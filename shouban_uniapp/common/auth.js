import config from './config';
import {
	postJson,
	get
} from './httpRequest';
import {
	getRuntimePlatform,
	isWechatBrowser,
	finishLoginNavigation
} from './platform';
import {
	getWxAppid,
	publicYuMing
} from './queue';
import {
	isOaOAuthEnabled
} from './oaOAuthConfig.js';

const OAUTH_STATE_KEY = 'oauth_login_state';

export const saveAuthSession = (payload = {}) => {
	const user = payload.user || payload;
	const token = payload.token || user.token || 'mock-token';
	uni.setStorageSync('token', token);
	uni.setStorageSync('userId', user.userId || user.id || '');
	uni.setStorageSync('phone', user.phone || '');
	uni.setStorageSync('userName', user.userName || user.nickName || '');
	uni.setStorageSync('invitationCode', user.invitationCode || '');
	uni.setStorageSync('avatar', user.avatar || '/static/logo.png');
	if (user.openId) {
		uni.setStorageSync('openId', user.openId);
	}
};

export const clearAuthSession = () => {
	['token', 'userId', 'phone', 'userName', 'invitationCode', 'avatar', 'openId', 'unionId'].forEach(key => {
		uni.removeStorageSync(key);
	});
};

const PASSWORD_LOGIN = {
	key: 'password',
	label: '账号密码登录',
	primary: false
};

const CODE_LOGIN = {
	key: 'phone-code',
	label: '验证码登录',
	primary: false
};

export const getLoginMethods = () => {
	const platform = getRuntimePlatform();
	if (platform === 'mp-weixin') {
		return [{
			key: 'mp-weixin',
			label: '微信一键登录',
			primary: true
		}];
	}
	if (platform === 'h5-wechat') {
		const methods = [{
			...PASSWORD_LOGIN,
			primary: true
		}, CODE_LOGIN];
		if (isOaOAuthEnabled()) {
			methods.unshift({
				key: 'oa-oauth',
				label: '公众号授权登录',
				primary: true
			});
			methods[1] = {
				...PASSWORD_LOGIN,
				primary: false
			};
		}
		return methods;
	}
	if (platform === 'app') {
		return [{
			...PASSWORD_LOGIN,
			primary: true
		}, CODE_LOGIN];
	}
	return [{
		...PASSWORD_LOGIN,
		primary: true
	}, CODE_LOGIN];
};

const requestLogin = (url, data = {}) => postJson(url, data).then(res => {
	if (res.code === 0) {
		saveAuthSession(res.data || {});
		return res;
	}
	return Promise.reject(res);
});

export const loginWithPassword = payload => requestLogin('/app/base/auth/phonePasswordLogin', payload);

export const loginWithPhoneCode = payload => requestLogin('/app/base/auth/phoneCodeLogin', {
	phoneNo: payload.phoneNo,
	verifyCode: payload.verifyCode
});

export const loginWithMpWeixin = () => new Promise((resolve, reject) => {
	// #ifdef MP-WEIXIN
	uni.login({
		provider: 'weixin',
		success: async loginRes => {
			try {
				const res = await get('/app/base/auth/wxLogin', {
					code: loginRes.code
				});
				if (res.code !== 0) {
					reject(res);
					return;
				}
				const data = res.data || {};
				if (data.bindPhone && data.loginVO) {
					saveAuthSession(data.loginVO);
					if (data.openid) {
						uni.setStorageSync('openId', data.openid);
					}
					resolve({
						loggedIn: true
					});
					return;
				}
				if (data.openid) {
					uni.setStorageSync('wxBindOpenId', data.openid);
					resolve({
						needBindPhone: true,
						openId: data.openid
					});
					return;
				}
				reject({
					msg: data.errmsg || '微信登录失败，请重试'
				});
			} catch (error) {
				reject(error);
			}
		},
		fail: reject
	});
	// #endif
	// #ifndef MP-WEIXIN
	requestLogin('/app/base/auth/mpWeixinLogin', {
		code: 'mock-mp-code'
	}).then(resolve).catch(reject);
	// #endif
});

export const bindMpWeixinPhone = async (phoneCode, openId) => {
	const phoneRes = await get('/app/base/auth/getWxUserPhoneNumber', {
		code: phoneCode,
		openId
	});
	if (phoneRes.code !== 0) {
		return Promise.reject(phoneRes);
	}
	const phone = phoneRes.data?.purePhoneNumber || phoneRes.data?.phoneNumber;
	if (!phone) {
		return Promise.reject({
			msg: '获取手机号失败'
		});
	}
	const registerRes = await postJson('/app/base/auth/wxJsRegister', {
		openId,
		phone,
		username: `用户${phone.slice(-4)}`
	});
	if (registerRes.code !== 0) {
		return Promise.reject(registerRes);
	}
	saveAuthSession(registerRes.data || {});
	if (openId) {
		uni.setStorageSync('openId', openId);
	}
	uni.removeStorageSync('wxBindOpenId');
	return registerRes;
};

export const loginWithAppWeixin = () => {
	// #ifdef APP-PLUS
	return new Promise((resolve, reject) => {
		uni.login({
			provider: 'weixin',
			success: res => {
				requestLogin('/app/base/auth/appWeixinLogin', {
					code: res.code
				}).then(resolve).catch(reject);
			},
			fail: reject
		});
	});
	// #endif
	return requestLogin('/app/base/auth/appWeixinLogin', {
		code: 'mock-app-code'
	});
};

const buildOAuthRedirectUri = () => {
	// #ifdef H5
	const {
		origin,
		pathname,
		hash
	} = window.location;
	const base = `${origin}${pathname}`;
	return encodeURIComponent(`${base}${hash || '#/'}`.replace(/\/$/, '/'));
	// #endif
	return encodeURIComponent(`${publicYuMing()}/`);
};

export const startOaOAuthLogin = () => {
	if (!isOaOAuthEnabled()) {
		return Promise.reject({
			msg: '公众号授权登录未开启'
		});
	}
	const appId = config.OAUTH_APPID || getWxAppid();
	const state = `oa_${Date.now()}`;
	uni.setStorageSync(OAUTH_STATE_KEY, state);

	// #ifdef H5
	if (!isWechatBrowser()) {
		return Promise.reject({
			msg: '请在微信内置浏览器中打开'
		});
	}
	const redirectUri = buildOAuthRedirectUri();
	const authUrl =
		`https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${redirectUri}&response_type=code&scope=snsapi_userinfo&state=${state}#wechat_redirect`;
	window.location.href = authUrl;
	return Promise.resolve({
		redirecting: true
	});
	// #endif

	return Promise.reject({
		msg: '当前环境不支持公众号授权'
	});
};

export const exchangeOaOAuthCode = (code, state = '') => requestLogin('/app/base/auth/oaOAuthLogin', {
	code,
	state
});

const parseH5AuthQuery = () => {
	// #ifdef H5
	const search = window.location.search || '';
	const hashQuery = (window.location.hash || '').split('?')[1] || '';
	const params = new URLSearchParams(search || hashQuery);
	return {
		code: params.get('code') || '',
		state: params.get('state') || ''
	};
	// #endif
	return {
		code: '',
		state: ''
	};
};

const cleanOAuthQuery = () => {
	// #ifdef H5
	const url = new URL(window.location.href);
	url.searchParams.delete('code');
	url.searchParams.delete('state');
	const hash = url.hash.split('?')[0] || '#/';
	window.history.replaceState({}, '', `${url.origin}${url.pathname}${hash}`);
	// #endif
};

export const handleOAuthReturn = async () => {
	// #ifdef H5
	if (!isWechatBrowser() || !isOaOAuthEnabled()) {
		return false;
	}
	const {
		code,
		state
	} = parseH5AuthQuery();
	if (!code) {
		return false;
	}
	const cachedState = uni.getStorageSync(OAUTH_STATE_KEY);
	if (cachedState && state && cachedState !== state) {
		uni.showToast({
			title: '授权状态校验失败',
			icon: 'none'
		});
		return false;
	}
	try {
		await exchangeOaOAuthCode(code, state);
		cleanOAuthQuery();
		uni.removeStorageSync(OAUTH_STATE_KEY);
		finishLoginNavigation();
		return true;
	} catch (error) {
		uni.showToast({
			title: error?.msg || '公众号登录失败',
			icon: 'none'
		});
		return false;
	}
	// #endif
	return false;
};

export const performLogin = async method => {
	if (method === 'password') {
		uni.navigateTo({
			url: '/pages/public/loginphone?mode=password'
		});
		return {
			navigated: true
		};
	}
	if (method === 'phone-code') {
		uni.navigateTo({
			url: '/pages/public/loginphone?mode=code'
		});
		return {
			navigated: true
		};
	}
	if (method === 'mp-weixin') {
		const res = await loginWithMpWeixin();
		if (res?.needBindPhone) {
			return res;
		}
		finishLoginNavigation();
		return res;
	}
	if (method === 'app-weixin') {
		const res = await loginWithAppWeixin();
		finishLoginNavigation();
		return res;
	}
	if (method === 'oa-oauth') {
		return startOaOAuthLogin();
	}
	return Promise.reject({
		msg: '不支持的登录方式'
	});
};

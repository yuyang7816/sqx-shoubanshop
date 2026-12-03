/**
 * 运行时平台识别
 * mp-weixin: 微信小程序
 * app: App
 * h5-wechat: H5 微信内置浏览器（公众号环境）
 * h5: H5 普通浏览器
 */
export const isWechatBrowser = () => {
	// #ifdef H5
	if (typeof navigator !== 'undefined') {
		return /micromessenger/i.test(navigator.userAgent);
	}
	// #endif
	return false;
};

export const getRuntimePlatform = () => {
	// #ifdef MP-WEIXIN
	return 'mp-weixin';
	// #endif

	// #ifdef APP-PLUS
	return 'app';
	// #endif

	// #ifdef H5
	return isWechatBrowser() ? 'h5-wechat' : 'h5';
	// #endif

	return 'unknown';
};

export const getPlatformLabel = () => {
	const map = {
		'mp-weixin': '微信小程序',
		app: 'App',
		'h5-wechat': '微信内置浏览器',
		h5: 'H5浏览器',
		unknown: '未知环境'
	};
	return map[getRuntimePlatform()] || '未知环境';
};

export const isLoggedIn = () => !!uni.getStorageSync('token');

export const whenLoggedIn = async (handler, fallback) => {
	if (!isLoggedIn()) {
		return typeof fallback === 'function' ? fallback() : fallback;
	}
	return handler();
};

const LOGIN_REDIRECT_KEY = 'login_redirect_url';
const MY_PAGE_URL = '/pages/my/index';

const normalizeLoginRedirect = url => {
	const path = String(url || MY_PAGE_URL).split('?')[0];
	// 登录成功后回到「我的」Tab，不进入用户信息编辑页
	if (path === '/pages/my/userinfo') {
		return MY_PAGE_URL;
	}
	return url || MY_PAGE_URL;
};

export const setLoginRedirect = url => {
	if (url) {
		uni.setStorageSync(LOGIN_REDIRECT_KEY, normalizeLoginRedirect(url));
	}
};

export const consumeLoginRedirect = () => {
	const url = normalizeLoginRedirect(uni.getStorageSync(LOGIN_REDIRECT_KEY) || MY_PAGE_URL);
	uni.removeStorageSync(LOGIN_REDIRECT_KEY);
	return url;
};

export const goLoginPage = (redirectUrl = '') => {
	const pages = getCurrentPages();
	const current = pages[pages.length - 1];
	const fallback = current ? `/${current.route}` : '/pages/my/index';
	setLoginRedirect(redirectUrl || fallback);
	uni.navigateTo({
		url: '/pages/public/login'
	});
};

export const ensureLoggedIn = (redirectUrl = '') => {
	if (isLoggedIn()) {
		return true;
	}
	goLoginPage(redirectUrl);
	return false;
};

export const finishLoginNavigation = () => {
	const url = consumeLoginRedirect();
	if (url.indexOf('/pages/') === 0 && [
		'/pages/index/index',
		'/pages/index/plus',
		'/pages/index/welfare',
		'/pages/Mall/index',
		'/pages/my/index'
	].includes(url.split('?')[0])) {
		uni.switchTab({
			url: url.split('?')[0]
		});
		return;
	}
	uni.redirectTo({
		url,
		fail: () => {
			uni.switchTab({
				url: '/pages/my/index'
			});
		}
	});
};

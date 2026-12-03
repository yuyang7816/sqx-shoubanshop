import {
	post
} from './httpRequest';
import {
	fetchUserWallet,
	payWithBalance
} from './mallApi.js';
import {
	getRuntimePlatform,
	isLoggedIn,
	goLoginPage
} from './platform';
import {
	hasPayMethodPickerHost,
	showPayMethodPicker
} from './payMethodPicker.js';
import {
	isOaOAuthEnabled
} from './oaOAuthConfig.js';

export const PAY_BUSINESS_TYPE = {
	MALL_ORDER: 'mall_order',
	DRAW_ORDER: 'draw_order',
	DELIVERY_FREIGHT: 'delivery_freight',
	WALLET_RECHARGE: 'wallet_recharge'
};

const WALLET_PAY_METHOD_ID = 3;

/** 与后端 BusinessType 枚举 code 对齐 */
const PAY_METHOD_META = {
	wechat: {
		id: 1,
		key: 'wechat',
		name: '微信支付',
		image: '/static/image/weixin.png'
	},
	alipay: {
		id: 2,
		key: 'alipay',
		name: '支付宝支付',
		image: '/static/image/zhifubao.png'
	}
};

const createWalletPayMethod = balance => {
	const amount = Number(balance || 0);
	return {
		id: WALLET_PAY_METHOD_ID,
		key: 'wallet',
		name: `余额支付（¥${amount.toFixed(2)}）`,
		image: '/static/image/index/ye.png',
		balance: amount
	};
};

const normalizePayMethodOptions = options => {
	if (typeof options === 'number') {
		return {
			amount: options
		};
	}
	return options || {};
};

export const getPayMethods = () => {
	if (!isLoggedIn()) {
		return [];
	}
	const platform = getRuntimePlatform();
	if (platform === 'mp-weixin') {
		return [PAY_METHOD_META.wechat];
	}
	if (platform === 'h5-wechat') {
		return isOaOAuthEnabled() ? [PAY_METHOD_META.wechat] : [];
	}
	if (platform === 'app') {
		return [PAY_METHOD_META.wechat, PAY_METHOD_META.alipay];
	}
	if (platform === 'h5') {
		return [PAY_METHOD_META.alipay];
	}
	return [PAY_METHOD_META.alipay];
};

export const getOnlinePayMethods = () => getPayMethods();

const appendWalletPayMethodIfNeeded = async (methods, businessType) => {
	if (businessType === PAY_BUSINESS_TYPE.WALLET_RECHARGE || !isLoggedIn()) {
		return methods;
	}
	try {
		const wallet = await fetchUserWallet();
		if (Number(wallet?.amount || 0) > 0) {
			methods.unshift(createWalletPayMethod(wallet.amount));
		}
	} catch (error) {
		// 余额查询失败时不影响在线支付
	}
	return methods;
};

/** 获取可用支付方式；余额 > 0 时追加余额支付（充值除外） */
export const getAvailablePayMethods = async (options = {}) => {
	const {
		amount = 0,
		businessType
	} = normalizePayMethodOptions(options);
	const methods = [...getPayMethods()];
	return appendWalletPayMethodIfNeeded(methods, businessType);
};

export const getDefaultPayMethod = async (options = {}) => {
	const methods = await getAvailablePayMethods(options);
	return methods[0]?.key || '';
};

export const choosePayMethod = async (options = {}) => {
	const normalized = normalizePayMethodOptions(options);
	const methods = await getAvailablePayMethods(normalized);
	if (!methods.length && Number(normalized.amount || 0) > 0) {
		throw new Error('暂无可用支付方式');
	}
	if (!hasPayMethodPickerHost()) {
		throw new Error('支付选择器未就绪');
	}
	const result = await showPayMethodPicker({
		methods,
		amount: normalized.amount,
		defaultKey: methods[0]?.key,
		deduct: normalized.deduct
	});
	return typeof result === 'object' ? result.payMethod : result;
};

const getDefaultOnlinePayMethod = () => getOnlinePayMethods()[0]?.key || '';

const getWxAppScene = () => {
	const platform = getRuntimePlatform();
	if (platform === 'mp-weixin') {
		return 'ma';
	}
	if (platform === 'h5-wechat') {
		return 'mp';
	}
	if (platform === 'app') {
		return 'app';
	}
	return '';
};

const getPayTradeType = () => {
	const platform = getRuntimePlatform();
	if (platform === 'mp-weixin' || platform === 'h5-wechat') {
		return 'JSAPI';
	}
	if (platform === 'app') {
		return 'APP';
	}
	return 'H5';
};

const getPayChannel = payMethod => (payMethod === 'alipay' ? 'ali' : 'wx');

const buildPayRedirectUri = redirectUri => {
	const path = redirectUri || '/pages/my/index';
	// #ifdef H5
	if (typeof window !== 'undefined' && !/^https?:\/\//i.test(path)) {
		const normalized = path.startsWith('/') ? path : `/${path}`;
		return `${window.location.origin}/#${normalized}`;
	}
	// #endif
	return path;
};

const unwrapPayResponse = res => {
	if (!res || res.code !== 0) {
		throw new Error(res?.msg || '支付失败');
	}
	return res.data;
};

export const PAY_PENDING_TIP = '已跳转支付宝，请完成付款';

export const isPayPending = payResult => !!(payResult?.success && payResult?.pending);

export const isPayCompleted = payResult => !!(payResult?.success && !payResult?.pending);

const resolveAlipayHtml = orderInfo => {
	const raw = orderInfo?.appOrderInfo ?? orderInfo?.raw ?? '';
	if (typeof raw === 'string') {
		return raw.trim();
	}
	if (raw && typeof raw === 'object') {
		return String(raw.body || raw.form || raw.pageRedirectionData || '').trim();
	}
	return '';
};

const parsePayPayload = payload => {
	if (!payload) {
		return {};
	}
	if (typeof payload === 'object') {
		return payload;
	}
	try {
		return JSON.parse(payload);
	} catch (e) {
		return {
			raw: payload
		};
	}
};

/** 微信 SDK 返回 packageValue，小程序/JSAPI 调起需要 package */
const normalizeWechatPayParams = (params = {}) => {
	const pkg = params.package
		|| params.packageValue
		|| (params.prepayId ? `prepay_id=${params.prepayId}` : '');
	return {
		...params,
		appId: params.appId || params.appid,
		timeStamp: params.timeStamp || params.timestamp || '',
		nonceStr: params.nonceStr || params.noncestr,
		package: pkg,
		signType: params.signType || params.sign_type || 'MD5',
		paySign: params.paySign || params.pay_sign
	};
};

/** 调用后端 PayController 统一支付（支付前业务校验 + 获取支付参数） */
export const invokeUnifiedPay = async (options = {}) => {
	const payMethod = options.payMethod || await getDefaultPayMethod(options);
	const payload = {
		orderNo: options.orderNo,
		businessType: options.businessType,
		tradeType: options.tradeType || getPayTradeType(),
		redirectUri: buildPayRedirectUri(options.redirectUri || options.redirectUrl),
		amount: Number(options.amount || 0),
		channel: options.channel || getPayChannel(payMethod),
		openId: options.openId || uni.getStorageSync('openId') || '',
		wxAppScene: options.wxAppScene || getWxAppScene()
	};
	return unwrapPayResponse(await post('/app/base/pay/pay', payload));
};

const invokeWeixinJsapiPay = params => new Promise((resolve, reject) => {
	const normalized = normalizeWechatPayParams(params);
	if (!normalized.timeStamp || !normalized.package || !normalized.paySign) {
		reject(new Error('微信支付参数异常'));
		return;
	}
	const payParams = {
		appId: normalized.appId,
		timeStamp: String(normalized.timeStamp),
		nonceStr: normalized.nonceStr,
		package: normalized.package,
		signType: normalized.signType,
		paySign: normalized.paySign
	};
	const invoke = () => {
		// eslint-disable-next-line no-undef
		WeixinJSBridge.invoke('getBrandWCPayRequest', payParams, res => {
			const msg = String(res?.err_msg || '');
			if (msg.includes(':ok')) {
				resolve({
					success: true,
					payType: '微信JSAPI支付',
					raw: res
				});
				return;
			}
			if (msg.includes(':cancel')) {
				reject(new Error('支付已取消'));
				return;
			}
			reject(new Error(msg || '微信支付失败'));
		});
	};
	// eslint-disable-next-line no-undef
	if (typeof WeixinJSBridge === 'undefined') {
		document.addEventListener('WeixinJSBridgeReady', invoke, false);
	} else {
		invoke();
	}
});

const submitAlipayForm = html => {
	const content = String(html || '').trim();
	if (!content) {
		throw new Error('支付宝支付参数异常');
	}
	if (!/<form[\s>]/i.test(content)) {
		throw new Error('支付宝支付参数异常');
	}

	// H5 SPA 内动态 append 表单 submit 往往不会真正跳转，直接写入整页表单最可靠
	// #ifdef H5
	document.open();
	document.write(content);
	document.close();
	// #endif

	// #ifndef H5
	const wrap = document.createElement('div');
	wrap.style.display = 'none';
	wrap.innerHTML = content;
	document.body.appendChild(wrap);
	const form = wrap.querySelector('form');
	if (!form) {
		document.body.removeChild(wrap);
		throw new Error('支付宝支付参数异常');
	}
	form.submit();
	// #endif

	return {
		success: true,
		pending: true,
		payType: '支付宝支付'
	};
};

const requestWechatPay = (orderInfo = {}) => new Promise((resolve, reject) => {
	const payParams = normalizeWechatPayParams(parsePayPayload(orderInfo.wxPayParams || orderInfo.appOrderInfo));
	if (!payParams.timeStamp || !payParams.package || !payParams.paySign) {
		reject(new Error('微信支付参数异常'));
		return;
	}

	// #ifdef MP-WEIXIN
	uni.requestPayment({
		provider: 'wxpay',
		timeStamp: String(payParams.timeStamp),
		nonceStr: payParams.nonceStr,
		package: payParams.package,
		signType: payParams.signType,
		paySign: payParams.paySign,
		success: res => resolve({
			success: true,
			payType: '微信支付',
			raw: res
		}),
		fail: reject
	});
	return;
	// #endif

	// #ifdef APP-PLUS
	uni.requestPayment({
		provider: 'wxpay',
		orderInfo: orderInfo.appOrderInfo || payParams,
		success: res => resolve({
			success: true,
			payType: '微信支付',
			raw: res
		}),
		fail: reject
	});
	return;
	// #endif

	// #ifdef H5
	if (getRuntimePlatform() === 'h5-wechat') {
		invokeWeixinJsapiPay(payParams).then(resolve).catch(reject);
		return;
	}
	reject(new Error('当前环境不支持微信支付'));
	// #endif

	reject(new Error('当前环境不支持微信支付'));
});

const requestAlipayPay = (orderInfo = {}) => new Promise((resolve, reject) => {
	const payContent = resolveAlipayHtml(orderInfo);

	// #ifdef APP-PLUS
	uni.requestPayment({
		provider: 'alipay',
		orderInfo: payContent,
		success: res => resolve({
			success: true,
			payType: '支付宝支付',
			raw: res
		}),
		fail: reject
	});
	return;
	// #endif

	// #ifdef H5
	try {
		resolve(submitAlipayForm(payContent));
	} catch (error) {
		reject(error);
	}
	return;
	// #endif

	reject(new Error('当前环境不支持支付宝支付'));
});

const requestWalletPay = async (options = {}) => {
	await payWithBalance({
		orderNo: options.orderNo,
		businessType: options.businessType
	});
	return {
		success: true,
		payType: '余额支付'
	};
};

export const requestPayment = async (options = {}) => {
	if (!isLoggedIn()) {
		goLoginPage(options.redirectUrl || '/pages/index/orderDet');
		return {
			success: false,
			needLogin: true
		};
	}

	let payMethod = options.payMethod;
	if (!payMethod) {
		try {
			payMethod = await choosePayMethod(options);
		} catch (error) {
			return {
				success: false,
				cancelled: true,
				error
			};
		}
	}
	const amount = Number(options.amount || 0);
	const hasPayContext = !!(options.orderNo && options.businessType);

	if (!hasPayContext) {
		uni.showToast({
			title: '支付参数不完整',
			icon: 'none'
		});
		return {
			success: false,
			error: new Error('支付参数不完整')
		};
	}

	if (payMethod === 'wallet') {
		try {
			return await requestWalletPay(options);
		} catch (error) {
			uni.showToast({
				title: error?.message || error?.msg || '余额支付失败',
				icon: 'none'
			});
			return {
				success: false,
				error
			};
		}
	}

	try {
		const payPayload = await invokeUnifiedPay({
			...options,
			payMethod,
			amount
		});
		const parsedPayload = parsePayPayload(payPayload);
		const payOrderInfo = {
			...options,
			amount,
			appOrderInfo: typeof payPayload === 'string' ? payPayload : payPayload,
			wxPayParams: parsedPayload,
			raw: typeof payPayload === 'string'
				? payPayload
				: (parsedPayload.raw || parsedPayload.body || '')
		};

		if (payMethod === 'alipay') {
			return await requestAlipayPay(payOrderInfo);
		}
		return await requestWechatPay(payOrderInfo);
	} catch (error) {
		const errMsg = String(error?.errMsg || error?.message || error?.msg || '');
		const cancelled = errMsg.includes('cancel') || errMsg.includes('取消');
		uni.showToast({
			title: cancelled ? '支付已取消' : (errMsg || '支付失败'),
			icon: 'none'
		});
		return {
			success: false,
			cancelled: true,
			error
		};
	}
};

export const getPayTypeLabel = payMethod => {
	if (payMethod === 'wallet') {
		return '余额支付';
	}
	if (payMethod === 'alipay') {
		return '支付宝支付';
	}
	const platform = getRuntimePlatform();
	if (platform === 'h5-wechat') {
		return '微信JSAPI支付';
	}
	return '微信支付';
};

export const requestOnlinePayment = async (options = {}) => requestPayment({
	...options,
	redirectUrl: options.redirectUrl || '/my/wallet/index'
});

export {
	getDefaultOnlinePayMethod
};

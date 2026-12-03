import {
	fetchConfigInfo
} from './mallApi.js';

const STORAGE_KEYS = {
	mode: 'SelKeFu',
	phone: 'kefuPhone',
	wxNumber: 'sys_customer_wx_number',
	qrcode: 'sys_customer_qrcode',
	corpId: 'SelKeFuAppId',
	link: 'SelKeFuLink',
	imWelcome: 'sys_customer_im_welcome'
};

/** 1=企业微信 2=电话 4=微信二维码 5=在线IM */
export const CUSTOMER_MODES = {
	WECOM: '1',
	PHONE: '2',
	WX_QR: '4',
	IM: '5'
};

const pickMode = value => {
	const mode = String(value || '').trim();
	if (mode === '3') {
		return CUSTOMER_MODES.WX_QR;
	}
	return ['1', '2', '4', '5'].includes(mode) ? mode : CUSTOMER_MODES.WX_QR;
};

export const loadCustomerServiceConfig = async () => {
	try {
		const [
			mode,
			phone,
			wxNumber,
			qrcode,
			corpId,
			link,
			imWelcome
		] = await Promise.all([
			fetchConfigInfo('sys_customer_mode').catch(() => ''),
			fetchConfigInfo('sys_customer_phone').catch(() => ''),
			fetchConfigInfo('sys_customer_wx_number').catch(() => ''),
			fetchConfigInfo('sys_customer_qrcode').catch(() => ''),
			fetchConfigInfo('sys_customer_corp_id').catch(() => ''),
			fetchConfigInfo('sys_customer_link').catch(() => ''),
			fetchConfigInfo('sys_customer_im_welcome').catch(() => '')
		]);
		const resolvedMode = pickMode(mode);
		uni.setStorageSync(STORAGE_KEYS.mode, resolvedMode);
		if (phone) uni.setStorageSync(STORAGE_KEYS.phone, phone);
		if (wxNumber) uni.setStorageSync(STORAGE_KEYS.wxNumber, wxNumber);
		if (qrcode) uni.setStorageSync(STORAGE_KEYS.qrcode, qrcode);
		if (corpId) uni.setStorageSync(STORAGE_KEYS.corpId, corpId);
		if (link) uni.setStorageSync(STORAGE_KEYS.link, link);
		if (imWelcome) uni.setStorageSync(STORAGE_KEYS.imWelcome, imWelcome);
		return {
			mode: resolvedMode,
			phone,
			wxNumber,
			qrcode,
			corpId,
			link,
			imWelcome
		};
	} catch (e) {
		return {
			mode: uni.getStorageSync(STORAGE_KEYS.mode) || CUSTOMER_MODES.WX_QR
		};
	}
};

const goLoginInfo = () => {
	uni.navigateTo({
		url: '/pages/public/login'
	});
};

const openWebOrPage = url => {
	if (!url) {
		return;
	}
	if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1) {
		uni.navigateTo({
			url
		});
		return;
	}
	// #ifndef H5
	uni.navigateTo({
		url: `/pages/index/webView?url=${encodeURIComponent(url)}`
	});
	// #endif
	// #ifdef H5
	window.location.href = url;
	// #endif
};

/** 统一客服入口：企业微信 / 电话 / 微信二维码 / 在线IM */
export const openCustomerService = (options = {}) => {
	const requireLogin = options.requireLogin !== false;
	if (requireLogin && !uni.getStorageSync('token')) {
		goLoginInfo();
		return;
	}
	const mode = String(uni.getStorageSync(STORAGE_KEYS.mode) || CUSTOMER_MODES.WX_QR);
	if (mode === CUSTOMER_MODES.WECOM) {
		// #ifdef MP-WEIXIN
		try {
			wx.openCustomerServiceChat({
				extInfo: {
					url: uni.getStorageSync(STORAGE_KEYS.link)
				},
				corpId: uni.getStorageSync(STORAGE_KEYS.corpId),
				fail() {
					uni.showToast({
						title: '企业客服暂不可用',
						icon: 'none'
					});
				}
			});
		} catch (error) {
			uni.showToast({
				title: '请更新至微信最新版本',
				icon: 'none'
			});
		}
		return;
		// #endif
		openWebOrPage(uni.getStorageSync(STORAGE_KEYS.link));
		return;
	}
	if (mode === CUSTOMER_MODES.PHONE) {
		const phone = uni.getStorageSync(STORAGE_KEYS.phone);
		if (!phone) {
			uni.showToast({
				title: '暂未配置客服电话',
				icon: 'none'
			});
			return;
		}
		uni.makePhoneCall({
			phoneNumber: phone
		});
		return;
	}
	if (mode === CUSTOMER_MODES.IM) {
		uni.navigateTo({
			url: '/my/setting/imChat'
		});
		return;
	}
	uni.navigateTo({
		url: '/my/setting/customer'
	});
};

export const getCustomerMode = () => {
	const mode = String(uni.getStorageSync(STORAGE_KEYS.mode) || CUSTOMER_MODES.WX_QR);
	return mode === '3' ? CUSTOMER_MODES.WX_QR : mode;
};

export const getImWelcomeText = () => uni.getStorageSync(STORAGE_KEYS.imWelcome)
	|| '您好，在线客服为您服务，请描述您的问题~';

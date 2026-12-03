const INVITER_CODE_KEY = 'inviterCode';

const pickCode = value => {
	if (!value || typeof value !== 'string') {
		return '';
	}
	return value.trim();
};

export const parseInviterCodeFromOptions = (options = {}) => {
	let code = pickCode(options.inviterCode || options.invitationCode || '');
	if (code || !options.scene) {
		return code;
	}
	const scene = decodeURIComponent(String(options.scene));
	const matched = scene.match(/(?:inviterCode|invitationCode)[=:]([A-Za-z0-9]+)/i);
	if (matched) {
		return pickCode(matched[1]);
	}
	if (/^[A-Za-z0-9]{4,12}$/.test(scene)) {
		return scene;
	}
	return '';
};

export const parseInviterCodeFromUrl = () => {
	// #ifdef H5
	if (typeof window !== 'undefined' && window.location && window.location.search) {
		const params = new URLSearchParams(window.location.search);
		return pickCode(params.get('inviterCode') || params.get('invitationCode') || '');
	}
	// #endif
	return '';
};

export const saveInviterCode = code => {
	const nextCode = pickCode(code);
	if (!nextCode) {
		return false;
	}
	uni.setStorageSync(INVITER_CODE_KEY, nextCode);
	return true;
};

export const getInviterCode = () => pickCode(uni.getStorageSync(INVITER_CODE_KEY) || '');

export const clearInviterCode = () => {
	uni.removeStorageSync(INVITER_CODE_KEY);
};

export const captureInviterCode = (options = {}) => {
	const code = parseInviterCodeFromOptions(options) || parseInviterCodeFromUrl();
	if (code) {
		saveInviterCode(code);
		return code;
	}
	return '';
};

export const buildInviteShareUrl = (baseUrl, invitationCode) => {
	const code = pickCode(invitationCode);
	const url = String(baseUrl || '').trim();
	if (!url) {
		return code ? `?inviterCode=${encodeURIComponent(code)}` : '';
	}
	if (!code) {
		return url;
	}
	const joiner = url.includes('?') ? '&' : '?';
	return `${url}${joiner}inviterCode=${encodeURIComponent(code)}`;
};

/** H5 / App 扫码注册链接（history 路由） */
export const buildInviteRegisterUrl = (baseUrl, invitationCode) => {
	const code = pickCode(invitationCode);
	const domain = String(baseUrl || '').trim().replace(/\/+$/, '');
	if (!domain) {
		return code ? `/pages/public/register?inviterCode=${encodeURIComponent(code)}` : '';
	}
	if (!code) {
		return domain;
	}
	const registerPath = '/pages/public/register';
	if (domain.includes(registerPath)) {
		return buildInviteShareUrl(domain, code);
	}
	return `${domain}${registerPath}?inviterCode=${encodeURIComponent(code)}`;
};

/** 小程序分享 / 转发路径（不含前导 /） */
export const buildInviteSharePath = (invitationCode, target = 'register') => {
	const code = pickCode(invitationCode);
	if (target === 'index') {
		return code
			? `pages/index/index?inviterCode=${encodeURIComponent(code)}`
			: 'pages/index/index';
	}
	return code
		? `pages/public/register?inviterCode=${encodeURIComponent(code)}`
		: 'pages/public/register';
};

import {
	fetchConfigInfo,
	resolveMediaUrl
} from './mallApi.js';
import {
	showAppModal
} from './appModal.js';

const STORAGE_KEYS = {
	qrcode: 'sys_official_group_qrcode',
	title: 'sys_official_group_title',
	subtitle: 'sys_official_group_subtitle',
	tips: 'sys_official_group_tips'
};

export const OFFICIAL_GROUP_DEFAULTS = {
	title: '加入官方交流群',
	subtitle: '超多惊喜等着你',
	tips: [
		'1.套系上新资讯抢先知',
		'2.精彩福利活动不错过',
		'3.潮玩经验的交流与分享'
	],
	qrcode: '/static/logo.png',
	tipText: '长按图片保存二维码'
};

const parseTips = raw => {
	const text = String(raw || '').trim();
	if (!text) {
		return [...OFFICIAL_GROUP_DEFAULTS.tips];
	}
	return text.split(/\r?\n/).map(item => item.trim()).filter(Boolean);
};

export const getOfficialGroupPayload = () => {
	const qrcodeRaw = uni.getStorageSync(STORAGE_KEYS.qrcode) || OFFICIAL_GROUP_DEFAULTS.qrcode;
	return {
		title: uni.getStorageSync(STORAGE_KEYS.title) || OFFICIAL_GROUP_DEFAULTS.title,
		subtitle: uni.getStorageSync(STORAGE_KEYS.subtitle) || OFFICIAL_GROUP_DEFAULTS.subtitle,
		qrcode: resolveMediaUrl(qrcodeRaw),
		tips: parseTips(uni.getStorageSync(STORAGE_KEYS.tips)),
		tipText: OFFICIAL_GROUP_DEFAULTS.tipText
	};
};

export const loadOfficialGroupConfig = async () => {
	try {
		const [qrcode, title, subtitle, tips] = await Promise.all([
			fetchConfigInfo('sys_official_group_qrcode').catch(() => ''),
			fetchConfigInfo('sys_official_group_title').catch(() => ''),
			fetchConfigInfo('sys_official_group_subtitle').catch(() => ''),
			fetchConfigInfo('sys_official_group_tips').catch(() => '')
		]);
		if (qrcode) uni.setStorageSync(STORAGE_KEYS.qrcode, qrcode);
		if (title) uni.setStorageSync(STORAGE_KEYS.title, title);
		if (subtitle) uni.setStorageSync(STORAGE_KEYS.subtitle, subtitle);
		if (tips) uni.setStorageSync(STORAGE_KEYS.tips, tips);
		return getOfficialGroupPayload();
	} catch (error) {
		return getOfficialGroupPayload();
	}
};

export const showOfficialGroupModal = async (options = {}) => {
	const payload = await loadOfficialGroupConfig();
	return showAppModal({
		mode: 'group',
		showCancel: false,
		confirmText: '关闭',
		...payload,
		...options
	});
};

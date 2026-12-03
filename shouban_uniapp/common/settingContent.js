import {
	fetchConfigInfo
} from './mallApi.js';
import {
	goLoginPage,
	isLoggedIn
} from './platform.js';

/** 设置中心协议/说明类配置 key */
export const SETTING_CONFIG_KEYS = {
	about: 'sys_about_me',
	userAgreement: 'prot_user',
	privacy: 'prot_privacy',
	purchase: 'prot_delivery'
};

export const formatSettingHtml = html => String(html || '')
	.replace(/<img/gi, '<img style="width:100%;height:auto;"');

export async function loadSettingContent(key) {
	const value = await fetchConfigInfo(key);
	return formatSettingHtml(String(value || '').trim());
}

/** 需登录才能访问的设置子页 */
export const SETTING_LOGIN_PATHS = [
	'/my/setting/feedback',
	'/my/setting/zhuxiao',
	'/my/setting/imChat'
];

export function isSettingLoginRequired(path = '') {
	return SETTING_LOGIN_PATHS.some(item => String(path).startsWith(item));
}

export function goSettingPage(path) {
	if (isSettingLoginRequired(path) && !isLoggedIn()) {
		goLoginPage(path);
		return;
	}
	uni.navigateTo({
		url: path
	});
}

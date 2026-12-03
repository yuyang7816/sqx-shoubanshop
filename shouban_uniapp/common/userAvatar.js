import {
	resolveMediaUrl
} from './mallApi.js';

/** 用户无头像时的本地默认图（与登录页品牌 logo 一致） */
export const DEFAULT_USER_AVATAR = '/static/logo.png';

/** 在线客服默认头像 */
export const DEFAULT_SERVICE_AVATAR = '/static/image/service-avatar.svg';

export const isEmptyAvatar = (avatar = '') => {
	const text = String(avatar || '').trim();
	return !text || text === 'null' || text === 'undefined';
};

/** 返回可用的头像地址（本地路径或远程 URL 字符串） */
export const resolveUserAvatar = (avatar = '', fallback = DEFAULT_USER_AVATAR) => {
	if (isEmptyAvatar(avatar)) {
		return fallback;
	}
	return String(avatar).trim();
};

/** 返回可直接用于 image 组件的完整地址 */
export const resolveUserAvatarUrl = (avatar = '') => resolveMediaUrl(resolveUserAvatar(avatar));

const isDefaultAvatarPath = (avatar = '') => {
	const text = String(avatar || '').trim();
	return !text
		|| text === DEFAULT_USER_AVATAR
		|| text.endsWith('/static/logo.png')
		|| text.endsWith('static/logo.png');
};

export const normalizeUserAvatarForSave = (avatar = '') => {
	if (isEmptyAvatar(avatar) || isDefaultAvatarPath(avatar)) {
		return '';
	}
	return String(avatar).trim();
};

export const getStoredUserAvatarUrl = () => resolveUserAvatarUrl(uni.getStorageSync('avatar'));

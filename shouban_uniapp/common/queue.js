import {
	getH5SiteOrigin
} from './config.js';

export const getWxAppid = () => {
	return '';
};
export const getInvitation = () => {
	return uni.getStorageSync('publicRelation');
};
export const getAppDownUrl = () => {
	return uni.getStorageSync('appurl');
};
export const publicYuMing = () => getH5SiteOrigin();
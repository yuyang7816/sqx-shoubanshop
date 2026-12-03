import {
	fetchInviteH5Domain
} from './inviteConfig.js';
import {
	getH5SiteOrigin
} from './config.js';
import {
	resolveMediaUrl
} from './mallApi.js';
import {
	getInviterCode
} from './invite.js';
import {
	showShareLinkModal
} from './shareLinkModal.js';

const getShareInviterCode = () => {
	const ownCode = String(uni.getStorageSync('invitationCode') || '').trim();
	return ownCode || getInviterCode();
};

/** 小程序分享路径（不含前导 /） */
export const buildGoodsSharePath = (goodsId, inviterCode = '') => {
	const id = Number(goodsId);
	if (!id) {
		return 'pages/index/detail';
	}
	let path = `pages/index/detail?id=${id}`;
	const code = String(inviterCode || getShareInviterCode() || '').trim();
	if (code) {
		path += `&inviterCode=${encodeURIComponent(code)}`;
	}
	return path;
};

/** H5 / App 链接分享地址 */
export const buildGoodsShareUrl = async (goodsId, inviterCode = '') => {
	const id = Number(goodsId);
	const code = String(inviterCode || getShareInviterCode() || '').trim();
	const query = code
		? `/pages/index/detail?id=${id}&inviterCode=${encodeURIComponent(code)}`
		: `/pages/index/detail?id=${id}`;

	let domain = String(await fetchInviteH5Domain() || '').trim().replace(/\/+$/, '');
	if (!domain) {
		domain = getH5SiteOrigin();
	}
	// #ifdef H5
	if (!domain && typeof window !== 'undefined' && window.location?.origin) {
		domain = window.location.origin;
	}
	// #endif
	if (!domain) {
		return query;
	}
	return `${domain}${query}`;
};

/** 商品分享：弹框展示链接并支持复制；小程序同时支持原生转发 */
export const shareMallGoods = async (goods = {}) => {
	const goodsId = Number(goods.id);
	const name = goods.name || '精选好物';
	const price = Number(goods.price || 0).toFixed(2);
	const imageUrl = resolveMediaUrl(goods.imageUrl || '');
	const shareUrl = await buildGoodsShareUrl(goodsId);
	const shareText = `${name} ¥${price}\n${shareUrl}`;

	await showShareLinkModal({
		title: '分享商品',
		subtitle: `${name} ¥${price}`,
		link: shareUrl,
		copyText: shareText,
		confirmText: '复制链接',
		cancelText: '关闭'
	});

	return {
		title: name,
		path: buildGoodsSharePath(goodsId),
		imageUrl
	};
};

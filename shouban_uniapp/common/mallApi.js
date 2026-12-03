import config from './config';
import {
	postJson,
	get
} from './httpRequest';
import {
	formatOrderPayType
} from './orderFormat.js';

const SELECTED_PRODUCT_KEY = 'mall_selected_product';
const SELECTED_ADDRESS_KEY = 'selected_address_id';
const SELECTED_COUPON_KEY = 'selected_coupon';
const SELECTED_DEMON_PRIZES_KEY = 'selected_demon_prizes';

export const COLLECTION_TARGET = {
	MALL_GOODS: 1,
	PLUS_PACK: 2,
	FAN_PACK: 3
};

const unwrap = res => {
	if (!res || res.code !== 0) {
		throw new Error(res?.msg || '请求失败');
	}
	return res.data;
};

const toNumber = value => Number(value || 0);

const formatTime = value => {
	if (!value) {
		return '';
	}
	return String(value).replace('T', ' ').slice(0, 19);
};

/** 将相对路径转为可访问的完整媒体地址 */
export const resolveMediaUrl = (url = '') => {
	const text = String(url || '').trim();
	if (!text) {
		return '';
	}
	if (/^(https?:\/\/|data:|\/static\/|wxfile:\/\/|blob:)/i.test(text)) {
		return text;
	}
	if (text.startsWith('/')) {
		return `${config.APIHOST}${text}`;
	}
	return `${config.UPLOADAPI}/${text.replace(/^\/+/, '')}`;
};

const isProxiedCanvasImageUrl = (url = '') => /\/file\/proxy\?url=/i.test(String(url));

/** H5 Canvas 绘制远程图时走同源代理，避免 OSS 跨域 */
export const resolveCanvasImageUrl = (url = '') => {
	const resolved = resolveMediaUrl(url);
	if (!resolved) {
		return '';
	}
	if (isProxiedCanvasImageUrl(resolved)) {
		return resolved;
	}
	if (typeof window !== 'undefined' && 'document' in window && /^https?:\/\//i.test(resolved)) {
		return `${config.APIHOST}/file/proxy?url=${encodeURIComponent(resolved)}`;
	}
	return resolved;
};

const MESSAGE_TYPE_LABEL = {
	1: '系统公告',
	2: '个人消息'
};

export const isImChatMessage = item => {
	const url = String(item?.url || '');
	const title = String(item?.title || '');
	return /imChat|customer-chat|customerChat/i.test(url)
		|| ['客服回复', '在线客服', '客服消息'].includes(title);
};

const mapMessage = item => {
	const imageUrlsRaw = item?.imageUrls || item?.image_urls || '';
	const imageUrls = String(imageUrlsRaw)
		.split(',')
		.map(s => s.trim())
		.filter(Boolean);
	return {
		id: item.id,
		title: item.title || '',
		content: item.content || '',
		type: item.type,
		typeLabel: MESSAGE_TYPE_LABEL[item.type] || '消息',
		isRead: item.isRead === 1 || item.is_read === 1,
		url: item.url || '',
		imageUrls,
		createTime: formatTime(item.createTime || item.create_time)
	};
};

const isBadGoodsImageUrl = (url = '') => !url || /placeholder|via\.placeholder|wikimedia\.org|192\.168\.|127\.0\.0\.1|localhost/i.test(String(url));

const GOODS_IMAGE_FALLBACK_RULES = [
	[/初音|雪未来|miku/i, 'https://tu.mianyazuju.com/2026/08/10/4889aad1-385f-460e-8c29-7164970cf77b.jpg'],
	[/炭治郎/i, 'https://tu.mianyazuju.com/2026/08/10/62558325-2ef1-470d-ba97-dfecbdb1a68c.jpg'],
	[/祢豆子/i, 'https://tu.mianyazuju.com/2026/08/10/9090f169-dc02-4764-9e4e-b648090e32c7.jpg'],
	[/五条悟|咒术/i, 'https://tu.mianyazuju.com/2026/08/10/348505fa-a78d-4a67-a036-2c9831c91933.jpg'],
	[/雷电将军|原神.*手办/i, 'https://tu.mianyazuju.com/2026/08/10/d103895b-ace0-4691-a870-7a9c063a6b20.jpg'],
	[/原神/i, 'https://tu.mianyazuju.com/2026/08/10/507777b3-3f08-438b-8659-80d70b9c2ff8.jpg'],
	[/初号机|EVA/i, 'https://tu.mianyazuju.com/2026/08/10/ade26e2e-fe93-4d2e-9f4a-b39a559ca4aa.jpg'],
	[/路飞|海贼王/i, 'https://tu.mianyazuju.com/2026/08/10/b3136694-0bb7-4468-bc37-c07a363d0de1.jpg'],
	[/鸣人|火影/i, 'https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg'],
	[/盲盒/i, 'https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg'],
	[/机甲|高达|机动战士/i, 'https://tu.mianyazuju.com/2026/08/10/d1abb2e5-3418-4ef3-96a8-2a1fb2771882.jpg']
];

const resolveGoodsImageUrl = (name = '', imageUrl = '') => {
	if (!isBadGoodsImageUrl(imageUrl)) {
		return resolveMediaUrl(imageUrl);
	}
	const text = String(name || '');
	for (const [pattern, url] of GOODS_IMAGE_FALLBACK_RULES) {
		if (pattern.test(text)) {
			return resolveMediaUrl(url);
		}
	}
	return '/static/logo.png';
};

export const mapGoodsCard = item => ({
	id: item.id,
	name: item.name,
	imageUrl: resolveGoodsImageUrl(item.name, item.imageUrl),
	price: toNumber(item.price),
	originPrice: toNumber(item.originPrice),
	category: item.category,
	freightBase: item.freightBase == null ? null : toNumber(item.freightBase),
	freightFreeAmount: item.freightFreeAmount == null ? null : toNumber(item.freightFreeAmount)
});

export const fetchMallCategoryList = async () => unwrap(await get('/app/mall/category/list')) || [];

export const mapPlusPackCard = item => ({
	id: item.id,
	name: item.name,
	imageUrl: item.imageUrl,
	price: toNumber(item.priceSingle),
	priceSingle: toNumber(item.priceSingle)
});

export const mapFanPackCard = item => ({
	id: item.id,
	name: item.name,
	imageUrl: resolveMediaUrl(item.imageUrl) || '/static/logo.png',
	price: toNumber(item.priceSingle),
	priceSingle: toNumber(item.priceSingle)
});

export const mapHouseCard = item => ({
	id: item.id,
	name: item.name,
	intro: item.intro,
	value: toNumber(item.totalValue),
	users: item.joinCount || 0,
	prizes: item.prizeCount || 0,
	status: item.status === 2 ? 'ended' : item.status === 0 ? 'draft' : 'running',
	houseType: item.houseType,
	creatorId: item.creatorId,
	roomType: item.roomType || 1,
	hasPassword: !!item.hasPassword,
	openType: item.openType || 1,
	drawTime: item.drawTime || '',
	createTime: item.createTime || '',
	joined: !!item.joined,
	participants: (item.participants || []).map(participant => ({
		userId: participant.userId,
		userName: participant.userName || '玩家',
		avatar: resolveMediaUrl(participant.avatar)
	})),
	prizeItems: (item.prizes || []).map(prize => ({
		id: prize.id,
		name: prize.prizeName,
		prizeName: prize.prizeName,
		imageUrl: resolveMediaUrl(prize.prizeImage),
		winnerUserId: prize.winnerUserId,
		winnerUserName: prize.winnerUserName,
		winnerAvatar: resolveMediaUrl(prize.winnerAvatar)
	}))
});

export const setSelectedProduct = product => {
	uni.setStorageSync(SELECTED_PRODUCT_KEY, product);
};

export const getSelectedProduct = () => uni.getStorageSync(SELECTED_PRODUCT_KEY) || null;

export const setSelectedAddressId = id => {
	uni.setStorageSync(SELECTED_ADDRESS_KEY, id);
};

export const getSelectedAddressId = () => uni.getStorageSync(SELECTED_ADDRESS_KEY) || null;

export const setSelectedCoupon = coupon => {
	if (coupon) {
		uni.setStorageSync(SELECTED_COUPON_KEY, coupon);
	} else {
		uni.removeStorageSync(SELECTED_COUPON_KEY);
	}
};

export const getSelectedCoupon = () => uni.getStorageSync(SELECTED_COUPON_KEY) || null;

/** 下单/支付完成后清理结算上下文，避免返回确认页重复下单 */
export const clearCheckoutSelection = () => {
	uni.removeStorageSync(SELECTED_PRODUCT_KEY);
	uni.removeStorageSync(SELECTED_COUPON_KEY);
};

const PENDING_CHECKOUT_ORDER_KEY = 'mall_pending_checkout_order_id';

/** 记录待支付订单，支付回跳或离开确认页时使用 */
export const setPendingCheckoutOrderId = id => {
	if (id == null || id === '') {
		uni.removeStorageSync(PENDING_CHECKOUT_ORDER_KEY);
		return;
	}
	uni.setStorageSync(PENDING_CHECKOUT_ORDER_KEY, id);
};

export const getPendingCheckoutOrderId = () => uni.getStorageSync(PENDING_CHECKOUT_ORDER_KEY) || '';

export const clearPendingCheckoutOrderId = () => {
	uni.removeStorageSync(PENDING_CHECKOUT_ORDER_KEY);
};

export const setSelectedDemonPrizes = prizes => {
	uni.setStorageSync(SELECTED_DEMON_PRIZES_KEY, prizes || []);
};

export const getSelectedDemonPrizes = () => uni.getStorageSync(SELECTED_DEMON_PRIZES_KEY) || [];

export const clearSelectedDemonPrizes = () => {
	uni.removeStorageSync(SELECTED_DEMON_PRIZES_KEY);
};

export const fetchConfigInfo = async key => {
	const data = await unwrap(await postJson('/app/config/info', {
		key
	}));
	return data?.value || '';
};

export const fetchNewbieGuideConfig = async () => unwrap(await postJson('/app/config/newbie-guide', {})) || {};

export const fetchBannerPage = async (classify, page = 1, limit = 20) => {
	const data = await unwrap(await postJson('/app/base/banner/page', {
		classify,
		page,
		limit
	}));
	return data?.records || [];
};

export const fetchHelpCategoryList = async () => unwrap(await get('/app/help/category/list')) || [];

export const fetchHelpArticleInfo = async id => unwrap(await postJson('/app/help/article/info', {
	id
}));

const defaultPromoBlocks = () => ({
	left: {
		imageUrl: '/static/logo.png'
	},
	right: {
		imageUrl: '/static/logo.png',
		url: '/pages/index/plus'
	},
	bottom: {
		imageUrl: '/static/logo.png',
		url: '/pages/Mall/index'
	}
});

/** 首页聚合：Banner/导航/推广/发货须知 + 推荐 PLUS/一番赏/商城 */
export const fetchHomePageData = async () => {
	const data = await unwrap(await get('/app/home/index')) || {};
	const promoBlocks = data.promoBlocks || {};
	return {
		banners: data.banners || [],
		navList: data.navList || [],
		deliveryNotice: data.deliveryNotice || {
			content: '现货商品按平台规则发货，预售商品以下单页说明为准。'
		},
		promoBlocks: {
			left: promoBlocks.left || defaultPromoBlocks().left,
			right: promoBlocks.right || defaultPromoBlocks().right,
			bottom: promoBlocks.bottom || defaultPromoBlocks().bottom
		},
		plusList: (data.plusList || []).map(mapPlusPackCard),
		fanList: (data.fanList || []).map(mapFanPackCard),
		mallList: (data.mallList || []).map(mapGoodsCard)
	};
};

export const saveFeedback = async payload => unwrap(await postJson('/app/feedback/save', payload));

export const commitCancelAccount = async payload => unwrap(await postJson('/app/cancelAccount/commit', payload));

export const fetchGoodsPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/mall/goods/page', {
		page: params.page || 1,
		limit: params.limit || 20,
		category: params.category,
		keyword: params.keyword,
		sortField: params.sortField,
		sortOrder: params.sortOrder
	}));
	return {
		...data,
		records: (data?.records || []).map(mapGoodsCard)
	};
};

const parseJsonArray = value => {
	if (Array.isArray(value)) {
		return value.filter(Boolean);
	}
	if (!value) {
		return [];
	}
	try {
		const parsed = JSON.parse(value);
		return Array.isArray(parsed) ? parsed.filter(Boolean) : [];
	} catch (e) {
		return String(value)
			.split(',')
			.map(item => item.trim())
			.filter(Boolean);
	}
};

export const fetchGoodsInfo = async id => {
	const data = await unwrap(await postJson('/app/mall/goods/info', {
		id
	}));
	const carouselImages = parseJsonArray(data.images);
	const detailImages = parseJsonArray(data.detailImages || data.detail_images);
	const galleryImages = detailImages.length
		? detailImages
		: (carouselImages.length ? carouselImages : (data.imageUrl ? [data.imageUrl] : []));
	return {
		...data,
		price: toNumber(data.price),
		originPrice: toNumber(data.originPrice),
		releasePrice: toNumber(data.releasePrice),
		sales: toNumber(data.sales),
		freightBase: data.freightBase == null ? null : toNumber(data.freightBase),
		freightFreeAmount: data.freightFreeAmount == null ? null : toNumber(data.freightFreeAmount),
		carouselImages: carouselImages.length
			? carouselImages
			: (data.imageUrl ? [data.imageUrl] : []),
		detailImages: galleryImages,
		mainDetailImage: galleryImages[0] || data.imageUrl || '',
		subDetailImages: galleryImages.slice(1)
	};
};

export const fetchAddressList = async () => {
	const list = await unwrap(await get('/app/address/list')) || [];
	return list.map(item => ({
		...item,
		isDefault: item.isDefault === 1
	}));
};

export const fetchAddressInfo = async id => unwrap(await postJson('/app/address/info', {
	id
}));

export const saveAddress = async payload => unwrap(await postJson('/app/address/save', {
	...payload,
	isDefault: payload.isDefault ? 1 : 0
}));

export const deleteAddress = async id => unwrap(await postJson('/app/address/delete', {
	id
}));

export const setDefaultAddress = async id => unwrap(await postJson('/app/address/setDefault', {
	id
}));

export const getSelectedAddress = async () => {
	const list = await fetchAddressList();
	const selectedId = getSelectedAddressId();
	return list.find(item => String(item.id) === String(selectedId))
		|| list.find(item => item.isDefault)
		|| list[0]
		|| null;
};

export const fetchCouponList = async status => {
	const body = status === undefined ? {} : {
		status
	};
	return await unwrap(await postJson('/app/coupon/list', body)) || [];
};

export const fetchUsableCoupons = async goodsAmount => {
	return await unwrap(await postJson('/app/coupon/usable', {
		goodsAmount
	})) || [];
};

export const receiveCoupon = async templateId => unwrap(await postJson('/app/coupon/receive', {
	templateId
}));

export const fetchCouponCount = async () => {
	const data = await unwrap(await postJson('/app/coupon/count', {}));
	return data?.count || 0;
};

export const createMallOrder = async payload => {
	const data = await unwrap(await postJson('/app/mall/order/create', {
		...payload,
		usePlusCoin: !!payload.usePlusCoin
	}));
	return {
		...data,
		price: toNumber(data.price),
		goodsAmount: toNumber(data.goodsAmount),
		freightAmount: toNumber(data.freightAmount),
		couponAmount: toNumber(data.couponAmount),
		plusCoinUsed: toNumber(data.plusCoinUsed),
		plusCoinDeduct: toNumber(data.plusCoinDeduct),
		payAmount: toNumber(data.payAmount),
		needPay: data.needPay !== false && toNumber(data.payAmount) > 0
	};
};

export const fetchMallOrderPreview = async payload => {
	const data = await unwrap(await postJson('/app/mall/order/preview', {
		...payload,
		usePlusCoin: !!payload.usePlusCoin
	}));
	return {
		...data,
		goodsAmount: toNumber(data.goodsAmount),
		freightAmount: toNumber(data.freightAmount),
		couponAmount: toNumber(data.couponAmount),
		plusCoinUsed: toNumber(data.plusCoinUsed),
		plusCoinDeduct: toNumber(data.plusCoinDeduct),
		maxPlusCoinUsable: toNumber(data.maxPlusCoinUsable),
		maxPlusCoinDeduct: toNumber(data.maxPlusCoinDeduct),
		estimatedPayAmount: toNumber(data.estimatedPayAmount),
		plusCoinBalance: toNumber(data.plusCoinBalance)
	};
};

const mapOrderVo = order => {
	if (!order) {
		return null;
	}
	let address = null;
	if (order.addressSnapshot) {
		try {
			address = typeof order.addressSnapshot === 'string'
				? JSON.parse(order.addressSnapshot)
				: order.addressSnapshot;
		} catch (e) {
			address = null;
		}
	}
	return {
		...order,
		price: toNumber(order.price),
		goodsAmount: toNumber(order.goodsAmount),
		freight: toNumber(order.freightAmount),
		freightAmount: toNumber(order.freightAmount),
		discount: toNumber(order.couponAmount),
		couponAmount: toNumber(order.couponAmount),
		plusCoinUsed: toNumber(order.plusCoinUsed),
		plusCoinDeduct: toNumber(order.plusCoinDeduct),
		totalAmount: toNumber(order.payAmount),
		payAmount: toNumber(order.payAmount),
		goodsImage: resolveMediaUrl(order.goodsImage),
		payTypeLabel: formatOrderPayType(order.payType),
		createTime: formatTime(order.createTime),
		payTime: formatTime(order.payTime),
		shipTime: formatTime(order.shipTime),
		address
	};
};

export const fetchOrderPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/mall/order/page', {
		page: params.page || 1,
		limit: params.limit || 20,
		status: params.status
	}));
	return {
		...data,
		records: (data?.records || []).map(mapOrderVo)
	};
};

export const fetchOrderInfo = async id => mapOrderVo(await unwrap(await postJson('/app/mall/order/info', {
	id
})));

export const cancelOrder = async id => unwrap(await postJson('/app/mall/order/cancel', {
	id
}));

export const confirmOrder = async id => unwrap(await postJson('/app/mall/order/confirm', {
	id
}));

export const remindShip = async id => unwrap(await postJson('/app/mall/order/remind-ship', {
	id
}));

export const fetchOrderLogistics = async id => unwrap(await postJson('/app/mall/order/logistics', {
	id
}));

export const fetchDeliveryLogistics = async id => unwrap(await postJson('/app/cabinet/delivery/logistics', {
	id
}));

export const applyOrderRefund = async payload => unwrap(await postJson('/app/mall/order/refund/apply', payload));

const parseAddressSnapshot = snapshot => {
	if (!snapshot) {
		return null;
	}
	try {
		return typeof snapshot === 'string' ? JSON.parse(snapshot) : snapshot;
	} catch (error) {
		return null;
	}
};

const mapRefundItem = item => ({
	...item,
	amount: toNumber(item.amount ?? item.refundAmount),
	refundAmount: toNumber(item.refundAmount ?? item.amount),
	price: toNumber(item.price),
	goodsAmount: toNumber(item.goodsAmount),
	freightAmount: toNumber(item.freightAmount),
	couponAmount: toNumber(item.couponAmount),
	payAmount: toNumber(item.payAmount),
	goodsImage: resolveMediaUrl(item.goodsImage),
	payTypeLabel: formatOrderPayType(item.payType),
	address: parseAddressSnapshot(item.addressSnapshot),
	canViewLogistics: !!item.canViewLogistics,
	createTime: formatTime(item.createTime),
	payTime: formatTime(item.payTime),
	shipTime: formatTime(item.shipTime),
	auditTime: formatTime(item.auditTime),
	refundTime: formatTime(item.refundTime)
});

export const fetchRefundPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/mall/order/refund/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(mapRefundItem)
	};
};

export const fetchRefundInfo = async id => mapRefundItem(await unwrap(await postJson('/app/mall/order/refund/info', {
	id
})));

export const fetchReceivableCoupons = async () => unwrap(await postJson('/app/coupon/templates', {})) || [];

export const fetchUserWallet = async () => {
	const data = await unwrap(await get('/app/userWallet/wallet'));
	return {
		...data,
		amount: toNumber(data?.amount)
	};
};

export const fetchWithdrawalAccount = async type => {
	const data = await unwrap(await get(`/app/withdrawalAccount/getUserWithdrawalAccount?type=${type}`));
	return data || null;
};

export const saveWithdrawalAccount = async payload => unwrap(await postJson('/app/withdrawalAccount/save', payload));

export const createWalletRecharge = async amount => {
	const data = await unwrap(await postJson('/app/userWallet/recharge/create', {
		amount: toNumber(amount)
	}));
	return {
		...data,
		payAmount: toNumber(data?.payAmount)
	};
};

export const applyWalletWithdraw = async payload => unwrap(await postJson('/app/userWallet/withdraw/apply', {
	amount: toNumber(payload.amount),
	accountType: payload.accountType
}));

export const fetchWithdrawConfig = async () => {
	const data = await unwrap(await get('/app/userWallet/withdraw/config'));
	return {
		minAmount: toNumber(data?.minAmount),
		maxAmount: toNumber(data?.maxAmount),
		serviceFeeRate: toNumber(data?.serviceFeeRate)
	};
};

const WITHDRAW_STATUS_LABEL = {
	1: '审核中',
	2: '提现成功',
	3: '已拒绝'
};

const WITHDRAW_ACCOUNT_LABEL = {
	1: '支付宝',
	2: '微信'
};

export const fetchWithdrawRecords = async (params = {}) => {
	const data = await unwrap(await postJson('/app/withdrawRecord/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(item => ({
			...item,
			amount: toNumber(item.amount),
			actualAmount: toNumber(item.actualAmount),
			serviceFee: toNumber(item.serviceFee),
			accountLabel: WITHDRAW_ACCOUNT_LABEL[item.accountType] || '账户',
			statusLabel: WITHDRAW_STATUS_LABEL[item.status] || '处理中',
			createTime: formatTime(item.createTime)
		}))
	};
};

export const fetchWalletTransactions = async (params = {}) => {
	const data = await unwrap(await postJson('/app/userWallet/transaction/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(item => ({
			...item,
			amount: toNumber(item.amount),
			title: item.title || item.description || '钱包变动',
			desc: item.description || '',
			createTime: formatTime(item.createTime)
		}))
	};
};

export const fetchBillList = async () => {
	const data = await fetchOrderPage({
		page: 1,
		limit: 100
	});
	return (data.records || [])
		.filter(item => item.status >= 1 && item.status <= 3)
		.map(item => ({
			id: item.id,
			title: item.goodsName || '商城订单',
			orderNo: item.orderNo,
			amount: item.payAmount,
			payType: '在线支付',
			createTime: formatTime(item.payTime || item.createTime)
		}));
};

export const simulatePaySuccess = async () => {
	throw new Error('已禁用模拟支付，请使用微信或支付宝在线支付');
};

export const fetchCabinetList = async () => unwrap(await postJson('/app/cabinet/list', {})) || [];

export const fetchDemonCabinetList = async () => unwrap(await postJson('/app/cabinet/demon/list', {})) || [];

export const fetchDemonCabinetCount = async () => {
	const data = await unwrap(await postJson('/app/cabinet/demon/count', {}));
	return data?.count || 0;
};

export const fetchPlusPackPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/prize/plus/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(mapPlusPackCard)
	};
};

export const fetchPlusPackInfo = async id => unwrap(await postJson('/app/prize/plus/info', {
	id
}));

export const fetchPlusRecentWins = async packId => unwrap(await postJson('/app/prize/plus/recentWins', {
	id: packId
})) || [];

export const fetchFanPackPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/prize/fan/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(mapFanPackCard)
	};
};

export const fetchFanPackInfo = async id => unwrap(await postJson('/app/prize/fan/info', {
	id
}));

export const fetchFanBoxInfo = async boxId => unwrap(await postJson('/app/prize/fan/box/info', {
	boxId
}));

export const fetchFanBoxList = async packId => unwrap(await postJson('/app/prize/fan/box/list', {
	packId
})) || [];

export const createDrawOrder = async payload => {
	const body = {
		...payload,
		usePlusCoin: !!payload.usePlusCoin
	};
	if (payload.couponId) {
		body.couponId = payload.couponId;
	}
	const data = await unwrap(await postJson('/app/prize/draw/create', body));
	return mapDrawOrder(data);
};

export const fetchDrawOrderPreview = async payload => {
	const body = {
		...payload
	};
	if (payload.usePlusCoin != null) {
		body.usePlusCoin = !!payload.usePlusCoin;
	}
	if (payload.couponId) {
		body.couponId = payload.couponId;
	}
	const data = await unwrap(await postJson('/app/prize/draw/preview', body));
	return {
		...data,
		originalAmount: toNumber(data.originalAmount),
		payAmount: toNumber(data.payAmount),
		plusCoinUsed: toNumber(data.plusCoinUsed),
		plusCoinDeduct: toNumber(data.plusCoinDeduct),
		couponAmount: toNumber(data.couponAmount),
		maxPlusCoinUsable: toNumber(data.maxPlusCoinUsable),
		maxPlusCoinDeduct: toNumber(data.maxPlusCoinDeduct),
		mandatoryCoins: toNumber(data.mandatoryCoins),
		plusCoinBalance: toNumber(data.plusCoinBalance),
		drawDeductEnabled: data.drawDeductEnabled === true,
		needPay: data.needPay !== false && toNumber(data.payAmount) > 0
	};
};

const mapDrawOrder = data => ({
	...data,
	originalAmount: toNumber(data.originalAmount),
	payAmount: toNumber(data.payAmount),
	plusCoinUsed: toNumber(data.plusCoinUsed),
	plusCoinDeduct: toNumber(data.plusCoinDeduct),
	needPay: data.needPay !== false && toNumber(data.payAmount) > 0
});

export const fetchDrawOrderInfo = async id => {
	const data = await unwrap(await postJson('/app/prize/draw/info', {
		id
	}));
	return mapDrawOrder(data);
};

export const fetchPendingDrawDuplicates = async () => {
	const data = await unwrap(await postJson('/app/prize/draw/pendingDuplicates', {}));
	return Array.isArray(data) ? data : [];
};

export const confirmDrawChoice = async (resultId, choice) => unwrap(await postJson('/app/prize/draw/confirmChoice', {
	resultId,
	choice
}));

export const WIN_RECORD_SOURCE = {
	PLUS: 1,
	FAN: 2,
	HOUSE: 3,
	TURNTABLE: 4
};

export const fetchWinRecordPage = async (params = {}) => {
	const payload = {
		page: params.page || 1,
		limit: params.limit || 50
	};
	if (params.source != null) {
		payload.source = params.source;
	}
	const data = await unwrap(await postJson('/app/prize/record/page', payload));
	return {
		...data,
		records: (data?.records || []).map(item => ({
			...item,
			nickName: item.sourceName || '玩家',
			winTime: formatTime(item.createTime)
		}))
	};
};

export const fetchCabinetCount = async () => {
	const data = await unwrap(await postJson('/app/cabinet/count', {}));
	return data?.count || 0;
};

export const moveToDemonCabinet = async itemIds => {
	const data = await unwrap(await postJson('/app/cabinet/moveToDemon', {
		itemIds
	}));
	return data?.count || 0;
};

export const restoreFromDemonCabinet = async itemIds => {
	const data = await unwrap(await postJson('/app/cabinet/demon/restore', {
		itemIds
	}));
	return data?.count || 0;
};

export const applyCabinetDelivery = async (itemIds, addressId) => {
	const data = await unwrap(await postJson('/app/cabinet/delivery/apply', {
		itemIds,
		addressId
	}));
	return {
		...data,
		freightAmount: toNumber(data.freightAmount),
		needPayFreight: !!data.needPayFreight
	};
};

const mapDeliveryStatusText = item => {
	if (item.needPayFreight) {
		return '待支付运费';
	}
	if (item.status === 1) {
		return '已发货';
	}
	if (item.status === 2) {
		return '已完成';
	}
	if (item.status === 3) {
		return '已取消';
	}
	return '待发货';
};

const CABINET_SOURCE_LABEL = {
	1: '商城',
	2: 'PLUS',
	3: '一番赏'
};

const CABINET_GOODS_TYPE_LABEL = {
	1: '现货',
	2: '预售'
};

const CABINET_ITEM_STATUS_LABEL = {
	0: '在袋',
	1: '已申请发货',
	2: '已入魔王柜',
	3: '已发货'
};

const mapDeliveryItem = item => ({
	id: item.id,
	name: item.name || `赏品#${item.id}`,
	imageUrl: resolveMediaUrl(item.imageUrl),
	source: item.source,
	sourceText: CABINET_SOURCE_LABEL[item.source] || '赏袋',
	goodsType: item.goodsType,
	goodsTypeText: CABINET_GOODS_TYPE_LABEL[item.goodsType] || '现货',
	status: item.status,
	statusText: CABINET_ITEM_STATUS_LABEL[item.status] || '-'
});

const mapDeliveryDetail = data => {
	const items = (data?.items || []).map(mapDeliveryItem);
	const namesFromItems = items.map(item => item.name).join('、');
	const firstItem = items[0];
	return {
		...data,
		status: data.statusText || mapDeliveryStatusText(data),
		statusCode: data.status,
		itemCount: data.itemCount || items.length,
		items,
		itemNamesText: data.itemNamesText || namesFromItems,
		displayName: (data.itemNamesText || namesFromItems).split('、').filter(Boolean)[0] || '',
		coverImageUrl: resolveMediaUrl(data.coverImageUrl || firstItem?.imageUrl),
		freightAmount: toNumber(data.freightAmount),
		cashPayAmount: toNumber(data.cashPayAmount ?? data.freightAmount),
		plusCoinUsed: toNumber(data.plusCoinUsed),
		plusCoinDeduct: toNumber(data.plusCoinDeduct),
		maxPlusCoinUsable: toNumber(data.maxPlusCoinUsable),
		maxPlusCoinDeduct: toNumber(data.maxPlusCoinDeduct),
		needPayFreight: !!data.needPayFreight,
		canCancel: !!data.canCancel,
		canViewLogistics: !!data.canViewLogistics,
		createTime: formatTime(data.createTime),
		shipTime: formatTime(data.shipTime),
		addressText: data.addressText || '-'
	};
};

export const fetchDeliveryInfo = async id => {
	const data = await unwrap(await postJson('/app/cabinet/delivery/info', {
		id
	}));
	return mapDeliveryDetail(data);
};

export const cancelDeliveryApply = async id => {
	await unwrap(await postJson('/app/cabinet/delivery/cancel', {
		id
	}));
};

export const fetchDeliveryPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/cabinet/delivery/page', {
		page: params.page || 1,
		limit: params.limit || 50
	}));
	return {
		...data,
		records: (data?.records || []).map(mapDeliveryDetail)
	};
};

export const fetchDeliveryFreightPreview = async (id, options = {}) => {
	const body = {
		id
	};
	if (options.usePlusCoin != null) {
		body.usePlusCoin = !!options.usePlusCoin;
	}
	if (options.couponId) {
		body.couponId = options.couponId;
	}
	const data = await unwrap(await postJson('/app/cabinet/delivery/freightPreview', body));
	return mapDeliveryFreightPay(data);
};

export const fetchDeliveryPayFreight = async (id, options = {}) => {
	const legacyUsePlusCoin = typeof options === 'boolean' ? options : options.usePlusCoin;
	const body = {
		id,
		usePlusCoin: !!legacyUsePlusCoin
	};
	if (options.couponId) {
		body.couponId = options.couponId;
	}
	const data = await unwrap(await postJson('/app/cabinet/delivery/payFreight', body));
	return mapDeliveryFreightPay(data);
};

const mapDeliveryFreightPay = data => ({
	...data,
	freightAmount: toNumber(data.freightAmount),
	cashPayAmount: toNumber(data.cashPayAmount ?? data.freightAmount),
	payAmount: toNumber(data.cashPayAmount ?? data.freightAmount),
	plusCoinUsed: toNumber(data.plusCoinUsed),
	plusCoinDeduct: toNumber(data.plusCoinDeduct),
	couponAmount: toNumber(data.couponAmount),
	maxPlusCoinUsable: toNumber(data.maxPlusCoinUsable),
	maxPlusCoinDeduct: toNumber(data.maxPlusCoinDeduct),
	needPay: data.needPay !== false && toNumber(data.cashPayAmount ?? data.freightAmount) > 0
});

export const fetchPlusCoinDrawConfig = async () => {
	const data = await unwrap(await get('/app/plusCoin/draw/config'));
	return {
		enabled: !!data?.enabled,
		coinsPerYuan: toNumber(data?.coinsPerYuan),
		maxCoinsPerOrder: toNumber(data?.maxCoinsPerOrder),
		maxDeductRatio: toNumber(data?.maxDeductRatio),
		dailyMaxCoins: toNumber(data?.dailyMaxCoins),
		balance: toNumber(data?.balance)
	};
};

export const fetchPlusCoinBalance = async () => {
	const data = await unwrap(await get('/app/plusCoin/balance'));
	return {
		balance: toNumber(data?.balance),
		totalIncome: toNumber(data?.totalIncome),
		totalExpense: toNumber(data?.totalExpense)
	};
};

export const fetchPlusCoinExchangeConfig = async () => {
	const data = await unwrap(await get('/app/plusCoin/exchange/config'));
	return {
		balance: toNumber(data?.balance),
		coinsPerYuan: toNumber(data?.coinsPerYuan),
		freightMaxDeductRatio: toNumber(data?.freightMaxDeductRatio),
		turntableCost: toNumber(data?.turntableCost),
		turntableDailyMax: toNumber(data?.turntableDailyMax),
		turntableTodayUsed: toNumber(data?.turntableTodayUsed),
		turntableChance: toNumber(data?.turntableChance),
		coupons: (data?.coupons || []).map(item => ({
			...item,
			amount: toNumber(item.amount),
			threshold: toNumber(item.threshold),
			coinCost: toNumber(item.coinCost)
		}))
	};
};

export const exchangePlusCoinCoupon = async templateId => unwrap(await postJson('/app/plusCoin/exchange/coupon', {
	templateId
}));

export const exchangePlusCoinTurntable = async (count = 1) => {
	const data = await unwrap(await postJson('/app/plusCoin/exchange/turntable', {
		count
	}));
	return {
		...data,
		exchangedCount: toNumber(data?.exchangedCount),
		turntableChance: toNumber(data?.turntableChance),
		turntableTodayUsed: toNumber(data?.turntableTodayUsed)
	};
};

export const fetchPlusCoinLedger = async (params = {}) => {
	const data = await unwrap(await postJson('/app/plusCoin/ledger/page', {
		page: params.page || 1,
		limit: params.limit || 20
	}));
	return {
		...data,
		records: (data?.records || []).map(item => ({
			...item,
			amount: toNumber(item.amount),
			createTime: formatTime(item.createTime)
		}))
	};
};

export const fetchInvitePlusCoinPage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/plusCoin/invite/page', {
		page: params.page || 1,
		limit: params.limit || 50
	}));
	const resolveInviteLevel = bizType => (Number(bizType) === 12 ? 2 : 1);
	return {
		...data,
		records: (data?.records || []).map(item => ({
			id: item.id,
			desc: item.remark || '邀请奖励',
			inviteeName: '',
			orderAmount: '',
			amount: toNumber(item.amount),
			bizType: item.bizType,
			level: resolveInviteLevel(item.bizType),
			createTime: formatTime(item.createTime)
		}))
	};
};

export const fetchWelfareTaskList = async (category = null) => unwrap(await postJson('/app/welfare/task/list', {
	category: category || undefined
})) || [];

export const fetchWelfareTaskCategoryList = async () => unwrap(await postJson('/app/welfare/task/category/list', {})) || [];

export const fetchTurntableTypeList = async () => unwrap(await postJson('/app/welfare/turntable/type/list', {})) || [];

export const claimWelfareTask = async taskId => unwrap(await postJson('/app/welfare/task/claim', {
	taskId
}));

export const fetchTurntablePrizes = async (turntableType = 1) => unwrap(await postJson('/app/welfare/turntable/prizes', {
	turntableType
})) || [];

export const fetchTurntableChance = async (turntableType = 1) => {
	const data = await unwrap(await postJson('/app/welfare/turntable/chance', {
		turntableType
	}));
	return data?.chance || 0;
};

export const drawTurntable = async (turntableType = 1) => unwrap(await postJson('/app/welfare/turntable/draw', {
	turntableType
}));

export const redeemWelfareCdk = async code => unwrap(await postJson('/app/welfare/cdk/redeem', {
	code
}));

export const fetchWelfareHousePage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/welfare/house/page', {
		page: params.page || 1,
		limit: params.limit || 20,
		type: params.type
	}));
	return {
		...data,
		records: (data?.records || []).map(mapHouseCard)
	};
};

export const fetchWelfareHouseInfo = async id => mapHouseCard(await unwrap(await postJson('/app/welfare/house/info', {
	id
})));

export const createWelfareHouse = async payload => mapHouseCard(await unwrap(await postJson('/app/welfare/house/create', payload)));

export const joinWelfareHouse = async (id, roomPassword) => unwrap(await postJson('/app/welfare/house/join', {
	houseId: id,
	roomPassword: roomPassword || undefined
}));

export const fetchMyCreatedHouses = async (params = {}) => {
	const data = await unwrap(await postJson('/app/welfare/house/myCreated', {
		page: params.page || 1,
		limit: params.limit || 50
	}));
	return {
		...data,
		records: (data?.records || []).map(mapHouseCard)
	};
};

export const fetchMyJoinedHouses = async (params = {}) => fetchWelfareHousePage({
	page: params.page || 1,
	limit: params.limit || 50,
	type: 'joined'
});

export const toggleCollection = async (targetType, targetId) => {
	const data = await unwrap(await postJson('/app/collection/toggle', {
		targetType,
		targetId
	}));
	return !!data?.collected;
};

export const checkCollection = async (targetType, targetId) => {
	const data = await unwrap(await postJson('/app/collection/check', {
		targetType,
		targetId
	}));
	return !!data?.collected;
};

export const fetchCollectionList = async (params = {}) => {
	const data = await unwrap(await postJson('/app/collection/list', {
		page: params.page || 1,
		limit: params.limit || 100,
		targetType: params.targetType
	}));
	return data?.records || [];
};

export const fetchCollectionDisplayList = async categoryCode => {
	const collections = await fetchCollectionList({
		targetType: COLLECTION_TARGET.MALL_GOODS
	});
	const goodsList = await Promise.all(collections.map(async item => {
		try {
			const goods = await fetchGoodsInfo(item.targetId);
			return mapGoodsCard(goods);
		} catch (e) {
			return null;
		}
	}));
	return goodsList
		.filter(Boolean)
		.filter(item => !categoryCode || item.category === categoryCode);
};

export const payWithBalance = async payload => unwrap(await postJson('/app/userWallet/payWithBalance', {
	orderNo: payload.orderNo,
	businessType: payload.businessType
}));

export const fetchReferralData = async () => {
	const data = await unwrap(await get('/app/referral/userCommission/referralData'));
	return {
		num: data?.num || 0,
		level2Num: data?.level2Num || 0,
		commission: toNumber(data?.commission),
		inviteCount: data?.num || 0,
		level1Count: data?.num || 0,
		level2Count: data?.level2Num || 0
	};
};

/** 邀请小程序码（scene=邀请码，跳转注册页） */
export const fetchInviteWxacode = async () => {
	const data = await unwrap(await get('/app/referral/userCommission/inviteWxacode'));
	return {
		imageBase64: data?.imageBase64 || ''
	};
};

export const fetchReferralUserList = async () => {
	const data = await unwrap(await get('/app/referral/userCommission/referralUserList'));
	return (data?.records || []).map(item => ({
		id: item.userId,
		nickName: item.userName || item.nickName || '用户',
		phone: item.phone || '',
		registerTime: formatTime(item.createTime),
		level: Number(item.level) || 1,
		parentNickName: item.parentNickName || ''
	}));
};

const resolveCommissionLevel = (title = '') => (String(title).includes('二级') ? 2 : 1);

/** @deprecated 邀请奖励已统一为 PLUS 币，请使用 fetchInvitePlusCoinPage */
export const fetchReferralRewardList = async () => {
	const data = await unwrap(await get('/app/referral/userCommission/referralList'));
	return (data?.records || []).map(item => ({
		id: item.id || `${item.createTime || ''}-${item.amount || 0}`,
		title: item.title || '',
		desc: item.description || item.title || '订单分佣',
		inviteeName: item.userName || '',
		amount: toNumber(item.amount),
		createTime: formatTime(item.createTime),
		level: resolveCommissionLevel(item.title),
		isCash: true
	}));
};

export const fetchWalletSummary = async () => {
	const [plusCoin, couponCount] = await Promise.all([
		fetchPlusCoinBalance().catch(() => ({
			balance: 0
		})),
		fetchCouponCount().catch(() => 0)
	]);
	return {
		coins: 0,
		plusCoins: plusCoin.balance || 0,
		couponCount
	};
};

export const fetchMessagePage = async (params = {}) => {
	const data = await unwrap(await postJson('/app/messages/page', {
		page: params.page || 1,
		limit: params.limit || 20,
		isRead: params.isRead,
		type: params.type,
		excludeImChat: params.excludeImChat !== false
	}));
	const records = (data?.records || [])
		.map(mapMessage)
		.filter(item => params.excludeImChat === false || !isImChatMessage(item));
	return {
		records,
		total: data?.total || 0
	};
};

export const fetchMessageInfo = async id => {
	const data = await unwrap(await postJson('/app/messages/info', {
		id
	}));
	return mapMessage(data);
};

export const fetchUnreadMessageCount = async () => {
	const data = await unwrap(await postJson('/app/messages/unreadCount', {}));
	return Number(data?.count || 0);
};

export const markMessageRead = async id => {
	await unwrap(await postJson('/app/messages/read', {
		id
	}));
};

export const markAllMessagesRead = async () => {
	await unwrap(await postJson('/app/messages/readAll', {}));
};

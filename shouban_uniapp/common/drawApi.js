import {
	createDrawOrder,
	fetchDrawOrderInfo,
	fetchDrawOrderPreview,
	fetchPendingDrawDuplicates,
	confirmDrawChoice,
	setSelectedCoupon
} from './mallApi.js';
import {
	requestPayment,
	getAvailablePayMethods,
	PAY_BUSINESS_TYPE,
	isPayCompleted,
	isPayPending,
	PAY_PENDING_TIP
} from './payment.js';
import {
	showPayMethodPicker
} from './payMethodPicker.js';
import {
	showAppModal
} from './appModal.js';

export const DRAW_COUNT_MAP = {
	'1抽': 1,
	'5抽': 5,
	'10抽': 10
};

export const formatDrawPrice = value => Number(value || 0).toFixed(2);

/** PLUS 赏剩余可抽次数：有限库存求和；全部 null 表示不限 */
export const calcPlusRemainTotal = (items = []) => {
	const list = items || [];
	if (!list.length) {
		return 0;
	}
	const finite = list.filter(item => item.stock != null);
	if (!finite.length) {
		return null;
	}
	return finite.reduce((sum, item) => sum + Math.max(0, Number(item.stock) || 0), 0);
};

export const resolvePlusRemainTotal = (packInfo, items = []) => {
	if (packInfo?.remainTotal != null) {
		return packInfo.remainTotal;
	}
	return calcPlusRemainTotal(items);
};

export const plusStockShortageTip = remainTotal => {
	if (remainTotal == null || remainTotal <= 0) {
		return '赏品不足';
	}
	return `赏品不足，当前仅剩${remainTotal}抽`;
};

const applyDrawRemainLimit = (row, remainTotal) => {
	if (!row || row.disabled || !row.drawCount || remainTotal == null) {
		return row;
	}
	if (row.drawCount > remainTotal) {
		return {
			...row,
			disabled: true,
			stockDisabled: true
		};
	}
	return row;
};

export const buildPlusTableList = (pack, context = {}) => {
	const remainTotal = context.remainTotal;
	const welfareSuffix = pack?.packType === 1 && pack?.plusCoinCost > 0
		? ` +${pack.plusCoinCost}币`
		: '';
	const tiers = (pack?.drawTiers || [])
		.filter(t => t.visible === 1 || t.visible === true)
		.sort((a, b) => (a.sort || 0) - (b.sort || 0) || a.drawCount - b.drawCount);
	if (tiers.length) {
		return tiers.map(tier => applyDrawRemainLimit({
			name: `${tier.drawCount}抽`,
			price: `${formatDrawPrice(tier.price)}${welfareSuffix && tier.drawCount > 1
				? ` +${(pack.plusCoinCost || 0) * tier.drawCount}币`
				: welfareSuffix}`,
			drawCount: tier.drawCount
		}, remainTotal));
	}
	const rows = [{
		name: '1抽',
		price: `${formatDrawPrice(pack?.priceSingle)}${welfareSuffix}`,
		drawCount: 1
	}, {
		name: '5抽',
		price: `${formatDrawPrice(pack?.priceFive)}${welfareSuffix ? ` +${(pack.plusCoinCost || 0) * 5}币` : ''}`,
		drawCount: 5
	}, {
		name: '10抽',
		price: `${formatDrawPrice(pack?.priceTen)}${welfareSuffix ? ` +${(pack.plusCoinCost || 0) * 10}币` : ''}`,
		drawCount: 10
	}, {
		name: '12抽',
		price: `${formatDrawPrice(Number(pack?.priceSingle || 0) * 12 * 0.95)}${welfareSuffix ? ` +${(pack.plusCoinCost || 0) * 12}币` : ''}`,
		drawCount: 12
	}];
	return rows.filter(item => item.drawCount > 0).map(item => applyDrawRemainLimit(item, remainTotal));
};

export const buildFanTableList = (pack, context = {}) => {
	const single = Number(pack?.priceSingle || 0);
	const remainTotal = Number(context.remainTotal || 0);
	const userDrawCount = Number(context.userDrawCount || 0);
	const allUnlockDraws = Number(context.allUnlockDraws || pack?.allUnlockDraws || 10);
	const buildAllTier = () => {
		const unlocked = userDrawCount >= allUnlockDraws;
		const need = Math.max(0, allUnlockDraws - userDrawCount);
		return {
			name: 'ALL',
			price: unlocked ? formatDrawPrice(single * remainTotal) : `还需抽${need}张 开启`,
			drawCount: unlocked ? remainTotal : 0,
			disabled: !unlocked,
			isAll: true
		};
	};
	const tiers = (pack?.drawTiers || [])
		.filter(t => t.visible === 1 || t.visible === true)
		.sort((a, b) => (a.sort || 0) - (b.sort || 0) || a.drawCount - b.drawCount);
	if (tiers.length) {
		const rows = tiers
			.filter(t => t.drawCount > 0)
			.map(tier => applyDrawRemainLimit({
				name: `${tier.drawCount}抽`,
				price: formatDrawPrice(tier.price),
				drawCount: tier.drawCount
			}, remainTotal));
		const hasAllTier = tiers.some(t => t.drawCount === 0);
		if (hasAllTier) {
			rows.push(buildAllTier());
		}
		return rows;
	}
	return [
		applyDrawRemainLimit({
			name: '1抽',
			price: formatDrawPrice(single),
			drawCount: 1
		}, remainTotal),
		applyDrawRemainLimit({
			name: '5抽',
			price: formatDrawPrice(single * 5),
			drawCount: 5
		}, remainTotal),
		applyDrawRemainLimit({
			name: '10抽',
			price: formatDrawPrice(single * 10),
			drawCount: 10
		}, remainTotal),
		buildAllTier()
	];
};

export const stripFanGradePrefix = name => {
	if (!name) {
		return '';
	}
	return String(name)
		.replace(/^[A-Za-z]赏\s*/, '')
		.replace(/^(Last|LAST)\s*/i, '')
		.trim();
};

const PLUS_GRADE_ORDER = ['欧皇款', '隐藏款', '基础款'];

export const stripPlusGradePrefix = (name, grade) => {
	if (!name) {
		return name;
	}
	for (const itemGrade of PLUS_GRADE_ORDER) {
		const prefix = `${itemGrade} `;
		if (name.startsWith(prefix)) {
			return name.slice(prefix.length);
		}
	}
	if (grade && name.startsWith(grade)) {
		return name.slice(grade.length).replace(/^\s+/, '');
	}
	return name;
};

const plusItemDisplayKey = item => {
	const name = (stripPlusGradePrefix(item.name || item.prizeName, item.grade) || '').trim();
	const imageUrl = (item.imageUrl || item.prizeImage || '').trim();
	return `${name}\0${imageUrl}`;
};

export const groupPlusItemsByGrade = items => {
	const map = {};
	(items || []).forEach(item => {
		const grade = item.grade || '其他';
		if (!map[grade]) {
			map[grade] = {
				grade,
				probability: item.probability,
				items: [],
				_itemKeys: new Set()
			};
		}
		const displayName = stripPlusGradePrefix(item.name || item.prizeName, grade);
		const key = plusItemDisplayKey({
			...item,
			name: displayName
		});
		if (map[grade]._itemKeys.has(key)) {
			const existing = map[grade].items.find(row => plusItemDisplayKey({
				...row,
				name: row.name
			}) === key);
			if (existing) {
				existing.duplicateCount = (existing.duplicateCount || 1) + 1;
			}
			return;
		}
		map[grade]._itemKeys.add(key);
		map[grade].items.push({
			...item,
			name: displayName,
			duplicateCount: 1
		});
	});
	return PLUS_GRADE_ORDER
		.filter(grade => map[grade])
		.concat(Object.keys(map).filter(grade => !PLUS_GRADE_ORDER.includes(grade)))
		.map(grade => {
			const {
				_itemKeys,
				...group
			} = map[grade];
			return group;
		});
};

const showDuplicateBatchModal = duplicates => {
	const listText = duplicates.map((prize, index) => `${index + 1}. ${prize.prizeName}`).join('\n');
	return showAppModal({
		title: '抽到重复赏品',
		content: `以下 ${duplicates.length} 个赏品与赏袋/魔王柜已有相同赏品重复：\n\n${listText}\n\n购买领取将放入赏袋；不购买则存入魔王柜。`,
		confirmText: '全部购买领取',
		cancelText: '全部存入魔王柜',
		contentAlign: 'left'
	}).then(res => (res.confirm ? 'buy' : 'demon'));
};

export const processApiDrawResults = async results => {
	const list = results || [];
	const duplicates = list.filter(item => item.isDuplicate === 1);
	const normals = list.filter(item => item.isDuplicate !== 1);
	const dupActions = [];

	if (duplicates.length > 0) {
		const action = await showDuplicateBatchModal(duplicates);
		const choice = action === 'buy' ? 1 : 2;
		for (const prize of duplicates) {
			await confirmDrawChoice(prize.id, choice);
			dupActions.push({
				prize,
				action
			});
		}
	}

	return {
		normals,
		duplicates: dupActions
	};
};

const chooseDrawPayOptions = async ({
	drawType,
	packId,
	boxId,
	drawCount
}) => {
	setSelectedCoupon(null);
	const initialPreview = await fetchDrawOrderPreview({
		drawType,
		packId,
		boxId,
		drawCount,
		usePlusCoin: false
	});

	if (initialPreview.mandatoryCoins > 0 && initialPreview.plusCoinBalance < initialPreview.mandatoryCoins) {
		throw new Error(`福利套系需 ${initialPreview.mandatoryCoins} PLUS币，余额不足`);
	}

	const methods = await getAvailablePayMethods({
		amount: initialPreview.payAmount,
		businessType: PAY_BUSINESS_TYPE.DRAW_ORDER
	});

	const mandatoryHint = initialPreview.mandatoryCoins > 0
		? `福利套系需消耗 ${initialPreview.mandatoryCoins} PLUS币`
		: '';

	try {
		return await showPayMethodPicker({
			methods,
			amount: initialPreview.payAmount,
			deduct: {
				enabled: true,
				plusCoinDeductMode: 'draw',
				couponSelectAmount: initialPreview.originalAmount,
				originalAmount: initialPreview.originalAmount,
				plusPreview: initialPreview,
				mandatoryPlusCoinHint: mandatoryHint,
				onPreviewRefresh: ({
					usePlusCoin,
					couponId
				}) => fetchDrawOrderPreview({
					drawType,
					packId,
					boxId,
					drawCount,
					usePlusCoin,
					couponId
				})
			}
		});
	} catch (error) {
		throw new Error('支付已取消');
	}
};

export const runDrawFlow = async ({
	drawType,
	packId,
	boxId,
	drawCount,
	redirectUrl,
	usePlusCoin,
	couponId
}) => {
	let finalUsePlusCoin = usePlusCoin;
	let finalCouponId = couponId;
	let payMethod = '';

	if (usePlusCoin === undefined && couponId === undefined) {
		const payChoice = await chooseDrawPayOptions({
			drawType,
			packId,
			boxId,
			drawCount
		});
		finalUsePlusCoin = payChoice.usePlusCoin;
		finalCouponId = payChoice.couponId;
		payMethod = payChoice.payMethod;
	} else {
		finalUsePlusCoin = !!usePlusCoin;
		finalCouponId = couponId ?? null;
	}

	const order = await createDrawOrder({
		drawType,
		packId,
		boxId,
		drawCount,
		usePlusCoin: finalUsePlusCoin,
		couponId: finalCouponId
	});
	setSelectedCoupon(null);

	if (order.needPay) {
		const payResult = await requestPayment({
			amount: order.payAmount,
			orderNo: order.orderNo,
			businessType: PAY_BUSINESS_TYPE.DRAW_ORDER,
			redirectUrl: redirectUrl || '/my/gift/plusDetail',
			payMethod: payMethod || undefined
		});
		if (isPayPending(payResult)) {
			uni.showToast({
				title: PAY_PENDING_TIP,
				icon: 'none'
			});
			throw new Error('支付未完成');
		}
		if (!isPayCompleted(payResult)) {
			throw new Error('支付已取消');
		}
	} else if (order.plusCoinUsed > 0) {
		uni.showToast({
			title: `已用 ${order.plusCoinUsed} PLUS币完成抽奖`,
			icon: 'none'
		});
	}
	uni.showLoading({
		title: '抽奖中...'
	});
	try {
		const detail = await fetchDrawOrderInfo(order.id);
		return detail.results || [];
	} finally {
		uni.hideLoading();
	}
};

export const showDrawResultSummary = ({
	normals,
	duplicates
}) => {
	const names = [
		...(normals || []).map(prize => prize.prizeName),
		...(duplicates || []).map(row => `${row.prize.prizeName}${row.action === 'demon' ? '→魔王柜' : ''}`)
	].join('、');
	showAppModal({
		title: '抽奖结果',
		content: names ? `恭喜获得：${names}` : '本次未获得新赏品',
		confirmText: '我的赏袋',
		cancelText: '知道了',
		contentAlign: 'left'
	}).then(res => {
		if (res.confirm) {
			uni.navigateTo({
				url: '/my/gift/Cabinet'
			});
		}
	});
};

export const executeDrawAndShowResult = async (options, redirectUrl) => {
	const results = await runDrawFlow({
		...options,
		redirectUrl
	});
	const summary = await processApiDrawResults(results);
	showDrawResultSummary(summary, redirectUrl);
	return summary;
};

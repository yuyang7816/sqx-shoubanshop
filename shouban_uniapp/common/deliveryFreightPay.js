import {
	fetchDeliveryFreightPreview,
	fetchDeliveryPayFreight,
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

const formatAmount = value => {
	const amount = Number(value || 0);
	return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
};

/** 是否可使用 PLUS 币抵扣（支持部分抵扣 + 线上支付组合） */
export const canUsePlusFreightPay = preview => !!(preview && preview.maxPlusCoinUsable > 0);

const chooseFreightPayOptions = async (id, preview) => {
	setSelectedCoupon(null);
	const methods = await getAvailablePayMethods({
		amount: preview.payAmount ?? preview.cashPayAmount ?? preview.freightAmount,
		businessType: PAY_BUSINESS_TYPE.DELIVERY_FREIGHT
	});

	try {
		return await showPayMethodPicker({
			methods,
			amount: preview.payAmount ?? preview.cashPayAmount ?? preview.freightAmount,
			deduct: {
				enabled: true,
				plusCoinDeductMode: 'freight',
				couponSelectAmount: preview.freightAmount,
				originalAmount: preview.freightAmount,
				plusPreview: preview,
				onPreviewRefresh: ({
					usePlusCoin,
					couponId
				}) => fetchDeliveryFreightPreview(id, {
					usePlusCoin,
					couponId
				})
			}
		});
	} catch (error) {
		throw new Error('已取消支付');
	}
};

export const payDeliveryFreight = async ({
	id,
	redirectUrl,
	onSuccess,
	usePlusCoin: usePlusCoinParam,
	couponId: couponIdParam
} = {}) => {
	if (!id) {
		throw new Error('发货申请不存在');
	}

	const preview = await fetchDeliveryFreightPreview(id, {
		usePlusCoin: false
	});

	let usePlusCoin = false;
	let couponId = null;
	let payMethod = '';

	if (usePlusCoinParam === undefined && couponIdParam === undefined) {
		const payChoice = await chooseFreightPayOptions(id, preview);
		usePlusCoin = payChoice.usePlusCoin;
		couponId = payChoice.couponId;
		payMethod = payChoice.payMethod;
	} else {
		usePlusCoin = !!usePlusCoinParam;
		couponId = couponIdParam ?? null;
	}

	const payInfo = await fetchDeliveryPayFreight(id, {
		usePlusCoin,
		couponId
	});
	setSelectedCoupon(null);

	if (!payInfo.needPay) {
		uni.showToast({
			title: '支付成功',
			icon: 'success'
		});
		onSuccess?.();
		return {
			success: true,
			plusOnly: payInfo.plusCoinUsed > 0
		};
	}

	const payResult = await requestPayment({
		amount: payInfo.cashPayAmount ?? payInfo.freightAmount,
		orderNo: payInfo.applyNo,
		businessType: PAY_BUSINESS_TYPE.DELIVERY_FREIGHT,
		redirectUrl: redirectUrl || `/my/order/deliveryDetail?id=${id}`,
		payMethod: payMethod || undefined
	});

	if (isPayPending(payResult)) {
		uni.showToast({
			title: PAY_PENDING_TIP,
			icon: 'none'
		});
		return {
			success: false,
			pending: true
		};
	}

	if (isPayCompleted(payResult)) {
		onSuccess?.();
		uni.showToast({
			title: '支付成功',
			icon: 'success'
		});
		return {
			success: true
		};
	}

	return {
		success: false,
		cancelled: !!payResult?.cancelled
	};
};

/** @deprecated 使用 canUsePlusFreightPay */
export const canFullPlusFreightPay = canUsePlusFreightPay;

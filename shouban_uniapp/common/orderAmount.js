/** 与后端 MallOrderAmountCalculator 对齐的商城订单金额计算 */

export const calcMallFreight = (goodsAmount, deliveryType = 1, options = {}) => {
	if (Number(deliveryType) === 2) {
		return 0;
	}
	const base = Number(options.freightBase ?? 5);
	const threshold = Number(options.freeThreshold ?? 100);
	const goods = Number(goodsAmount || 0);
	if (threshold > 0 && goods >= threshold) {
		return 0;
	}
	return base;
};

export const calcAppliedCouponDiscount = (goodsAmount, freightAmount, couponAmount = 0) => {
	const goods = Number(goodsAmount || 0);
	const freight = Number(freightAmount || 0);
	const coupon = Number(couponAmount || 0);
	return Math.min(coupon, goods + freight);
};

/** 与后端 CashPayAmountSupport 对齐：线上支付最低 0.1 元 */
export const MIN_ONLINE_PAY_AMOUNT = 0.1;

export const enforceMinOnlinePay = (payable, plusCoinDeduct = 0) => {
	const payableNum = Number(payable || 0);
	const plusDeduct = Number(plusCoinDeduct || 0);
	if (payableNum <= 0) {
		return 0;
	}
	let cash = Math.max(Number((payableNum - plusDeduct).toFixed(2)), 0);
	if (cash > MIN_ONLINE_PAY_AMOUNT) {
		return cash;
	}
	return payableNum < MIN_ONLINE_PAY_AMOUNT ? payableNum : MIN_ONLINE_PAY_AMOUNT;
};

export const calcMallPayAmount = (goodsAmount, freightAmount, couponAmount = 0, plusCoinDeduct = 0) => {
	const goods = Number(goodsAmount || 0);
	const freight = Number(freightAmount || 0);
	const coupon = Number(couponAmount || 0);
	const payable = Math.max(goods + freight - coupon, 0);
	return enforceMinOnlinePay(payable, plusCoinDeduct);
};

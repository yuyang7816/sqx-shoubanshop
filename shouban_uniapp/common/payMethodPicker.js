import {
	reactive
} from 'vue';
import {
	fetchUsableCoupons,
	getSelectedCoupon,
	setSelectedCoupon
} from './mallApi.js';

const createDefaultState = () => ({
	visible: false,
	amount: 0,
	methods: [],
	selectedKey: '',
	onSuccess: null,
	onFail: null,
	deductEnabled: false,
	usePlusCoin: false,
	couponId: null,
	selectedCoupon: null,
	couponSelectAmount: 0,
	usableCouponCount: 0,
	plusPreview: null,
	onPreviewRefresh: null,
	pendingResume: false,
	mandatoryPlusCoinHint: '',
	originalAmount: 0,
	couponAmount: 0,
	plusCoinDeduct: 0,
	previewLoading: false,
	plusCoinDeductMode: ''
});

export const payMethodPickerState = reactive(createDefaultState());

let hostCount = 0;
let nextHostId = 0;
const mountedHostIds = new Set();

export const registerPayMethodPickerHost = () => {
	hostCount += 1;
	const hostId = ++nextHostId;
	mountedHostIds.add(hostId);
	return hostId;
};

export const unregisterPayMethodPickerHost = hostId => {
	hostCount = Math.max(0, hostCount - 1);
	if (hostId) {
		mountedHostIds.delete(hostId);
	}
	if (!hasPayMethodPickerHost() && payMethodPickerState.visible) {
		finishPayMethodPicker(null);
	}
};

export const hasPayMethodPickerHost = () => hostCount > 0;

export const shouldRenderPayMethodPicker = hostId => {
	if (!hostId || mountedHostIds.size === 0) {
		return false;
	}
	return hostId === Math.max(...mountedHostIds);
};

const applyPreviewToState = preview => {
	if (!preview) {
		return;
	}
	payMethodPickerState.amount = Number(preview.payAmount ?? preview.cashPayAmount ?? preview.estimatedPayAmount ?? payMethodPickerState.amount);
	payMethodPickerState.originalAmount = Number(preview.originalAmount ?? preview.freightAmount ?? payMethodPickerState.originalAmount);
	payMethodPickerState.couponAmount = Number(preview.couponAmount || 0);
	payMethodPickerState.plusCoinDeduct = Number(preview.plusCoinDeduct || 0);
	payMethodPickerState.plusPreview = {
		...(payMethodPickerState.plusPreview || {}),
		...preview,
		maxPlusCoinUsable: preview.maxPlusCoinUsable || 0,
		maxPlusCoinDeduct: preview.maxPlusCoinDeduct || 0,
		plusCoinUsed: preview.plusCoinUsed || 0,
		plusCoinDeduct: preview.plusCoinDeduct || 0,
		mandatoryCoins: preview.mandatoryCoins || 0,
		plusCoinBalance: preview.plusCoinBalance || 0,
		drawDeductEnabled: preview.drawDeductEnabled === true
	};
	if ((preview.maxPlusCoinUsable || 0) <= 0) {
		payMethodPickerState.usePlusCoin = false;
	}
};

export const refreshPayMethodPickerPreview = async () => {
	if (!payMethodPickerState.deductEnabled || typeof payMethodPickerState.onPreviewRefresh !== 'function') {
		return;
	}
	payMethodPickerState.previewLoading = true;
	try {
		const preview = await payMethodPickerState.onPreviewRefresh({
			usePlusCoin: payMethodPickerState.usePlusCoin,
			couponId: payMethodPickerState.couponId
		});
		applyPreviewToState(preview);
	} catch (error) {
		uni.showToast({
			title: error?.message || '金额计算失败',
			icon: 'none'
		});
	} finally {
		payMethodPickerState.previewLoading = false;
	}
};

const refreshPayMethodPickerCoupons = async () => {
	if (!payMethodPickerState.deductEnabled) {
		return;
	}
	try {
		const coupons = await fetchUsableCoupons(payMethodPickerState.couponSelectAmount || 0);
		payMethodPickerState.usableCouponCount = coupons.length;
		if (payMethodPickerState.couponId && !coupons.some(item => String(item.id) === String(payMethodPickerState.couponId))) {
			payMethodPickerState.couponId = null;
			payMethodPickerState.selectedCoupon = null;
			setSelectedCoupon(null);
			await refreshPayMethodPickerPreview();
		}
	} catch (error) {
		payMethodPickerState.usableCouponCount = 0;
	}
};

const finishPayMethodPicker = result => {
	const success = payMethodPickerState.onSuccess;
	const fail = payMethodPickerState.onFail;
	Object.assign(payMethodPickerState, createDefaultState());
	if (result == null) {
		fail?.(new Error('已取消支付'));
		return;
	}
	success?.(result);
};

export const closePayMethodPicker = payMethodKey => {
	if (!payMethodPickerState.visible && !payMethodPickerState.pendingResume) {
		return;
	}
	if (payMethodKey !== undefined && payMethodKey !== null) {
		finishPayMethodPicker({
			payMethod: payMethodKey,
			usePlusCoin: payMethodPickerState.usePlusCoin,
			couponId: payMethodPickerState.couponId
		});
		return;
	}
	finishPayMethodPicker(null);
};

export const setPayPickerUsePlusCoin = async value => {
	if (!payMethodPickerState.deductEnabled) {
		return;
	}
	payMethodPickerState.usePlusCoin = !!value;
	await refreshPayMethodPickerPreview();
};

export const openPayPickerCouponSelect = () => {
	if (!payMethodPickerState.deductEnabled) {
		return;
	}
	payMethodPickerState.pendingResume = true;
	payMethodPickerState.visible = false;
	const amount = payMethodPickerState.couponSelectAmount || 0;
	uni.navigateTo({
		url: `/my/youhuijuan/index?mode=select&amount=${amount}`
	});
};

export const resumePayMethodPickerIfPending = async () => {
	if (!payMethodPickerState.pendingResume) {
		return;
	}
	payMethodPickerState.pendingResume = false;
	const coupon = getSelectedCoupon();
	payMethodPickerState.selectedCoupon = coupon;
	payMethodPickerState.couponId = coupon?.id ?? null;
	payMethodPickerState.visible = true;
	await refreshPayMethodPickerCoupons();
	await refreshPayMethodPickerPreview();
};

export const showPayMethodPicker = ({
	methods = [],
	amount = 0,
	defaultKey = '',
	deduct = null
} = {}) => {
	if (!methods.length && Number(amount || 0) > 0) {
		return Promise.reject(new Error('暂无可用支付方式'));
	}
	if (!hasPayMethodPickerHost()) {
		return Promise.reject(new Error('支付选择器未就绪'));
	}
	return new Promise((resolve, reject) => {
		const selectedCoupon = deduct?.selectedCoupon ?? getSelectedCoupon();
		Object.assign(payMethodPickerState, createDefaultState(), {
			visible: true,
			amount: Number(amount || 0),
			methods,
			selectedKey: defaultKey || methods[0]?.key || '',
			deductEnabled: !!deduct?.enabled,
			usePlusCoin: !!deduct?.usePlusCoin,
			couponId: deduct?.couponId ?? selectedCoupon?.id ?? null,
			selectedCoupon,
			couponSelectAmount: Number(deduct?.couponSelectAmount || 0),
			originalAmount: Number(deduct?.originalAmount || deduct?.couponSelectAmount || 0),
			plusPreview: deduct?.plusPreview || null,
			onPreviewRefresh: deduct?.onPreviewRefresh || null,
			mandatoryPlusCoinHint: deduct?.mandatoryPlusCoinHint || '',
			plusCoinDeductMode: deduct?.plusCoinDeductMode || '',
			onSuccess: resolve,
			onFail: reject
		});
		if (deduct?.enabled) {
			if (deduct?.plusPreview) {
				applyPreviewToState(deduct.plusPreview);
			}
			refreshPayMethodPickerCoupons();
			if (typeof deduct?.onPreviewRefresh === 'function') {
				refreshPayMethodPickerPreview();
			}
		}
	});
};

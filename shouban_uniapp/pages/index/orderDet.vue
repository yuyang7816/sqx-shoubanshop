<template>
	<view class="checkout-page">
		<view class="card card--address" @click="chooseAddress">
			<view class="address-card">
				<view class="address-card__icon">
					<up-icon name="map-fill" color="#F3B64D" size="20"></up-icon>
				</view>
				<view class="address-card__main">
					<template v-if="address">
						<view class="address-user">
							<text class="address-user__name">{{ address.name }}</text>
							<text class="address-user__phone">{{ maskPhone(address.phone) }}</text>
						</view>
						<view class="address-detail">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</view>
					</template>
					<view class="address-empty" v-else>请选择收货地址</view>
				</view>
				<up-icon name="arrow-right" color="rgba(255,248,234,0.45)" size="16"></up-icon>
			</view>
		</view>

		<view class="card">
			<view class="section-title">商品信息</view>
			<view class="product-row">
				<image class="product-row__image" :src="goods.imageUrl" mode="aspectFill"></image>
				<view class="product-row__content">
					<view class="product-row__name">{{ goods.name }}</view>
					<view class="product-row__meta">
						<text class="product-row__tag">单价 ¥{{ goods.price }}</text>
						<text class="product-row__tag">运费 {{ freightText }}</text>
					</view>
					<view class="product-row__footer">
						<view class="product-row__price">¥{{ goodsAmountValue }}</view>
						<view class="qty-stepper">
							<view class="qty-stepper__btn" @click.stop="changeNum(-1)">
								<up-icon name="minus-circle-fill" color="#9B968B" size="26"></up-icon>
							</view>
							<view class="qty-stepper__num">{{ num }}</view>
							<view class="qty-stepper__btn" @click.stop="changeNum(1)">
								<up-icon name="plus-circle-fill" color="#FFF0CF" size="26"></up-icon>
							</view>
						</view>
					</view>
				</view>
			</view>

			<view class="option-list">
				<view class="option-row" @click="goCoupon">
					<view class="option-row__main">
						<text class="option-row__label">优惠券</text>
						<text class="option-row__hint">{{ usableCouponCount }} 张可用</text>
					</view>
					<view class="option-row__action">
						<text :class="{ 'option-row__value--active': selectedCoupon }">
							{{ couponActionText }}
						</text>
						<up-icon name="arrow-right" color="rgba(255,248,234,0.45)" size="14"></up-icon>
					</view>
				</view>

				<view class="option-row" v-if="plusPreview.maxPlusCoinUsable > 0">
					<view class="option-row__main">
						<text class="option-row__label">PLUS币抵扣</text>
						<text class="option-row__hint">{{ plusPreview.maxPlusCoinUsable }} 币 · 可抵 ¥{{ plusPreview.maxPlusCoinDeduct }}</text>
					</view>
					<up-switch
						:modelValue="usePlusCoin"
						@change="onPlusCoinChange"
						activeColor="#F3B64D"
						inactiveColor="#5A5A5A"
						size="20"
						@tap.stop
					></up-switch>
				</view>
			</view>

			<view class="remark-box">
				<view class="remark-box__label">订单备注</view>
				<up-input
					v-model="remark"
					border="none"
					placeholder="选填，请先和商家协商一致"
					color="#FFF8EA"
					placeholderStyle="color: rgba(255,248,234,0.35)"
				></up-input>
			</view>
		</view>

		<view class="card card--summary">
			<view class="section-title">发货方式</view>
			<view class="delivery-radio">
				<up-radio-group v-model="radiovalue" placement="row">
					<up-radio
						v-for="item in radiolist"
						:key="item.id"
						:name="item.id"
						:label="item.name"
						iconColor="#000000"
						bgColor="#333433"
						inactiveColor="#FFF0CF"
						activeColor="#FFF0CF"
						labelColor="#FFF8EA"
						labelSize="14"
						size="18"
						iconSize="12"
					></up-radio>
				</up-radio-group>
			</view>
			<view class="delivery-tip">{{ freightHint }}</view>

			<view class="card-divider"></view>

			<view class="section-title section-title--sub">费用明细</view>
			<view class="price-summary">
				<view class="price-row">
					<text class="price-row__label">商品金额</text>
					<text class="price-row__value">¥{{ goodsAmountValue }}</text>
				</view>
				<view class="price-row">
					<text class="price-row__label">运费</text>
					<text class="price-row__value">¥{{ radiovalue === 2 ? 0 : freightAmount }}</text>
				</view>
				<view class="price-row" v-if="appliedCouponDiscount">
					<text class="price-row__label">优惠券</text>
					<text class="price-row__value price-row__value--discount">-¥{{ appliedCouponDiscount }}</text>
				</view>
				<view class="price-row" v-if="usePlusCoin && plusPreview.plusCoinDeduct">
					<text class="price-row__label">PLUS币抵扣</text>
					<text class="price-row__value price-row__value--discount">-¥{{ plusPreview.plusCoinDeduct }}</text>
				</view>
				<view class="price-row price-row--total">
					<text class="price-row__label">实付</text>
					<text class="price-row__total">¥{{ displayPayAmount }}</text>
				</view>
			</view>
		</view>

		<view class="bottom-bar-placeholder"></view>

		<view class="bottom-bar">
			<view class="bottom-bar__agree">
				<up-checkbox
					shape="circle"
					name="agree"
					usedAlone
					v-model:checked="checkboxValue"
					activeColor="#FFF0CF"
					iconColor="#000000"
					iconSize="15"
					bgColor="#333433"
				></up-checkbox>
				<view class="bottom-bar__agree-text">
					我已阅读并同意
					<text class="bottom-bar__link" @click.stop="goAgreement('/my/setting/xieyi')">《购买协议》</text>
					和
					<text class="bottom-bar__link" @click.stop="goAgreement('/my/setting/mimi')">《隐私条款》</text>
				</view>
			</view>

			<view class="bottom-bar__action">
				<view class="bottom-bar__price">
					<text class="bottom-bar__price-label">实付</text>
					<text class="bottom-bar__price-value">¥{{ displayPayAmount }}</text>
				</view>
				<view class="bottom-bar__btn" :class="{ 'bottom-bar__btn--disabled': submitting }" @click="submitOrder">立即支付</view>
			</view>
		</view>

		<PayMethodPickerHost />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed,
		watch
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		requestPayment,
		PAY_BUSINESS_TYPE,
		isPayCompleted,
		isPayPending,
		PAY_PENDING_TIP
	} from '@/common/payment.js';
	import {
		calcMallFreight,
		calcMallPayAmount,
		calcAppliedCouponDiscount
	} from '@/common/orderAmount.js';
	import {
		getSelectedProduct,
		getSelectedAddress,
		getSelectedCoupon,
		fetchUsableCoupons,
		fetchGoodsInfo,
		setSelectedProduct,
		createMallOrder,
		fetchMallOrderPreview,
		clearCheckoutSelection,
		setPendingCheckoutOrderId,
		getPendingCheckoutOrderId,
		clearPendingCheckoutOrderId
	} from '@/common/mallApi.js';

	import {
		ensureLoggedIn
	} from '@/common/platform.js';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';

	const goods = reactive(getSelectedProduct() || {
		id: null,
		name: '',
		imageUrl: '',
		price: 0,
		freightBase: null,
		freightFreeAmount: null
	});
	const remark = ref('');
	const num = ref(1);
	const radiolist = reactive([{
		id: 1,
		name: '立即发货'
	}, {
		id: 2,
		name: '放入赏袋'
	}]);
	const radiovalue = ref(1);
	const checkboxValue = ref(false);
	const address = ref(null);
	const selectedCoupon = ref(null);
	const usableCouponCount = ref(0);
	const usePlusCoin = ref(false);
	const plusPreview = reactive({
		maxPlusCoinUsable: 0,
		maxPlusCoinDeduct: 0,
		plusCoinUsed: 0,
		plusCoinDeduct: 0,
		couponAmount: 0,
		estimatedPayAmount: null
	});
	const submitting = ref(false);

	const freightOptions = computed(() => ({
		freightBase: goods.freightBase ?? undefined,
		freeThreshold: goods.freightFreeAmount ?? undefined
	}));

	const freightAmount = computed(() => calcMallFreight(
		goods.price * num.value,
		radiovalue.value,
		freightOptions.value
	));
	const goodsAmountValue = computed(() => goods.price * num.value);
	const freightValue = computed(() => (radiovalue.value === 2 ? 0 : freightAmount.value));
	const appliedCouponDiscount = computed(() => {
		if (plusPreview.couponAmount > 0) {
			return plusPreview.couponAmount;
		}
		return calcAppliedCouponDiscount(
			goodsAmountValue.value,
			freightValue.value,
			selectedCoupon.value?.amount
		);
	});
	const couponActionText = computed(() => {
		if (selectedCoupon.value) {
			return `-¥${appliedCouponDiscount.value}`;
		}
		return '去选择';
	});
	const freightText = computed(() => radiovalue.value === 2 ? '放入赏袋免运费' : (freightAmount.value ? `¥${freightAmount.value}` : '包邮'));
	const payAmount = computed(() => calcMallPayAmount(
		goodsAmountValue.value,
		freightValue.value,
		selectedCoupon.value?.amount
	));
	const displayPayAmount = computed(() => plusPreview.estimatedPayAmount ?? payAmount.value);
	const freightHint = computed(() => {
		if (radiovalue.value === 2) {
			return '放入赏袋后不需要运费。';
		}
		const base = goods.freightBase ?? 5;
		const threshold = goods.freightFreeAmount ?? 100;
		const isCustom = goods.freightBase != null || goods.freightFreeAmount != null;
		const scope = isCustom ? '该商品' : '平台';
		const thresholdText = threshold > 0 ? `满${threshold}元包邮` : '不设包邮门槛';
		return `注: 购买商城商品时请填写正确的发货地址。${scope}发货基础运费${base}元，${thresholdText}。放入赏袋后不需要运费。`;
	});

	const refreshPlusPreview = async () => {
		if (!goods.id) {
			plusPreview.maxPlusCoinUsable = 0;
			plusPreview.maxPlusCoinDeduct = 0;
			plusPreview.plusCoinUsed = 0;
			plusPreview.plusCoinDeduct = 0;
			plusPreview.couponAmount = 0;
			plusPreview.estimatedPayAmount = payAmount.value;
			return;
		}
		try {
			const preview = await fetchMallOrderPreview({
				goodsId: goods.id,
				quantity: num.value,
				deliveryType: radiovalue.value,
				couponId: selectedCoupon.value?.id,
				usePlusCoin: usePlusCoin.value
			});
			plusPreview.maxPlusCoinUsable = preview.maxPlusCoinUsable || 0;
			plusPreview.maxPlusCoinDeduct = preview.maxPlusCoinDeduct || 0;
			plusPreview.plusCoinUsed = preview.plusCoinUsed || 0;
			plusPreview.plusCoinDeduct = preview.plusCoinDeduct || 0;
			plusPreview.couponAmount = preview.couponAmount || 0;
			plusPreview.estimatedPayAmount = preview.estimatedPayAmount ?? payAmount.value;
			if (plusPreview.maxPlusCoinUsable <= 0) {
				usePlusCoin.value = false;
			}
		} catch (error) {
			plusPreview.maxPlusCoinUsable = 0;
			plusPreview.maxPlusCoinDeduct = 0;
			plusPreview.plusCoinUsed = 0;
			plusPreview.plusCoinDeduct = 0;
			plusPreview.couponAmount = 0;
			plusPreview.estimatedPayAmount = payAmount.value;
			usePlusCoin.value = false;
		}
	};

	const refreshUsableCoupons = async () => {
		try {
			const goodsAmount = goods.price * num.value;
			const coupons = await fetchUsableCoupons(goodsAmount);
			usableCouponCount.value = coupons.length;
			if (selectedCoupon.value && !coupons.some(item => String(item.id) === String(selectedCoupon.value.id))) {
				selectedCoupon.value = null;
			}
		} catch (error) {
			usableCouponCount.value = 0;
		}
		await refreshPlusPreview();
	};

	const onPlusCoinChange = value => {
		usePlusCoin.value = !!value;
		refreshPlusPreview();
	};

	onShow(async () => {
		if (!ensureLoggedIn('/pages/index/orderDet')) {
			return;
		}
		const selected = getSelectedProduct();
		if (!selected?.id) {
			const pendingOrderId = getPendingCheckoutOrderId();
			if (pendingOrderId) {
				clearPendingCheckoutOrderId();
				uni.reLaunch({
					url: `/my/order/detail?id=${pendingOrderId}`
				});
				return;
			}
			uni.redirectTo({
				url: '/pages/Mall/index'
			});
			return;
		}
		try {
			const latest = await fetchGoodsInfo(selected.id);
			Object.assign(goods, latest);
			setSelectedProduct({ ...selected, ...latest });
		} catch (error) {
			Object.assign(goods, selected);
		}
		address.value = await getSelectedAddress();
		selectedCoupon.value = getSelectedCoupon();
		await refreshUsableCoupons();
	});

	watch(num, () => {
		refreshUsableCoupons();
	});

	watch(radiovalue, () => {
		refreshUsableCoupons();
	});

	const maskPhone = phone => String(phone || '').replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
	const chooseAddress = () => {
		uni.navigateTo({
			url: '/my/address/index?mode=select'
		});
	};
	const changeNum = step => {
		num.value = Math.max(1, num.value + step);
	};
	const goCoupon = () => {
		uni.navigateTo({
			url: `/my/youhuijuan/index?mode=select&amount=${goodsAmountValue.value}`
		});
	};
	const goAgreement = url => {
		uni.navigateTo({
			url
		});
	};
	const submitOrder = async () => {
		if (submitting.value) {
			return;
		}
		if (!ensureLoggedIn('/pages/index/orderDet')) {
			return;
		}
		if (!checkboxValue.value) {
			uni.showToast({
				title: '请先阅读并同意协议',
				icon: 'none'
			});
			return;
		}
		if (radiovalue.value === 1 && !address.value) {
			uni.showToast({
				title: '请选择收货地址',
				icon: 'none'
			});
			return;
		}
		submitting.value = true;
		try {
			const order = await createMallOrder({
				goodsId: goods.id,
				quantity: num.value,
				deliveryType: radiovalue.value,
				addressId: radiovalue.value === 1 ? address.value?.id : undefined,
				couponId: selectedCoupon.value?.id,
				remark: remark.value,
				usePlusCoin: usePlusCoin.value
			});
			const orderDetailUrl = `/my/order/detail?id=${order.id}`;
			setPendingCheckoutOrderId(order.id);
			clearCheckoutSelection();
			const goAfterCheckout = (toastTitle) => {
				clearPendingCheckoutOrderId();
				if (toastTitle) {
					uni.showToast({
						title: toastTitle,
						icon: 'success'
					});
					setTimeout(() => {
						if (radiovalue.value === 2) {
							uni.reLaunch({ url: '/my/gift/Cabinet' });
							return;
						}
						uni.reLaunch({ url: orderDetailUrl });
					}, 600);
					return;
				}
				if (radiovalue.value === 2) {
					uni.reLaunch({ url: '/my/gift/Cabinet' });
					return;
				}
				uni.reLaunch({ url: orderDetailUrl });
			};
			if (!order.needPay) {
				goAfterCheckout(order.plusCoinUsed > 0
					? `已用 ${order.plusCoinUsed} PLUS币完成支付`
					: (radiovalue.value === 2 ? '已放入赏袋' : '支付成功'));
				return;
			}
			const payResult = await requestPayment({
				amount: order.payAmount,
				orderNo: order.orderNo,
				businessType: PAY_BUSINESS_TYPE.MALL_ORDER,
				redirectUrl: orderDetailUrl
			});
			if (isPayPending(payResult)) {
				uni.showToast({
					title: PAY_PENDING_TIP,
					icon: 'none'
				});
				goAfterCheckout('');
				return;
			}
			if (!isPayCompleted(payResult)) {
				goAfterCheckout('');
				return;
			}
			goAfterCheckout(radiovalue.value === 2 ? '已放入赏袋' : '支付成功');
		} catch (error) {
			uni.showToast({
				title: error.message || '下单失败',
				icon: 'none'
			});
		} finally {
			submitting.value = false;
		}
	};
</script>

<style lang="scss">
	page {
		background: #161616;
	}

	.checkout-page {
		min-height: 100vh;
		padding: 24rpx 24rpx 0;
		box-sizing: border-box;
		background: #161616;
	}

	.card {
		margin-bottom: 20rpx;
		padding: 26rpx 28rpx;
		border-radius: 22rpx;
		background: linear-gradient(180deg, #262626 0%, #1d1d1d 100%);
		box-shadow: inset 0 0 1rpx rgba(255, 255, 255, 0.2);
		box-sizing: border-box;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 700;
		color: #fff0cf;
		line-height: 1.2;

		&--sub {
			margin-top: 4rpx;
		}
	}

	.card--address {
		padding: 0;
		overflow: hidden;
	}

	.address-card {
		display: flex;
		align-items: center;
		gap: 18rpx;
		padding: 28rpx;
	}

	.address-card__icon {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: rgba(243, 182, 77, 0.12);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.address-card__main {
		flex: 1;
		min-width: 0;
	}

	.address-user {
		display: flex;
		align-items: center;
		gap: 16rpx;

		&__name {
			font-size: 30rpx;
			font-weight: 700;
			color: #fff8ea;
		}

		&__phone {
			font-size: 26rpx;
			color: rgba(255, 248, 234, 0.72);
		}
	}

	.address-detail {
		margin-top: 10rpx;
		font-size: 25rpx;
		line-height: 1.65;
		color: rgba(255, 248, 234, 0.74);
	}

	.address-empty {
		font-size: 28rpx;
		color: rgba(255, 248, 234, 0.45);
	}

	.product-row {
		display: flex;
		align-items: flex-start;
		margin-top: 22rpx;

		&__image {
			width: 148rpx;
			height: 148rpx;
			border-radius: 16rpx;
			flex-shrink: 0;
			background: rgba(255, 248, 234, 0.06);
		}

		&__content {
			flex: 1;
			min-width: 0;
			margin-left: 20rpx;
		}

		&__name {
			font-size: 28rpx;
			line-height: 1.5;
			font-weight: 600;
			color: #fff8ea;
			display: -webkit-box;
			-webkit-box-orient: vertical;
			-webkit-line-clamp: 2;
			overflow: hidden;
		}

		&__meta {
			display: flex;
			flex-wrap: wrap;
			gap: 12rpx;
			margin-top: 14rpx;
		}

		&__tag {
			padding: 4rpx 14rpx;
			border-radius: 999rpx;
			background: rgba(255, 248, 234, 0.06);
			font-size: 22rpx;
			color: rgba(255, 248, 234, 0.68);
		}

		&__footer {
			display: flex;
			align-items: center;
			justify-content: space-between;
			margin-top: 18rpx;
		}

		&__price {
			font-size: 34rpx;
			font-weight: 700;
			color: #fff0cf;
		}
	}

	.qty-stepper {
		display: flex;
		align-items: center;
		gap: 8rpx;

		&__btn {
			display: flex;
			align-items: center;
			justify-content: center;
		}

		&__num {
			min-width: 48rpx;
			text-align: center;
			font-size: 28rpx;
			font-weight: 600;
			color: #fff8ea;
		}
	}

	.option-list {
		margin-top: 24rpx;
		border-top: 1rpx solid rgba(255, 248, 234, 0.08);
	}

	.option-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		padding: 22rpx 0;
		border-bottom: 1rpx solid rgba(255, 248, 234, 0.06);

		&:last-child {
			border-bottom: none;
			padding-bottom: 0;
		}

		&__main {
			flex: 1;
			min-width: 0;
		}

		&__label {
			display: block;
			font-size: 28rpx;
			color: #fff8ea;
		}

		&__hint {
			display: block;
			margin-top: 8rpx;
			font-size: 22rpx;
			color: rgba(255, 248, 234, 0.52);
		}

		&__action {
			display: flex;
			align-items: center;
			gap: 8rpx;
			font-size: 26rpx;
			color: rgba(255, 248, 234, 0.72);
			flex-shrink: 0;
		}

		&__value--active {
			color: #f0c675;
			font-weight: 600;
		}
	}

	.remark-box {
		margin-top: 24rpx;
		padding: 20rpx 22rpx;
		border-radius: 14rpx;
		background: rgba(255, 248, 234, 0.05);

		&__label {
			margin-bottom: 10rpx;
			font-size: 24rpx;
			color: rgba(255, 248, 234, 0.72);
		}
	}

	.delivery-radio {
		margin-top: 22rpx;
	}

	::v-deep .delivery-radio .u-radio-group {
		display: flex;
		flex-wrap: nowrap;
		gap: 48rpx;
	}

	::v-deep .delivery-radio .u-radio {
		margin-right: 0 !important;
		flex-shrink: 0;
	}

	::v-deep .delivery-radio .u-radio__text {
		white-space: nowrap;
		font-size: 28rpx !important;
	}

	.delivery-tip {
		margin-top: 18rpx;
		padding: 18rpx 20rpx;
		border-radius: 14rpx;
		background: rgba(243, 182, 77, 0.08);
		border: 1rpx solid rgba(243, 182, 77, 0.14);
		font-size: 22rpx;
		line-height: 1.7;
		color: rgba(255, 248, 234, 0.68);
	}

	.card-divider {
		margin: 28rpx 0 24rpx;
		height: 1rpx;
		background: rgba(255, 248, 234, 0.08);
	}

	.price-summary {
		margin-top: 8rpx;
	}

	.price-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 18rpx;
		gap: 20rpx;

		&--total {
			margin-top: 24rpx;
			padding-top: 22rpx;
			border-top: 1rpx solid rgba(255, 248, 234, 0.08);
		}

		&__label {
			font-size: 25rpx;
			color: rgba(255, 248, 234, 0.72);
		}

		&__value {
			font-size: 26rpx;
			color: #fff8ea;

			&--discount {
				color: #f0c675;
			}
		}

		&__total {
			font-size: 40rpx;
			font-weight: 700;
			color: #fff0cf;
		}
	}

	.bottom-bar-placeholder {
		height: calc(220rpx + env(safe-area-inset-bottom, 0px));
	}

	.bottom-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom, 0px));
		background: linear-gradient(180deg, rgba(29, 29, 29, 0.98) 0%, rgba(22, 22, 22, 0.99) 100%);
		backdrop-filter: blur(16rpx);
		box-sizing: border-box;
		border-top: 1rpx solid rgba(255, 248, 234, 0.08);
		box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.35);
		z-index: 20;
	}

	.bottom-bar__agree {
		display: flex;
		align-items: center;
		gap: 12rpx;
		padding-bottom: 14rpx;
	}

	.bottom-bar__agree-text {
		flex: 1;
		min-width: 0;
		font-size: 22rpx;
		line-height: 1.65;
		color: rgba(255, 248, 234, 0.78);
		word-break: break-all;
	}

	.bottom-bar__link {
		color: #f3b64d;
	}

	.bottom-bar__action {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 24rpx;
	}

	.bottom-bar__price {
		display: flex;
		align-items: baseline;
		gap: 8rpx;
		flex-shrink: 0;
	}

	.bottom-bar__price-label {
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.72);
	}

	.bottom-bar__price-value {
		font-size: 40rpx;
		font-weight: 700;
		color: #fff0cf;
		line-height: 1;
	}

	.bottom-bar__btn {
		min-width: 260rpx;
		height: 88rpx;
		padding: 0 40rpx;
		background: linear-gradient(180deg, #ffe7c1 0%, #f0b14b 100%);
		border-radius: 44rpx;
		font-weight: 700;
		font-size: 30rpx;
		color: #5d4118;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 20rpx rgba(240, 177, 75, 0.22);
		flex-shrink: 0;
	}

	.bottom-bar__btn--disabled {
		opacity: 0.6;
		pointer-events: none;
	}
</style>

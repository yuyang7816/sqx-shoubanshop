<template>
	<up-popup
		:show="payMethodPickerState.visible && shouldRender"
		mode="bottom"
		bgColor="transparent"
		:duration="220"
		:safeAreaInsetBottom="true"
		:overlayOpacity="0.72"
		:zIndex="10095"
		:closeOnClickOverlay="true"
		@close="handleCancel"
	>
		<view class="pay-picker">
			<view class="pay-picker__header">
				<view class="pay-picker__title">确认支付</view>
				<view class="pay-picker__amount">应付 ¥{{ formatAmount(payMethodPickerState.amount) }}</view>
			</view>

			<view v-if="payMethodPickerState.deductEnabled" class="pay-picker__deduct">
				<view class="pay-picker__deduct-row" @click="openCouponSelect">
					<view class="pay-picker__deduct-main">
						<text class="pay-picker__deduct-label">优惠券</text>
						<text class="pay-picker__deduct-hint">{{ payMethodPickerState.usableCouponCount }} 张可用</text>
					</view>
					<view class="pay-picker__deduct-action">
						<text :class="{ 'pay-picker__deduct-value--active': payMethodPickerState.couponId }">{{ couponActionText }}</text>
						<up-icon name="arrow-right" color="rgba(255,248,234,0.45)" size="14"></up-icon>
					</view>
				</view>

				<view
					v-if="showPlusCoinRow"
					class="pay-picker__deduct-row pay-picker__deduct-row--switch"
				>
					<view class="pay-picker__deduct-main">
						<text class="pay-picker__deduct-label">PLUS币抵扣</text>
						<text class="pay-picker__deduct-hint">{{ plusCoinHintText }}</text>
					</view>
					<up-switch
						:modelValue="payMethodPickerState.usePlusCoin"
						:disabled="!plusCoinCanToggle"
						@change="onPlusCoinChange"
						activeColor="#F3B64D"
						inactiveColor="#5A5A5A"
						size="20"
						@tap.stop
					></up-switch>
				</view>

				<view v-if="payMethodPickerState.mandatoryPlusCoinHint" class="pay-picker__mandatory">
					{{ payMethodPickerState.mandatoryPlusCoinHint }}
				</view>

				<view class="pay-picker__breakdown">
					<view v-if="payMethodPickerState.originalAmount > 0" class="pay-picker__breakdown-row">
						<text>订单金额</text>
						<text>¥{{ formatAmount(payMethodPickerState.originalAmount) }}</text>
					</view>
					<view v-if="payMethodPickerState.couponAmount > 0" class="pay-picker__breakdown-row pay-picker__breakdown-row--discount">
						<text>优惠券</text>
						<text>-¥{{ formatAmount(payMethodPickerState.couponAmount) }}</text>
					</view>
					<view
						v-if="payMethodPickerState.usePlusCoin && payMethodPickerState.plusCoinDeduct > 0"
						class="pay-picker__breakdown-row pay-picker__breakdown-row--discount"
					>
						<text>PLUS币抵扣</text>
						<text>-¥{{ formatAmount(payMethodPickerState.plusCoinDeduct) }}</text>
					</view>
				</view>
			</view>

			<view v-if="showPayMethods" class="pay-picker__list">
				<view class="pay-picker__list-title">支付方式</view>
				<view
					v-for="item in payMethodPickerState.methods"
					:key="item.key"
					class="pay-picker__item"
					:class="{
						'pay-picker__item--active': item.key === payMethodPickerState.selectedKey,
						'pay-picker__item--disabled': isDisabled(item)
					}"
					@click="selectMethod(item)"
				>
					<image class="pay-picker__icon" :src="getIcon(item)" mode="aspectFit"></image>
					<view class="pay-picker__info">
						<view class="pay-picker__name">{{ item.name }}</view>
						<view v-if="item.key === 'wallet' && isDisabled(item)" class="pay-picker__hint">余额不足，请选择其他方式</view>
					</view>
					<view class="pay-picker__check">
						<view v-if="item.key === payMethodPickerState.selectedKey" class="pay-picker__check-dot"></view>
					</view>
				</view>
			</view>

			<view v-else-if="payMethodPickerState.deductEnabled" class="pay-picker__free-tip">
				抵扣后无需在线支付，确认后将直接完成
			</view>

			<view class="pay-picker__actions">
				<view class="pay-picker__btn pay-picker__btn--ghost" @click="handleCancel">取消</view>
				<view
					class="pay-picker__btn"
					:class="{ 'pay-picker__btn--disabled': payMethodPickerState.previewLoading }"
					@click="handleConfirm"
				>{{ payMethodPickerState.previewLoading ? '计算中...' : '确认支付' }}</view>
			</view>
		</view>
	</up-popup>
</template>

<script setup>
	import {
		computed,
		onUnmounted,
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		payMethodPickerState,
		closePayMethodPicker,
		registerPayMethodPickerHost,
		unregisterPayMethodPickerHost,
		shouldRenderPayMethodPicker,
		openPayPickerCouponSelect,
		resumePayMethodPickerIfPending,
		setPayPickerUsePlusCoin
	} from '@/common/payMethodPicker.js';

	const hostId = ref(0);
	hostId.value = registerPayMethodPickerHost();
	const shouldRender = computed(() => shouldRenderPayMethodPicker(hostId.value));

	onUnmounted(() => {
		unregisterPayMethodPickerHost(hostId.value);
	});

	onShow(() => {
		resumePayMethodPickerIfPending();
	});

	const formatAmount = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const showPayMethods = computed(() => Number(payMethodPickerState.amount || 0) > 0);

	const plusPreview = computed(() => payMethodPickerState.plusPreview || {});

	const showPlusCoinRow = computed(() => {
		const mode = payMethodPickerState.plusCoinDeductMode;
		if (mode === 'draw') {
			return plusPreview.value.drawDeductEnabled === true;
		}
		if (mode === 'freight') {
			return (plusPreview.value.maxPlusCoinUsable || 0) > 0;
		}
		return (plusPreview.value.maxPlusCoinUsable || 0) > 0;
	});

	const plusCoinCanToggle = computed(() => (plusPreview.value.maxPlusCoinUsable || 0) > 0);

	const plusCoinHintText = computed(() => {
		const balance = plusPreview.value.plusCoinBalance || 0;
		const maxUsable = plusPreview.value.maxPlusCoinUsable || 0;
		const maxDeduct = plusPreview.value.maxPlusCoinDeduct || 0;
		if (maxUsable > 0) {
			return `${maxUsable} 币 · 可抵 ¥${formatAmount(maxDeduct)}（余额 ${balance} 币）`;
		}
		if (balance <= 0) {
			return 'PLUS币余额不足';
		}
		return `余额 ${balance} 币，本单暂不可抵扣`;
	});

	const couponActionText = computed(() => {
		if (payMethodPickerState.couponAmount > 0) {
			return `-¥${formatAmount(payMethodPickerState.couponAmount)}`;
		}
		if (payMethodPickerState.selectedCoupon?.amount) {
			return `-¥${formatAmount(payMethodPickerState.selectedCoupon.amount)}`;
		}
		return '去选择';
	});

	const getIcon = item => (item?.key === 'wallet' ? '/static/image/index/ye.png' : item?.image);

	const isDisabled = item => {
		if (item?.key !== 'wallet') {
			return false;
		}
		const balance = Number(item.balance ?? 0);
		return balance < Number(payMethodPickerState.amount || 0);
	};

	const selectMethod = item => {
		if (isDisabled(item)) {
			uni.showToast({
				title: '余额不足',
				icon: 'none'
			});
			return;
		}
		payMethodPickerState.selectedKey = item.key;
	};

	const openCouponSelect = () => {
		openPayPickerCouponSelect();
	};

	const onPlusCoinChange = value => {
		if (!plusCoinCanToggle.value) {
			return;
		}
		setPayPickerUsePlusCoin(value);
	};

	const handleCancel = () => {
		closePayMethodPicker(null);
	};

	const handleConfirm = () => {
		if (payMethodPickerState.previewLoading) {
			return;
		}
		if (!showPayMethods.value) {
			closePayMethodPicker('');
			return;
		}
		const current = payMethodPickerState.methods.find(item => item.key === payMethodPickerState.selectedKey)
			|| payMethodPickerState.methods[0];
		if (!current || isDisabled(current)) {
			uni.showToast({
				title: '请选择可用支付方式',
				icon: 'none'
			});
			return;
		}
		closePayMethodPicker(current.key);
	};
</script>

<style lang="scss" scoped>
	.pay-picker {
		background: #242727;
		border-radius: 28rpx 28rpx 0 0;
		padding: 32rpx 30rpx calc(24rpx + env(safe-area-inset-bottom));
		border-top: 1rpx solid rgba(251, 251, 216, 0.12);
		max-height: 82vh;
		overflow-y: auto;
	}

	.pay-picker__header {
		text-align: center;
		margin-bottom: 24rpx;
	}

	.pay-picker__title {
		font-size: 34rpx;
		font-weight: 700;
		color: #fff0cf;
	}

	.pay-picker__amount {
		margin-top: 10rpx;
		font-size: 40rpx;
		font-weight: 700;
		color: #fff8ea;
	}

	.pay-picker__deduct {
		margin-bottom: 20rpx;
		padding: 8rpx 0 4rpx;
		border-bottom: 1rpx solid rgba(255, 248, 234, 0.08);
	}

	.pay-picker__deduct-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 18rpx 0;
		gap: 16rpx;
	}

	.pay-picker__deduct-row--switch {
		padding-right: 4rpx;
	}

	.pay-picker__deduct-main {
		flex: 1;
		min-width: 0;
	}

	.pay-picker__deduct-label {
		display: block;
		font-size: 28rpx;
		color: #fff8ea;
		font-weight: 600;
	}

	.pay-picker__deduct-hint {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.45);
	}

	.pay-picker__deduct-action {
		display: flex;
		align-items: center;
		gap: 8rpx;
		font-size: 26rpx;
		color: rgba(255, 248, 234, 0.55);
		flex-shrink: 0;
	}

	.pay-picker__deduct-value--active {
		color: #f3b64d;
	}

	.pay-picker__mandatory {
		font-size: 22rpx;
		color: #f3b64d;
		padding: 0 0 12rpx;
		line-height: 1.5;
	}

	.pay-picker__breakdown {
		padding: 8rpx 0 12rpx;
	}

	.pay-picker__breakdown-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.65);
		padding: 6rpx 0;
	}

	.pay-picker__breakdown-row--discount {
		color: #f3b64d;
	}

	.pay-picker__list-title {
		font-size: 26rpx;
		color: rgba(255, 248, 234, 0.55);
		margin-bottom: 12rpx;
	}

	.pay-picker__list {
		margin-bottom: 24rpx;
	}

	.pay-picker__free-tip {
		margin-bottom: 24rpx;
		padding: 20rpx;
		border-radius: 16rpx;
		background: rgba(243, 182, 77, 0.08);
		font-size: 24rpx;
		color: #f3b64d;
		text-align: center;
		line-height: 1.5;
	}

	.pay-picker__item {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 26rpx 20rpx;
		margin-bottom: 16rpx;
		border-radius: 18rpx;
		background: rgba(255, 255, 255, 0.04);
		border: 2rpx solid transparent;
	}

	.pay-picker__item--active {
		border-color: rgba(255, 240, 207, 0.55);
		background: rgba(255, 240, 207, 0.08);
	}

	.pay-picker__item--disabled {
		opacity: 0.45;
	}

	.pay-picker__icon {
		width: 56rpx;
		height: 56rpx;
		flex-shrink: 0;
	}

	.pay-picker__info {
		flex: 1;
		min-width: 0;
	}

	.pay-picker__name {
		font-size: 30rpx;
		color: #fff8ea;
		font-weight: 600;
	}

	.pay-picker__hint {
		margin-top: 6rpx;
		font-size: 22rpx;
		color: #f3b64d;
	}

	.pay-picker__check {
		width: 36rpx;
		height: 36rpx;
		border-radius: 50%;
		border: 2rpx solid rgba(255, 240, 207, 0.45);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.pay-picker__check-dot {
		width: 20rpx;
		height: 20rpx;
		border-radius: 50%;
		background: #fff0cf;
	}

	.pay-picker__actions {
		display: flex;
		gap: 20rpx;
	}

	.pay-picker__btn {
		flex: 1;
		height: 88rpx;
		border-radius: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 30rpx;
		font-weight: 700;
		color: #2f2b24;
		background: linear-gradient(90deg, #fef2dc 0%, #fee4bf 100%);
	}

	.pay-picker__btn--ghost {
		color: #fff8ea;
		background: rgba(255, 255, 255, 0.08);
		border: 1rpx solid rgba(255, 248, 234, 0.18);
	}

	.pay-picker__btn--disabled {
		opacity: 0.6;
	}
</style>

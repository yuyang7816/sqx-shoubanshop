<template>
	<view class="coupon-card" :class="{ 'coupon-card--disabled': disabled }">
		<view class="coupon-card__date-tag">{{ dateRange }}</view>
		<view class="coupon-card__body">
			<view class="coupon-card__amount">
				<text class="coupon-card__currency">¥</text>
				<text class="coupon-card__value">{{ amountText }}</text>
			</view>
			<view class="coupon-card__threshold">满{{ thresholdText }}可使用</view>
		</view>
		<view
			class="coupon-card__action"
			:class="{ 'coupon-card__action--disabled': disabled || actionDisabled }"
			@click="handleAction"
		>
			<view class="coupon-card__deco">
				<view class="coupon-card__deco-line coupon-card__deco-line--long"></view>
				<view class="coupon-card__deco-line coupon-card__deco-line--short"></view>
				<view class="coupon-card__deco-line coupon-card__deco-line--long"></view>
			</view>
			<text class="coupon-card__action-text">{{ actionText }}</text>
			<view class="coupon-card__deco coupon-card__deco--reverse">
				<view class="coupon-card__deco-line coupon-card__deco-line--long"></view>
				<view class="coupon-card__deco-line coupon-card__deco-line--short"></view>
				<view class="coupon-card__deco-line coupon-card__deco-line--long"></view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue';
	import {
		formatCouponAmount,
		formatCouponDateRange,
		normalizeCouponDateRange
	} from '@/my/youhuijuan/couponFormat.js';

	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
		actionText: {
			type: String,
			default: '立即使用'
		},
		disabled: {
			type: Boolean,
			default: false
		},
		actionDisabled: {
			type: Boolean,
			default: false
		}
	});

	const emit = defineEmits(['action']);

	const amountText = computed(() => formatCouponAmount(props.item?.amount));
	const thresholdText = computed(() => formatCouponAmount(props.item?.threshold));
	const dateRange = computed(() => {
		const formattedRange = formatCouponDateRange(props.item?.startDate, props.item?.endDate);
		if (formattedRange && formattedRange !== '--') {
			return formattedRange;
		}
		const normalizedRange = normalizeCouponDateRange(props.item?.dateRange);
		if (normalizedRange) {
			return normalizedRange;
		}
		return '--';
	});

	const handleAction = () => {
		if (props.disabled || props.actionDisabled) {
			return;
		}
		emit('action', props.item);
	};
</script>

<style lang="scss" scoped>
	.coupon-card {
		position: relative;
		width: 100%;
		height: 248rpx;
		box-sizing: border-box;
		background: url('/my/static/yhqbg.png') no-repeat center center;
		background-size: 100% 100%;
		overflow: hidden;

		&--disabled {
			filter: grayscale(0.18) brightness(0.82);
			opacity: 0.92;
		}
	}

	.coupon-card__date-tag {
		position: absolute;
		top: 10rpx;
		left: 14rpx;
		z-index: 2;
		max-width: calc(100% - 28rpx);
		box-sizing: border-box;
		color: #36332E;
		font-size: 18rpx;
		line-height: 1.3;
		font-weight: 500;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.coupon-card__body {
		position: relative;
		z-index: 1;
		padding: 56rpx 18rpx 0;
	}

	.coupon-card__amount {
		display: flex;
		align-items: baseline;
		color: #fff6df;
	}

	.coupon-card__currency {
		font-size: 32rpx;
		font-weight: 500;
		line-height: 1;
		margin-right: 2rpx;
	}

	.coupon-card__value {
		font-size: 68rpx;
		font-weight: 500;
		line-height: 0.95;
		letter-spacing: -1rpx;
	}

	.coupon-card__threshold {
		margin-top: 8rpx;
		font-size: 22rpx;
		line-height: 1.3;
		color: rgba(214, 205, 186, 0.72);
	}

	.coupon-card__action {
		position: absolute;
		left: 16rpx;
		right: 16rpx;
		bottom: 14rpx;
		height: 56rpx;
		padding: 0 12rpx 4rpx;
		box-sizing: border-box;
		background: url('/my/static/yhqbtn.png') no-repeat center center;
		background-size: 100% 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;

		&--disabled {
			.coupon-card__action-text {
				color: rgba(43, 48, 56, 0.62);
			}
		}
	}

	.coupon-card__action-text {
		font-size: 26rpx;
		font-weight: 700;
		color: #2f343c;
		line-height: 1;
	}

	.coupon-card__deco {
		width: 34rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
		gap: 5rpx;
		flex-shrink: 0;
	}

	.coupon-card__deco--reverse {
		transform: scaleX(-1);
	}

	.coupon-card__deco-line {
		height: 3rpx;
		border-radius: 999rpx;
		background: rgba(47, 52, 60, 0.72);

		&--long {
			width: 100%;
		}

		&--short {
			width: 68%;
			align-self: flex-end;
		}
	}
</style>

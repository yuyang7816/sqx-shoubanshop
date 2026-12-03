<template>
	<view v-if="detail" class="detail-page">
		<view class="order-state card-panel">
			<view class="state-info">
				<view class="state-info__title">{{ detail.status }}</view>
				<view class="state-info__desc">{{ statusDesc }}</view>
			</view>
			<image class="order-state__image" src="/my/static/order.png" mode="aspectFit"></image>
		</view>

		<view class="address-card card-panel" v-if="detail.addressText">
			<view class="address-card__title">收货信息</view>
			<view class="address-card__detail">{{ detail.addressText }}</view>
		</view>

		<view class="goods-card card-panel">
			<view class="goods-card__title">发货赏品列表（{{ detail.itemCount || detail.items?.length || 0 }}件）</view>
			<view v-if="detail.items?.length" class="goods-card__list">
				<view class="goods-card__item" v-for="item in detail.items" :key="item.id">
					<image class="goods-card__image" :src="item.imageUrl || '/static/image/index/default.png'" mode="aspectFill"></image>
					<view class="goods-card__content">
						<view class="goods-card__name">{{ item.name || ('赏品#' + item.id) }}</view>
						<view class="goods-card__meta">
							<text>{{ item.sourceText }} · {{ item.goodsTypeText }}</text>
							<text>{{ item.statusText }}</text>
						</view>
					</view>
				</view>
			</view>
			<view v-else class="goods-card__empty">暂无赏品明细，请联系客服核对</view>
		</view>

		<view class="order-info card-panel">
			<view class="order-info__row order-info__row--primary">
				<view class="order-info__label">申请单号</view>
				<view class="order-info__main">
					<text class="order-info__value">{{ detail.applyNo }}</text>
					<view class="copy-btn" @click="copyApplyNo">复制</view>
				</view>
			</view>
			<view class="order-info__row">
				<view class="order-info__label">赏品件数</view>
				<view class="order-info__value">{{ detail.itemCount || detail.items?.length || 0 }} 件</view>
			</view>
			<view class="order-info__row" v-if="!detail.needPayFreight">
				<view class="order-info__label">运费</view>
				<view class="order-info__value">¥{{ formatAmount(detail.freightAmount) }}</view>
			</view>
			<view class="order-info__row" v-else>
				<view class="order-info__label">运费状态</view>
				<view class="order-info__value">待支付运费</view>
			</view>
			<view class="order-info__row" v-if="!detail.needPayFreight && detail.cashPayAmount != null">
				<view class="order-info__label">现金应付</view>
				<view class="order-info__value">¥{{ formatAmount(detail.cashPayAmount) }}</view>
			</view>
			<view class="order-info__row">
				<view class="order-info__label">申请时间</view>
				<view class="order-info__value">{{ detail.createTime || '-' }}</view>
			</view>
			<view class="order-info__row" v-if="detail.shipTime">
				<view class="order-info__label">发货时间</view>
				<view class="order-info__value">{{ detail.shipTime }}</view>
			</view>
			<view class="order-info__row" v-if="detail.expressCompany">
				<view class="order-info__label">物流公司</view>
				<view class="order-info__value">{{ detail.expressCompany }}</view>
			</view>
			<view class="order-info__row" v-if="detail.expressNo">
				<view class="order-info__label">物流单号</view>
				<view class="order-info__value">{{ detail.expressNo }}</view>
			</view>
		</view>

		<view class="action-bar" v-if="showActionBar">
			<view v-if="detail.canCancel" class="action-btn action-btn--ghost" @click="cancelApply">取消发货</view>
			<view v-if="detail.canViewLogistics" class="action-btn action-btn--ghost" @click="viewLogistics">查看物流</view>
			<view v-if="detail.needPayFreight" class="action-btn" @click="payFreight">支付运费 ¥{{ formatAmount(detail.freightAmount) }}</view>
		</view>

		<AppModalHost />
		<PayMethodPickerHost />
	</view>
</template>

<script setup>
	import { ref, computed } from 'vue';
	import { onLoad, onShow } from '@dcloudio/uni-app';
	import {
		fetchDeliveryInfo,
		cancelDeliveryApply
	} from '@/common/mallApi.js';
	import { payDeliveryFreight } from '@/common/deliveryFreightPay.js';
	import { confirmCancelDelivery } from '@/common/orderAction.js';
	import { resumePayMethodPickerIfPending } from '@/common/payMethodPicker.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';

	const detail = ref(null);
	const deliveryId = ref('');
	const paying = ref(false);

	const statusDesc = computed(() => {
		if (!detail.value) return '';
		if (detail.value.statusCode === 3) return '该发货申请已取消，赏品已退回赏袋';
		if (detail.value.needPayFreight) return '请先支付运费，平台才会安排发货';
		if (detail.value.statusCode === 1) return '你的赏品已发出，请注意查收';
		if (detail.value.statusCode === 2) return '发货已完成';
		return '平台正在为你安排发货，未发货前可取消申请';
	});

	const showActionBar = computed(() => {
		if (!detail.value) return false;
		return detail.value.canCancel || detail.value.canViewLogistics || detail.value.needPayFreight;
	});

	const formatAmount = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const loadDetail = async () => {
		if (!deliveryId.value) return;
		try {
			detail.value = await fetchDeliveryInfo(deliveryId.value);
		} catch (error) {
			detail.value = null;
			uni.showToast({
				title: error?.message || '加载失败',
				icon: 'none'
			});
		}
	};

	const copyApplyNo = () => {
		if (!detail.value?.applyNo) return;
		uni.setClipboardData({
			data: String(detail.value.applyNo),
			success: () => {
				uni.showToast({ title: '复制成功', icon: 'success' });
			}
		});
	};

	const viewLogistics = () => {
		if (!detail.value?.id) {
		 return;
		}
		uni.navigateTo({
			url: `/my/order/logistics?type=delivery&id=${detail.value.id}`
		});
	};

	const cancelApply = async () => {
		if (!detail.value?.id) {
			return;
		}
		const confirmed = await confirmCancelDelivery();
		if (!confirmed) {
			return;
		}
		try {
			await cancelDeliveryApply(detail.value.id);
			uni.showToast({ title: '已取消发货', icon: 'success' });
			await loadDetail();
		} catch (error) {
			uni.showToast({
				title: error?.message || '取消失败',
				icon: 'none'
			});
		}
	};

	const payFreight = async () => {
		if (!detail.value?.id || paying.value) return;
		paying.value = true;
		try {
			await payDeliveryFreight({
				id: detail.value.id,
				redirectUrl: `/my/order/deliveryDetail?id=${deliveryId.value}`,
				onSuccess: loadDetail
			});
		} catch (error) {
			if (error?.message !== '已取消支付') {
				uni.showToast({
					title: error?.msg || error?.message || '支付失败',
					icon: 'none'
				});
			}
		} finally {
			paying.value = false;
		}
	};

	onLoad(option => {
		deliveryId.value = option.id || '';
	});
	onShow(() => {
		resumePayMethodPickerIfPending();
		loadDetail();
	});
</script>

<style lang="scss">
	.detail-page {
		min-height: 100vh;
		padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
	}

	.card-panel {
		margin: 20rpx 30rpx;
		padding: 30rpx;
		background: #202324;
		border-radius: 16rpx;
	}

	.order-state {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.state-info__title {
		font-size: 36rpx;
		color: #fff0cf;
		font-weight: 600;
		margin-bottom: 12rpx;
	}

	.state-info__desc {
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.7);
	}

	.order-state__image {
		width: 120rpx;
		height: 120rpx;
	}

	.address-card__title,
	.goods-card__title {
		font-size: 28rpx;
		color: #fff0cf;
		margin-bottom: 16rpx;
	}

	.address-card__detail {
		font-size: 26rpx;
		line-height: 1.6;
		color: #fff8ea;
	}

	.goods-card__item {
		display: flex;
		gap: 20rpx;
		padding: 20rpx 0;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);
	}

	.goods-card__item:last-child {
		border-bottom: none;
		padding-bottom: 0;
	}

	.goods-card__empty {
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.55);
		padding: 12rpx 0;
	}

	.goods-card__image {
		width: 120rpx;
		height: 120rpx;
		border-radius: 12rpx;
		background: #2d3032;
		flex-shrink: 0;
	}

	.goods-card__content {
		flex: 1;
		min-width: 0;
	}

	.goods-card__name {
		font-size: 28rpx;
		color: #fff8ea;
		margin-bottom: 12rpx;
		line-height: 1.5;
		word-break: break-all;
	}

	.goods-card__meta {
		display: flex;
		justify-content: space-between;
		gap: 16rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.65);
	}

	.order-info__row {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		gap: 20rpx;
		padding: 18rpx 0;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);
		font-size: 26rpx;
	}

	.order-info__row:last-child {
		border-bottom: none;
	}

	.order-info__label {
		color: rgba(255, 248, 234, 0.65);
		flex-shrink: 0;
	}

	.order-info__value {
		color: #fff8ea;
		text-align: right;
	}

	.order-info__value--wrap {
		max-width: 420rpx;
		line-height: 1.6;
		word-break: break-all;
	}

	.order-info__main {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.copy-btn {
		padding: 6rpx 16rpx;
		border: 1rpx solid rgba(255, 213, 138, 0.5);
		border-radius: 999rpx;
		font-size: 22rpx;
		color: #ffd58a;
	}

	.action-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 20rpx 30rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(18, 19, 20, 0.96);
		display: flex;
		gap: 20rpx;
	}

	.action-btn {
		flex: 1;
		height: 88rpx;
		line-height: 88rpx;
		text-align: center;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #ffd58a, #ffb347);
		color: #2b1f08;
		font-size: 30rpx;
		font-weight: 600;
	}

	.action-btn--ghost {
		background: rgba(255, 240, 207, 0.12);
		color: #fff0cf;
		border: 1rpx solid rgba(255, 213, 138, 0.45);
	}
</style>

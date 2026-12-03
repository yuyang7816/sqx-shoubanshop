<template>
	<view v-if="logistics" class="logistics-page">
		<view class="status-card card-panel">
			<view class="status-card__title">{{ logistics.statusText || '运输中' }}</view>
			<view class="status-card__desc">{{ statusDesc }}</view>
		</view>

		<view v-if="summaryInfo" class="goods-card card-panel">
			<view class="goods-card__main">
				<image
					class="goods-card__image"
					:src="summaryInfo.image || '/static/image/index/default.png'"
					mode="aspectFill"
				></image>
				<view class="goods-card__content">
					<view class="goods-card__title">{{ summaryInfo.title || '订单商品' }}</view>
					<view class="goods-card__meta">{{ summaryInfo.meta }}</view>
					<view class="goods-card__no">{{ summaryInfo.referenceLabel }}：{{ summaryInfo.referenceNo || '-' }}</view>
				</view>
			</view>
		</view>

		<view class="express-card card-panel">
			<view class="express-row">
				<view class="express-row__label">物流公司</view>
				<view class="express-row__value">{{ logistics.expressCompany || '-' }}</view>
			</view>
			<view class="express-row">
				<view class="express-row__label">物流单号</view>
				<view class="express-row__main">
					<text class="express-row__value">{{ logistics.expressNo || '-' }}</text>
					<view v-if="logistics.expressNo" class="copy-btn" @click="copyExpressNo">复制</view>
				</view>
			</view>
		</view>

		<view class="track-card card-panel">
			<view class="track-card__head">
				<view class="track-card__title">物流轨迹</view>
				<view v-if="logistics.thirdPartyQuery" class="track-card__tag">实时同步</view>
			</view>
			<view v-if="logistics.queryTip" class="track-tip">{{ logistics.queryTip }}</view>
			<view v-if="tracks.length" class="track-list">
				<view
					v-for="(item, index) in tracks"
					:key="`${item.time}-${index}`"
					class="track-item"
					:class="{ 'track-item--active': index === 0 }"
				>
					<view class="track-item__dot"></view>
					<view class="track-item__content">
						<view class="track-item__text">{{ item.content }}</view>
						<view class="track-item__time">{{ item.time }}</view>
					</view>
				</view>
			</view>
			<view v-else class="track-empty">暂无物流轨迹，请稍后再查</view>
		</view>
	</view>
	<view v-else-if="!loading" class="track-empty page-empty">暂无物流信息</view>
</template>

<script setup>
	import { ref, computed } from 'vue';
	import { onLoad } from '@dcloudio/uni-app';
	import {
		fetchDeliveryLogistics,
		fetchOrderLogistics,
		fetchOrderInfo,
		fetchDeliveryInfo
	} from '@/common/mallApi.js';

	const orderId = ref('');
	const logisticsType = ref('order');
	const logistics = ref(null);
	const contextInfo = ref(null);
	const loading = ref(false);

	const tracks = computed(() => logistics.value?.tracks || []);

	const statusDesc = computed(() => {
		if (logistics.value?.signed) {
			return '包裹已签收';
		}
		if (logistics.value?.thirdPartyQuery) {
			return '物流信息已同步，请留意派送通知';
		}
		return '包裹运输中，可复制运单号查询最新进度';
	});

	const summaryInfo = computed(() => {
		const info = contextInfo.value;
		if (!info) {
			return null;
		}
		if (logisticsType.value === 'delivery') {
			return {
				image: info.coverImageUrl || info.items?.[0]?.imageUrl,
				title: info.itemNamesText || info.items?.[0]?.itemName || '赏袋发货',
				meta: `共 ${info.itemCount || 0} 件`,
				referenceLabel: '申请单号',
				referenceNo: info.applyNo
			};
		}
		return {
			image: info.goodsImage,
			title: info.goodsName || '商城订单',
			meta: `共 ${info.quantity || 0} 件`,
			referenceLabel: '订单编号',
			referenceNo: info.orderNo
		};
	});

	onLoad(option => {
		orderId.value = option.id || '';
		logisticsType.value = option.type === 'delivery' ? 'delivery' : 'order';
		loadPageData();
	});

	const loadPageData = async () => {
		if (!orderId.value) return;
		loading.value = true;
		try {
			const [logisticsData, detailData] = await Promise.all([
				logisticsType.value === 'delivery'
					? fetchDeliveryLogistics(orderId.value)
					: fetchOrderLogistics(orderId.value),
				logisticsType.value === 'delivery'
					? fetchDeliveryInfo(orderId.value)
					: fetchOrderInfo(orderId.value)
			]);
			logistics.value = logisticsData;
			contextInfo.value = detailData;
		} catch (error) {
			logistics.value = null;
			contextInfo.value = null;
			uni.showToast({ title: error.message || '查询物流失败', icon: 'none' });
		} finally {
			loading.value = false;
		}
	};

	const copyExpressNo = () => {
		if (!logistics.value?.expressNo) return;
		uni.setClipboardData({
			data: String(logistics.value.expressNo),
			success: () => uni.showToast({ title: '复制成功', icon: 'success' })
		});
	};
</script>

<style lang="scss">
	page { background: #1A1A1A; }
	.logistics-page { padding: 20rpx 30rpx 36rpx; }
	.card-panel {
		margin-bottom: 20rpx;
		background: #202324;
		border-radius: 20rpx;
		padding: 24rpx;
		color: #fff8ea;
	}
	.status-card__title { font-size: 36rpx; font-weight: 700; color: #FFF0CF; }
	.status-card__desc { margin-top: 12rpx; font-size: 28rpx; color: rgba(255,248,234,.82); }
	.goods-card__main { display: flex; gap: 20rpx; }
	.goods-card__image {
		width: 142rpx;
		height: 142rpx;
		border-radius: 12rpx;
		background: rgba(255,255,255,.06);
		flex-shrink: 0;
	}
	.goods-card__content { flex: 1; min-width: 0; }
	.goods-card__title {
		font-size: 30rpx;
		font-weight: 700;
		color: #FFF0CF;
		line-height: 1.45;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}
	.goods-card__meta {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: rgba(255,248,234,.72);
	}
	.goods-card__no {
		margin-top: 10rpx;
		font-size: 24rpx;
		color: rgba(255,248,234,.62);
		word-break: break-all;
	}
	.track-card__head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}
	.track-card__title { font-size: 32rpx; font-weight: 700; color: #FFF0CF; }
	.track-card__tag {
		padding: 4rpx 14rpx;
		border-radius: 999rpx;
		background: rgba(255,240,207,.14);
		font-size: 22rpx;
		color: #FFF0CF;
	}
	.track-tip {
		margin-bottom: 16rpx;
		padding: 16rpx 18rpx;
		border-radius: 12rpx;
		background: rgba(255,248,234,.08);
		font-size: 24rpx;
		line-height: 1.6;
		color: rgba(255,248,234,.72);
	}
	.express-row {
		display: flex; justify-content: space-between; align-items: flex-start;
		gap: 24rpx; margin-top: 20rpx;
	}
	.express-row:first-child { margin-top: 0; }
	.express-row__label { flex-shrink: 0; font-size: 28rpx; color: rgba(255,248,234,.74); }
	.express-row__main {
		flex: 1; min-width: 0; display: flex; align-items: center;
		justify-content: flex-end; gap: 16rpx;
	}
	.express-row__value {
		font-size: 28rpx; color: #FFF8EA; text-align: right; word-break: break-all;
	}
	.copy-btn {
		padding: 6rpx 16rpx; border-radius: 999rpx;
		background: rgba(255,248,234,.2); font-size: 22rpx;
		color: rgba(255,248,234,.82); flex-shrink: 0;
	}
	.track-list { position: relative; padding-left: 8rpx; }
	.track-item { display: flex; gap: 20rpx; position: relative; padding-bottom: 28rpx; }
	.track-item:not(:last-child)::before {
		content: ''; position: absolute; left: 11rpx; top: 24rpx; bottom: 0;
		width: 2rpx; background: rgba(255,248,234,.16);
	}
	.track-item__dot {
		width: 24rpx; height: 24rpx; border-radius: 50%;
		background: rgba(255,248,234,.28); margin-top: 6rpx; flex-shrink: 0;
	}
	.track-item--active .track-item__dot {
		background: #FFF0CF; box-shadow: 0 0 0 8rpx rgba(255,240,207,.12);
	}
	.track-item__text { font-size: 28rpx; line-height: 1.5; color: #FFF8EA; }
	.track-item--active .track-item__text { color: #FFF0CF; font-weight: 600; }
	.track-item__time { margin-top: 8rpx; font-size: 24rpx; color: rgba(255,248,234,.62); }
	.track-empty, .page-empty {
		padding: 80rpx 30rpx; text-align: center; font-size: 28rpx;
		color: rgba(255,248,234,.62);
	}
</style>

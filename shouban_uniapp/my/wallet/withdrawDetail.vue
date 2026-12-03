<template>
	<view class="withdraw-detail-page">
		<view class="list-box">
			<view class="record-card" v-for="item in list" :key="item.id">
				<view class="record-card__main">
					<view class="record-card__title">提现到{{ item.accountLabel }}</view>
					<view class="record-card__desc">申请金额 ¥{{ item.amount }}</view>
					<view class="record-card__desc" v-if="Number(item.serviceFee) > 0">手续费 ¥{{ item.serviceFee }}，实际到账 ¥{{ item.actualAmount }}</view>
					<view class="record-card__desc record-card__desc--reason" v-if="item.reason">拒绝原因：{{ item.reason }}</view>
					<view class="record-card__time">{{ item.createTime }}</view>
				</view>
				<view class="record-card__side">
					<view class="record-card__amount">-¥{{ item.amount }}</view>
					<view class="record-card__status" :class="`record-card__status--${item.status}`">{{ item.statusLabel }}</view>
				</view>
			</view>
			<empty v-if="!list.length && !loading"></empty>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		fetchWithdrawRecords
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';

	const list = ref([]);
	const loading = ref(false);
	const page = ref(1);
	const total = ref(0);

	const refreshData = async () => {
		loading.value = true;
		page.value = 1;
		try {
			const data = await fetchWithdrawRecords({
				page: 1,
				limit: 20
			});
			total.value = data.total || 0;
			list.value = data.records || [];
		} catch (e) {
			list.value = [];
			total.value = 0;
		} finally {
			loading.value = false;
		}
	};

	const loadMore = async () => {
		if (loading.value || list.value.length >= total.value) {
			return;
		}
		loading.value = true;
		const nextPage = page.value + 1;
		try {
			const data = await fetchWithdrawRecords({
				page: nextPage,
				limit: 20
			});
			const records = data.records || [];
			if (!records.length) {
				return;
			}
			page.value = nextPage;
			list.value = [...list.value, ...records];
		} catch (e) {
			// ignore load-more errors
		} finally {
			loading.value = false;
		}
	};

	onShow(() => {
		refreshData();
	});

	onPullDownRefresh(async () => {
		await refreshData();
		uni.stopPullDownRefresh();
	});

	onReachBottom(() => {
		loadMore();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.withdraw-detail-page {
		padding-bottom: 40rpx;
	}

	.list-box {
		margin: 24rpx 30rpx 0;
	}

	.record-card {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		padding: 24rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.08);
	}

	.record-card + .record-card {
		margin-top: 16rpx;
	}

	.record-card__main {
		min-width: 0;
		flex: 1;
	}

	.record-card__title {
		font-size: 28rpx;
		color: #FFFFE8;
	}

	.record-card__desc,
	.record-card__time {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 244, 227, 0.65);
	}

	.record-card__desc--reason {
		color: #FF9F8A;
	}

	.record-card__side {
		flex-shrink: 0;
		margin-left: 20rpx;
		text-align: right;
	}

	.record-card__amount {
		font-size: 32rpx;
		font-weight: bold;
		color: rgba(255, 244, 227, 0.75);
	}

	.record-card__status {
		margin-top: 10rpx;
		font-size: 22rpx;
	}

	.record-card__status--1 {
		color: #FFE8C7;
	}

	.record-card__status--2 {
		color: #7BE0A8;
	}

	.record-card__status--3 {
		color: #FF9F8A;
	}

	.empty {
		padding: 80rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.55);
	}
</style>

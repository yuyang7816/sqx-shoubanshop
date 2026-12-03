<template>
	<view class="fund-page">
		<view class="list-box">
			<view class="ledger-card" v-for="item in list" :key="item.key">
				<view class="ledger-card__main">
					<view class="ledger-card__title">{{ item.title }}</view>
					<view class="ledger-card__desc" v-if="item.desc">{{ item.desc }}</view>
					<view class="ledger-card__time">{{ item.createTime }}</view>
				</view>
				<view class="ledger-card__amount" :class="item.type === 'income' ? 'ledger-card__amount--income' : 'ledger-card__amount--expense'">
					{{ item.type === 'income' ? '+' : '-' }}{{ item.amount }}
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
		fetchBillList,
		fetchWalletTransactions
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';

	const list = ref([]);
	const loading = ref(false);
	const page = ref(1);
	const total = ref(0);
	const billList = ref([]);
	const walletRecords = ref([]);

	const parseTime = value => {
		if (!value) {
			return 0;
		}
		return new Date(String(value).replace(/-/g, '/')).getTime() || 0;
	};

	const mapBillItems = bills => (bills || []).map(item => ({
		key: `bill-${item.id}`,
		title: item.title,
		desc: item.orderNo ? `订单号：${item.orderNo}` : '',
		createTime: item.createTime,
		sortTime: parseTime(item.createTime),
		type: 'expense',
		amount: Number(item.amount || 0).toFixed(2)
	}));

	const mapWalletItems = records => (records || []).map(item => ({
		key: `wallet-${item.id}`,
		title: item.title,
		desc: item.desc || '',
		createTime: item.createTime,
		sortTime: parseTime(item.createTime),
		type: item.direction === 1 ? 'income' : 'expense',
		amount: Number(item.amount || 0).toFixed(2)
	}));

	const rebuildList = () => {
		list.value = [...mapBillItems(billList.value), ...mapWalletItems(walletRecords.value)]
			.sort((a, b) => b.sortTime - a.sortTime);
	};

	const refreshData = async () => {
		loading.value = true;
		page.value = 1;
		try {
			const [bills, walletPage] = await Promise.all([
				fetchBillList().catch(() => []),
				fetchWalletTransactions({
					page: 1,
					limit: 20
				}).catch(() => ({
					records: [],
					total: 0
				}))
			]);
			billList.value = bills;
			walletRecords.value = walletPage.records || [];
			total.value = walletPage.total || 0;
			rebuildList();
		} catch (e) {
			billList.value = [];
			walletRecords.value = [];
			list.value = [];
			total.value = 0;
		} finally {
			loading.value = false;
		}
	};

	const loadMore = async () => {
		if (loading.value || walletRecords.value.length >= total.value) {
			return;
		}
		loading.value = true;
		const nextPage = page.value + 1;
		try {
			const walletPage = await fetchWalletTransactions({
				page: nextPage,
				limit: 20
			});
			const records = walletPage.records || [];
			if (!records.length) {
				return;
			}
			page.value = nextPage;
			walletRecords.value = [...walletRecords.value, ...records];
			rebuildList();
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

	.fund-page {
		padding-bottom: 40rpx;
	}

	.list-box {
		margin: 24rpx 30rpx 0;
	}

	.ledger-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.08);
	}

	.ledger-card + .ledger-card {
		margin-top: 16rpx;
	}

	.ledger-card__title {
		font-size: 28rpx;
		color: #FFFFE8;
	}

	.ledger-card__desc,
	.ledger-card__time {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 244, 227, 0.65);
	}

	.ledger-card__amount {
		font-size: 32rpx;
		font-weight: bold;
		flex-shrink: 0;
		margin-left: 20rpx;
	}

	.ledger-card__amount--income {
		color: #FFE8C7;
	}

	.ledger-card__amount--expense {
		color: rgba(255, 244, 227, 0.75);
	}

	.empty {
		padding: 80rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.55);
	}
</style>

<template>
	<view class="ledger-page">
		<view class="tab-bar">
			<view class="tab-bar__item" :class="tabIndex === 0 ? 'tab-bar__item--active' : ''" @click="switchTab(0)">
				全部
			</view>
			<view class="tab-bar__item" :class="tabIndex === 1 ? 'tab-bar__item--active' : ''" @click="switchTab(1)">
				收入
			</view>
			<view class="tab-bar__item" :class="tabIndex === 2 ? 'tab-bar__item--active' : ''" @click="switchTab(2)">
				支出
			</view>
		</view>

		<view class="list-box">
			<view class="ledger-card" v-for="item in currentList" :key="item.id">
				<view class="ledger-card__main">
					<view class="ledger-card__title">{{ item.title }}</view>
					<view class="ledger-card__time">{{ item.createTime }}</view>
				</view>
				<view class="ledger-card__amount" :class="item.type === 'income' ? 'ledger-card__amount--income' : 'ledger-card__amount--expense'">
					{{ item.type === 'income' ? '+' : '-' }}{{ item.amount }}
				</view>
			</view>
			<empty v-if="!loading && !currentList.length"></empty>
			<view class="loading-tip" v-if="loading">加载中...</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue';
	import {
		onLoad,
		onShow,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		fetchPlusCoinLedger
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';

	const tabLabels = ['', '收入', '支出'];
	const tabIndex = ref(0);
	const allList = ref([]);
	const loading = ref(false);
	const pageNum = ref(1);
	const hasMore = ref(true);
	const pageSize = 20;

	const currentList = computed(() => {
		if (tabIndex.value === 0) return allList.value;
		const type = tabIndex.value === 1 ? 'income' : 'expense';
		return allList.value.filter(item => item.type === type);
	});

	const loadLedger = async (reset = false) => {
		if (loading.value) return;
		if (reset) {
			pageNum.value = 1;
			hasMore.value = true;
			allList.value = [];
		}
		if (!hasMore.value) return;
		loading.value = true;
		try {
			const page = await fetchPlusCoinLedger({
				page: pageNum.value,
				limit: pageSize
			});
			const records = (page?.records || []).map(item => ({
				id: item.id,
				title: item.remark || 'PLUS币变动',
				createTime: item.createTime,
				type: item.direction === 1 ? 'income' : 'expense',
				amount: item.amount
			}));
			allList.value = reset ? records : allList.value.concat(records);
			hasMore.value = records.length >= pageSize;
			if (hasMore.value) {
				pageNum.value += 1;
			}
		} catch (e) {
			if (reset) {
				allList.value = [];
			}
		} finally {
			loading.value = false;
		}
	};

	const switchTab = index => {
		tabIndex.value = index;
	};

	onLoad(options => {
		if (options.tab === 'income') tabIndex.value = 1;
		if (options.tab === 'expense') tabIndex.value = 2;
	});

	onShow(() => {
		loadLedger(true);
	});

	onReachBottom(() => {
		loadLedger(false);
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.ledger-page {
		padding-bottom: 40rpx;
	}

	.tab-bar,
	.list-box {
		margin: 24rpx 30rpx 0;
	}

	.tab-bar {
		display: flex;
		padding: 8rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.tab-bar__item {
		flex: 1;
		height: 72rpx;
		line-height: 72rpx;
		text-align: center;
		font-size: 26rpx;
		color: rgba(255, 244, 227, 0.7);
		border-radius: 12rpx;
	}

	.tab-bar__item--active {
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-weight: bold;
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

	.loading-tip {
		padding: 80rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.55);
	}
</style>

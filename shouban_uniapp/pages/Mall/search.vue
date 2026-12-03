<template>
	<view class="search-page">
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="#1A1A1A" leftIconColor="#FFFFFF" titleColor="#FFFFFF" :autoBack="true" title="搜索">
			<template #center>
				<view class="search-bar">
					<up-search v-model="keyword" placeholder="搜索商品名称" searchIconSize="36" :showAction="true"
						actionText="搜索" bgColor="#333332" height="66rpx" :focus="inputFocus" @search="doSearch"
						@custom="doSearch" @clear="onClear"></up-search>
				</view>
			</template>
		</up-navbar>
		<!-- #endif -->

		<view v-if="!searched" class="history-panel">
			<view v-if="historyList.length" class="history-head">
				<view class="history-title">搜索历史</view>
				<view class="history-clear" @click="clearHistory">清空</view>
			</view>
			<view v-if="historyList.length" class="history-tags">
				<view class="history-tag" v-for="(item, index) in historyList" :key="index"
					@click="searchByKeyword(item)">
					{{ item }}
				</view>
			</view>
			<up-empty v-else mode="search" text="输入关键词搜索商品" iconColor="#666" color="#A5A5A5"></up-empty>
		</view>

		<view v-else class="result-panel">
			<view class="result-head">
				<text class="result-keyword">搜索「{{ keyword.trim() }}」</text>
				<text class="result-count">共 {{ total }} 件</text>
			</view>
			<view v-if="list.length" class="result-list">
				<view class="listbox">
					<view v-for="(item, index) in list" :key="item.id || index" @click="goDetail(item)">
						<figureItem :userData="item" />
					</view>
					<view style="width: 215rpx;height: 0;"></view>
				</view>
				<view class="loadmore-wrap">
					<up-loadmore :status="status" color="#FFFFE8" />
				</view>
			</view>
			<image v-else-if="status !== 'loading'" class="result-empty-icon" src="/static/image/asd.png" mode="widthFix"></image>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		nextTick
	} from 'vue';
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import figureItem from '@/components/figure/index';
	import {
		searchGoodsPage,
		setSelectedProduct
	} from '@/common/mallApi.js';

	const SEARCH_HISTORY_KEY = 'mall_search_history';
	const MAX_HISTORY = 10;
	const PAGE_SIZE = 20;

	const keyword = ref('');
	const inputFocus = ref(true);
	const searched = ref(false);
	const status = ref('loadmore');
	const page = ref(1);
	const total = ref(0);
	const list = reactive([]);
	const historyList = reactive([]);

	const loadHistory = () => {
		const stored = uni.getStorageSync(SEARCH_HISTORY_KEY);
		historyList.splice(0, historyList.length, ...(Array.isArray(stored) ? stored : []));
	};

	const saveHistory = kw => {
		const trimmed = (kw || '').trim();
		if (!trimmed) {
			return;
		}
		const next = [trimmed, ...historyList.filter(item => item !== trimmed)].slice(0, MAX_HISTORY);
		historyList.splice(0, historyList.length, ...next);
		uni.setStorageSync(SEARCH_HISTORY_KEY, next);
	};

	const clearHistory = () => {
		historyList.splice(0, historyList.length);
		uni.removeStorageSync(SEARCH_HISTORY_KEY);
	};

	const loadGoods = async (reset = false) => {
		const kw = (keyword.value || '').trim();
		if (!kw) {
			searched.value = false;
			list.splice(0, list.length);
			total.value = 0;
			status.value = 'loadmore';
			return;
		}
		if (reset) {
			page.value = 1;
		}
		if (status.value === 'loading') {
			return;
		}
		status.value = 'loading';
		try {
			const result = await searchGoodsPage({
				page: page.value,
				limit: PAGE_SIZE,
				keyword: kw
			});
			const records = result.records || [];
			total.value = Number(result.total || 0);
			if (reset) {
				list.splice(0, list.length, ...records);
			} else {
				list.push(...records);
			}
			status.value = records.length < PAGE_SIZE ? 'nomore' : 'loadmore';
		} catch (error) {
			status.value = 'loadmore';
			if (reset) {
				list.splice(0, list.length);
				total.value = 0;
			}
			uni.showToast({
				title: error.message || '搜索失败',
				icon: 'none'
			});
		}
	};

	const doSearch = () => {
		const kw = (keyword.value || '').trim();
		if (!kw) {
			uni.showToast({
				title: '请输入搜索关键词',
				icon: 'none'
			});
			return;
		}
		saveHistory(kw);
		searched.value = true;
		loadGoods(true);
	};

	const searchByKeyword = kw => {
		keyword.value = kw;
		doSearch();
	};

	const onClear = () => {
		keyword.value = '';
		searched.value = false;
		list.splice(0, list.length);
		total.value = 0;
		status.value = 'loadmore';
		nextTick(() => {
			inputFocus.value = true;
		});
	};

	const goDetail = item => {
		setSelectedProduct(item);
		uni.navigateTo({
			url: `/pages/index/detail?id=${item.id}`
		});
	};

	onLoad(options => {
		loadHistory();
		if (options?.keyword) {
			keyword.value = decodeURIComponent(options.keyword);
			doSearch();
		}
	});

	onPullDownRefresh(async () => {
		if (searched.value) {
			await loadGoods(true);
		}
		uni.stopPullDownRefresh();
	});

	onReachBottom(() => {
		if (!searched.value || status.value === 'nomore' || status.value === 'loading') {
			return;
		}
		page.value += 1;
		loadGoods(false);
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.search-page {
		min-height: 100vh;
		background: #1A1A1A;
	}

	.search-bar {
		flex: 1;
		padding: 0 30rpx;
	}

	.result-empty-icon {
		display: block;
		width: 600rpx;
		margin: 80rpx auto 0;
	}

	.history-panel {
		padding: 30rpx;
	}

	.history-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 24rpx;
	}

	.history-title {
		font-size: 28rpx;
		color: #FFFFE8;
	}

	.history-clear {
		font-size: 24rpx;
		color: #A5A5A5;
	}

	.history-tags {
		display: flex;
		flex-wrap: wrap;
	}

	.history-tag {
		padding: 10rpx 24rpx;
		margin: 0 20rpx 20rpx 0;
		background: #333332;
		border-radius: 30rpx;
		font-size: 26rpx;
		color: #FFFFE8;
	}

	.result-panel {
		padding-top: 10rpx;
	}

	.result-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 0 30rpx 20rpx;
		padding-bottom: 16rpx;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);
	}

	.result-keyword {
		font-size: 28rpx;
		color: #FFFFE8;
	}

	.result-count {
		font-size: 24rpx;
		color: #A5A5A5;
	}

	.listbox {
		margin: 0 30rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}

	.loadmore-wrap {
		width: 100%;
		padding: 20rpx 0 40rpx;
	}
</style>

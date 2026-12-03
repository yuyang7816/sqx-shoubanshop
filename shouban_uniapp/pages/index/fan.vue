<template>
	<view class="fan-page">
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="transparent" title="一番赏" titleColor="#FFFFFF" leftIcon=""></up-navbar>
		<!-- #endif -->
		<view class="fan-header">
			<view class="fan-header__title">一番赏专区</view>
			<view class="fan-header__desc">精选套系 · 逐箱开赏</view>
		</view>

		<view class="listbox">
			<view class="listbox__item" v-for="(item, index) in list" :key="item.id || index" @click="goDetail(item)">
				<figureItem :userData="item" :imageHeight="238" :titleWeight="400" :priceWeight="400" />
			</view>
		</view>

		<view class="loadmore-wrap" v-if="list.length">
			<view v-if="status === 'loading'" class="loadmore-text">加载中...</view>
			<view v-else-if="status === 'nomore'" class="loadmore-text">没有更多了</view>
		</view>
		<empty v-if="!list.length && status !== 'loading'"></empty>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive
	} from 'vue';
	import {
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import figureItem from '@/components/figure/index';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchFanPackPage
	} from '@/common/mallApi.js';

	const status = ref('loadmore');
	const list = reactive([]);
	const page = ref(1);
	const hasMore = ref(true);

	const loadList = async (reset = false) => {
		if (reset) {
			page.value = 1;
			hasMore.value = true;
		}
		if (!hasMore.value) {
			status.value = 'nomore';
			return;
		}
		status.value = 'loading';
		try {
			const data = await fetchFanPackPage({
				page: page.value,
				limit: 12
			});
			const records = data.records || [];
			if (reset) {
				list.splice(0, list.length, ...records);
			} else {
				const exists = new Set(list.map(item => item.id));
				list.push(...records.filter(item => !exists.has(item.id)));
			}
			hasMore.value = records.length >= 12;
			status.value = hasMore.value ? 'loadmore' : 'nomore';
		} catch (e) {
			if (reset) {
				list.splice(0, list.length);
			}
			status.value = 'nomore';
			uni.showToast({
				title: e?.message || '加载失败',
				icon: 'none'
			});
		}
	};

	onShow(() => {
		loadList(true);
	});

	const goDetail = item => {
		uni.navigateTo({
			url: `/my/gift/FanPrize?id=${item.id}`
		});
	};

	onPullDownRefresh(async () => {
		await loadList(true);
		uni.stopPullDownRefresh();
	});

	onReachBottom(() => {
		if (!hasMore.value) {
			return;
		}
		page.value += 1;
		loadList(false);
	});
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.fan-page {
		min-height: 100vh;
		background: #1A1A1A;
		padding-bottom: 30rpx;
	}

	.fan-header {
		padding: 24rpx 30rpx 8rpx;

		&__title {
			font-size: 36rpx;
			line-height: 1.2;
			font-weight: 600;
			color: #FFF8EA;
		}

		&__desc {
			margin-top: 10rpx;
			font-size: 24rpx;
			line-height: 1.3;
			color: rgba(255, 248, 234, 0.62);
		}
	}

	.listbox {
		padding: 18rpx 30rpx 0;
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 12rpx;
		box-sizing: border-box;

		&__item {
			min-width: 0;
		}
	}

	.loadmore-wrap {
		padding: 26rpx 0 36rpx;
	}

	.loadmore-text {
		text-align: center;
		font-size: 22rpx;
		line-height: 1.2;
		color: rgba(255, 248, 237, 0.78);
	}
</style>

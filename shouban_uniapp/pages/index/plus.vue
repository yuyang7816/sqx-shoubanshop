	<template>
		<view class="plus-page">
			<!-- #ifndef H5 -->
			<up-navbar :placeholder="true" bgColor="transparent" title="PLUS赏" titleColor="#FFFFFF" leftIcon=""></up-navbar>
			<!-- #endif -->
			<view class="topbg">
				<image class="topbg__image" src="/static/image/plusbg.png" mode="widthFix"></image>
			</view>

		<view class="listbox">
			<view class="plus-card" v-for="(item,index) in list" :key="item.id || index" @click="goDetail(item)">
				<image class="plus-card__image" :src="item.imageUrl || '/static/logo.png'" mode="aspectFill"></image>
				<view class="plus-card__body">
					<view class="plus-card__title">{{ item.name }}</view>
					<view class="plus-card__price">￥{{ formatPrice(item.price ?? item.priceSingle) }}/抽</view>
				</view>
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
	import {
		fetchPlusPackPage
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';

	const status = ref('loadmore');
	const list = reactive([]);
	const page = ref(1);
	const hasMore = ref(true);

	const formatPrice = value => Number(value || 0).toFixed(2);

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
			const data = await fetchPlusPackPage({
				page: page.value,
				limit: 10
			});
			const records = data.records || [];
			if (reset) {
				list.splice(0, list.length, ...records);
			} else {
				list.push(...records);
			}
			hasMore.value = records.length >= 10;
			status.value = hasMore.value ? 'loadmore' : 'nomore';
		} catch (e) {
			if (reset) {
				list.splice(0, list.length);
			}
			status.value = 'nomore';
		}
	};

	onShow(() => {
		loadList(true);
	});

	const goDetail = item => {
		uni.navigateTo({
			url: `/my/gift/plusDetail?id=${item.id}`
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

	.plus-page {
		background: #1A1A1A;
	}

	.topbg {
		width: 100%;

		&__image {
			width: 100%;
			display: block;
		}
	}

	.listbox {
		padding: 18rpx 16rpx 0;
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 18rpx 12rpx;
		box-sizing: border-box;
	}

	.plus-card {
		background: #050505;
		border: 2rpx solid rgba(255, 250, 240, 0.92);
		border-radius: 10rpx;
		overflow: hidden;
		box-sizing: border-box;
		box-shadow: 0 6rpx 18rpx rgba(0, 0, 0, 0.18);

		&__image {
			width: 100%;
			height: 326rpx;
			display: block;
		}

		&__body {
			padding: 16rpx 14rpx 18rpx;
		}

		&__title {
			font-size: 22rpx;
			line-height: 1.35;
			font-weight: 400;
			color: #FFF8ED;
			display: -webkit-box;
			-webkit-line-clamp: 1;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}

		&__price {
			margin-top: 14rpx;
			font-size: 22rpx;
			line-height: 1.2;
			font-weight: 400;
			color: rgba(255, 248, 237, 0.92);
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

<template>
	<view class="shopping-page">
		<view class="shopping-title">番赏专区</view>
		<view class="shopping-desc">这里是分包中的番赏占位页，可直接跳转到前台可交互的番赏详情。</view>
		<view class="shopping-card" @click="goPage('/my/gift/FanPrize')">打开番赏详情演示</view>
		<view class="shopping-card" @click="goPage('/pages/index/welfare')">返回福利模块</view>
	</view>
</template>

<script setup>
	import {
		smartNavigate
	} from '@/common/navigate.js';

	const goPage = url => {
		smartNavigate(url);
	};
</script>

<style lang="scss">
	.shopping-page {
		padding: 32rpx;
	}

	.shopping-title {
		font-size: 38rpx;
		font-weight: bold;
		color: #fff;
	}

	.shopping-desc {
		font-size: 26rpx;
		color: #d7d7d7;
		margin: 20rpx 0 40rpx;
		line-height: 1.7;
	}

	.shopping-card {
		padding: 28rpx 32rpx;
		margin-bottom: 24rpx;
		border-radius: 20rpx;
		background: #242727;
		color: #fff6e8;
	}
</style>

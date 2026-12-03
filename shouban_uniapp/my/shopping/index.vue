<template>
	<view class="shopping-page">
		<view class="shopping-title">商城分包演示页</view>
		<view class="shopping-desc">这里用于串联分包页面，当前使用 mock 数据展示商城、番赏和 PLUS 入口。</view>
		<view class="shopping-card" @click="goPage('/pages/Mall/index')">进入商城首页</view>
		<view class="shopping-card" @click="goPage('/my/shopping/fanshang')">查看番赏专区</view>
		<view class="shopping-card" @click="goPage('/my/shopping/plus')">查看 PLUS 专区</view>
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

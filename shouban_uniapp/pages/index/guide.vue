<template>
	<view class="guide-page">
		<view v-if="loading" class="guide-state">加载中...</view>
		<template v-else>
			<view v-if="guideData.content" class="guide-content rich-content" v-html="guideData.content"></view>
			<view v-else class="guide-state">暂无攻略内容</view>
		</template>
	</view>
</template>

<script setup>
	import {
		reactive,
		ref
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	import {
		loadNewbieGuideConfig
	} from '@/common/newbieGuide.js';

	const loading = ref(true);
	const guideData = reactive({
		content: ''
	});

	const loadGuide = async () => {
		loading.value = true;
		try {
			const payload = await loadNewbieGuideConfig();
			guideData.content = payload.content;
		} catch (error) {
			guideData.content = '';
			uni.showToast({
				title: error?.message || '攻略加载失败',
				icon: 'none'
			});
		} finally {
			loading.value = false;
		}
	};

	onLoad(loadGuide);
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.guide-page {
		padding: 24rpx 24rpx 40rpx;
	}

	.guide-state {
		padding: 80rpx 0;
		text-align: center;
		font-size: 28rpx;
		color: rgba(255, 248, 234, 0.55);
	}

	.guide-intro {
		padding: 34rpx 30rpx;
		border-radius: 20rpx;
		background: linear-gradient(180deg, rgba(52, 48, 40, 0.98) 0%, rgba(31, 31, 31, 0.98) 100%);
		border: 1px solid rgba(255, 248, 234, 0.12);
		box-shadow: 0 16rpx 44rpx rgba(0, 0, 0, 0.24);
	}

	.guide-intro__tag {
		display: inline-block;
		padding: 6rpx 16rpx;
		border-radius: 8rpx;
		background: rgba(255, 232, 199, 0.18);
		font-size: 22rpx;
		color: #FFE8C7;
	}

	.guide-intro__title {
		margin-top: 16rpx;
		font-size: 40rpx;
		font-weight: bold;
		color: #FFFFE8;
	}

	.guide-intro__desc {
		margin-top: 12rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: rgba(255, 247, 227, 0.88);
	}

	.guide-content {
		margin-top: 24rpx;
		padding: 28rpx 30rpx;
		border-radius: 20rpx;
		background: linear-gradient(180deg, rgba(36, 36, 36, 0.98) 0%, rgba(28, 28, 28, 0.98) 100%);
		border: 1px solid rgba(255, 248, 234, 0.08);
	}

	.rich-content {
		font-size: 28rpx;
		color: rgba(255, 244, 227, 0.9);
		line-height: 1.8;
		word-break: break-word;
	}

	:deep(.rich-content h3),
	:deep(.guide-content h3) {
		margin: 24rpx 0 12rpx;
		font-size: 30rpx;
		font-weight: 600;
		color: #FFF6E6;
	}

	:deep(.rich-content h3:first-child),
	:deep(.guide-content h3:first-child) {
		margin-top: 0;
	}

	:deep(.rich-content p),
	:deep(.guide-content p) {
		margin: 0 0 16rpx;
		font-size: 26rpx;
		color: rgba(255, 244, 227, 0.82);
	}

	:deep(.rich-content strong),
	:deep(.guide-content strong) {
		color: #FFE8C7;
		font-weight: 600;
	}
</style>

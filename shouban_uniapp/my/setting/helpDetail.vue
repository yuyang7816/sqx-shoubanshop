<template>
	<view>

		<view class="helpTitle">{{ resultData.title }}</view>
		<view class="helpCon" v-html="content "></view>

	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		fetchHelpArticleInfo
	} from '@/common/mallApi.js';

	const helpWordId = ref('');
	const resultData = ref()
	const content = ref('')

	// 获取详情
	const getContent = async () => {
		try {
			const data = await fetchHelpArticleInfo(helpWordId.value);
			resultData.value = data;
			content.value = (data.content || '').replace(new RegExp('img', 'g'),
				'img style="width:100%;height:auto;"');
		} catch (error) {
			uni.showToast({
				title: error?.message || '文章加载失败',
				icon: 'none'
			});
		}
	}

	onLoad(options => {
		helpWordId.value = options.helpWordId
		uni.setNavigationBarTitle({
			title: options.title
		});
		getContent()
	});
	onShow(() => {

	});
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});
</script>

<style>
	page {
		background: #171717;
	}

	.helpTitle {
		font-size: 40rpx;
		font-weight: bold;
		margin: 50rpx 30rpx 30rpx;

	}

	.helpCon {
		font-size: 30rpx;
		margin: 30rpx 30rpx 50rpx;

		line-height: 2em;
	}
</style>
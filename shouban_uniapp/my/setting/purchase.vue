<template>
	<view class="content-page">
		<view v-if="loading" class="state-tip">加载中...</view>
		<view v-else-if="!content" class="state-tip">暂无内容</view>
		<view v-else class="rich-content" v-html="content"></view>
	</view>
</template>

<script setup>
import {
	ref
} from 'vue';
import {
	onLoad
} from '@dcloudio/uni-app';
import {
	loadSettingContent,
	SETTING_CONFIG_KEYS
} from '@/common/settingContent.js';

const loading = ref(true);
const content = ref('');

const loadContent = async () => {
	loading.value = true;
	try {
		content.value = await loadSettingContent(SETTING_CONFIG_KEYS.purchase);
	} catch (error) {
		uni.showToast({
			title: error?.message || '内容加载失败',
			icon: 'none'
		});
	} finally {
		loading.value = false;
	}
};

onLoad(() => {
	loadContent();
});
</script>

<style lang="scss">
page {
	background: #171717;
}

.content-page {
	padding: 32rpx;
}

.state-tip {
	padding: 80rpx 0;
	text-align: center;
	color: #999;
	font-size: 28rpx;
}

.rich-content {
	font-size: 28rpx;
	color: #FFFFFF;
	line-height: 1.8;
}
</style>

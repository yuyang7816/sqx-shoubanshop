<template>
	<view>
		<view class="headTop">
			<view>昵称</view>
			<view>奖品</view>
			<view>中奖时间</view>
		</view>
		<view class="infol">
			<view class="infolist" v-for="item in list" :key="item.id">
				<view>{{ item.nickName }}</view>
				<view>{{ item.prizeName }}</view>
				<view>{{ item.winTime }}</view>
			</view>
		</view>
		<empty v-if="!list.length"></empty>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchWinRecordPage,
		WIN_RECORD_SOURCE
	} from '@/common/mallApi.js';

	const list = ref([]);

	onShow(async () => {
		try {
			const data = await fetchWinRecordPage({
				source: WIN_RECORD_SOURCE.FAN
			});
			list.value = data.records || [];
		} catch (e) {
			list.value = [];
		}
	});
</script>

<style lang="scss" scoped>
	.headTop,
	.infolist {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 20rpx 30rpx;
	}
</style>

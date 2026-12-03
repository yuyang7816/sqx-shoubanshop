<template>
	<view>
		<view class="bill-item" v-for="item in list" :key="item.id">
		<view class="bill-title">{{ item.title }}</view>
		<view class="bill-row">
			<text>订单号：{{ item.orderNo }}</text>
			<text class="bill-amount">¥{{ item.amount }}</text>
		</view>
		<view class="bill-row">
			<text>{{ item.payType }}</text>
			<text>{{ item.createTime }}</text>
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
		fetchBillList
	} from '@/common/mallApi.js';

	const list = ref([]);

	onShow(async () => {
		try {
			list.value = await fetchBillList();
		} catch (e) {
			list.value = [];
		}
	});
</script>

<style lang="scss">
	.bill-item {
		margin: 20rpx 30rpx;
		padding: 30rpx;
		background: #202324;
		border-radius: 16rpx;
	}

	.bill-title {
		font-size: 30rpx;
		color: #fff0cf;
		margin-bottom: 16rpx;
	}

	.bill-row {
		display: flex;
		justify-content: space-between;
		font-size: 24rpx;
		color: #fff8ea;
		margin-top: 8rpx;
	}

	.bill-amount {
		font-size: 32rpx;
		color: #fff0cf;
	}
</style>

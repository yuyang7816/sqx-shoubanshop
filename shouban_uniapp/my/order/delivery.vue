<template>
	<view></view>
</template>

<script setup>
	import { onLoad } from '@dcloudio/uni-app';

	onLoad(option => {
		const tab = option.tab ? `&tab=${option.tab}` : '';
		uni.redirectTo({
			url: `/my/order/records?type=delivery${tab}`
		});
	});
</script>

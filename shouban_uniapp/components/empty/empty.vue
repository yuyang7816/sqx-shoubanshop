<template>
	<view class="app-empty">
		<image class="app-empty__icon" :src="displayIcon" mode="widthFix" />
	</view>
</template>

<script setup>
	import { computed } from 'vue';

	const props = defineProps({
		image: {
			type: String,
			default: ''
		}
	});

	const displayIcon = computed(() => props.image || '/static/image/asd.png');
</script>

<style lang="scss" scoped>
	.app-empty {
		padding: 40rpx 0;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.app-empty__icon {
		width: 600rpx;
		display: block;
	}
</style>

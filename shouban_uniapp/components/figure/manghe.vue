<template>
	<view>
		<view class="boxInfo">
			<image :src="userData.imageUrl?userData.imageUrl:'/static/logo.png'" mode="aspectFill"></image>
			<view class="boxInfo_Cot">
				<view class="boxInfo_CotTitle ">{{userData.name}}</view>
				<view class="boxInfo_CotPrice"><text>￥</text>{{ drawPrice }}/抽</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue';

	const props = defineProps({
		// 基本Object类型
		userData: {
			type: Object,
			required: true,
			// 默认值工厂函数，返回新对象避免引用问题
			default: () => ({
				name: 'UA 精灵宝可梦 超梦 正版授权雕像',
				imageUrl: '',
				price: 25,
			})
		},
	});

	const drawPrice = computed(() => {
		const price = props.userData?.price ?? props.userData?.priceSingle;
		return Number(price || 0).toFixed(2);
	});
</script>

<style lang="scss" scoped>
	.boxInfo {
		width: 100%;
		background: #000000;
		border-radius: 12rpx;
		border: 2rpx solid #FFFAF0;
		overflow: hidden;
		box-sizing: border-box;
		min-height: 362rpx;

		image {
			width: 100%;
			height: 286rpx;
			border-radius: 8rpx 8rpx 0 0;
		}

		.boxInfo_Cot {
			padding: 10rpx 12rpx 14rpx;

			.boxInfo_CotTitle {
				font-weight: 600;
				font-size: 24rpx;
				line-height: 1.4;
				color: #FFFCF0;
				display: -webkit-box;
				-webkit-line-clamp: 1;
				-webkit-box-orient: vertical;
				overflow: hidden;
			}

			.boxInfo_CotPrice {
				font-weight: 700;
				font-size: 26rpx;
				color: #FFFCF0;
				line-height: 1.2;
				margin-top: 6rpx;

				text {
					font-size: 22rpx;
				}
			}
		}
	}
</style>

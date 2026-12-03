<template>
	<view>
		<view class="boxInfo">
			<image :src="userData.imageUrl?userData.imageUrl:'/static/logo.png'" mode="aspectFill" :style="imageStyle"></image>
			<view class="boxInfo_Cot">
				<view class="boxInfo_CotTitle " :style="titleStyle">{{userData.name}}</view>
				<view class="boxInfo_CotPrice" :style="priceStyle"><text>￥</text>{{ formatPrice(userData.price) }}</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	// 定义props - 使用TypeScript写法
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
		imageHeight: {
			type: [Number, String],
			default: 238
		},
		titleWeight: {
			type: [Number, String],
			default: 600
		},
		priceWeight: {
			type: [Number, String],
			default: 700
		}
	})

	const formatPrice = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const imageStyle = {
		height: `${props.imageHeight}rpx`
	};

	const titleStyle = {
		fontWeight: String(props.titleWeight)
	};

	const priceStyle = {
		fontWeight: String(props.priceWeight)
	};
</script>

<style lang="scss" scoped>
	.boxInfo {
		width: 100%;
		background: #000000;
		border-radius: 12rpx;
		border: 2rpx solid #FFFAF0;
		overflow: hidden;
		box-sizing: border-box;
		min-height: 314rpx;

		image {
			width: 100%;
			border-radius: 8rpx 8rpx 0 0;
		}

		.boxInfo_Cot {
			padding: 10rpx 12rpx 14rpx;

			.boxInfo_CotTitle {
				font-size: 24rpx;
				line-height: 1.4;
				color: #FFFCF0;
				display: -webkit-box;
				-webkit-line-clamp: 1;
				-webkit-box-orient: vertical;
				overflow: hidden;
			}

			.boxInfo_CotPrice {
				margin-top: 6rpx;
				font-size: 26rpx;
				color: #FFFCF0;
				line-height: 1.2;

				text {
					font-size: 22rpx;
				}
			}
		}
	}
</style>

<template>
	<view class="margin-bottom-sm">
		<view class="boxInfo">
			<image
				:src="userData.imageUrl || userData.prizeImage || '/static/logo.png'"
				mode="aspectFill"></image>
			<view class="shoukong" v-if="soldOut">
				<text>售罄</text>
			</view>
			<view class="glcj" v-if="badgeText">{{ badgeText }}</view>
			<view class="dup-count" v-if="duplicateCount > 1">x{{ duplicateCount }}</view>
		</view>
		<view class="boxInfo_Cot">
			<view class="boxInfo_CotTitle" :class="{ 'boxInfo_CotTitle--center': centerTitle }">{{ displayName }}</view>
			<view class="boxInfo_CotPrice" v-if="subText">
				<text>{{ subLabel }}</text>{{ subText }}
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue';

	const props = defineProps({
		userData: {
			type: Object,
			required: true,
			default: () => ({})
		},
		index: {
			type: Number,
			default: 0
		},
		centerTitle: {
			type: Boolean,
			default: false
		}
	});

	/** 一番赏按 remainQty 判断售罄；PLUS 赏按 stock 判断 */
	const soldOut = computed(() => {
		if (props.userData.soldOut) {
			return true;
		}
		const remain = props.userData.remainQty;
		if (remain != null && remain <= 0) {
			return true;
		}
		const stock = props.userData.stock;
		return stock != null && stock <= 0;
	});

	const badgeText = computed(() => {
		if (props.userData.isGift === 1) {
			return '赠品';
		}
		if (props.userData.remainQty != null && props.userData.totalQty != null) {
			return `剩${props.userData.remainQty}/${props.userData.totalQty}`;
		}
		if (props.userData.stock != null) {
			return `剩${props.userData.stock}`;
		}
		if (props.userData.probability != null) {
			const val = Number(props.userData.probability);
			const pct = val <= 1 ? val * 100 : val;
			return `概率${pct.toFixed(2)}%`;
		}
		return '';
	});

	const displayName = computed(() => props.userData.name || props.userData.prizeName || '赏品');

	const subLabel = computed(() => (props.userData.referencePrice != null ? '参考价:' : ''));

	const subText = computed(() => {
		if (props.userData.referencePrice != null) {
			return props.userData.referencePrice;
		}
		return '';
	});

	const duplicateCount = computed(() => Number(props.userData.duplicateCount || 0));
</script>

<style lang="scss">
	.boxInfo {
		width: 160rpx;
		height: 160rpx;
		background: linear-gradient(-20deg, #000000 0%, #313231 100%);
		border-radius: 4rpx;
		border: 1px solid #3C3D3D;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;

		image {
			width: 150rpx;
			height: 150rpx;
			background: #191919;
			border-radius: 4rpx;
			border: 1px solid #92867B;
		}

		.glcj {
			position: absolute;
			bottom: 10rpx;
			right: 10rpx;
			font-weight: 400;
			font-size: 18rpx;
			color: #FFF6EE;
		}

		.dup-count {
			position: absolute;
			top: 8rpx;
			right: 8rpx;
			min-width: 36rpx;
			height: 28rpx;
			padding: 0 8rpx;
			border-radius: 14rpx;
			background: rgba(255, 213, 153, 0.92);
			font-weight: 700;
			font-size: 18rpx;
			line-height: 28rpx;
			color: #5b3f19;
			text-align: center;
		}

		.shoukong {
			width: 140rpx;
			height: 140rpx;
			background: rgba(0, 0, 0, 0.4);
			position: absolute;
			top: 10rpx;
			right: 10rpx;
			display: flex;
			align-items: center;
			justify-content: center;

			text {
				width: 93rpx;
				height: 29rpx;
				background: linear-gradient(90deg, #191919 1%, #F8DFBB 54%, #191919 100%);
				font-weight: 500;
				font-size: 22rpx;
				color: #453C35;
				text-align: center;
			}
		}
	}

	.boxInfo_Cot {
		.boxInfo_CotTitle {
			width: 160rpx;
			font-weight: 400;
			font-size: 26rpx;
			color: #FFFCF0;
			display: -webkit-box;
			-webkit-line-clamp: 1;
			-webkit-box-orient: vertical;
			overflow: hidden;

			&--center {
				display: block;
				text-align: center;
				font-weight: normal;
			}
		}

		.boxInfo_CotPrice {
			font-weight: 400;
			font-size: 24rpx;
			color: #FFFCF0;
			margin-top: 10rpx;

			text {
				font-size: 24rpx;
			}
		}
	}
</style>

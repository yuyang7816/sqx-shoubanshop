<template>
	<view class="tech-frame" :class="rootClass" :style="rootStyle">
		<view class="tech-frame__head">
			<view class="tech-frame__head-bar">
				<view class="tech-frame__head-notch tech-frame__head-notch--left"></view>
				<view class="tech-frame__head-notch tech-frame__head-notch--right"></view>
			</view>
			<view class="tech-frame__head-line"></view>
		</view>
		<view class="tech-frame__body">
			<view class="tech-frame__rail tech-frame__rail--left"></view>
			<view class="tech-frame__content">
				<slot />
			</view>
			<view class="tech-frame__rail tech-frame__rail--right"></view>
		</view>
		<view class="tech-frame__foot">
			<view class="tech-frame__foot-line"></view>
			<view class="tech-frame__foot-notch"></view>
		</view>
	</view>
</template>

<script setup>
const props = defineProps({
	rootClass: {
		type: String,
		default: ''
	},
	paddingBottom: {
		type: String,
		default: '100rpx'
	}
});

const rootStyle = {
	paddingBottom: props.paddingBottom
};
</script>

<style lang="scss" scoped>
$frame-bg: #191816;
$frame-line: #d9cbb3;
$frame-line-dim: #8f8270;
$frame-gold: #e8dcc8;

.tech-frame {
	position: relative;
	margin: 30rpx 20rpx 0 10rpx;
	box-sizing: border-box;
}

.tech-frame__head {
	position: relative;
	height: 132rpx;
	padding: 0 18rpx;
}

.tech-frame__head-bar {
	position: relative;
	height: 28rpx;
	background: linear-gradient(180deg, $frame-gold 0%, $frame-line 100%);
	clip-path: polygon(0 0, calc(100% - 36rpx) 0, 100% 100%, 0 100%);
}

.tech-frame__head-notch {
	position: absolute;
	top: 0;
	width: 18rpx;
	height: 10rpx;
	background: $frame-bg;

	&--left {
		left: 0;
		clip-path: polygon(0 0, 100% 0, 0 100%);
	}

	&--right {
		right: 36rpx;
		width: 72rpx;
		height: 28rpx;
		background: repeating-linear-gradient(
			-58deg,
			$frame-bg 0,
			$frame-bg 8rpx,
			transparent 8rpx,
			transparent 16rpx
		);
	}
}

.tech-frame__head-line {
	position: absolute;
	left: 18rpx;
	right: 18rpx;
	bottom: 18rpx;
	height: 2rpx;
	background: linear-gradient(90deg, $frame-line 0%, rgba($frame-line, 0.35) 50%, $frame-line 100%);
}

.tech-frame__body {
	position: relative;
	display: flex;
	min-height: 120rpx;
	background: $frame-bg;
}

.tech-frame__rail {
	width: 18rpx;
	flex-shrink: 0;
	position: relative;

	&::before {
		content: '';
		position: absolute;
		top: 0;
		bottom: 0;
		width: 2rpx;
		background: linear-gradient(180deg, rgba($frame-line, 0.85), rgba($frame-line, 0.45), rgba($frame-line, 0.85));
	}

	&--left::before {
		right: 4rpx;
	}

	&--right::before {
		left: 4rpx;
	}
}

.tech-frame__content {
	flex: 1;
	min-width: 0;
	position: relative;
	z-index: 1;
}

.tech-frame__foot {
	position: relative;
	height: 56rpx;
	padding: 0 18rpx;
	background: $frame-bg;
}

.tech-frame__foot-line {
	position: absolute;
	left: 18rpx;
	right: 18rpx;
	top: 18rpx;
	height: 2rpx;
	background: linear-gradient(90deg, $frame-line 0%, rgba($frame-line, 0.35) 50%, $frame-line 100%);
}

.tech-frame__foot-notch {
	position: absolute;
	left: 50%;
	top: 10rpx;
	width: 120rpx;
	height: 18rpx;
	margin-left: -60rpx;
	border: 2rpx solid $frame-line;
	border-top: none;
	background: $frame-bg;
	clip-path: polygon(0 0, 12rpx 100%, calc(100% - 12rpx) 100%, 100% 0);
}
</style>

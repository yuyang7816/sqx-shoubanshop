<template>
	<up-popup
		:show="show"
		mode="center"
		bgColor="transparent"
		:duration="200"
		:safeAreaInsetBottom="false"
		:overlayOpacity="APP_MODAL_THEME.overlayOpacity"
		:zIndex="10090"
		:closeOnClickOverlay="closeOnClickOverlay"
		@close="emitOverlayClose"
	>
		<view class="theme-modal">
			<view v-if="mode === 'group'" class="theme-modal-card theme-modal-card--group">
				<image class="theme-modal-card__bg" src="/static/image/index/codeback.jpg" mode="aspectFill"></image>
				<view class="theme-modal-close" @click="emitClose(false)">
					<image src="/static/image/close.png" mode="aspectFit"></image>
				</view>
				<view class="theme-modal-head">
					<view class="theme-modal-title theme-modal-title--group">{{ title }}</view>
					<view v-if="subtitle" class="theme-modal-subtitle theme-modal-subtitle--group">{{ subtitle }}</view>
				</view>
				<view class="theme-modal-qr">
					<image class="theme-modal-qr__img" :src="qrcode" mode="aspectFit" show-menu-by-longpress></image>
				</view>
				<view class="theme-modal-list">
					<view v-for="(item, index) in tips" :key="index" class="theme-modal-list__item">{{ item }}</view>
				</view>
			</view>

			<view v-else class="theme-modal-card theme-modal-card--dialog">
				<view v-if="title" class="theme-modal-title">{{ title }}</view>
				<view v-if="subtitle" class="theme-modal-subtitle">{{ subtitle }}</view>
				<scroll-view scroll-y class="theme-modal-body">
					<text v-if="editable && content" class="theme-modal-content theme-modal-content--editable">
						{{ content }}
					</text>
					<textarea
						v-if="editable"
						:value="inputValue"
						class="theme-modal-input"
						:placeholder="placeholderText || '请输入'"
						placeholder-style="color: rgba(255, 248, 234, 0.45)"
						:maxlength="200"
						@input="onInput"
					></textarea>
					<text
						v-else
						class="theme-modal-content"
						:class="{ 'theme-modal-content--left': contentAlign === 'left' }"
					>{{ content }}</text>
				</scroll-view>
				<view class="theme-modal-actions" :class="{ 'theme-modal-actions--single': !showCancel }">
					<up-button
						v-if="showCancel"
						:text="cancelText"
						:customStyle="cancelButtonStyle"
						@click="emitClose(false)"
					></up-button>
					<up-button
						:text="confirmText"
						:customStyle="confirmButtonStyle"
						@click="emitClose(true)"
					></up-button>
				</view>
			</view>

			<view v-if="mode === 'group'" class="theme-modal-tip">{{ tipText }}</view>
		</view>
	</up-popup>
</template>

<script setup>
	import {
		computed
	} from 'vue';
	import {
		APP_MODAL_THEME,
		buildModalButtonStyle
	} from '@/common/appModalTheme.js';

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		mode: {
			type: String,
			default: 'dialog'
		},
		title: {
			type: String,
			default: ''
		},
		subtitle: {
			type: String,
			default: ''
		},
		content: {
			type: String,
			default: ''
		},
		confirmText: {
			type: String,
			default: '确定'
		},
		cancelText: {
			type: String,
			default: '取消'
		},
		showCancel: {
			type: Boolean,
			default: true
		},
		editable: {
			type: Boolean,
			default: false
		},
		placeholderText: {
			type: String,
			default: ''
		},
		inputValue: {
			type: String,
			default: ''
		},
		qrcode: {
			type: String,
			default: ''
		},
		tips: {
			type: Array,
			default: () => []
		},
		tipText: {
			type: String,
			default: '长按图片保存二维码'
		},
		contentAlign: {
			type: String,
			default: 'center'
		},
		closeOnClickOverlay: {
			type: Boolean,
			default: false
		}
	});

	const emit = defineEmits(['close', 'update:inputValue']);

	const cancelButtonStyle = computed(() => buildModalButtonStyle('cancel'));
	const confirmButtonStyle = computed(() => {
		const style = buildModalButtonStyle('confirm');
		if (!props.showCancel) {
			return {
				...style,
				flex: '0 1 auto',
				minWidth: '280rpx'
			};
		}
		return style;
	});

	const emitClose = (confirm, dismissed = false) => {
		emit('close', {
			confirm: !!confirm,
			dismissed: !!dismissed
		});
	};

	const emitOverlayClose = () => {
		emitClose(false, true);
	};

	const onInput = event => {
		emit('update:inputValue', event?.detail?.value || '');
	};
</script>

<style lang="scss" scoped>
	.theme-modal {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.theme-modal-card {
		position: relative;
		overflow: hidden;
		box-sizing: border-box;
	}

	.theme-modal-card--dialog {
		width: 607rpx;
		min-height: 320rpx;
		max-height: 78vh;
		padding: 48rpx 36rpx 36rpx;
		background: #242424;
		border: 1rpx solid rgba(251, 251, 216, 0.12);
		border-radius: 24rpx;
		display: flex;
		flex-direction: column;
	}

	.theme-modal-card--group {
		width: 607rpx;
		height: 809rpx;
	}

	.theme-modal-card__bg {
		position: absolute;
		left: 0;
		top: 0;
		width: 100%;
		height: 100%;
		z-index: 0;
	}

	.theme-modal-close {
		position: absolute;
		right: 18rpx;
		top: 14rpx;
		z-index: 3;
		width: 44rpx;
		height: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;

		image {
			width: 30rpx;
			height: 33rpx;
		}
	}

	.theme-modal-head {
		position: absolute;
		left: 0;
		right: 0;
		top: 68rpx;
		z-index: 2;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.theme-modal-title {
		font-size: 34rpx;
		font-weight: 700;
		line-height: 1.4;
		color: #FBFBD8;
		text-align: center;
	}

	.theme-modal-title--group {
		font-size: 52rpx;
		font-weight: 800;
		font-style: italic;
		line-height: 1.15;
		color: #F5D88A;
		transform: skewX(-10deg);
		text-shadow: 0 3rpx 6rpx rgba(74, 42, 10, 0.45);
	}

	.theme-modal-subtitle {
		margin-top: 12rpx;
		font-size: 26rpx;
		line-height: 1.4;
		color: rgba(255, 248, 234, 0.72);
		text-align: center;
	}

	.theme-modal-subtitle--group {
		margin-top: 4rpx;
		font-size: 44rpx;
		font-weight: 800;
		font-style: italic;
		color: #F5D88A;
		transform: skewX(-10deg);
		text-shadow: 0 3rpx 6rpx rgba(74, 42, 10, 0.45);
	}

	.theme-modal-body {
		flex: 1;
		max-height: 46vh;
		margin-top: 24rpx;
	}

	.theme-modal-content {
		display: block;
		font-size: 28rpx;
		color: rgba(255, 248, 234, 0.82);
		line-height: 44rpx;
		white-space: pre-wrap;
		word-break: break-word;
		text-align: center;
	}

	.theme-modal-content--editable {
		margin-bottom: 20rpx;
		text-align: left;
	}

	.theme-modal-content--left {
		text-align: left;
		word-break: break-all;
		padding: 16rpx 20rpx;
		border-radius: 12rpx;
		background: rgba(255, 255, 255, 0.06);
	}

	.theme-modal-input {
		width: 100%;
		min-height: 180rpx;
		padding: 20rpx;
		box-sizing: border-box;
		border-radius: 16rpx;
		background: rgba(255, 255, 255, 0.08);
		color: #FFF8EA;
		font-size: 28rpx;
		line-height: 40rpx;
	}

	.theme-modal-actions {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		margin-top: 32rpx;
	}

	.theme-modal-actions--single {
		justify-content: center;
	}

	.theme-modal-qr {
		position: absolute;
		left: 116rpx;
		top: 196rpx;
		width: 354rpx;
		height: 354rpx;
		z-index: 2;
		padding: 22rpx;
		box-sizing: border-box;
		background: rgba(255, 255, 255, 0.5);
		border-radius: 28rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.theme-modal-qr__img {
		width: 100%;
		height: 100%;
	}

	.theme-modal-list {
		position: absolute;
		left: 108rpx;
		top: 610rpx;
		width: 390rpx;
		z-index: 2;
	}

	.theme-modal-list__item {
		font-size: 26rpx;
		color: #FFFFFF;
		line-height: 44rpx;
		text-align: left;
	}

	.theme-modal-tip {
		margin-top: 22rpx;
		font-size: 26rpx;
		color: #FFFFFF;
		text-align: center;
	}
</style>

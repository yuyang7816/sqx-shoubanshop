<template>
	<view class="refund-page">
		<view class="card-panel">
			<view class="card-panel__title">申请售后</view>
			<view class="card-panel__desc">仅已发货且未确认收货的订单可申请售后，提交后需商家审核。</view>
		</view>

		<view class="card-panel">
			<view class="form-label">售后原因</view>
			<textarea
				v-model="reason"
				class="form-textarea"
				maxlength="200"
				placeholder="请填写售后原因，如：质量问题/发错货/不想要了"
				placeholder-class="form-placeholder"
			></textarea>
			<view class="form-count">{{ reason.length }}/200</view>
		</view>

		<view class="card-panel">
			<view class="form-label">问题描述（选填）</view>
			<textarea
				v-model="description"
				class="form-textarea form-textarea--small"
				maxlength="500"
				placeholder="可补充说明具体情况"
				placeholder-class="form-placeholder"
			></textarea>
		</view>

		<view class="action-bar">
			<view class="action-btn" :class="{ 'action-btn--disabled': submitting }" @click="submitRefund">
				{{ submitting ? '提交中...' : '提交申请' }}
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue';
	import { onLoad } from '@dcloudio/uni-app';
	import { applyOrderRefund, fetchOrderInfo } from '@/common/mallApi.js';

	const orderId = ref('');
	const reason = ref('');
	const description = ref('');
	const submitting = ref(false);
	const blocked = ref(false);

	onLoad(async option => {
		orderId.value = option.orderId || '';
		if (!orderId.value) {
			return;
		}
		try {
			const order = await fetchOrderInfo(orderId.value);
			if (order.status === 3) {
				blocked.value = true;
				uni.showModal({
					title: '无法申请售后',
					content: '已确认收货的订单不可申请售后',
					showCancel: false,
					success: () => {
						uni.redirectTo({
							url: `/my/order/detail?id=${orderId.value}`
						});
					}
				});
				return;
			}
			if (order.status === 1) {
				blocked.value = true;
				uni.showModal({
					title: '无法申请售后',
					content: '商家尚未发货，请返回订单详情使用「取消订单」，系统将自动退款',
					showCancel: false,
					success: () => {
						uni.redirectTo({
							url: `/my/order/detail?id=${orderId.value}`
						});
					}
				});
				return;
			}
			if (order.status !== 2) {
				blocked.value = true;
				uni.showModal({
					title: '无法申请售后',
					content: '当前订单状态不可申请售后',
					showCancel: false,
					success: () => {
						uni.redirectTo({
							url: `/my/order/detail?id=${orderId.value}`
						});
					}
				});
				return;
			}
			if (order.refundStatus === 2) {
				blocked.value = true;
				uni.showModal({
					title: '无法申请售后',
					content: `该订单售后已被拒绝，无法再次申请。拒绝原因：${order.refundAuditRemark || '商家未填写'}`,
					showCancel: false,
					success: () => {
						uni.redirectTo({
							url: `/my/order/detail?id=${orderId.value}`
						});
					}
				});
			} else if (order.refundStatus === 0 || order.status === 5) {
				blocked.value = true;
				uni.showModal({
					title: '无法申请售后',
					content: '该订单已有进行中的售后申请',
					showCancel: false,
					success: () => {
						uni.redirectTo({
							url: `/my/order/detail?id=${orderId.value}`
						});
					}
				});
			}
		} catch (error) {
			uni.showToast({
				title: error.message || '加载订单失败',
				icon: 'none'
			});
		}
	});

	const submitRefund = async () => {
		if (blocked.value) {
			return;
		}
		if (submitting.value) {
			return;
		}
		if (!orderId.value) {
			uni.showToast({
				title: '订单信息缺失',
				icon: 'none'
			});
			return;
		}
		const reasonText = String(reason.value || '').trim();
		if (!reasonText) {
			uni.showToast({
				title: '请填写售后原因',
				icon: 'none'
			});
			return;
		}
		submitting.value = true;
		try {
			await applyOrderRefund({
				orderId: Number(orderId.value),
				reason: reasonText,
				description: String(description.value || '').trim() || undefined
			});
			uni.showToast({
				title: '售后申请已提交',
				icon: 'success'
			});
			setTimeout(() => {
				uni.redirectTo({
					url: `/my/order/detail?id=${orderId.value}`
				});
			}, 800);
		} catch (error) {
			uni.showToast({
				title: error.message || '申请失败',
				icon: 'none'
			});
		} finally {
			submitting.value = false;
		}
	};
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.refund-page {
		padding: 20rpx 30rpx 36rpx;
	}

	.card-panel {
		margin-bottom: 20rpx;
		background: #202324;
		border-radius: 20rpx;
		padding: 24rpx;
		color: #fff8ea;
		box-sizing: border-box;
	}

	.card-panel__title {
		font-size: 34rpx;
		font-weight: 700;
		color: #FFF0CF;
	}

	.card-panel__desc {
		margin-top: 12rpx;
		font-size: 26rpx;
		line-height: 1.6;
		color: rgba(255, 248, 234, 0.72);
	}

	.form-label {
		font-size: 28rpx;
		color: #FFF0CF;
		margin-bottom: 16rpx;
	}

	.form-textarea {
		width: 100%;
		min-height: 180rpx;
		padding: 20rpx;
		box-sizing: border-box;
		border-radius: 16rpx;
		background: rgba(255, 248, 234, 0.06);
		font-size: 28rpx;
		line-height: 1.6;
		color: #FFF8EA;
	}

	.form-textarea--small {
		min-height: 140rpx;
	}

	.form-placeholder {
		color: rgba(255, 248, 234, 0.38);
	}

	.form-count {
		margin-top: 12rpx;
		text-align: right;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.5);
	}

	.action-bar {
		display: flex;
		justify-content: center;
		margin-top: 40rpx;
	}

	.action-btn {
		width: 100%;
		height: 88rpx;
		background-image: url('/static/image/btnbg.png');
		background-size: 100% 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-weight: bold;
		font-size: 30rpx;
		color: #685845;
	}

	.action-btn--disabled {
		opacity: 0.72;
	}
</style>

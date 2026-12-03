<template>
	<view class="recharge-page">
		<view class="form-card">
			<view class="form-label">充值金额（元）</view>
			<input class="form-input" v-model="amount" type="digit" placeholder="请输入充值金额" />
			<view class="quick-row">
				<view class="quick-item" v-for="item in quickAmounts" :key="item" @click="amount = String(item)">{{ item }}</view>
			</view>
		</view>

		<view class="form-card pay-card">
			<view class="form-label">支付方式</view>
			<view class="pay-list">
				<view
					v-for="item in payMethods"
					:key="item.key"
					class="pay-item"
					:class="{ 'pay-item--active': item.key === selectedPayMethod }"
					@click="selectPayMethod(item)"
				>
					<image class="pay-item__icon" :src="item.image" mode="aspectFit"></image>
					<view class="pay-item__name">{{ item.name }}</view>
					<view class="pay-item__check">
						<view v-if="item.key === selectedPayMethod" class="pay-item__check-dot"></view>
					</view>
				</view>
			</view>
		</view>

		<view class="submit-btn" :class="{ 'submit-btn--disabled': submitting || !selectedPayMethod }" @click="submitRecharge">
			{{ submitting ? '处理中...' : '立即充值' }}
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		createWalletRecharge
	} from '@/common/mallApi.js';
	import {
		PAY_BUSINESS_TYPE,
		getAvailablePayMethods,
		requestOnlinePayment,
		isPayCompleted,
		isPayPending,
		PAY_PENDING_TIP
	} from '@/common/payment.js';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';

	const amount = ref('');
	const submitting = ref(false);
	const payMethods = ref([]);
	const selectedPayMethod = ref('');
	const quickAmounts = [50, 100, 200, 500];

	const loadPayMethods = async () => {
		const methods = await getAvailablePayMethods({
			businessType: PAY_BUSINESS_TYPE.WALLET_RECHARGE
		});
		payMethods.value = methods;
		selectedPayMethod.value = methods[0]?.key || '';
	};

	const selectPayMethod = item => {
		selectedPayMethod.value = item.key;
	};

	onShow(async () => {
		if (!ensureLoggedIn('/my/wallet/recharge')) {
			return;
		}
		await loadPayMethods();
	});

	const submitRecharge = async () => {
		if (submitting.value) {
			return;
		}
		if (!ensureLoggedIn('/my/wallet/recharge')) {
			return;
		}
		const payAmount = Number(amount.value || 0);
		if (!payAmount || payAmount <= 0) {
			uni.showToast({
				title: '请输入有效金额',
				icon: 'none'
			});
			return;
		}
		if (!selectedPayMethod.value) {
			uni.showToast({
				title: '请选择支付方式',
				icon: 'none'
			});
			return;
		}
		submitting.value = true;
		try {
			const order = await createWalletRecharge(payAmount);
			const payResult = await requestOnlinePayment({
				orderNo: order.orderNo,
				businessType: PAY_BUSINESS_TYPE.WALLET_RECHARGE,
				amount: order.payAmount,
				payMethod: selectedPayMethod.value,
				redirectUrl: '/my/wallet/index',
				simulateOnSuccess: false
			});
			if (isPayPending(payResult)) {
				uni.showToast({
					title: PAY_PENDING_TIP,
					icon: 'none'
				});
				return;
			}
			if (isPayCompleted(payResult)) {
				uni.showToast({
					title: '支付成功，余额到账可能有延迟',
					icon: 'success'
				});
				setTimeout(() => {
					uni.navigateBack();
				}, 800);
			}
		} catch (e) {
			uni.showToast({
				title: e?.message || '充值失败',
				icon: 'none'
			});
		} finally {
			submitting.value = false;
		}
	};
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.recharge-page {
		padding: 30rpx;
	}

	.form-card {
		padding: 30rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.form-label {
		font-size: 28rpx;
		color: #FFF5E4;
		font-weight: bold;
	}

	.form-input {
		margin-top: 20rpx;
		height: 88rpx;
		padding: 0 24rpx;
		border-radius: 12rpx;
		background: #1A1A1A;
		color: #FFFFE8;
		font-size: 32rpx;
	}

	.quick-row {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-top: 24rpx;
	}

	.quick-item {
		min-width: 120rpx;
		height: 64rpx;
		line-height: 64rpx;
		text-align: center;
		border-radius: 32rpx;
		background: rgba(255, 248, 234, 0.08);
		color: #FFF5E4;
		font-size: 26rpx;
	}

	.submit-btn {
		margin-top: 40rpx;
		height: 88rpx;
		line-height: 88rpx;
		text-align: center;
		border-radius: 44rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-size: 30rpx;
		font-weight: bold;
	}

	.submit-btn--disabled {
		opacity: 0.6;
	}

	.pay-card {
		margin-top: 24rpx;
	}

	.pay-list {
		margin-top: 20rpx;
	}

	.pay-item {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 24rpx 20rpx;
		margin-bottom: 16rpx;
		border-radius: 12rpx;
		background: #1A1A1A;
		border: 2rpx solid transparent;
	}

	.pay-item:last-child {
		margin-bottom: 0;
	}

	.pay-item--active {
		border-color: rgba(255, 240, 207, 0.55);
		background: rgba(255, 240, 207, 0.08);
	}

	.pay-item__icon {
		width: 56rpx;
		height: 56rpx;
		flex-shrink: 0;
	}

	.pay-item__name {
		flex: 1;
		font-size: 28rpx;
		color: #FFF8EA;
		font-weight: 600;
	}

	.pay-item__check {
		width: 36rpx;
		height: 36rpx;
		border-radius: 50%;
		border: 2rpx solid rgba(255, 240, 207, 0.45);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.pay-item__check-dot {
		width: 20rpx;
		height: 20rpx;
		border-radius: 50%;
		background: #FFF0CF;
	}
</style>

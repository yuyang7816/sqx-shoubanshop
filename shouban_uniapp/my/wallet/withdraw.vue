<template>
	<view class="withdraw-page">
		<view class="form-card">
			<view class="form-label">可提现余额：¥{{ balance }}</view>
			<view class="rule-tip">单次提现 {{ withdrawMin }}~{{ withdrawMax }} 元，手续费 {{ feeRateText }}</view>
			<view class="form-label mt">提现金额（元）</view>
			<input class="form-input" v-model="amount" type="digit" placeholder="请输入提现金额" />
			<view v-if="previewFee" class="fee-tip">预计手续费 ¥{{ previewFee }}，实际到账 ¥{{ previewActual }}</view>
			<view class="form-label mt">提现到</view>
			<view class="account-row">
				<view class="account-item" :class="accountType === 1 ? 'account-item--active' : ''" @click="selectAccountType(1)">支付宝</view>
				<view class="account-item" :class="accountType === 2 ? 'account-item--active' : ''" @click="selectAccountType(2)">微信</view>
			</view>
			<view class="tip" :class="isCurrentBound ? 'tip--bound' : 'tip--unbound'" @click="goBind">{{ bindTip }}</view>
		</view>
		<view class="submit-btn" @click="submitWithdraw">立即提现</view>
		<AppModalHost />
	</view>
</template>

<script setup>
	import {
		computed,
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import {
		showAppModal
	} from '@/common/appModal.js';
	import {
		fetchUserWallet,
		applyWalletWithdraw,
		fetchWithdrawalAccount,
		fetchWithdrawConfig
	} from '@/common/mallApi.js';

	const amount = ref('');
	const balance = ref('0.00');
	const accountType = ref(1);
	const alipayAccount = ref(null);
	const wechatAccount = ref(null);
	const withdrawMin = ref('1');
	const withdrawMax = ref('10000');
	const serviceFeeRate = ref(0.02);
	const submitting = ref(false);

	const feeRateText = computed(() => `${(Number(serviceFeeRate.value || 0) * 100).toFixed(0)}%`);

	const isAccountBound = (account, type) => {
		if (!account?.accountNumber) {
			return false;
		}
		if (type === 1) {
			return !!(account.accountName && account.accountNumber);
		}
		return true;
	};

	const currentAccount = computed(() => (
		accountType.value === 1 ? alipayAccount.value : wechatAccount.value
	));

	const isCurrentBound = computed(() => isAccountBound(currentAccount.value, accountType.value));

	const bindTip = computed(() => {
		if (isCurrentBound.value) {
			return accountType.value === 1 ? '支付宝账户已绑定' : '微信收款码已绑定';
		}
		return accountType.value === 1 ? '未绑定支付宝账户，点击前往绑定' : '未绑定微信收款码，点击前往绑定';
	});

	const promptBind = async (type = accountType.value) => {
		const isAlipay = type === 1;
		const result = await showAppModal({
			title: isAlipay ? '绑定支付宝账户' : '绑定微信收款码',
			content: isAlipay
				? '您还未绑定支付宝账户，绑定后才能提现到支付宝。是否前往绑定？'
				: '您还未绑定微信收款码，绑定后才能提现到微信。是否前往绑定？',
			confirmText: '去绑定',
			cancelText: '暂不绑定',
			showCancel: true
		});
		if (result.confirm) {
			uni.navigateTo({
				url: `/my/wallet/account?type=${type}`
			});
		}
	};

	const refreshAccount = async type => {
		const account = await fetchWithdrawalAccount(type).catch(() => null);
		if (type === 1) {
			alipayAccount.value = account;
		} else {
			wechatAccount.value = account;
		}
		return account;
	};

	const loadAccounts = async () => {
		await Promise.all([
			refreshAccount(1),
			refreshAccount(2)
		]);
	};

	const selectAccountType = async type => {
		accountType.value = type;
		await refreshAccount(type);
	};

	const previewFee = computed(() => {
		const value = Number(amount.value || 0);
		if (!value || value <= 0) {
			return '';
		}
		return (value * Number(serviceFeeRate.value || 0)).toFixed(2);
	});

	const previewActual = computed(() => {
		const value = Number(amount.value || 0);
		if (!value || value <= 0) {
			return '0.00';
		}
		return (value - Number(previewFee.value || 0)).toFixed(2);
	});

	const refreshBalance = async () => {
		try {
			const wallet = await fetchUserWallet();
			balance.value = Number(wallet?.amount || 0).toFixed(2);
		} catch (e) {
			balance.value = '0.00';
		}
	};

	const refreshWithdrawConfig = async () => {
		try {
			const config = await fetchWithdrawConfig();
			withdrawMin.value = Number(config?.minAmount || 1).toString();
			withdrawMax.value = Number(config?.maxAmount || 10000).toString();
			serviceFeeRate.value = Number(config?.serviceFeeRate || 0.02);
		} catch (e) {
			// 使用默认值
		}
	};

	const goBind = async () => {
		if (isCurrentBound.value) {
			uni.navigateTo({
				url: `/my/wallet/account?type=${accountType.value}`
			});
			return;
		}
		await promptBind(accountType.value);
	};

	const submitWithdraw = async () => {
		if (submitting.value) {
			return;
		}
		const withdrawAmount = Number(amount.value || 0);
		if (!amount.value || !withdrawAmount || withdrawAmount <= 0) {
			await showAppModal({
				title: '提示',
				content: '请输入提现金额',
				confirmText: '知道了',
				showCancel: false
			});
			return;
		}
		if (withdrawAmount < Number(withdrawMin.value)) {
			await showAppModal({
				title: '提示',
				content: `最小提现金额为 ${withdrawMin.value} 元`,
				confirmText: '知道了',
				showCancel: false
			});
			return;
		}
		if (withdrawAmount > Number(withdrawMax.value)) {
			await showAppModal({
				title: '提示',
				content: `最大提现金额为 ${withdrawMax.value} 元`,
				confirmText: '知道了',
				showCancel: false
			});
			return;
		}
		if (withdrawAmount > Number(balance.value)) {
			await showAppModal({
				title: '提示',
				content: '提现金额不能超过可提现余额',
				confirmText: '知道了',
				showCancel: false
			});
			return;
		}

		submitting.value = true;
		try {
			const account = await refreshAccount(accountType.value);
			if (!isAccountBound(account, accountType.value)) {
				await promptBind(accountType.value);
				return;
			}
			await applyWalletWithdraw({
				amount: withdrawAmount,
				accountType: accountType.value
			});
			uni.showToast({
				title: '提现申请已提交',
				icon: 'success'
			});
			setTimeout(() => {
				uni.navigateBack();
			}, 800);
		} catch (e) {
			const message = e?.message || '提现失败';
			if (/绑定|账户|收款码/.test(message)) {
				await promptBind(accountType.value);
				return;
			}
			await showAppModal({
				title: '提现失败',
				content: message,
				confirmText: '知道了',
				showCancel: false
			});
		} finally {
			submitting.value = false;
		}
	};

	onShow(async () => {
		refreshBalance();
		refreshWithdrawConfig();
		await loadAccounts();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.withdraw-page {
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
	}

	.rule-tip,
	.fee-tip {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.65);
		line-height: 1.5;
	}

	.form-label.mt {
		margin-top: 24rpx;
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

	.account-row {
		display: flex;
		gap: 20rpx;
		margin-top: 20rpx;
	}

	.account-item {
		flex: 1;
		height: 72rpx;
		line-height: 72rpx;
		text-align: center;
		border-radius: 12rpx;
		background: rgba(255, 248, 234, 0.08);
		color: #FFF5E4;
		font-size: 26rpx;
	}

	.account-item--active {
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-weight: bold;
	}

	.tip {
		margin-top: 24rpx;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.65);
	}

	.tip--bound {
		color: rgba(255, 232, 199, 0.88);
	}

	.tip--unbound {
		color: #ffb4a8;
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
</style>

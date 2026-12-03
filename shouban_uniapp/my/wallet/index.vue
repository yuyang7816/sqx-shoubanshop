<template>
	<view class="wallet-page">
		<view class="balance-card">
			<view class="balance-card__label">账户余额（元）</view>
			<view class="balance-card__value">{{ balance }}</view>
			<view class="balance-card__actions">
				<view class="action-btn" @click="goNav('/my/wallet/recharge')">充值</view>
				<view class="action-btn action-btn--ghost" @click="goNav('/my/wallet/withdraw')">提现</view>
			</view>
		</view>

		<view class="link-row">
			<view class="link-item" v-for="item in menuList" :key="item.key" @click="goNav(item.url)">
				<view class="link-item__left">
					<view class="link-item__icon" :class="`link-item__icon--${item.key}`">
						<u-icon :name="item.icon" size="20" color="#FFF5E4"></u-icon>
					</view>
					<text class="link-item__title">{{ item.title }}</text>
				</view>
				<view class="link-item__right">
					<text v-if="item.status !== undefined" class="link-status">{{ item.status }}</text>
					<u-icon v-else name="arrow-right" size="14" color="rgba(255, 244, 227, 0.45)"></u-icon>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed
	} from 'vue';
	import {
		onShow,
		onPullDownRefresh
	} from '@dcloudio/uni-app';
	import {
		fetchUserWallet,
		fetchWithdrawalAccount
	} from '@/common/mallApi.js';

	const balance = ref('0.00');
	const accountStatus = reactive({
		alipay: false,
		wechat: false
	});

	const menuList = computed(() => [{
		key: 'alipay',
		title: '绑定支付宝账户',
		icon: 'zhifubao-circle-fill',
		url: '/my/wallet/account?type=1',
		status: accountStatus.alipay ? '已绑定' : '未绑定'
	}, {
		key: 'wechat',
		title: '绑定微信收款码',
		icon: 'weixin-fill',
		url: '/my/wallet/account?type=2',
		status: accountStatus.wechat ? '已绑定' : '未绑定'
	}, {
		key: 'fund',
		title: '资金明细',
		icon: 'list',
		url: '/my/wallet/fundDetail'
	}, {
		key: 'bill',
		title: '我的账单',
		icon: 'file-text-fill',
		url: '/my/order/bill'
	}, {
		key: 'withdraw',
		title: '提现明细',
		icon: 'red-packet-fill',
		url: '/my/wallet/withdrawDetail'
	}]);

	const goNav = url => {
		uni.navigateTo({
			url
		});
	};

	const loadAccounts = async () => {
		const [alipay, wechat] = await Promise.all([
			fetchWithdrawalAccount(1).catch(() => null),
			fetchWithdrawalAccount(2).catch(() => null)
		]);
		accountStatus.alipay = !!(alipay?.accountName && alipay?.accountNumber);
		accountStatus.wechat = !!wechat?.accountNumber;
	};

	const refreshData = async () => {
		try {
			const wallet = await fetchUserWallet();
			balance.value = Number(wallet?.amount || 0).toFixed(2);
		} catch (e) {
			balance.value = '0.00';
		}
		await loadAccounts();
	};

	onShow(() => {
		const bindType = uni.getStorageSync('wallet_account_bind_success');
		if (bindType) {
			uni.removeStorageSync('wallet_account_bind_success');
			const label = Number(bindType) === 1 ? '支付宝账户' : '微信收款码';
			uni.showToast({
				title: `${label}绑定成功`,
				icon: 'success'
			});
		}
		refreshData();
	});

	onPullDownRefresh(async () => {
		await refreshData();
		uni.stopPullDownRefresh();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.wallet-page {
		padding-bottom: 40rpx;
	}

	.balance-card,
	.link-row {
		margin: 24rpx 30rpx 0;
	}

	.balance-card {
		padding: 40rpx 30rpx;
		border-radius: 16rpx;
		text-align: center;
		background: linear-gradient(180deg, rgba(79, 72, 54, 0.95) 0%, rgba(36, 36, 36, 0.95) 100%);
		border: 1px solid rgba(255, 248, 234, 0.15);
	}

	.balance-card__label {
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.75);
	}

	.balance-card__value {
		margin-top: 12rpx;
		font-size: 56rpx;
		font-weight: bold;
		color: #FFE8C7;
	}

	.balance-card__actions {
		display: flex;
		justify-content: center;
		gap: 24rpx;
		margin-top: 30rpx;
	}

	.action-btn {
		min-width: 180rpx;
		height: 72rpx;
		line-height: 72rpx;
		border-radius: 36rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-size: 28rpx;
		font-weight: bold;
	}

	.action-btn--ghost {
		background: transparent;
		border: 1px solid rgba(255, 248, 234, 0.35);
		color: #FFF5E4;
	}

	.link-row {
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
		overflow: hidden;
	}

	.link-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 28rpx 24rpx;
		border-bottom: 1px solid rgba(255, 248, 234, 0.08);
	}

	.link-item:last-child {
		border-bottom: none;
	}

	.link-item__left {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.link-item__icon {
		width: 56rpx;
		height: 56rpx;
		border-radius: 14rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		margin-right: 20rpx;
	}

	.link-item__icon--alipay {
		background: rgba(22, 119, 255, 0.18);
	}

	.link-item__icon--wechat {
		background: rgba(7, 193, 96, 0.18);
	}

	.link-item__icon--fund {
		background: rgba(255, 232, 199, 0.15);
	}

	.link-item__icon--bill {
		background: rgba(255, 210, 140, 0.18);
	}

	.link-item__icon--withdraw {
		background: rgba(255, 120, 80, 0.18);
	}

	.link-item__title {
		font-size: 28rpx;
		color: #FFFFE8;
	}

	.link-item__right {
		display: flex;
		align-items: center;
		flex-shrink: 0;
		margin-left: 16rpx;
	}

	.link-status {
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.65);
	}
</style>

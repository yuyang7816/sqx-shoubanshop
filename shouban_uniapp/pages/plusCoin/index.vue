<template>
	<view class="plus-coin-page">
		<view class="balance-card">
			<view class="balance-card__label">当前余额</view>
			<view class="balance-card__value">{{ stats.balance }}<text>个</text></view>
			<view class="balance-card__action" @click="goLedger('all')">
				<text>查看明细</text>
				<up-icon name="arrow-right" color="#1A1A1A" size="14"></up-icon>
			</view>
		</view>

		<view class="coupon-section" v-if="exchangeConfig.coupons.length">
			<view class="section-title">PLUS币兑换优惠券</view>
			<view class="exchange-coupon" v-for="item in exchangeConfig.coupons" :key="item.templateId">
				<view class="exchange-coupon__info">
					<view class="exchange-coupon__name">{{ item.name }}</view>
					<view class="exchange-coupon__desc">满{{ item.threshold }}减{{ item.amount }} · {{ item.coinCost }} PLUS币</view>
					<view class="exchange-coupon__limit" v-if="item.todayRemain != null">今日剩余 {{ item.todayRemain }} 次</view>
				</view>
				<view class="exchange-coupon__btn" :class="item.canExchange ? '' : 'exchange-coupon__btn--disabled'" @click="exchangeCouponItem(item)">
					兑换
				</view>
			</view>
		</view>
		<empty v-else-if="loaded"></empty>
	</view>
</template>

<script setup>
	import {
		reactive,
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		fetchPlusCoinBalance,
		fetchPlusCoinExchangeConfig,
		exchangePlusCoinCoupon
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';

	const stats = reactive({
		balance: 0,
		income: 0,
		expense: 0
	});
	const exchangeConfig = ref({
		coupons: []
	});
	const loaded = ref(false);

	const refreshData = async () => {
		try {
			const balance = await fetchPlusCoinBalance();
			stats.balance = balance.balance;
			stats.income = balance.totalIncome;
			stats.expense = balance.totalExpense;
		} catch (e) {
			stats.balance = 0;
			stats.income = 0;
			stats.expense = 0;
		}
		try {
			const config = await fetchPlusCoinExchangeConfig();
			exchangeConfig.value = config;
		} catch (e) {
			exchangeConfig.value = {
				coupons: []
			};
		} finally {
			loaded.value = true;
		}
	};

	const goLedger = tab => {
		const query = tab === 'all' ? '' : `?tab=${tab}`;
		uni.navigateTo({
			url: `/pages/plusCoin/ledger${query}`
		});
	};

	const exchangeCouponItem = async item => {
		if (!ensureLoggedIn('/pages/plusCoin/index') || !item?.canExchange) {
			return;
		}
		try {
			await exchangePlusCoinCoupon(item.templateId);
			await refreshData();
			uni.showToast({
				title: '优惠券已兑换',
				icon: 'success'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '兑换失败',
				icon: 'none'
			});
		}
	};

	onShow(() => {
		refreshData();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.plus-coin-page {
		padding-bottom: 40rpx;
	}

	.balance-card,
	.coupon-section,
	.coupon-empty {
		margin: 24rpx 30rpx 0;
	}

	.balance-card {
		padding: 40rpx 0;
		border-radius: 16rpx;
		text-align: center;
		background: linear-gradient(180deg, rgba(79, 72, 54, 0.95) 0%, rgba(36, 36, 36, 0.95) 100%);
		border: 1px solid rgba(255, 248, 234, 0.15);

		.balance-card__label {
			font-size: 24rpx;
			color: rgba(255, 244, 227, 0.75);
		}

		.balance-card__value {
			margin-top: 12rpx;
			font-size: 56rpx;
			font-weight: bold;
			color: #FFE8C7;

			text {
				margin-left: 6rpx;
				font-size: 28rpx;
				font-weight: normal;
			}
		}

		.balance-card__action {
			margin: 24rpx auto 0;
			width: 220rpx;
			height: 64rpx;
			border-radius: 999rpx;
			background: #FFE8C7;
			color: #1A1A1A;
			font-size: 24rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			gap: 8rpx;
		}
	}

	.section-title {
		margin-bottom: 16rpx;
		font-size: 28rpx;
		font-weight: bold;
		color: #FFE8C7;
	}

	.exchange-coupon {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.08);
	}

	.exchange-coupon + .exchange-coupon {
		margin-top: 16rpx;
	}

	.exchange-coupon__name {
		font-size: 28rpx;
		color: #fff0cf;
		margin-bottom: 8rpx;
	}

	.exchange-coupon__desc,
	.exchange-coupon__limit {
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.72);
	}

	.exchange-coupon__btn {
		min-width: 120rpx;
		height: 56rpx;
		line-height: 56rpx;
		text-align: center;
		background: linear-gradient(90deg, #fbfbd8, #d4c48a);
		border-radius: 28rpx;
		font-size: 24rpx;
		color: #312203;
	}

	.exchange-coupon__btn--disabled {
		opacity: 0.45;
	}

	.coupon-empty {
		padding: 40rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.55);
	}
</style>

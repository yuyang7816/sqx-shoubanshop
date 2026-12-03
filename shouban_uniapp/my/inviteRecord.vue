<template>
	<view class="record-page">
		<view class="stats-card">
			<view class="stats-card__item">
				<view class="stats-card__value">{{ stats.inviteCount }}</view>
				<view class="stats-card__label">累计邀请</view>
			</view>
			<view class="stats-card__item stats-card__item--link" @click="goPlusHistory">
				<view class="stats-card__value">{{ stats.earnedPlusCoins }}</view>
				<view class="stats-card__label">已获得PLUS币</view>
			</view>
		</view>

		<view class="rule-box">
			<view class="rule-box__item" v-for="(item, index) in rewardRules" :key="index">
				<text class="rule-box__dot"></text>
				<text>{{ item }}</text>
			</view>
		</view>

		<view class="tab-bar">
			<view class="tab-bar__item" :class="tabIndex === 0 ? 'tab-bar__item--active' : ''" @click="switchTab(0)">
				一级好友({{ stats.level1Count }})
			</view>
			<view class="tab-bar__item" :class="tabIndex === 1 ? 'tab-bar__item--active' : ''" @click="switchTab(1)">
				二级好友({{ stats.level2Count }})
			</view>
		</view>

		<view class="list-box">
			<view class="record-card" v-for="item in currentList" :key="item.id">
				<view class="record-card__main">
					<view class="record-card__name">{{ item.nickName }}</view>
					<view class="record-card__meta">{{ item.phone }} · {{ item.registerTime }}</view>
					<view class="record-card__parent" v-if="item.level === 2 && item.parentNickName">
						来自一级好友：{{ item.parentNickName }}
					</view>
				</view>
				<view class="record-card__status">已邀请</view>
			</view>
			<empty v-if="!currentList.length"></empty>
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
		onLoad,
		onShow
	} from '@dcloudio/uni-app';
	import {
		fetchReferralData,
		fetchReferralUserList,
		fetchPlusCoinBalance
	} from '@/common/mallApi.js';
	import {
		loadInviteConfig,
		buildInviteRewardRules
	} from '@/common/inviteConfig.js';
	import empty from '@/components/empty/empty.vue';

	const activity = reactive({
		registerReward: '100',
		firstOrderReward: '50'
	});
	const stats = reactive({
		inviteCount: 0,
		earnedPlusCoins: 0,
		level1Count: 0,
		level2Count: 0
	});
	const tabIndex = ref(0);
	const level1List = ref([]);
	const level2List = ref([]);

	const currentList = computed(() => tabIndex.value === 0 ? level1List.value : level2List.value);
	const rewardRules = computed(() => buildInviteRewardRules(activity));

	const loadPageConfig = async () => {
		try {
			const config = await loadInviteConfig();
			Object.assign(activity, config);
		} catch (e) {
			Object.assign(activity, {
				registerReward: '100',
				firstOrderReward: '50'
			});
		}
	};

	const refreshData = async () => {
		try {
			const [referral, plusCoin, users] = await Promise.all([
				fetchReferralData(),
				fetchPlusCoinBalance(),
				fetchReferralUserList()
			]);
			Object.assign(stats, referral);
			stats.earnedPlusCoins = plusCoin.totalIncome || 0;
			level1List.value = users.filter(item => item.level === 1);
			level2List.value = users.filter(item => item.level === 2);
		} catch (e) {
			level1List.value = [];
			level2List.value = [];
		}
	};

	const switchTab = index => {
		tabIndex.value = index;
	};

	const goPlusHistory = () => {
		const level = tabIndex.value === 1 ? '2' : '1';
		uni.navigateTo({
			url: `/my/invitePlusHistory?level=${level}`
		});
	};

	onLoad(options => {
		if (options.level === '2') {
			tabIndex.value = 1;
		}
	});

	onShow(() => {
		loadPageConfig();
		refreshData();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.record-page {
		padding-bottom: 40rpx;
	}

	.stats-card,
	.rule-box,
	.tab-bar,
	.list-box {
		margin: 24rpx 30rpx 0;
	}

	.stats-card {
		display: flex;
		padding: 24rpx 0;
		border-radius: 16rpx;
		background: #202324;
	}

	.stats-card__item {
		flex: 1;
		text-align: center;
	}

	.stats-card__value {
		font-size: 40rpx;
		color: #fff0cf;
		font-weight: bold;
	}

	.stats-card__label {
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #fff8ea;
	}

	.rule-box {
		padding: 24rpx;
		border-radius: 16rpx;
		background: #202324;
	}

	.rule-box__intro,
	.rule-box__item {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: #fff8ea;
		line-height: 1.6;
	}

	.tab-bar {
		display: flex;
		border-radius: 16rpx;
		overflow: hidden;
		background: #202324;
	}

	.tab-bar__item {
		flex: 1;
		text-align: center;
		padding: 24rpx 0;
		font-size: 26rpx;
		color: #fff8ea;
	}

	.tab-bar__item--active {
		color: #fff0cf;
		background: rgba(255, 240, 207, 0.08);
	}

	.record-card {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 24rpx;
		margin-bottom: 16rpx;
		border-radius: 16rpx;
		background: #202324;
	}

	.record-card__name {
		font-size: 28rpx;
		color: #fff0cf;
	}

	.record-card__meta,
	.record-card__parent {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.72);
	}

	.record-card__status {
		font-size: 24rpx;
		color: #f3b64d;
	}

	.empty {
		padding: 60rpx 0;
		text-align: center;
		color: rgba(255, 248, 234, 0.6);
		font-size: 24rpx;
	}
</style>

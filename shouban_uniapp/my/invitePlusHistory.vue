<template>
	<view class="plus-page">
		<view class="stats-card">
			<view class="stats-card__item">
				<view class="stats-card__value">{{ currentInviteCount }}</view>
				<view class="stats-card__label">{{ tabIndex === 0 ? '一级邀请' : '二级邀请' }}</view>
			</view>
			<view class="stats-card__item">
				<view class="stats-card__value">{{ currentTotalAmount }}</view>
				<view class="stats-card__label">{{ tabIndex === 0 ? '一级PLUS币' : '二级PLUS币' }}</view>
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

		<view class="rule-box">
			<view class="rule-box__item" v-for="(item, index) in rewardRules" :key="index">
				<text class="rule-box__dot"></text>
				<text>{{ item }}</text>
			</view>
		</view>

		<view class="list-title">{{ tabIndex === 0 ? '一级收益明细' : '二级收益明细' }}</view>
		<view class="list-box">
			<view class="history-card" v-for="item in currentList" :key="item.id">
				<view class="history-card__main">
					<view class="history-card__title">{{ item.desc }}</view>
					<view class="history-card__meta">
						<text v-if="item.inviteeName">{{ item.inviteeName }} · </text>
						<text>{{ item.createTime }}</text>
					</view>
				</view>
				<view class="history-card__amount">+{{ item.amount }}</view>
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
		fetchInvitePlusCoinPage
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
		level1Count: 0,
		level2Count: 0
	});
	const tabIndex = ref(0);
	const level1List = ref([]);
	const level2List = ref([]);

	const currentList = computed(() => tabIndex.value === 0 ? level1List.value : level2List.value);
	const currentInviteCount = computed(() => tabIndex.value === 0 ? stats.level1Count : stats.level2Count);
	const currentTotalAmount = computed(() => {
		const total = currentList.value.reduce((sum, item) => sum + Number(item.amount || 0), 0);
		return tabIndex.value === 0 ? total : total.toFixed(2);
	});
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
			const [referral, plusCoinData] = await Promise.all([
				fetchReferralData(),
				fetchInvitePlusCoinPage()
			]);
			stats.level1Count = referral.level1Count || 0;
			stats.level2Count = referral.level2Count || 0;
			const records = plusCoinData.records || [];
			level1List.value = records
				.filter(item => item.level === 1)
				.sort((a, b) => String(b.createTime || '').localeCompare(String(a.createTime || '')));
			level2List.value = records
				.filter(item => item.level === 2)
				.sort((a, b) => String(b.createTime || '').localeCompare(String(a.createTime || '')));
		} catch (e) {
			level1List.value = [];
			level2List.value = [];
		}
	};

	const switchTab = index => {
		tabIndex.value = index;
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

	.plus-page {
		padding-bottom: 40rpx;
	}

	.stats-card,
	.rule-box,
	.tab-bar,
	.list-box {
		margin: 24rpx 30rpx 0;
	}

	.stats-card,
	.tab-bar,
	.rule-box,
	.history-card {
		border-radius: 16rpx;
		background: #202324;
	}

	.stats-card {
		display: flex;
		padding: 24rpx 0;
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

	.tab-bar {
		display: flex;
		overflow: hidden;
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

	.rule-box {
		padding: 24rpx;
	}

	.rule-box__intro,
	.rule-box__item {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: #fff8ea;
		line-height: 1.6;
	}

	.list-title {
		margin: 24rpx 30rpx 0;
		font-size: 28rpx;
		color: #fff0cf;
	}

	.history-card {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 24rpx;
		margin-bottom: 16rpx;
	}

	.history-card__title {
		font-size: 28rpx;
		color: #fff0cf;
	}

	.history-card__meta {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.72);
	}

	.history-card__amount {
		font-size: 30rpx;
		color: #f3b64d;
	}

	.empty {
		padding: 60rpx 0;
		text-align: center;
		color: rgba(255, 248, 234, 0.6);
		font-size: 24rpx;
	}
</style>

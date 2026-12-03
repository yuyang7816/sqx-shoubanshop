<template>
	<view class="my-house-page">
		<up-sticky :customNavHeight="0">
			<view class="tab-wrap">
				<view class="main-tab">
					<view
						v-for="(item, index) in mainTabs"
						:key="index"
						class="main-tab-item"
						:class="{ 'main-tab-item--active': tabIndex === index }"
						@click="switchTab(index)"
					>
						<text>{{ item.name }}</text>
						<view v-if="tabIndex === index" class="main-tab-item__line"></view>
					</view>
				</view>
			</view>
		</up-sticky>

		<view class="house-list">
			<view
				class="itembox"
				v-for="item in houseList"
				:key="item.id"
				@click="goDetail(item.id)"
			>
				<view class="itembox_head">
					<view class="itembox_title">{{ item.name }}</view>
					<view class="itembox_status" :class="item.status === 'ended' ? 'itembox_status--ended' : ''">
						{{ item.status === 'ended' ? '已结束' : '进行中' }}
					</view>
				</view>
				<view class="itembox_tit">{{ item.intro || '暂无简介' }}</view>
				<view class="itembox_meta" v-if="tabIndex === 0">
					<text>房间：{{ formatRoomType(item.roomType, item.hasPassword) }}</text>
					<text>开奖：{{ formatOpenType(item.openType) }}</text>
				</view>
				<view class="itembox_tit itembox_tit--draw" v-if="item.drawTime">
					开奖时间：{{ formatDrawTime(item.drawTime) }}
				</view>
				<scroll-view
					v-if="getDisplayPrizes(item.prizeItems).length"
					class="itemboxImage-scroll margin-tb-sm"
					scroll-x
					:show-scrollbar="false"
				>
					<view class="itemboxImage-track">
						<view
							class="itemboxImage_ite"
							v-for="(prize, prizeIndex) in getDisplayPrizes(item.prizeItems)"
							:key="prizeIndex"
						>
							<image :src="prize.imageUrl || '/static/logo.png'" mode="aspectFill"></image>
							<view class="itemboxImage_count" v-if="prize.count > 1">x{{ prize.count }}</view>
						</view>
					</view>
				</scroll-view>
				<view class="itembox_tit">
					价值：{{ item.value }}
					<text>参与人数：{{ item.users }}</text>
					<text v-if="tabIndex === 0">赏品：{{ item.prizes }}件</text>
				</view>
			</view>
			<empty v-if="!loading && !houseList.length"></empty>
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue';
	import { onLoad, onShow, onPullDownRefresh } from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchMyJoinedHouses,
		fetchMyCreatedHouses
	} from '@/common/mallApi.js';
	import {
		groupIdenticalPrizeItems
	} from '@/common/welfarePrizeDisplay.js';

	const getDisplayPrizes = prizeItems => groupIdenticalPrizeItems(prizeItems || []);

	const formatDrawTime = value => {
		if (!value) {
			return '-';
		}
		return String(value).replace('T', ' ').slice(0, 16);
	};

	const formatRoomType = (roomType, hasPassword) => {
		if (roomType === 2 || hasPassword) {
			return '需密码';
		}
		return '无密码';
	};

	const formatOpenType = openType => (openType === 2 ? '手动开奖' : '定时开奖');

	const tabIndex = ref(0);
	const houseList = ref([]);
	const loading = ref(false);

	const mainTabs = reactive([
		{ name: '我发布的' },
		{ name: '我参加的' }
	]);

	const loadList = async () => {
		loading.value = true;
		try {
			const data = tabIndex.value === 0
				? await fetchMyCreatedHouses()
				: await fetchMyJoinedHouses();
			houseList.value = data.records || [];
		} catch (e) {
			houseList.value = [];
		} finally {
			loading.value = false;
		}
	};

	onLoad(option => {
		const tab = Number(option.tab);
		if (!Number.isNaN(tab) && (tab === 0 || tab === 1)) {
			tabIndex.value = tab;
		}
	});

	onShow(loadList);

	onPullDownRefresh(async () => {
		await loadList();
		uni.stopPullDownRefresh();
	});

	const switchTab = index => {
		if (tabIndex.value === index) {
			return;
		}
		tabIndex.value = index;
		loadList();
	};

	const goDetail = id => {
		if (!id) {
			return;
		}
		uni.navigateTo({
			url: `/my/gift/HouseDetail?id=${id}`
		});
	};
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.tab-wrap {
		background: #1A1A1A;
	}

	.main-tab {
		display: flex;
		align-items: stretch;
		width: 100%;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);
	}

	.main-tab-item {
		flex: 1;
		position: relative;
		height: 88rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		color: rgba(255, 248, 234, 0.72);

		&--active {
			font-size: 32rpx;
			font-weight: bold;
			color: #FFF0CF;
		}

		&__line {
			position: absolute;
			left: 50%;
			bottom: 0;
			width: 72rpx;
			height: 6rpx;
			transform: translateX(-50%);
			border-radius: 999rpx;
			background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%);
		}
	}

	.house-list {
		padding-bottom: 40rpx;
	}

	.itembox {
		margin: 20rpx 30rpx 0;
		background: #202324;
		border-radius: 16rpx;
		padding: 24rpx 30rpx 30rpx;
	}

	.itembox_head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
	}

	.itembox_title {
		flex: 1;
		min-width: 0;
		font-size: 32rpx;
		font-weight: 700;
		color: #FFF6EB;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.itembox_status {
		flex-shrink: 0;
		font-size: 24rpx;
		color: #fff0cf;

		&--ended {
			color: rgba(255, 248, 234, 0.55);
		}
	}

	.itembox_tit {
		font-size: 22rpx;
		color: rgba(255, 246, 235, 0.82);
		margin-top: 8rpx;

		text {
			margin-left: 20rpx;
		}

		&--draw {
			color: #fff0cf;
		}
	}

	.itembox_meta {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 246, 235, 0.72);
	}

	.itemboxImage-scroll {
		width: 100%;
		margin-top: 16rpx;
		white-space: nowrap;
	}

	.itemboxImage-track {
		display: inline-flex;
		align-items: flex-start;
		gap: 12rpx;
	}

	.itemboxImage_ite {
		position: relative;
		width: calc((100vw - 120rpx - 36rpx) / 4);
		flex: 0 0 calc((100vw - 120rpx - 36rpx) / 4);
		height: 110rpx;
		border-radius: 8rpx;
		overflow: hidden;
		background: rgba(255, 255, 255, 0.06);

		image {
			width: 100%;
			height: 100%;
			border-radius: 8rpx;
		}
	}

	.itemboxImage_count {
		position: absolute;
		right: 0;
		bottom: 0;
		min-width: 40rpx;
		height: 32rpx;
		padding: 0 8rpx;
		background: rgba(0, 0, 0, 0.55);
		border-radius: 8rpx 0 8rpx 0;
		font-size: 18rpx;
		color: #fff6eb;
		line-height: 32rpx;
		text-align: center;
	}
</style>

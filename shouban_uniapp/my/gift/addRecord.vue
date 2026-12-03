<template>
	<view>
		<view class="itembox " v-for="item in houseList" :key="item.id" @click="goNav(`/my/gift/HouseDetail?id=${item.id}`)">
			<view class="itembox_title">{{ item.name }}</view>
			<view class="itembox_tit">{{ item.intro }}</view>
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
			<view class="itembox_tit ">价值：{{ item.value }} <text>用户：{{ item.users }}</text></view>
		</view>
		<empty v-if="!houseList.length"></empty>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchMyCreatedHouses
	} from '@/common/mallApi.js';
	import {
		groupIdenticalPrizeItems
	} from '@/common/welfarePrizeDisplay.js';

	const getDisplayPrizes = prizeItems => groupIdenticalPrizeItems(prizeItems || []);

	const houseList = ref([]);

	onShow(async () => {
		try {
			const data = await fetchMyCreatedHouses();
			houseList.value = data.records || [];
		} catch (e) {
			houseList.value = [];
		}
	});

	const goNav = url => {
		uni.navigateTo({
			url
		});
	};
</script>

<style lang="scss">
	.itembox {
		margin: 30rpx 30rpx 20rpx 30rpx;
		background-image: url('/static/image/dianbg.png');
		background-size: 100% 100%;
		padding: 30rpx;
	}

	.itembox_title {
		font-size: 32rpx;
		color: #FFF6EB;
	}

	.itembox_tit {
		font-size: 22rpx;
		color: #FFF6EB;
		margin-top: 5rpx;
	}

	.itemboxImage-scroll {
		width: 100%;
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

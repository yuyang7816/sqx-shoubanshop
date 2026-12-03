<template>
	<view class="page">
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="transparent" leftIconColor="#FFFFFF" :autoBack="true" title=""></up-navbar>
		<!-- #endif -->

		<view class="Topbg">
			<image src="/static/image/swbg.png" mode="aspectFill"></image>
		</view>

		<view class="choujiang" v-if="house">
			<image class="choujiang__bg" src="/static/image/cjbg.png" mode="scaleToFill"></image>
			<view class="choujiang__body">
			<view class="tabHead">
				<view class="tabbox" :class="tabIndex === index ? 'tabboxAct' : ''" v-for="(item, index) in tablist"
					:key="index" @click="clickTab(item, index)">
					<image class="tabbox-bg" :src="tabIndex === index ? '/static/image/btnbg.png' : '/static/image/btnhbg.png'"
						mode="aspectFill"></image>
					<text>{{ item.name }}</text>
				</view>
			</view>

			<view v-if="tabIndex === 0" class="prize-panel">
				<view class="title">{{ currentPrizeName }}</view>

				<view class="swiper-wrapper" v-if="slides.length">
					<swiper :key="swiperKey" class="swiper" :current="swiperCurrent" :circular="swiperCircular"
						:display-multiple-items="swiperDisplayCount" previous-margin="32rpx" next-margin="32rpx"
						@change="onSwiperChange">
						<swiper-item v-for="(item, index) in slides" :key="index" class="swiper-item" @click="selectSlide(index)">
							<view class="slide-content" :class="{ active: currentIndex === index }">
								<image class="slide-frame"
									:src="currentIndex === index ? '/static/image/jink.png' : '/static/image/yink.png'"
									mode="scaleToFill"></image>
								<image :src="item.imageUrl" mode="aspectFill" class="slide-image" />
								<view class="slide-count" v-if="item.count > 1">x{{ item.count }}</view>
							</view>
						</swiper-item>
					</swiper>
				</view>

				<view class="price"><text style="font-size: 28rpx;">¥</text>{{ featuredPrice }}</view>
				<view class="numTit">共{{ house.prizes }}件 <text>价值¥{{ house.value }}</text></view>

				<view class="prize-grid-wrap" v-if="prizeCards.length">
					<image class="prize-grid__bg" src="/static/image/dianbg.png" mode="scaleToFill"></image>
					<scroll-view class="prize-grid" scroll-x>
					<view class="prize-grid__track">
						<view class="itembox" v-for="(item, index) in prizeCards" :key="index">
							<view class="itembox_img">
								<image :src="item.imageUrl" mode="aspectFill"></image>
								<view class="itembox_count">X{{ item.count }}</view>
							</view>
							<view class="itemboxTit">{{ item.name }}</view>
							<view class="itemboxPrice">
								<image class="itemboxPrice__bg" src="/static/image/btnhbg.png" mode="scaleToFill"></image>
								<text>¥{{ item.price }}/个</text>
							</view>
						</view>
					</view>
					</scroll-view>
				</view>

			</view>

			<view v-if="tabIndex === 1" class="panel">
				<view class="participant-item" v-for="item in participants" :key="item.userId">
					<image class="participant-item__avatar" :src="item.avatarUrl" mode="aspectFill"></image>
					<text class="participant-item__name">{{ item.userName }}</text>
				</view>
				<empty v-if="!participants.length"></empty>
			</view>

			<view v-if="tabIndex === 2" class="panel">
				<view class="win-item" v-for="item in winRecords" :key="item.id">
					<image class="win-item__avatar" :src="item.avatarUrl" mode="aspectFill"></image>
					<view class="win-item__content">
						<text class="win-item__name">{{ item.nickName }}</text>
						<text class="win-item__prize">获得 {{ item.prizeName }}</text>
					</view>
				</view>
				<empty v-if="!winRecords.length"></empty>
			</view>

			<view class="hdbottom" v-if="house.status === 'ended' || !isCreator">
				<view v-if="house.status === 'ended'" class="action-btn action-btn--active">
					<image src="/static/image/submit.png"></image>
					<text>活动已结束</text>
				</view>
				<view v-else-if="house.joined" class="action-btn action-btn--disabled">
					<image src="/static/image/btnhbg.png"></image>
					<text>已参与</text>
				</view>
				<view v-else class="action-btn action-btn--active" @click="joinActivity">
					<image src="/static/image/submit.png"></image>
					<text>立即参与</text>
				</view>
			</view>
			</view>
		</view>
		<AppModalHost />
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
		fetchWelfareHouseInfo,
		joinWelfareHouse
	} from '@/common/mallApi.js';
	import {
		resolveUserAvatarUrl
	} from '@/common/userAvatar.js';
	import {
		showAppModal
	} from '@/common/appModal.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import empty from '@/components/empty/empty.vue';
	import {
		groupIdenticalPrizeItems
	} from '@/common/welfarePrizeDisplay.js';

	const house = ref(null);
	const houseId = ref('');
	const currentUserId = ref('');
	const swiperKey = ref(0);
	const tablist = reactive([{
		name: '赏品'
	}, {
		name: '参与人数'
	}, {
		name: '中奖记录'
	}]);
	const tabIndex = ref(0);
	const currentIndex = ref(0);
	const swiperCurrent = ref(0);
	const winRecords = ref([]);
	const participants = ref([]);
	const prizeCards = ref([]);
	const slides = reactive([]);
	const SWIPER_VISIBLE_COUNT = 3;
	const swiperDisplayCount = computed(() => Math.min(SWIPER_VISIBLE_COUNT, Math.max(slides.length, 1)));
	const swiperCircular = computed(() => slides.length > SWIPER_VISIBLE_COUNT);

	const isCreator = computed(() => {
		if (!house.value?.creatorId || !currentUserId.value) {
			return false;
		}
		return String(house.value.creatorId) === String(currentUserId.value);
	});

	const featuredPrice = computed(() => {
		if (!house.value) {
			return '0';
		}
		const total = Number(house.value.value) || 0;
		const count = Number(house.value.prizes) || 0;
		if (!count) {
			return total;
		}
		const avg = total / count;
		return Number.isInteger(avg) ? avg : avg.toFixed(2);
	});

	const currentPrizeName = computed(() => {
		if (!slides.length) {
			return house.value?.name || '';
		}
		return slides[currentIndex.value]?.prizeName || house.value?.name || '';
	});

	const formatItemPrice = totalValue => {
		const total = Number(totalValue) || 0;
		const count = Number(house.value?.prizes) || 1;
		const avg = total / count;
		return Number.isInteger(avg) ? avg : avg.toFixed(2);
	};

	const getSwiperCenterOffset = () => {
		if (slides.length <= SWIPER_VISIBLE_COUNT) {
			return 0;
		}
		return Math.floor(SWIPER_VISIBLE_COUNT / 2);
	};

	const syncSwiperCurrentByIndex = index => {
		if (!slides.length) {
			swiperCurrent.value = 0;
			return;
		}
		const offset = getSwiperCenterOffset();
		swiperCurrent.value = (index - offset + slides.length) % slides.length;
	};

	const resetSwiperHighlight = () => {
		if (!slides.length) {
			currentIndex.value = 0;
			swiperCurrent.value = 0;
			return;
		}
		currentIndex.value = 0;
		swiperCurrent.value = 0;
		swiperKey.value += 1;
	};

	const syncHousePanels = houseData => {
		participants.value = (houseData?.participants || []).map(item => ({
			userId: item.userId,
			userName: item.userName || '玩家',
			avatarUrl: resolveUserAvatarUrl(item.avatar)
		}));
		winRecords.value = (houseData?.prizeItems || [])
			.filter(item => item.winnerUserId)
			.map(item => ({
				id: item.id,
				nickName: item.winnerUserName || '玩家',
				prizeName: item.prizeName || item.name || '',
				avatarUrl: resolveUserAvatarUrl(item.winnerAvatar)
			}));
	};

	const loadHouse = async () => {
		if (!houseId.value) {
			return;
		}
		try {
			house.value = await fetchWelfareHouseInfo(houseId.value);
			syncHousePanels(house.value);
			if (house.value?.prizeItems?.length) {
				const unitPrice = formatItemPrice(house.value.value);
				const groupedPrizes = groupIdenticalPrizeItems(house.value.prizeItems);
				prizeCards.value = groupedPrizes.map(item => ({
					name: item.name,
					price: unitPrice,
					imageUrl: item.imageUrl || '/static/logo.png',
					count: item.count
				}));
				slides.splice(0, slides.length, ...groupedPrizes.map(item => ({
					imageUrl: item.imageUrl || '/static/logo.png',
					prizeName: item.prizeName || item.name || house.value?.name || '',
					count: item.count
				})));
				resetSwiperHighlight();
			} else {
				prizeCards.value = [];
				slides.splice(0, slides.length);
			}
		} catch (e) {
			house.value = null;
		}
	};

	onLoad(option => {
		houseId.value = option.id || '';
		currentUserId.value = uni.getStorageSync('userId') || '';
	});
	onShow(() => {
		loadHouse();
	});

	const clickTab = (_, index) => {
		tabIndex.value = index;
	};
	const onSwiperChange = e => {
		const current = e.detail.current;
		if (!slides.length) {
			currentIndex.value = 0;
			swiperCurrent.value = 0;
			return;
		}
		const offset = getSwiperCenterOffset();
		currentIndex.value = (current + offset) % slides.length;
		swiperCurrent.value = current;
	};
	const selectSlide = index => {
		if (!slides.length || index === currentIndex.value) {
			return;
		}
		currentIndex.value = index;
		if (slides.length <= SWIPER_VISIBLE_COUNT) {
			return;
		}
		syncSwiperCurrentByIndex(index);
	};
	const joinActivity = async () => {
		if (!house.value || house.value.status === 'ended' || house.value.joined || isCreator.value) {
			return;
		}
		let password = '';
		if (house.value.roomType === 2) {
			const result = await showAppModal({
				title: '输入房间密码',
				content: '该赏屋需要密码才能参与',
				editable: true,
				placeholderText: '请输入房间密码',
				confirmText: '确认参与',
				cancelText: '取消',
				showCancel: true
			});
			if (!result?.confirm) {
				return;
			}
			password = String(result.content || '').trim();
			if (!password) {
				uni.showToast({
					title: '请输入房间密码',
					icon: 'none'
				});
				return;
			}
		}
		try {
			await joinWelfareHouse(house.value.id, password || undefined);
			await loadHouse();
			uni.showToast({
				title: '参与成功',
				icon: 'success'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '参与失败',
				icon: 'none'
			});
		}
	};
</script>

<style lang="scss">
	page {
		background-color: #000;
	}
</style>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background: #151515;
	}

	.Topbg {
		width: 100%;
		height: 269rpx;

		image {
			width: 100%;
			height: 100%;
			display: block;
		}
	}

	.hero-copy {
		position: absolute;
		left: 0;
		right: 0;
		bottom: 22rpx;
		padding: 0 32rpx;

		&__text {
			font-size: 24rpx;
			line-height: 1.45;
			color: #fff7ec;
			text-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.45);
			max-width: 88%;
		}
	}

	.choujiang {
		margin: 10rpx 10rpx 0;
		position: relative;
		min-height: 1120rpx;

		&__bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			display: block;
			z-index: 0;
		}

		&__body {
			position: relative;
			z-index: 1;
			min-height: 1120rpx;
			box-sizing: border-box;
			padding: 0 22rpx 32rpx;
			display: flex;
			flex-direction: column;
		}
	}

	.tabHead {
		margin: 0 12rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding-top: 120rpx;

		.tabbox {
			position: relative;
			width: 202rpx;
			height: 86rpx;
			font-weight: 500;
			font-size: 22rpx;
			color: #fffbf5;
			display: flex;
			align-items: center;
			justify-content: center;

			.tabbox-bg {
				position: absolute;
				top: 0;
				left: 0;
				width: 100%;
				height: 100%;
			}

			text {
				position: relative;
				z-index: 1;
			}
		}

		.tabboxAct {
			color: #685845;
			font-weight: 700;
		}
	}

	.prize-panel {
		flex: 1;
		min-height: 0;
		padding: 0 8rpx;
		overflow: hidden;
	}

	.title {
		font-size: 24rpx;
		color: #fff6eb;
		margin-top: 46rpx;
		text-align: center;
		font-weight: 700;
		line-height: 1.4;
	}

	.swiper-wrapper {
		// margin-top: 34rpx;
	}

	.swiper {
		width: 100%;
		height: 300rpx;

		.swiper-item {
			display: flex;
			justify-content: center;
			align-items: center;
			box-sizing: border-box;
			padding: 24rpx 0;
		}

		.slide-content {
			position: relative;
			width: 88%;
			height: 228rpx;
			max-width: 220rpx;
			border-radius: 24rpx;
			overflow: hidden;
			box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.1);
			opacity: 0.82;
			transform: scale(0.82);
			transition: transform 0.28s ease, opacity 0.28s ease;
			display: flex;
			align-items: center;
			justify-content: center;
			will-change: transform;
		}

		.slide-frame {
			position: absolute;
			top: 0;
			left: 0;
			right: 0;
			bottom: 0;
			width: 100%;
			height: 100%;
			z-index: 0;
		}

		.slide-content.active {
			transform: scale(1.1);
			opacity: 1;
			z-index: 10;
			box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.25);
		}

		.slide-image {
			position: relative;
			z-index: 1;
			width: 84%;
			height: 188rpx;
		}

		.slide-count {
			position: absolute;
			right: 12%;
			bottom: 12%;
			z-index: 2;
			min-width: 40rpx;
			height: 32rpx;
			padding: 0 8rpx;
			background: rgba(0, 0, 0, 0.55);
			border-radius: 8rpx;
			font-size: 18rpx;
			color: #fff6eb;
			line-height: 32rpx;
			text-align: center;
		}
	}

	.price {
		margin-top: 30rpx;
		text-align: center;
		font-weight: 700;
		font-size: 44rpx;
		color: #fff6eb;
		line-height: 1;

		text {
			font-size: 34rpx;
			margin-right: 4rpx;
		}
	}

	.numTit {
		margin-top: 12rpx;
		text-align: center;
		font-weight: 500;
		font-size: 22rpx;
		color: rgba(255, 246, 235, 0.88);
		letter-spacing: 1rpx;

		text {
			margin-left: 16rpx;
		}
	}

	.page-dots {
		display: flex;
		align-items: center;
		justify-content: center;
		margin-top: 18rpx;
	}

	.page-dot {
		width: 12rpx;
		height: 12rpx;
		margin: 0 5rpx;
		background: #4a4a4a;
		border-radius: 2rpx;

		&--active {
			background: #fff6eb;
		}
	}

	.prize-grid-wrap {
		position: relative;
		margin-top: 82rpx;
		width: 100%;
		min-height: 280rpx;
		padding-bottom: 12rpx;
		margin-left:10rpx;
	}

	.prize-grid__bg {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		width: 100%;
		height: 100%;
		border-radius: 16rpx;
	}

	.prize-grid {
		position: relative;
		z-index: 1;
		padding: 0 0 18rpx;
		width: 100%;
		box-sizing: border-box;
		white-space: nowrap;

		&__track {
			display: inline-flex;
			align-items: flex-start;
			padding: 30rpx 0 0;
			box-sizing: border-box;
		}
	}

	.prize-grid__track .itembox + .itembox {
		margin-left: 24rpx;
	}

	.itembox {
		width: 207rpx;
		flex: 0 0 207rpx;
		box-sizing: border-box;
		padding: 0 0 12rpx;
		text-align: center;
	}

	.itembox_img {
		width: 186rpx;
		height: 186rpx;
		background: linear-gradient(-20deg, #000 0%, #313231 100%);
		border-radius: 6rpx;
		border: 1px solid #3c3d3d;
		box-shadow: 0 0 0 1px rgba(255, 249, 234, 0.35), 0 0 18rpx rgba(255, 249, 234, 0.45);
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		overflow: hidden;
		margin: 0 auto;
		box-sizing: border-box;

		image {
			width: 100%;
			height: 100%;
			background: #191919;
			border-radius: 6rpx;
		}
	}

	.itembox_count {
		position: absolute;
		left: 0;
		bottom: 0;
		min-width: 46rpx;
		height: 34rpx;
		padding: 0 10rpx;
		background: rgba(0, 0, 0, 0.48);
		border-radius: 0 6rpx 0 6rpx;
		font-size: 18rpx;
		color: #fff6eb;
		line-height: 34rpx;
		text-align: center;
	}

	.itemboxTit {
		margin-top: 14rpx;
		font-size: 24rpx;
		color: #fff6eb;
		font-weight: 500;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.itemboxPrice {
		position: relative;
		display: inline-block;
		margin-top: 12rpx;
		min-width: 120rpx;
		height: 40rpx;
		padding: 0 18rpx;
		box-sizing: border-box;

		&__bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			z-index: 0;
		}

		text {
			position: relative;
			z-index: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			height: 40rpx;
			font-size: 18rpx;
			color: #FFF9EA;
			line-height: 1;
		}
	}

	.panel {
		flex: 1;
		min-height: 0;
		padding: 42rpx 24rpx 20rpx;
		overflow-y: auto;
	}

	.participant-item,
	.win-item {
		display: flex;
		align-items: center;
		padding: 18rpx 0;
		border-bottom: 1px solid rgba(255, 246, 235, 0.08);
	}

	.participant-item__avatar,
	.win-item__avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		flex: 0 0 72rpx;
		background: #2a2a2a;
	}

	.participant-item__name,
	.win-item__name {
		margin-left: 20rpx;
		font-size: 26rpx;
		color: #fff6eb;
		font-weight: 500;
	}

	.win-item__content {
		margin-left: 20rpx;
		display: flex;
		flex-direction: column;
		min-width: 0;
	}

	.win-item__prize {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 246, 235, 0.72);
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.panel-item,
	.panel-empty {
		font-size: 24rpx;
		color: #fff6eb;
		line-height: 1.8;
		padding: 16rpx 0;
		border-bottom: 1px solid rgba(255, 246, 235, 0.08);
	}

	.panel-empty {
		text-align: center;
		padding: 80rpx 0;
		color: rgba(255, 246, 235, 0.45);
		border-bottom: none;
	}

	.hdbottom {
		position: relative;
		flex-shrink: 0;
		margin-top: auto;
		padding-top: 36rpx;
		padding-bottom: calc(12rpx + env(safe-area-inset-bottom));
		display: flex;
		justify-content: center;
	}

	.action-btn {
		position: relative;
		width: 283rpx;
		height: 92rpx;

		image {
			width: 100%;
			height: 100%;
			display: block;
		}

		text {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			z-index: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			font-weight: 500;
			font-size: 30rpx;
		}
	}

	.action-btn--disabled text {
		color: #8a8278;
	}

	.action-btn--active text {
		color: #312203;
	}
</style>
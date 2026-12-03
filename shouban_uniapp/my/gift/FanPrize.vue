<template>
	<view class="">
		<view class="box-strip" :style="boxStripStyle">
			<scroll-view v-if="displayBoxes.length > 1" class="box-strip-scroll" scroll-x
				:scroll-into-view="displayBoxes.length > 3 ? scrollIntoBoxId : ''"
				scroll-with-animation show-scrollbar="false">
				<view class="box-strip-inner box-strip-inner--scroll"
					:class="{ 'box-strip-inner--center': displayBoxes.length <= 3 }">
					<view v-for="(item, index) in displayBoxes" :key="item.boxId || index" :id="'fan-box-' + index"
						class="box-card" :class="{ active: currentBoxIndex === index }" @click="selectBox(index)">
						<view class="slide-content">
							<view class="slide-image-wrap">
								<image :src="item.imageUrl" mode="aspectFill" class="slide-image" />
							</view>
							<image class="slide-frame"
								:src="currentBoxIndex === index ? '/static/image/jink.png' : '/static/image/yink.png'"
								mode="scaleToFill"></image>
						</view>
					</view>
				</view>
			</scroll-view>
			<view v-else class="box-strip-inner box-strip-inner--single">
				<view v-for="(item, index) in displayBoxes" :key="item.boxId || index" class="box-card"
					:class="{ active: currentBoxIndex === index }" @click="selectBox(index)">
					<view class="slide-content">
						<view class="slide-image-wrap">
							<image :src="item.imageUrl" mode="aspectFill" class="slide-image" />
						</view>
						<image class="slide-frame"
							:src="currentBoxIndex === index ? '/static/image/jink.png' : '/static/image/yink.png'"
							mode="scaleToFill"></image>
					</view>
				</view>
			</view>
		</view>

		<view class="icon">
			<view class="iconL">
				<view class="iconIte" @click="toggleCollect">
					<image src="/my/static/scIcon.png"></image>
					<text>{{ isCollected ? '已收藏' : '收藏' }}</text>
				</view>
				<view class="iconIte" @click="sharePrize">
					<image src="/my/static/shareIcon.png"></image>
					<text>分享</text>
				</view>
				<view class="iconIte" @click="showRule">
					<image src="/my/static/tipicon.png"></image>
					<text>说明</text>
				</view>

			</view>
			<view class="iconIte" style="margin-right: 0;" v-if="hotText">
				<image src="/my/static/hot.png" style="width: 25rpx;" mode="widthFix"></image>
				<text>{{ hotText }}</text>
			</view>
		</view>

		<view class="switch">
			<view class="switchl" @click="switchBox(-1)">
				<image class="switch__bg" src="/my/static/rightbg.png" mode="scaleToFill"></image>
				<text>上一箱</text>
			</view>
			<view class="switch_tit">当前第{{ currentBox?.boxNo || boxIndex }}/{{ boxList.length || 1 }}箱</view>
			<view class="switchR" @click="switchBox(1)">
				<image class="switch__bg" src="/my/static/leftbg.png" mode="scaleToFill"></image>
				<text>下一箱</text>
			</view>
		</view>

		<view class="tabHead">
			<view class="tabbox" :class="tabIndex==index?'tabboxAct':''" @click="renwuTab(item,index)"
				v-for="(item,index) in tab" :key="index">
				<image class="tabbox-bg" :src="tabIndex==index?'/static/image/btnbg.png':'/static/image/btnhbg.png'"
					mode="aspectFill"></image>
				<text>{{item.name}}</text>
			</view>
			<view class="switchIcon" @click="toggleViewMode">
				<image src="/my/static/huanxiang.png"></image>
			</view>
		</view>

		<view class="lotbox">
			<view class="lotbox-item" v-for="(item,index) in boxItems" :key="item.id || index">
				<lottery :userData="item" :index="index" center-title></lottery>
			</view>
		</view>

		<view class="taber" :class="{ 'taber--compact': tabelist.length >= 4 }">
			<view class="taberItem" v-for="(iten,index) in tabelist" :key="iten.name"
				:class="[iten.isAll ? 'taberIteml' : '', selectedPack === iten.name ? 'taberItemAct' : '', (boxSoldOut || iten.disabled) ? 'taberItemDisabled' : '']"
				@click="choosePack(iten)">
				<image class="taberItem__bg"
					:src="iten.isAll ? '/my/static/allchou.png' : '/my/static/dchou.png'"
					mode="scaleToFill"></image>
				<view class="taberItemInfo">
					<view class="taberItem_title">{{iten.name}}</view>
					<view class="taberItem_tit">{{iten.price}}</view>
				</view>
			</view>
		</view>



		<view class="leftFot">

			<view class="leftFot_ite" @click="goSd()">
				<image src="/static/image/shang.png"></image>
				<view class="leftFot_ite_tit">赏袋</view>
			</view>
		</view>
	</view>

	<PayMethodPickerHost />
	<AppModalHost />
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
	import lottery from '@/components/figure/lottery.vue';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import {
		fetchFanPackPage,
		fetchFanPackInfo,
		fetchFanBoxList,
		fetchFanBoxInfo,
		fetchConfigInfo,
		checkCollection,
		toggleCollection,
		COLLECTION_TARGET,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import {
		buildFanTableList,
		executeDrawAndShowResult,
		stripFanGradePrefix
	} from '@/common/drawApi.js';
	import {
		ensureLoggedIn,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		resumePayMethodPickerIfPending
	} from '@/common/payMethodPicker.js';
	import {
		showAppModal
	} from '@/common/appModal.js';

	const displayBoxes = ref([]);
	const isCollected = ref(false);
	const selectedPack = ref('1抽');
	const packId = ref(null);
	const packInfo = ref(null);
	const boxList = ref([]);
	const currentBoxIndex = ref(0);
	const boxItems = ref([]);
	const drawing = ref(false);
	const userDrawCount = ref(0);

	const tab = reactive([{
		name: '奖品'
	}, {
		name: '记录'
	}]);
	const tabIndex = ref(0);
	const boxIndex = computed(() => currentBox.value?.boxNo || currentBoxIndex.value + 1);
	const currentBox = computed(() => boxList.value[currentBoxIndex.value] || null);
	const boxSoldOut = computed(() => (currentBox.value?.remainTotal || 0) <= 0);
	const hotText = computed(() => {
		const remain = currentBox.value?.remainTotal;
		return remain != null ? `${remain}` : '';
	});
	const BOX_CAROUSEL_LAYOUT = {
		1: {
			card: 228,
			frame: 212,
			gap: 0,
			stripH: 300
		},
		2: {
			card: 158,
			frame: 196,
			gap: 4,
			stripH: 300
		},
		3: {
			card: 158,
			frame: 196,
			gap: 4,
			stripH: 300
		},
		scroll: {
			card: 158,
			frame: 196,
			gap: 4,
			stripH: 300
		}
	};

	const boxCarouselLayout = computed(() => {
		const count = displayBoxes.value.length || 1;
		if (count > 3) {
			return BOX_CAROUSEL_LAYOUT.scroll;
		}
		return BOX_CAROUSEL_LAYOUT[Math.min(count, 3)] || BOX_CAROUSEL_LAYOUT[2];
	});

	const boxStripStyle = computed(() => {
		const layout = boxCarouselLayout.value;
		return {
			'--box-card-w': `${layout.card}rpx`,
			'--box-frame-h': `${layout.frame}rpx`,
			'--box-gap': `${layout.gap}rpx`,
			height: `${layout.stripH}rpx`
		};
	});
	const scrollIntoBoxId = computed(() => `fan-box-${currentBoxIndex.value}`);
	const tabelist = reactive([]);

	const resolveBoxSlideImage = box => resolveMediaUrl(
		box?.coverImageUrl || packInfo.value?.imageUrl || '/static/logo.png'
	);

	const fillBoxSlides = () => {
		const nextBoxes = boxList.value.map(box => ({
			boxId: box.id,
			boxNo: box.boxNo,
			imageUrl: resolveBoxSlideImage(box)
		}));
		if (!nextBoxes.length && packInfo.value) {
			nextBoxes.push({
				boxId: null,
				boxNo: 1,
				imageUrl: resolveBoxSlideImage(null)
			});
		}
		displayBoxes.value = nextBoxes;
		if (currentBoxIndex.value >= nextBoxes.length) {
			currentBoxIndex.value = 0;
		}
	};

	const refreshTableList = () => {
		tabelist.splice(0, tabelist.length, ...buildFanTableList(packInfo.value, {
			remainTotal: currentBox.value?.remainTotal || 0,
			userDrawCount: userDrawCount.value,
			allUnlockDraws: packInfo.value?.allUnlockDraws
		}));
	};

	const loadCurrentBox = async () => {
		const box = currentBox.value;
		if (!box?.id) {
			boxItems.value = [];
			userDrawCount.value = 0;
			refreshTableList();
			return;
		}
		const info = await fetchFanBoxInfo(box.id);
		boxItems.value = (info.items || []).map(item => ({
			...item,
			name: stripFanGradePrefix(item.name),
			soldOut: item.remainQty != null && item.remainQty <= 0
		}));
		userDrawCount.value = info.userDrawCount || 0;
		if (boxList.value[currentBoxIndex.value]) {
			boxList.value[currentBoxIndex.value].remainTotal = info.remainTotal;
		}
		refreshTableList();
	};

	const syncCollectStatus = async () => {
		if (!packId.value || !isLoggedIn()) {
			isCollected.value = false;
			return;
		}
		try {
			isCollected.value = await checkCollection(COLLECTION_TARGET.FAN_PACK, packId.value);
		} catch (e) {
			isCollected.value = false;
		}
	};

	const loadFanPack = async id => {
		let targetId = id;
		if (!targetId) {
			const page = await fetchFanPackPage({
				page: 1,
				limit: 1
			});
			targetId = page?.records?.[0]?.id;
		}
		if (!targetId) {
			throw new Error('暂无番赏套系');
		}
		const pack = await fetchFanPackInfo(targetId);
		if (!pack) {
			throw new Error('暂无番赏套系');
		}
		packInfo.value = pack;
		packId.value = pack.id;
		boxList.value = await fetchFanBoxList(pack.id);
		currentBoxIndex.value = 0;
		fillBoxSlides();
		await loadCurrentBox();
		await syncCollectStatus();
	};

	const initPage = async query => {
		try {
			await loadFanPack(query?.id ? Number(query.id) : null);
		} catch (error) {
			uni.showToast({
				title: error.message || '加载失败',
				icon: 'none'
			});
		}
	};

	onLoad(query => {
		initPage(query || {});
	});

	onShow(() => {
		resumePayMethodPickerIfPending();
	});

	const selectBox = async index => {
		if (index === currentBoxIndex.value || index < 0 || index >= displayBoxes.value.length) {
			return;
		}
		currentBoxIndex.value = index;
		await loadCurrentBox();
	};
	// 跳转赏袋
	const goSd = () => {
		uni.navigateTo({
			url: '/my/gift/Cabinet'
		})
	};
	const renwuTab = (item, index) => {
		tabIndex.value = index;
		if (index === 1) {
			uni.navigateTo({
				url: '/my/gift/zhongjiang'
			});
		}
	};
	const toggleCollect = async () => {
		if (!ensureLoggedIn('/my/gift/FanPrize') || !packId.value) {
			return;
		}
		try {
			const collected = await toggleCollection(COLLECTION_TARGET.FAN_PACK, packId.value);
			isCollected.value = collected;
			uni.showToast({
				title: collected ? '已加入收藏' : '已取消收藏',
				icon: 'none'
			});
		} catch (error) {
			uni.showToast({
				title: error.message || '操作失败',
				icon: 'none'
			});
		}
	};
	const sharePrize = () => {
		const text = `${packInfo.value?.name || '一番赏'} 第${boxIndex.value}箱，来一起抽赏吧`;
		uni.setClipboardData({
			data: text,
			success: () => {
				uni.showToast({
					title: '分享文案已复制',
					icon: 'none'
				});
			}
		});
	};
	const showRule = async () => {
		let content = '';
		try {
			content = await fetchConfigInfo('prot_fan_draw');
		} catch (e) {}
		await showAppModal({
			title: '番赏说明',
			content: content || '支付成功后按当前箱库存开奖，重复赏品可选择购买领取或存入魔王柜。',
			showCancel: false,
			contentAlign: 'left'
		});
	};
	const toggleViewMode = async () => {
		if (boxList.value.length <= 1) {
			return;
		}
		let randomIndex = currentBoxIndex.value;
		while (randomIndex === currentBoxIndex.value) {
			randomIndex = Math.floor(Math.random() * boxList.value.length);
		}
		currentBoxIndex.value = randomIndex;
		await loadCurrentBox();
	};
	const switchBox = async step => {
		if (!boxList.value.length) return;
		const next = currentBoxIndex.value + step;
		if (next < 0 || next >= boxList.value.length) {
			uni.showToast({
				title: step > 0 ? '已是最后一箱' : '已是第一箱',
				icon: 'none'
			});
			return;
		}
		await selectBox(next);
	};
	const choosePack = async item => {
		if (!ensureLoggedIn('/my/gift/FanPrize')) {
			return;
		}
		if (item.disabled || !item.drawCount) {
			if (item.stockDisabled) {
				const remain = currentBox.value?.remainTotal || 0;
				uni.showToast({
					title: `当前箱仅剩${remain}抽，请选择其他抽数`,
					icon: 'none'
				});
				return;
			}
			uni.showToast({
				title: item.isAll ? item.price : '该档位暂未开放',
				icon: 'none'
			});
			return;
		}
		if (!packId.value || !currentBox.value?.id || drawing.value) {
			return;
		}
		if ((currentBox.value.remainTotal || 0) <= 0) {
			uni.showToast({
				title: '该箱已抽完',
				icon: 'none'
			});
			return;
		}
		const remain = currentBox.value.remainTotal || 0;
		if (item.drawCount > remain) {
			uni.showToast({
				title: `当前箱仅剩${remain}抽，请选择其他抽数`,
				icon: 'none'
			});
			return;
		}
		selectedPack.value = item.name;
		drawing.value = true;
		try {
			await executeDrawAndShowResult({
				drawType: 2,
				packId: packId.value,
				boxId: currentBox.value.id,
				drawCount: item.drawCount
			}, '/my/gift/FanPrize');
			await loadCurrentBox();
		} catch (error) {
			uni.showToast({
				title: error.message || '抽奖失败',
				icon: 'none'
			});
		} finally {
			drawing.value = false;
		}
	};
</script>

<style scoped lang="scss">
	.box-strip {
		width: 100%;
		padding: 20rpx 30rpx;
		box-sizing: border-box;
		overflow: visible;
	}

	.box-strip-scroll {
		width: 100%;
		height: 100%;
		overflow: visible;
	}

	.box-strip-inner {
		display: flex;
		align-items: center;
		justify-content: center;
		height: 100%;
		padding: 0 12rpx;
		box-sizing: border-box;
	}

	.box-strip-inner .box-card + .box-card {
		margin-left: var(--box-gap, 4rpx);
	}

	.box-strip-inner--scroll {
		display: inline-flex;
		min-width: 100%;
		padding: 0 12rpx;
		justify-content: flex-start;
		box-sizing: border-box;
	}

	.box-strip-inner--scroll.box-strip-inner--center {
		justify-content: center;
	}

	.box-strip-inner--single {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 100%;
		height: 100%;
		padding: 0 12rpx;
		box-sizing: border-box;
	}

	.box-card {
		flex: none;
		width: var(--box-card-w, 172rpx);
		display: flex;
		justify-content: center;
		align-items: center;
		overflow: visible;
	}

	.slide-content {
		width: 100%;
		height: var(--box-frame-h, 196rpx);
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.12);
		opacity: 0.62;
		transform: scale(0.82);
		transform-origin: center center;
		transition: transform 0.28s ease, opacity 0.28s ease, box-shadow 0.28s ease;
		position: relative;
		box-sizing: border-box;
		background: transparent;
	}

	.box-card.active {
		z-index: 2;
	}

	.box-card.active .slide-content {
		transform: scale(1.12);
		opacity: 1;
		box-shadow: 0 24rpx 64rpx rgba(0, 0, 0, 0.32);
	}

	.slide-image-wrap {
		position: absolute;
		top: 14rpx;
		right: 8rpx;
		bottom: 18rpx;
		left: 8rpx;
		z-index: 1;
		overflow: hidden;
	}

	.slide-image {
		width: 100%;
		height: 100%;
		display: block;
	}

	.slide-frame {
		position: absolute;
		top: 0;
		right: 0;
		bottom: 0;
		left: 0;
		z-index: 2;
		width: 100%;
		height: 100%;
		pointer-events: none;
	}

	.icon {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 0 30rpx;

		.iconL {
			display: flex;
			align-items: center;
		}

		.iconIte {
			display: flex;
			align-items: center;
			margin-right: 25rpx;

			text {

				font-weight: 500;
				font-size: 24rpx;
				color: #FFF8ED;
				margin-left: 10rpx;
			}

			image {
				width: 30rpx;
				height: 30rpx;
			}
		}
	}

	.switch {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 40rpx 30rpx;

		.switchl,
		.switchR {
			position: relative;
			width: 208rpx;
			height: 95rpx;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		.switch__bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			z-index: 0;
		}

		.switchl text,
		.switchR text {
			position: relative;
			z-index: 1;
			font-weight: 400;
			font-size: 30rpx;
			color: #685845;
		}

		.switch_tit {
			font-weight: 500;
			font-size: 26rpx;
			color: #FFF5E4;
		}
	}


	.tabHead {
		display: flex;
		align-items: center;
		margin: 0 70rpx;
		justify-content: space-between;





		.tabbox {
			position: relative;
			width: 189rpx;
			height: 75rpx;
			font-weight: 500;
			font-size: 26rpx;
			color: #FFFBF5;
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
		}

		.switchIcon {
			width: 101rpx;
			height: 79rpx;

			image {
				width: 100%;
				height: 100%;
			}
		}
	}

	.lotbox {
		display: flex;
		flex-wrap: wrap;
		justify-content: flex-start;
		margin: 30rpx;
		padding-bottom: 260rpx;

		.lotbox-item {
			width: 25%;
			box-sizing: border-box;
			padding: 0 8rpx 20rpx;
		}
	}

	.taber {
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		margin: 0 30rpx;
		position: fixed;
		bottom: 30rpx;
		left: 0;
		right: 0;

		.taberItem + .taberItem {
			margin-left: 16rpx;
		}

		&.taber--compact {
			margin: 0 20rpx;

			.taberItem + .taberItem {
				margin-left: 10rpx;
			}

			.taberItem {
				max-width: none;
				height: 198rpx;

				.taberItem_title {
					font-size: 28rpx;
				}

				.taberItem_tit {
					font-size: 22rpx;
					line-height: 1.2;
					word-break: break-all;
				}

				.taberItemInfo {
					width: 96rpx;
					bottom: 48rpx;
				}
			}

			.taberIteml {
				height: 218rpx;
			}
		}

		.taberItem {
			flex: 1;
			max-width: 175rpx;
			width: 145rpx;
			height: 182rpx;
			position: relative;

			.taberItem__bg {
				position: absolute;
				top: 0;
				left: 0;
				width: 100%;
				height: 100%;
				z-index: 0;
			}

			.taberItem_title {
				font-weight: bold;
				font-size: 34rpx;
				color: #675626;
			}

			.taberItem_tit {
				font-weight: bold;
				font-size: 28rpx;
				color: #675626;
			}
		}

		.taberItemInfo {
			width: 110rpx;
			margin: 0 auto;
			text-align: center;
			position: absolute;
			bottom: 35rpx;
			left: 0;
			right: 0;
			z-index: 1;
		}

		.taberIteml {
			width: 175rpx;
			height: 218rpx;

			.taberItem_title {
				font-weight: bold;
				font-size: 34rpx;
				color: #675626;
			}

			.taberItem_tit {
				font-weight: bold;
				font-size: 20rpx;
				color: #161512;
			}
		}

		.taberItemAct {
			transform: translateY(-8rpx);
			filter: brightness(1.08);
		}

		.taberItemDisabled {
			opacity: 0.45;
			filter: grayscale(0.6);
		}


	}

	.leftFot {
		position: fixed;
		right: 40rpx;
		bottom: 25%;
		z-index: 99;

		.leftFot_ite {
			margin-top: 30rpx;
			text-align: center;

			image {
				width: 82rpx;
				height: 86rpx;
				border-radius: 55%;
				background: rgba(252, 252, 252, 0.9);
				border: 1px solid rgba(255, 255, 255, 0.1);
				box-shadow:
					inset 0 0 30px rgba(255, 255, 255, 0.2),
					0 0 30px rgba(255, 255, 255, 0.3),
					0 10px 40px rgba(245, 245, 245, 0.4);
			}

			.leftFot_ite_tit {

				font-weight: 500;
				font-size: 26rpx;
				color: #FFE7C1;
			}
		}
	}
</style>
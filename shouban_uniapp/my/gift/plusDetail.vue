<template>
	<view class="" style="padding-bottom: 260rpx;">
		<view class="box-strip" :style="boxStripStyle">
			<scroll-view v-if="displaySlides.length > 1" class="box-strip-scroll" scroll-x
				:scroll-into-view="scrollIntoSlideId" scroll-with-animation show-scrollbar="false">
				<view class="box-strip-inner box-strip-inner--scroll">
					<view v-for="(item, index) in displaySlides" :key="item.id || index" :id="'plus-slide-' + index"
						class="box-card" :class="{ active: currentSlideIndex === index }" @click="selectSlide(index)">
						<view class="slide-content">
							<view class="slide-image-wrap">
								<image :src="item.imageUrl" mode="aspectFill" class="slide-image" />
							</view>
							<image class="slide-frame"
								:src="currentSlideIndex === index ? '/static/image/jink.png' : '/static/image/yink.png'"
								mode="scaleToFill"></image>
						</view>
					</view>
				</view>
			</scroll-view>
			<view v-else class="box-strip-inner box-strip-inner--single">
				<view v-for="(item, index) in displaySlides" :key="item.id || index" class="box-card"
					:class="{ active: currentSlideIndex === index }" @click="selectSlide(index)">
					<view class="slide-content">
						<view class="slide-image-wrap">
							<image :src="item.imageUrl" mode="aspectFill" class="slide-image" />
						</view>
						<image class="slide-frame"
							:src="currentSlideIndex === index ? '/static/image/jink.png' : '/static/image/yink.png'"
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
				<!-- <view class="iconIte" @click="toggleEffect">
					<image src="/my/static/txIcon.png"></image>
					<text>{{ effectEnabled ? '特效开' : '特效关' }}</text>
				</view> -->
			</view>
			<view class="iconIte" style="margin-right: 0;" v-if="hotText">
				<image src="/my/static/hot.png" style="width: 25rpx;" mode="widthFix"></image>
				<text>{{ hotText }}</text>
			</view>
		</view>


		<view class="" v-if="recentWins.length">
			<scroll-view class="scroll-view_H" scroll-x="true" scroll-left="0">
				<view v-for="(item,index) in recentWins" :key="index" class="scroll-view-item_H">
					<text>{{ item.userName }} 抽中 {{ item.grade }}</text>
				</view>
			</scroll-view>
		</view>

		<view class="prize-section" v-for="(group, gIndex) in prizeGroups" :key="gIndex">
			<view class="title">
				<text :class="gradeClass(group.grade)">{{ group.grade }}</text>概率：{{ formatProbability(group.probability) }}
			</view>
			<view class="lotbox">
				<view class="lotbox-item" v-for="(item,index) in group.items" :key="item.id || index">
					<lottery :userData="item" :index="index" center-title></lottery>
				</view>
			</view>
		</view>

		<view class="taber" :class="{ 'taber--compact': tabelist.length >= 4 }">
			<view class="taberItem" v-for="(iten,index) in tabelist" :key="iten.name"
				:class="[iten.isAll ? 'taberIteml' : '', { taberItemAct: selectedPack === iten.name }, (packSoldOut || iten.disabled) ? 'taberItemDisabled' : '']"
				@click="choosePack(iten)">
				<image class="taberItem__bg" :src="iten.isAll ? '/my/static/allchou.png' : '/my/static/dchou.png'"
					mode="scaleToFill"></image>
				<view class="taberItemInfo">
					<view class="taberItem_title">{{iten.name}}</view>
					<view class="taberItem_tit">{{iten.price}}</view>
				</view>
			</view>
		</view>



		<view class="leftFot">
			<!-- <view class="leftFot_ite" @click="refreshPrize">
				<image src="/my/static/shuaxin.png"></image>
				<view class="leftFot_ite_tit">刷新</view>
			</view> -->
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
		showAppModal
	} from '@/common/appModal.js';
	import {
		fetchPlusPackInfo,
		fetchPlusPackPage,
		fetchPlusRecentWins,
		fetchConfigInfo,
		checkCollection,
		toggleCollection,
		COLLECTION_TARGET
	} from '@/common/mallApi.js';
	import {
		buildPlusTableList,
		resolvePlusRemainTotal,
		plusStockShortageTip,
		groupPlusItemsByGrade,
		stripPlusGradePrefix,
		executeDrawAndShowResult
	} from '@/common/drawApi.js';
	import {
		ensureLoggedIn,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		resumePayMethodPickerIfPending
	} from '@/common/payMethodPicker.js';

	const displaySlides = ref([]);
	const currentSlideIndex = ref(0);
	const isCollected = ref(false);
	const selectedPack = ref('1抽');
	const packId = ref(null);
	const packInfo = ref(null);
	const prizeGroups = ref([]);
	const recentWins = ref([]);
	const tabelist = reactive([]);
	const drawing = ref(false);
	const plusRemainTotal = ref(null);
	const CAROUSEL_LAYOUT = {
		card: 158,
		frame: 196,
		gap: 4,
		stripH: 300
	};
	const BOX_CAROUSEL_LAYOUT = {
		1: {
			card: 228,
			frame: 212,
			gap: 0,
			stripH: 300
		}
	};
	const packSoldOut = computed(() => plusRemainTotal.value !== null && plusRemainTotal.value <= 0);
	const hotText = computed(() => {
		if (plusRemainTotal.value != null) {
			return plusRemainTotal.value > 0 ? `${plusRemainTotal.value}` : '';
		}
		return '';
	});
	const slideCarouselLayout = computed(() => {
		if (displaySlides.value.length <= 1) {
			return BOX_CAROUSEL_LAYOUT[1];
		}
		return CAROUSEL_LAYOUT;
	});
	const boxStripStyle = computed(() => {
		const layout = slideCarouselLayout.value;
		return {
			'--box-card-w': `${layout.card}rpx`,
			'--box-frame-h': `${layout.frame}rpx`,
			'--box-gap': `${layout.gap}rpx`,
			height: `${layout.stripH}rpx`
		};
	});
	const scrollIntoSlideId = computed(() => `plus-slide-${currentSlideIndex.value}`);

	const gradeClass = grade => {
		if (grade === '欧皇款') return 'ts';
		if (grade === '隐藏款') return 'yc';
		return '';
	};

	const formatProbability = value => {
		if (value == null) return '--';
		return `${(Number(value) * 100).toFixed(1)}%`;
	};

	const fillDisplaySlides = items => {
		const nextSlides = (items || []).map(item => ({
			id: item.id,
			imageUrl: item.imageUrl || packInfo.value?.imageUrl || '/static/logo.png',
			title: stripPlusGradePrefix(item.name, item.grade) || item.name,
			grade: item.grade
		}));
		if (!nextSlides.length) {
			nextSlides.push({
				id: null,
				imageUrl: packInfo.value?.imageUrl || '/static/logo.png',
				title: packInfo.value?.name || 'PLUS赏',
				grade: ''
			});
		}
		displaySlides.value = nextSlides;
		if (currentSlideIndex.value >= nextSlides.length) {
			currentSlideIndex.value = 0;
		}
	};

	const refreshTableList = () => {
		if (!packInfo.value) {
			tabelist.splice(0, tabelist.length);
			return;
		}
		tabelist.splice(0, tabelist.length, ...buildPlusTableList(packInfo.value, {
			remainTotal: plusRemainTotal.value
		}));
	};

	const syncCollectStatus = async () => {
		if (!packId.value || !isLoggedIn()) {
			isCollected.value = false;
			return;
		}
		try {
			isCollected.value = await checkCollection(COLLECTION_TARGET.PLUS_PACK, packId.value);
		} catch (e) {
			isCollected.value = false;
		}
	};

	const loadPackInfo = async id => {
		const info = await fetchPlusPackInfo(id);
		packInfo.value = info;
		packId.value = info.id;
		plusRemainTotal.value = resolvePlusRemainTotal(info, info.items || []);
		prizeGroups.value = groupPlusItemsByGrade(info.items || []);
		fillDisplaySlides(info.items || []);
		refreshTableList();
		await syncCollectStatus();
		await loadRecentWins();
	};

	const loadRecentWins = async () => {
		if (!packId.value) {
			recentWins.value = [];
			return;
		}
		try {
			recentWins.value = await fetchPlusRecentWins(packId.value);
		} catch (e) {
			recentWins.value = [];
		}
	};

	const initPage = async query => {
		try {
			if (query?.id) {
				await loadPackInfo(Number(query.id));
			} else {
				const page = await fetchPlusPackPage({
					page: 1,
					limit: 1
				});
				const first = page?.records?.[0];
				if (!first?.id) {
					uni.showToast({
						title: '暂无套系数据',
						icon: 'none'
					});
					return;
				}
				await loadPackInfo(first.id);
			}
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

	const selectSlide = index => {
		if (index < 0 || index >= displaySlides.value.length) {
			return;
		}
		currentSlideIndex.value = index;
	};

	const goSd = () => {
		uni.navigateTo({
			url: '/my/gift/Cabinet'
		});
	};
	const toggleCollect = async () => {
		if (!ensureLoggedIn('/my/gift/plusDetail') || !packId.value) {
			return;
		}
		try {
			const collected = await toggleCollection(COLLECTION_TARGET.PLUS_PACK, packId.value);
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
		const text = `${packInfo.value?.name || 'PLUS赏'}，当前选择档位：${selectedPack.value}`;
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
			content = await fetchConfigInfo('prot_plus_draw');
		} catch (e) {}
		await showAppModal({
			title: 'PLUS 赏说明',
			content: content || '支付成功后自动开奖。若抽到与赏袋/魔王柜重复的赏品，可在开奖后选择购买领取或存入魔王柜；同一次多抽出现重复也属正常。',
			showCancel: false,
			contentAlign: 'left'
		});
	};
	const choosePack = async item => {
		if (!ensureLoggedIn('/my/gift/plusDetail')) {
			return;
		}
		if (item.disabled || !item.drawCount) {
			if (item.stockDisabled && plusRemainTotal.value != null) {
				uni.showToast({
					title: plusStockShortageTip(plusRemainTotal.value),
					icon: 'none'
				});
				return;
			}
			uni.showToast({
				title: '该档位暂未开放',
				icon: 'none'
			});
			return;
		}
		if (!packId.value || drawing.value) {
			return;
		}
		if (packSoldOut.value) {
			uni.showToast({
				title: '该套系已抽完',
				icon: 'none'
			});
			return;
		}
		if (plusRemainTotal.value != null && item.drawCount > plusRemainTotal.value) {
			uni.showToast({
				title: plusStockShortageTip(plusRemainTotal.value),
				icon: 'none'
			});
			return;
		}
		selectedPack.value = item.name;
		drawing.value = true;
		try {
			await executeDrawAndShowResult({
				drawType: 1,
				packId: packId.value,
				drawCount: item.drawCount
			}, '/my/gift/plusDetail');
			await loadPackInfo(packId.value);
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
		padding: 0 32rpx;
		box-sizing: border-box;
	}

	.box-strip-inner .box-card+.box-card {
		margin-left: var(--box-gap, 4rpx);
	}

	.box-strip-inner--scroll {
		display: inline-flex;
		min-width: 100%;
		padding: 0 12rpx;
		justify-content: flex-start;
		box-sizing: border-box;
	}

	.box-strip-inner--single {
		display: flex;
		align-items: center;
		justify-content: center;
		height: 100%;
		padding: 0 32rpx;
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
		margin: 0 30rpx 20rpx 30rpx;

		.iconL {
			display: flex;
			align-items: center;
		}

		.iconIte {
			display: flex;
			align-items: center;
			margin-right: 25rpx;

			text {
				font-weight: 400;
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

	.scroll-view_H {
		white-space: nowrap;
		width: 100%;
		margin: 30rpx 0;
		padding: 0 30rpx;
		box-sizing: border-box;
	}

	.scroll-view-item_H {
		display: inline-flex;
		padding: 8rpx 25rpx;
		background: linear-gradient(90deg, #353430 0%, #635A53 100%);
		border-radius: 55rpx;
		border: 2px solid #8A8A7E;
		align-items: center;
		margin-right: 24rpx;

		text {
			font-weight: 400;
			font-size: 24rpx;
			color: #FFFFFF;
			white-space: nowrap;
		}
	}

	.prize-section {
		margin-bottom: 10rpx;
	}

	.title {
		font-weight: 400;
		font-size: 20rpx;
		color: #FFF8ED;
		margin: 0 30rpx 10rpx;

		text {
			font-weight: 400;
			font-size: 32rpx;
			color: #FFF6E6;
			font-style: italic;
			margin-right: 20rpx;
		}

		.ts {
			font-weight: 400;
			font-size: 32rpx;
			color: #FFF8ED;
			font-style: italic;
			background: linear-gradient(175deg, #FEF2DC 0%, #FFD599 100%);
			-webkit-background-clip: text;
			-webkit-text-fill-color: transparent;
			margin-right: 20rpx;
		}

		.yc {
			font-weight: 400;
			font-size: 32rpx;
			color: #FFF8ED;
			font-style: italic;
			background: linear-gradient(175deg, #FFEBC5 0%, #E8985B 100%);
			-webkit-background-clip: text;
			-webkit-text-fill-color: transparent;
		}
	}

	.lotbox {
		display: flex;
		align-items: flex-start;
		justify-content: flex-start;
		flex-wrap: wrap;
		margin: 15rpx 30rpx;

		.lotbox-item {
			width: 25%;
			box-sizing: border-box;
			// padding: 0 8rpx 20rpx;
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

		.taberItem+.taberItem {
			margin-left: 16rpx;
		}

		&.taber--compact {
			margin: 0 20rpx;

			.taberItem+.taberItem {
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
				font-weight: 400;
				font-size: 26rpx;
				color: #FFE7C1;
			}
		}
	}
</style>
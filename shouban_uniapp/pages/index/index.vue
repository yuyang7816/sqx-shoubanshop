<template>
	<view class="home-page">
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="transparent" title="首页" titleColor="#FFFFFF" leftIcon=""></up-navbar>
		<!-- #endif -->
		<view class="headTop">
			<up-search placeholder="搜索手办/雕像/周边" placeholderColor="rgba(255, 248, 234, 0.55)" searchIconSize="36"
				:showAction="false" bgColor="#333332" height="66rpx" :customStyle="{ width: '100%' }" v-model="keyword" :disabled="true"
				@click="goMallPage"></up-search>
		</view>

		<swiper class="banner-swiper" circular indicator-dots indicator-color="rgba(255,255,255,0.35)"
			indicator-active-color="#FFF8EA">
			<swiper-item v-for="(item,index) in homeData.banners" :key="index" @click="goNav(item.url)">
				<image class="banner-image" :src="item.imageUrl" mode="aspectFill"></image>
			</swiper-item>
		</swiper>

		<view class="nav-grid">
			<view class="nav-item" v-for="item in homeData.navList" :key="item.id" @click="goNav(item.url)">
				<image class="nav-icon" :src="item.imageUrl" mode="aspectFit"></image>
				<view class="nav-name">{{ item.name }}</view>
			</view>
		</view>

				<view class="fhbox">
			<image class="fhbox__bg" src="/static/image/index/fhTip.png" mode="widthFix"></image>
			<view
				v-if="homeData.deliveryNotice.content"
				class="fhbox_body rich-content"
				v-html="homeData.deliveryNotice.content"
			></view>
		</view>

		<view class="promo-row">
			<image class="promo-card" :src="homeData.promoBlocks.left.imageUrl" mode="aspectFill"
				@click="openGroupPopup"></image>
			<image class="promo-card" :src="homeData.promoBlocks.right.imageUrl" mode="aspectFill"
				@click="goNav(homeData.promoBlocks.right.url)"></image>
		</view>

		<image class="promo-bottom" :src="homeData.promoBlocks.bottom.imageUrl" mode="aspectFill"
			@click="goMore(homeData.promoBlocks.bottom.url)"></image>

		<view class="listH">
			<view class="listH_title">plus赏</view>
			<view class="listH_more" @click="goMore('/pages/index/plus')">
				更多
				<image src="/static/image/index/rightsj.png" mode="widthFix"></image>
			</view>
		</view>
		<scroll-view class="list-scroll" scroll-x :show-scrollbar="false" enable-flex>
			<view class="list-scroll__inner list-scroll__inner--plus">
				<view class="list-scroll__item" v-for="(item,index) in lists" :key="item.id || index" @click="goDetailplus(item)">
					<manghe :userData="item"></manghe>
				</view>
			</view>
		</scroll-view>

		<view class="listH">
			<view class="listH_title">一番赏</view>
			<view class="listH_more" @click="goMore('/pages/index/fan')">
				更多
				<image src="/static/image/index/rightsj.png" mode="widthFix"></image>
			</view>
		</view>
		<scroll-view class="list-scroll" scroll-x :show-scrollbar="false" enable-flex>
			<view class="list-scroll__inner list-scroll__inner--triple">
				<view class="list-scroll__item" v-for="(item,index) in fanList" :key="item.id || index" @click="goDetailCj(item)">
					<figureItem :userData="item" />
				</view>
			</view>
		</scroll-view>

		<view class="listH">
			<view class="listH_title">商城</view>
			<view class="listH_more" @click="goMore('/pages/Mall/index')">
				更多
				<image src="/static/image/index/rightsj.png" mode="widthFix"></image>
			</view>
		</view>
		<view class="listbox listbox--triple">
			<view v-for="(item,index) in mallList" :key="index" @click="goDetail(item)">
				<figureItem :userData="item" />
			</view>
		</view>

		<up-popup :show="show" mode="center" @close="show = false" bgColor="transparent" :safeAreaInsetBottom="false"
			:overlayOpacity="0.72">
			<view class="popup">
				<view class="popup-card">
					<image class="popup-card__bg" src="/static/image/index/codeback.jpg" mode="aspectFill"></image>
					<view class="popup-close" @click="show = false">
						<image src="/static/image/close.png" mode="aspectFit"></image>
					</view>
					<view class="popup-head">
						<view class="popup-title">{{ groupPopup.title }}</view>
						<view class="popup-subtitle">{{ groupPopup.subtitle }}</view>
					</view>
					<view class="popup-qr">
						<image class="popup-qr__img" :src="groupPopup.qrcode" mode="aspectFill" show-menu-by-longpress></image>
					</view>
					<view class="popup-list">
						<view class="popup-list__item" v-for="(tip, index) in groupPopup.tips" :key="index">{{ tip }}</view>
					</view>
				</view>
				<view class="popup-tip">{{ groupPopup.tipText }}</view>
			</view>
		</up-popup>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		watch
	} from 'vue';
	import {
		onShow,
		onLoad
	} from '@dcloudio/uni-app';
	import figureItem from '@/components/figure/index';
	import manghe from '@/components/figure/manghe.vue';
	import {
		smartNavigate
	} from '@/common/navigate.js';
	import {
		fetchHomePageData,
		setSelectedProduct
	} from '@/common/mallApi.js';
	import {
		goLoginPage,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		captureInviterCode
	} from '@/common/invite.js';
	import {
		loadOfficialGroupConfig,
		OFFICIAL_GROUP_DEFAULTS
	} from '@/common/officialGroup.js';

	const groupPopup = reactive({
		...OFFICIAL_GROUP_DEFAULTS
	});

	const homeData = reactive({
		banners: [],
		navList: [],
		deliveryNotice: {
			content: ''
		},
		promoBlocks: {
			left: {},
			right: {},
			bottom: {}
		}
	});
	const lists = reactive([]);
	const fanList = reactive([]);
	const mallList = reactive([]);
	const sourceLists = reactive({
		plus: [],
		fan: [],
		mall: []
	});
	const show = ref(false);
	const keyword = ref('');

	const loadHomeData = async () => {
		uni.showLoading({
			title: '加载中...',
			mask: true
		});
		try {
			const data = await fetchHomePageData();
			Object.assign(homeData, {
				banners: data.banners,
				navList: data.navList,
				deliveryNotice: data.deliveryNotice,
				promoBlocks: data.promoBlocks
			});
			sourceLists.plus = data.plusList || [];
			sourceLists.fan = data.fanList || [];
			sourceLists.mall = data.mallList || [];
			applyLists(sourceLists.plus, sourceLists.fan, sourceLists.mall);
		} catch (e) {
			Object.assign(homeData, {
				banners: [],
				navList: [],
				deliveryNotice: {
					content: ''
				},
				promoBlocks: {
					left: {},
					right: {},
					bottom: {}
				}
			});
			sourceLists.plus = [];
			sourceLists.fan = [];
			sourceLists.mall = [];
			lists.splice(0, lists.length);
			fanList.splice(0, fanList.length);
			mallList.splice(0, mallList.length);
			uni.showToast({
				title: e?.message || '首页加载失败',
				icon: 'none'
			});
		} finally {
			uni.hideLoading();
		}
	};

	const goMallPage = () => {
		smartNavigate('/pages/Mall/index');
	};

	const applyLists = (plusData, fanData, mallData) => {
		const kw = (keyword.value || '').trim().toLowerCase();
		const filterByKeyword = items => {
			if (!kw) {
				return items;
			}
			return items.filter(item => String(item.name || '').toLowerCase().includes(kw));
		};
		const plusFiltered = filterByKeyword(plusData);
		const fanFiltered = filterByKeyword(fanData);
		const mallFiltered = filterByKeyword(mallData);
		lists.splice(0, lists.length, ...plusFiltered);
		fanList.splice(0, fanList.length, ...fanFiltered);
		mallList.splice(0, mallList.length, ...mallFiltered.slice(0, 3));
	};

	const applySearch = () => {
		applyLists(sourceLists.plus, sourceLists.fan, sourceLists.mall);
	};

	onLoad(options => {
		captureInviterCode(options || {});
	});

	onShow(() => {
		loadHomeData();
		loadOfficialGroupConfig().then(payload => {
			Object.assign(groupPopup, payload);
		});
	});

	watch(keyword, () => {
		applySearch();
	});

	const goNav = url => {
		if (!url) return;
		if (isLoggedIn()) {
			smartNavigate(url);
			return;
		}
		goLoginPage(url);
	};

	const openGroupPopup = async () => {
		const payload = await loadOfficialGroupConfig();
		Object.assign(groupPopup, payload);
		show.value = true;
	};

	const goMore = url => {
		smartNavigate(url);
	};

	const goDetail = item => {
		setSelectedProduct(item);
		uni.navigateTo({
			url: `/pages/index/detail?id=${item.id}`
		});
	};

	const goDetailplus = item => {
		uni.navigateTo({
			url: `/my/gift/plusDetail?id=${item.id}`
		});
	};

	const goDetailCj = item => {
		uni.navigateTo({
			url: `/my/gift/FanPrize?id=${item.id}`
		});
	};
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.home-page {
		padding-bottom: 30rpx;
	}

	.headTop {
		width: 100%;
		padding: 20rpx 30rpx 0;
		background: #1A1A1A;
		box-sizing: border-box;
	}

	.banner-swiper {
		margin: 20rpx 30rpx 0;
		height: 300rpx;
		border-radius: 16rpx;
		overflow: hidden;
	}

	.banner-image {
		width: 100%;
		height: 100%;
		border-radius: 16rpx;
	}

	.nav-grid {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		padding: 24rpx 24rpx 10rpx;
	}

	.nav-item {
		width: 20%;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.nav-icon {
		width: 108rpx;
		height: 108rpx;
	}

	.nav-name {
		margin-top: 10rpx;
		font-size: 26rpx;
		color: #FFFFE8;
		text-align: center;
		line-height: 1.2;
	}

	.fhbox {
		margin: 10rpx 30rpx 0;
		position: relative;
		min-height: 180rpx;
		box-sizing: border-box;
	}

	.fhbox__bg {
		width: 100%;
		display: block;
	}

	.fhbox_body {
		position: absolute;
		left: 36rpx;
		right: 36rpx;
		bottom: 24rpx;
		font-size: 24rpx;
		line-height: 1.8;
		color: #FFF7E3;
		text-align: left;
		word-break: break-word;
	}

	:deep(.fhbox_body p),
	:deep(.fhbox_body.rich-content p) {
		margin: 0;
		font-size: 24rpx;
		line-height: 1.8;
		color: #FFF7E3;
	}

	:deep(.fhbox_body strong),
	:deep(.fhbox_body.rich-content strong) {
		color: #FFE8C7;
		font-weight: 600;
	}

	.promo-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 20rpx 30rpx 0;
	}

	.promo-card {
		width: 336rpx;
		height: 158rpx;
		border-radius: 12rpx;
	}

	.promo-bottom {
		display: block;
		width: calc(100% - 60rpx);
		height: 181rpx;
		margin: 20rpx 30rpx 0;
		border-radius: 12rpx;
	}

	.listH {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 30rpx 30rpx 0;

		.listH_title {
			font-size: 32rpx;
			color: #FFFFE8;
		}

		.listH_more {
			display: flex;
			align-items: center;
			font-size: 26rpx;
			color: #FFFFE8;

			image {
				width: 12rpx;
				height: 25rpx;
				margin-left: 6rpx;
			}
		}
	}

	.list-scroll {
		width: calc(100% - 16rpx);
		margin: 20rpx 0 0;
		white-space: nowrap;
	}

	.list-scroll__inner {
		display: inline-flex;
		flex-direction: row;
		flex-wrap: nowrap;
		justify-content: flex-start;
		align-items: flex-start;
		padding: 0 30rpx;
		box-sizing: border-box;
	}

	.list-scroll__inner--plus {
		gap: 18rpx;

		.list-scroll__item {
			width: 336rpx;
			flex-shrink: 0;
		}
	}

	.list-scroll__inner--triple {
		gap: 12rpx;

		.list-scroll__item {
			width: 222rpx;
			flex-shrink: 0;
		}
	}

	.listbox {
		margin: 20rpx 30rpx 0;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}

	.listbox--triple {
		> view {
			width: calc((100% - 24rpx) / 3);
			margin-bottom: 12rpx;
		}
	}

	.popup {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.popup-card {
		width: 607rpx;
		height: 809rpx;
		position: relative;
		overflow: hidden;
	}

	.popup-card__bg {
		position: absolute;
		left: 0;
		top: 0;
		width: 607rpx;
		height: 809rpx;
		z-index: 0;
	}

	.popup-close {
		position: absolute;
		right: 18rpx;
		top: 14rpx;
		z-index: 3;
		width: 44rpx;
		height: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;

		image {
			width: 30rpx;
			height: 33rpx;
		}
	}

	.popup-head {
		position: absolute;
		left: 0;
		right: 0;
		top: 68rpx;
		z-index: 2;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.popup-title {
		font-size: 52rpx;
		font-weight: 800;
		font-style: italic;
		line-height: 1.15;
		color: #F5D88A;
		text-align: center;
		transform: skewX(-10deg);
		text-shadow: 0 3rpx 6rpx rgba(74, 42, 10, 0.45);
	}

	.popup-subtitle {
		margin-top: 4rpx;
		font-size: 44rpx;
		font-weight: 800;
		font-style: italic;
		line-height: 1.15;
		color: #F5D88A;
		text-align: center;
		transform: skewX(-10deg);
		text-shadow: 0 3rpx 6rpx rgba(74, 42, 10, 0.45);
	}

	.popup-qr {
		position: absolute;
		left: 116rpx;
		top: 196rpx;
		width: 354rpx;
		height: 354rpx;
		z-index: 2;
		padding: 22rpx;
		box-sizing: border-box;
		background:rgba(255, 255, 255, 0.5);
		border-radius: 28rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.popup-qr__img {
		width: 100%;
		height: 100%;
	}

	.popup-list {
		position: absolute;
		left: 108rpx;
		top: 610rpx;
		width: 390rpx;
		z-index: 2;
	}

	.popup-list__item {
		font-size: 26rpx;
		color: #FFFFFF;
		line-height: 44rpx;
		text-align: left;
	}

	.popup-tip {
		margin-top: 22rpx;
		font-size: 26rpx;
		color: #FFFFFF;
		text-align: center;
		letter-spacing: 1rpx;
	}
</style>

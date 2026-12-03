<template>
	<view style="padding-bottom: 120rpx;">
		<!-- 2.0.19支持autoBack，默认为false -->
		<!-- #ifndef H5 -->
		<up-navbar title="商品详情" @rightClick="rightClick" leftIconColor="#FFFFFF" titleColor="#FFFFFF" :titleStyle="titleStyle "
			:bgColor="isTop?'#1A1A1A':'transparent'" :autoBack="true" :placeholder="isTop?true:false">
		</up-navbar>
		<!-- #endif -->

		<view class="">
			<swiper class="swiper" :autoplay="true" interval="2000" duration="500" :circular="true"
				style="width: 100%;height: 880rpx;">
				<swiper-item v-for="(item,index) in bannerList" :key='index' @click="previewBanner(index)">
					<image :src="item.imageUrl" mode="aspectFill" style="width: 100%;height: 880rpx;"></image>
				</swiper-item>
			</swiper>
		</view>

		<view class="info">
			<view class="infoTitle">{{ goods.name }}</view>
			<view class="flex justify-between margin-top-sm">
				<view class="infoMoney">
					<view class="infoPrice">¥<text> {{ goods.price.toFixed(2) }}</text></view>
					<text style="text-decoration: line-through;">原价 ¥{{ goods.originPrice.toFixed(2) }}</text>
				</view>
				<view class="infoSale">已售：{{ goods.sales || 0 }}</view>
			</view>
		</view>

		<view class="shopDetail">
			<view class="shopDetail_title">商品详情</view>
			<view class="shopDetail_tit">{{ goods.name }}</view>
			<view v-if="goods.brand" class="shopDetail_tit">品牌：{{ goods.brand }}</view>
			<view v-if="goods.dimensions" class="shopDetail_tit">尺寸：{{ goods.dimensions }}</view>
			<view v-if="goods.releasePrice > 0" class="shopDetail_tit">发售价格：¥{{ goods.releasePrice.toFixed(2) }}</view>
		</view>

		<view class="infoDetail" v-if="mainDetailImage || subDetailImages.length">
			<view class="infoDetail_title">图片展示</view>
			<view class="infoDetail_image" v-if="mainDetailImage">
				<image :src="mainDetailImage" mode="widthFix" @click="previewDetail(0)"></image>
				<view class="infoDetail_tit">主图</view>
			</view>
			<view class="" v-if="subDetailImages.length">
				<view class="infoDetail_images">
					<image
						v-for="(img, index) in subDetailImages"
						:key="index"
						:src="img"
						mode="aspectFill"
						@click="previewDetail(index + 1)"
					></image>
				</view>
				<view class="infoDetail_tit " style="text-align: center;">细节图</view>
			</view>
		</view>

		<view class="infoDetail" v-if="noticeContent">
			<view class="infoDetail_title">购物须知</view>
			<view>
				<text class="infoDetail_tit">关于发货 </text>
				<view class="">
					<up-read-more showHeight="70" :shadowStyle="shadowStyle" color='#FFF9EE' closeText="展开" toggle
						textIndent="0">
						<text class="infoDetail_tits">{{ noticeContent }}</text>
					</up-read-more>
				</view>
			</view>
		</view>

		<view class="taber">
			<view class="taber-actions">
				<view class="taberIcon" @click="collectGoods">
					<up-icon :name="isCollected ? 'star-fill' : 'star'" color="#FEF2DC" size="28"></up-icon>
					<text class="taberIcon__text">{{ isCollected ? '已收藏' : '收藏' }}</text>
				</view>
				<view class="taberIcon" @click="goCustomerService">
					<up-icon name="server-man" color="#FEF2DC" size="28"></up-icon>
					<text class="taberIcon__text">客服</text>
				</view>
				<view class="taberIcon" @click="handleShare">
					<up-icon name="share" color="#FEF2DC" size="28"></up-icon>
					<text class="taberIcon__text">分享</text>
				</view>
			</view>
			<view class="taberbtn" @click="goOrderDet()">立即购买</view>
		</view>

		<AppModalHost />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onPageScroll,
		onShareAppMessage
	} from '@dcloudio/uni-app';
	import {
		checkCollection,
		toggleCollection,
		COLLECTION_TARGET,
		fetchGoodsInfo,
		getSelectedProduct,
		setSelectedProduct,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import {
		ensureLoggedIn,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		openCustomerService
	} from '@/common/customerService.js';
	import {
		buildGoodsSharePath,
		shareMallGoods
	} from '@/common/mallShare.js';
	import {
		toPlainText
	} from '@/common/textUtils.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';

	const titleStyle = ref('color:#FFFFFF;')
	const isTop = ref(false);
	const goods = reactive({
		id: null,
		name: '',
		imageUrl: '',
		price: 0,
		originPrice: 0,
		releasePrice: 0,
		sales: 0,
		brand: '',
		dimensions: '',
		freightBase: null,
		freightFreeAmount: null
	});
	const isCollected = ref(false);
	const bannerList = reactive([]);
	const mainDetailImage = ref('');
	const subDetailImages = ref([]);
	const detailImageList = ref([]);
	const DEFAULT_NOTICE = `1、开赏后的赏品会放进赏袋，您可以到"赏袋"内手动申请发货。
2、请务必确保您填写的默认地址是真实有效的,因您地址错误或其他拒收等个人原因导致的任何损失由您自行承担。
3、我们会根据申请发货的先后顺序安排发货，如遇节假日或特殊情况会暂停或延缓发货，但我们会竭尽全力将现货商品尽快送达您的手中。`;
	const noticeContent = ref(DEFAULT_NOTICE);
	const shadowStyle = ref({
		backgroundImage: "none",
		paddingTop: "0",
		marginTop: "0",

	});

	const applyGoodsData = data => {
		Object.assign(goods, {
			...data,
			id: Number(data.id)
		});
		setSelectedProduct(goods);

		const carousel = (data.carouselImages || []).map(url => resolveMediaUrl(url)).filter(Boolean);
		const detailImages = (data.detailImages || []).map(url => resolveMediaUrl(url)).filter(Boolean);
		const banners = carousel.length
			? carousel
			: (data.imageUrl ? [resolveMediaUrl(data.imageUrl)] : []);

		bannerList.splice(0, bannerList.length, ...banners.map(imageUrl => ({
			imageUrl
		})));

		detailImageList.value = detailImages.length
			? detailImages
			: banners;
		mainDetailImage.value = detailImageList.value[0] || '';
		subDetailImages.value = detailImageList.value.slice(1);

		noticeContent.value = toPlainText(data.detail) || DEFAULT_NOTICE;
	};

	onPageScroll(e => {
		if (e.scrollTop > 20) {
			isTop.value = true
		} else {
			isTop.value = false
		}
	});

	const syncCollectionStatus = async () => {
		const goodsId = Number(goods.id);
		if (!goodsId || !isLoggedIn()) {
			isCollected.value = false;
			return;
		}
		try {
			isCollected.value = await checkCollection(COLLECTION_TARGET.MALL_GOODS, goodsId);
		} catch (e) {
			isCollected.value = false;
		}
	};

	onLoad(async option => {
		const selected = getSelectedProduct();
		const goodsId = Number(option?.id || selected?.id);
		if (!goodsId) {
			return;
		}
		isCollected.value = false;
		try {
			const data = await fetchGoodsInfo(goodsId);
			applyGoodsData(data);
			await syncCollectionStatus();
		} catch (error) {
			if (selected) {
				applyGoodsData({
					...selected,
					id: Number(selected.id)
				});
				await syncCollectionStatus();
			}
		}
	});
	onShow(async () => {
		await syncCollectionStatus();
	});
	// 跳转下单
	const goOrderDet = () => {
		if (!ensureLoggedIn('/pages/index/orderDet')) {
			return;
		}
		uni.navigateTo({
			url: '/pages/index/orderDet'
		});
	};
	const previewBanner = index => {
		uni.previewImage({
			urls: bannerList.map(item => item.imageUrl),
			current: index || 0
		});
	};
	const previewDetail = index => {
		if (!detailImageList.value.length) {
			return;
		}
		uni.previewImage({
			urls: detailImageList.value,
			current: index || 0
		});
	};
	// 返回上一页
	const rightClick = () => {
		uni.navigateBack()
	};
	const goCustomerService = () => {
		openCustomerService({
			requireLogin: false
		});
	};
	const handleShare = async () => {
		if (!goods.id) {
			return;
		}
		await shareMallGoods(goods);
	};
	const collectGoods = async () => {
		if (!ensureLoggedIn('/pages/index/detail')) {
			return;
		}
		const goodsId = Number(goods.id);
		if (!goodsId) {
			return;
		}
		try {
			const collected = await toggleCollection(COLLECTION_TARGET.MALL_GOODS, goodsId);
			isCollected.value = collected;
			uni.showToast({
				title: collected ? '已加入收藏' : '已取消收藏',
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '操作失败',
				icon: 'none'
			});
		}
	};
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});

	// #ifdef MP-WEIXIN
	onShareAppMessage(() => ({
		title: goods.name || '精选好物',
		path: buildGoodsSharePath(goods.id),
		imageUrl: resolveMediaUrl(goods.imageUrl || '')
	}));
	// #endif
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.info {
		margin: 30rpx;

		.infoTitle {
			font-weight: bold;
			font-size: 32rpx;
			color: #FEF5ED;
		}

		.infoMoney {
			display: flex;
			align-items: center;

			text {
				font-weight: 500;
				font-size: 24rpx;
				color: #B9B9B9;
				margin-left: 20rpx;
			}

			.infoPrice {
				
				font-weight: 500;
				font-size: 28rpx;
				color: #FEF5ED;

				text {
					font-size: 38rpx;
				}
			}
		}

		.infoSale {
			font-weight: 400;
			font-size: 26rpx;
			color: #D1D1D1;
		}
	}

	.shopDetail {
		margin: 30rpx;
		padding: 30rpx 30rpx 15rpx;
		// height: 297rpx;
		background-image: url('/static/image/dianbg.png');
		background-size: 100% 100%;

		.shopDetail_title {
			font-weight: bold;
			font-size: 32rpx;
			color: #FEF5ED;
			padding-bottom: 20rpx;
		}

		.shopDetail_tit {
			font-weight: 500;
			font-size: 28rpx;
			color: #FEF5ED;
			padding-bottom: 15rpx;
		}
	}

	.infoDetail {
		margin: 30rpx;

		.infoDetail_title {
			font-weight: bold;
			font-size: 32rpx;
			color: #FEF5ED;
		}

		.infoDetail_image {
			text-align: center;
			margin-top: 30rpx;

			image {
				width: 100%;
				height: 632rpx;
				box-shadow: -4rpx 18rpx 101rpx 0rpx rgba(24, 22, 18, 0.4);

			}

		}

		.infoDetail_tit {
			font-weight: 500;
			font-size: 26rpx;
			color: #FFF8EA;
			line-height: 50rpx;

		}

		.infoDetail_tits {
			display: block;
			font-weight: 500;
			font-size: 24rpx;
			color: #FFF9EE;
			line-height: 40rpx;
			white-space: pre-wrap;
			word-break: break-all;
		}

		.infoDetail_images {
			display: flex;
			align-items: center;
			flex-wrap: wrap;
			justify-content: space-between;
			margin: 30rpx 20rpx;

			image {
				width: 296rpx;
				height: 357rpx;
				box-shadow: -4rpx 18rpx 101rpx 0rpx rgba(24, 22, 18, 0.4);
			}
		}
	}

	.taber {
		height: 129rpx;
		background: linear-gradient(0deg, #000000 0%, #1A1A1A 100%);
		padding: 0 24rpx;
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 99;
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;

		.taber-actions {
			display: flex;
			align-items: center;
			flex-shrink: 0;
		}

		.taberIcon {
			width: 96rpx;
			min-height: 88rpx;
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
			font-weight: 500;
			font-size: 22rpx;
			color: #FFF5E2;
			background: transparent;
			border: none;
			padding: 0;
			margin: 0;
			line-height: normal;
			box-sizing: border-box;

			:deep(.u-icon) {
				display: flex;
				justify-content: center;
			}

			&::after {
				display: none;
				border: none;
			}

			&__text {
				display: block;
				width: 100%;
				margin-top: 6rpx;
				text-align: center;
				font-size: 22rpx;
				color: #FFF5E2;
				line-height: 1.2;
				white-space: nowrap;
			}
		}

		.taberIcon-btn {
			height: auto;
			line-height: inherit;
			font-size: inherit;
			color: inherit;
		}

		.taberbtn {
			flex: 1;
			min-width: 0;
			height: 76rpx;
			background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
			border-radius: 38rpx;
			font-weight: bold;
			font-size: 28rpx;
			color: #2F2B24;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}
</style>

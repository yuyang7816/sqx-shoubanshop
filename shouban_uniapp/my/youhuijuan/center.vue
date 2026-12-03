<template>
	<view>
		<up-sticky :customNavHeight="0">
			<view class="boxTop">
				<view class="boxTop_tab">
					<view class="boxTop_title">可领取优惠券</view>
					<view class="boxTop_desc">领完即止</view>
				</view>
				<view class="boxTop_actions">
					<view class="boxTopLink" @click="goMyCoupons">我的优惠券</view>
					<view class="boxTopIcon" @click="showRule">
						<image src="/my/static/tipicon.png"></image>
						<text>说明</text>
					</view>
				</view>
			</view>
		</up-sticky>

		<view class="litbox">
			<view class="litboxIte" v-for="item in displayList" :key="item.id">
				<view class="litboxIte_data">{{ item.dateRange || '--' }}</view>
				<view class="litboxIte_price">
					<text class="litboxIte_priceUnit">￥</text>
					<text class="litboxIte_priceValue">{{ formatCouponAmount(item.amount) }}</text>
				</view>
				<view class="litboxIte_tit">满{{ item.threshold }}可使用</view>
				<view
					class="litboxIte_btn"
					:class="{ 'litboxIte_btn--disabled': receivingId === item.id }"
					@click="handleReceive(item)"
				>
					{{ receivingId === item.id ? '领取中...' : '立即领取' }}
				</view>
			</view>
		</view>

		<empty v-if="!displayList.length && !loading"></empty>

		<view v-if="!displayList.length && !loading" class="my-coupon-entry" @click="goMyCoupons">
			查看我的优惠券
		</view>

		<view v-if="ruleVisible" class="rule-mask" @click="closeRule">
			<view class="rule-dialog" @click.stop>
				<view class="rule-dialog__title">领券说明</view>
				<view class="rule-dialog__content">{{ ruleContent }}</view>
				<view class="rule-dialog__btn" @click="closeRule">我知道了</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh
	} from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchReceivableCoupons,
		receiveCoupon
	} from '@/common/mallApi.js';
	import {
		goLoginPage,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		formatCouponAmount,
		mapCouponDisplayItem
	} from '@/my/youhuijuan/couponFormat.js';

	const displayList = ref([]);
	const receivingId = ref(null);
	const loading = ref(false);
	const ruleVisible = ref(false);
	const ruleContent = ref('');

	const ensureLogin = () => {
		if (isLoggedIn()) {
			return true;
		}
		goLoginPage('/my/youhuijuan/center');
		return false;
	};

	const loadList = async () => {
		if (!ensureLogin()) {
			displayList.value = [];
			return;
		}
		loading.value = true;
		try {
			const coupons = await fetchReceivableCoupons();
			displayList.value = (coupons || []).map(item => mapCouponDisplayItem({
				...item,
				startTime: item.startTime,
				endTime: item.endTime
			}));
		} catch (error) {
			displayList.value = [];
		} finally {
			loading.value = false;
		}
	};

	onLoad(() => {
		if (!ensureLogin()) {
			return;
		}
		loadList();
	});

	onShow(() => {
		if (isLoggedIn()) {
			loadList();
		}
	});

	onPullDownRefresh(async () => {
		await loadList();
		uni.stopPullDownRefresh();
	});

	const showRule = () => {
		ruleContent.value = '领券中心仅展示当前可领取且您尚未领取的优惠券。领取成功后可在「我的优惠券」中使用。';
		ruleVisible.value = true;
	};

	const closeRule = () => {
		ruleVisible.value = false;
	};

	const goMyCoupons = () => {
		if (!ensureLogin()) {
			return;
		}
		uni.navigateTo({
			url: '/my/youhuijuan/index'
		});
	};

	const handleReceive = async item => {
		if (!ensureLogin() || receivingId.value || !item?.id) {
			return;
		}
		receivingId.value = item.id;
		try {
			await receiveCoupon(item.id);
			uni.showToast({
				title: '领取成功',
				icon: 'success'
			});
			displayList.value = displayList.value.filter(coupon => coupon.id !== item.id);
		} catch (error) {
			uni.showToast({
				title: error?.message || '领取失败',
				icon: 'none'
			});
		} finally {
			receivingId.value = null;
		}
	};
</script>

<style lang="scss">
	.boxTop {
		display: flex;
		align-items: center;
		margin: 0 30rpx 20rpx;
		background: #1A1A1A;

		.boxTop_tab {
			flex: 1;
		}

		.boxTop_title {
			font-weight: bold;
			font-size: 32rpx;
			color: #FFFFE8;
		}

		.boxTop_desc {
			margin-top: 6rpx;
			font-size: 22rpx;
			color: rgba(255, 248, 237, 0.65);
		}

		.boxTop_actions {
			display: flex;
			align-items: center;
			gap: 24rpx;
		}

		.boxTopLink {
			font-weight: 500;
			font-size: 24rpx;
			color: #FFF8ED;
		}

		.boxTopIcon {
			display: flex;
			align-items: center;

			image {
				width: 30rpx;
				height: 30rpx;
			}

			text {
				font-weight: 500;
				font-size: 24rpx;
				color: #FFF8ED;
				margin-left: 6rpx;
			}
		}
	}

	.litbox {
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
		margin: 0 30rpx;

		.litboxIte {
			width: 338rpx;
			height: 226rpx;
			background: url('/my/static/yhqbg.png');
			background-size: cover;
			margin-bottom: 20rpx;
		}

		.litboxIte_data,
		.litboxIte_price,
		.litboxIte_tit,
		.litboxIte_btn {
			padding-left: 30rpx;
		}

		.litboxIte_data {
			font-size: 22rpx;
			color: #36332E;
			padding: 8rpx 15rpx;
		}

		.litboxIte_price {
			display: flex;
			align-items: baseline;
			gap: 6rpx;
			margin-top: 20rpx;
			color: #2B2118;
			text-shadow: 0 2rpx 10rpx rgba(249, 230, 181, 0.16);
			font-weight: 800;

			.litboxIte_priceUnit {
				font-size: 34rpx;
				line-height: 1;
				color: #514A3F;
				background: linear-gradient(175deg, #FFFFFF 0%, #F9E6B5 100%);
				-webkit-background-clip: text;
				-webkit-text-fill-color: transparent;
			}

			.litboxIte_priceValue {
				font-size: 58rpx;
				line-height: 1;
				letter-spacing: 0;
				color: #514A3F;
				background: linear-gradient(175deg, #FFFFFF 0%, #F9E6B5 100%);
				-webkit-background-clip: text;
				-webkit-text-fill-color: transparent;
			}
		}

		.litboxIte_tit {
			font-size: 22rpx;
			color: #7E7E7E;
		}

		.litboxIte_btn {
			background: url('/my/static/yhqbtn.png');
			background-size: cover;
			width: 297rpx;
			height: 55rpx;
			font-size: 28rpx;
			color: #262C35;
			display: flex;
			align-items: center;
			justify-content: center;
			margin: 15rpx auto 0;
		}

		.litboxIte_btn--disabled {
			opacity: 0.65;
		}
	}

	.my-coupon-entry {
		margin: 20rpx auto 40rpx;
		width: 320rpx;
		height: 72rpx;
		line-height: 72rpx;
		text-align: center;
		border-radius: 36rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		font-size: 28rpx;
		font-weight: 600;
		color: #1A1A1A;
	}

	.rule-mask {
		position: fixed;
		left: 0;
		top: 0;
		width: 100%;
		height: 100%;
		padding: 0 48rpx;
		box-sizing: border-box;
		background: rgba(0, 0, 0, 0.68);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}

	.rule-dialog {
		width: 100%;
		padding: 36rpx 32rpx 32rpx;
		border-radius: 20rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.12);
		box-sizing: border-box;
	}

	.rule-dialog__title {
		text-align: center;
		font-size: 32rpx;
		font-weight: 700;
		color: #FFF8ED;
	}

	.rule-dialog__content {
		margin-top: 24rpx;
		font-size: 26rpx;
		line-height: 1.8;
		color: rgba(255, 248, 237, 0.82);
	}

	.rule-dialog__btn {
		margin-top: 32rpx;
		height: 80rpx;
		border-radius: 14rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		font-size: 28rpx;
		color: #1A1A1A;
		display: flex;
		align-items: center;
		justify-content: center;
	}
</style>

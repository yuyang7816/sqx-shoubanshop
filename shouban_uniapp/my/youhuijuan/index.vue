<template>
	<view>
		<up-sticky :customNavHeight="0">
			<view class="boxTop">
				<view class="boxTop_tab">
					<up-tabs :list="listTab" lineWidth="40" :lineColor="lineColor" :activeStyle="activeStyle"
						:inactiveStyle="inactiveStyle" itemStyle="height: 42px;" @click="click"
						:current="current"></up-tabs>
				</view>
				<view class="boxTopIcon" @click="showRule">
					<image src="/my/static/tipicon.png"></image>
					<text>说明</text>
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
					:class="{ 'litboxIte_btn--selected': selectMode && isCouponSelected(item) }"
					@click="useCoupon(item)"
				>{{ getCouponBtnText(item) }}</view>
			</view>
		</view>
		<empty v-if="!displayList.length"></empty>

		<view v-if="ruleVisible" class="rule-mask" @click="closeRule">
			<view class="rule-dialog" @click.stop>
				<view class="rule-dialog__title">优惠券说明</view>
				<view class="rule-dialog__content">{{ ruleContent }}</view>
				<view class="rule-dialog__btn" @click="closeRule">我知道了</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive
	} from 'vue';
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		smartNavigate
	} from '@/common/navigate.js';
	import {
		fetchCouponList,
		fetchUsableCoupons,
		getSelectedCoupon,
		setSelectedCoupon
	} from '@/common/mallApi.js';
	import {
		formatCouponAmount,
		mapCouponDisplayItem
	} from '@/my/youhuijuan/couponFormat.js';

	const listTab = reactive([{
		name: '可使用'
	}, {
		name: '已使用'
	}, {
		name: '不可用'
	}]);
	const current = ref(0);
	const displayList = ref([]);
	const selectMode = ref(false);
	const selectGoodsAmount = ref(0);
	const selectedCouponId = ref('');
	const ruleVisible = ref(false);
	const lineColor = ref('linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%)');
	const activeStyle = ref({
		color: '#FFFFE8',
		fontWeight: 'bold',
		fontSize: '32rpx',
		transform: 'scale(1.05)'
	});
	const inactiveStyle = ref({
		color: '#FFFFE8',
		transform: 'scale(1)',
		fontSize: '28rpx',
	});

	const statusMap = [0, 1, 2];
	const ruleContent = ref('');

	const refreshSelectedCoupon = () => {
		const coupon = getSelectedCoupon();
		selectedCouponId.value = coupon?.id != null ? String(coupon.id) : '';
	};

	const loadList = async () => {
		try {
			if (selectMode.value && current.value === 0) {
				const coupons = await fetchUsableCoupons(selectGoodsAmount.value || 0);
				displayList.value = coupons.map(mapCouponDisplayItem);
				return;
			}
			const coupons = await fetchCouponList(statusMap[current.value]);
			displayList.value = coupons.map(mapCouponDisplayItem);
		} catch (error) {
			displayList.value = [];
		}
	};

	const isCouponSelected = item => !!selectedCouponId.value && String(item.id) === selectedCouponId.value;

	const getCouponBtnText = item => {
		if (!selectMode.value) {
			return '立即使用';
		}
		return isCouponSelected(item) ? '取消选择' : '选择';
	};

	onLoad(option => {
		selectMode.value = option.mode === 'select';
		selectGoodsAmount.value = Number(option.amount) || 0;
	});
	onShow(() => {
		refreshSelectedCoupon();
		loadList();
	});

	const click = item => {
		current.value = item.index;
		loadList();
	};
	const showRule = () => {
		ruleContent.value = selectMode.value ?
			'仅展示当前订单可用的优惠券。已选中的券可点击「取消选择」后返回确认页，实付金额将重新计算。' :
			'可使用优惠券需在有效期内且满足满减门槛；已使用/不可用券可在对应 Tab 查看。';
		ruleVisible.value = true;
	};
	const closeRule = () => {
		ruleVisible.value = false;
	};
	const useCoupon = item => {
		if (selectMode.value) {
			if (isCouponSelected(item)) {
				setSelectedCoupon(null);
			} else {
				setSelectedCoupon(item);
			}
			uni.navigateBack();
			return;
		}
		smartNavigate('/pages/Mall/index');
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

			&--selected {
				opacity: 0.92;
			}
		}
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

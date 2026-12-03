<template>
	<view class="order-page">
		<up-sticky :customNavHeight="0">
			<view class="tabTop">
				<up-tabs :list="listTab" lineWidth="30" :lineColor="lineColor" :activeStyle="activeStyle"
					:inactiveStyle="inactiveStyle" itemStyle="height: 42px;" @click="click" :current="current"></up-tabs>
			</view>
		</up-sticky>

		<view class="orderInfo" v-if="displayList.length">
			<view class="InfoIte" v-for="item in displayList" :key="item.id" @click="goDetail(item.id)">
				<view class="InfoIte_it">
					<image :src="item.goodsImage" mode="aspectFill"></image>
					<view class="InfoIte_itCot">
						<view class="InfoIte_itCot_title">{{ item.goodsName }}</view>
						<view class="InfoIte_itCot_tags" v-if="item.refundStatus != null && item.refundStatus !== ''">
							<text class="InfoIte_itCot_tag">{{ refundStatusText(item) }}</text>
						</view>
						<view class="flex justify-between margin-top-xs">
							<view class="InfoIte_itCot_tit">单价：¥<text>{{ item.price }}</text></view>
							<view class="InfoIte_itCot_tit">运费：¥<text>{{ item.freight }}</text></view>
						</view>
						<view class="flex justify-between margin-top-xs">
							<view class="InfoIte_itCot_tit">数量 {{ item.quantity }} 件</view>
							<view class="InfoIte_itCot_tits">合计：¥<text>{{ item.totalAmount }}</text></view>
						</view>
					</view>
				</view>
				<view class="flex align-center justify-between margin-top">
					<view class="statuName">{{ statusText(item.status) }}</view>
					<view class="flex action-row">
						<view
							v-for="action in actionList(item)"
							:key="action.key"
							class="btnbai"
							:class="{ 'btnbai--disabled': actionLoading }"
							@click.stop="handleAction(item, action.key)"
						>
							{{ action.label }}
						</view>
						<view
							v-if="showDetailButton(item)"
							class="btnbai"
							@click.stop="goDetail(item.id)"
						>查看详情</view>
					</view>
				</view>
			</view>
		</view>
		<view v-else>
			<empty></empty>
		</view>

		<AppModalHost />
		<PayMethodPickerHost />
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
		fetchOrderPage,
		confirmOrder,
		cancelOrder,
		remindShip
	} from '@/common/mallApi.js';
	import {
		confirmCancelOrder,
		getCancelSuccessTip
	} from '@/common/orderAction.js';
	import {
		requestPayment,
		PAY_BUSINESS_TYPE,
		isPayCompleted,
		isPayPending,
		PAY_PENDING_TIP
	} from '@/common/payment.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';
	import {
		formatOrderStatus,
		formatRefundStatus,
		canCancelOrder,
		canApplyRefund,
		canRemindShip,
		canConfirmOrder,
		canPayOrder,
		canViewOrderLogistics
	} from '@/common/orderFormat.js';

	const listTab = reactive([{
		name: '全部'
	}, {
		name: '待发货'
	}, {
		name: '已发货'
	}, {
		name: '售后'
	}]);
	const current = ref(0);
	const displayList = ref([]);
	const actionLoading = ref(false);
	const lineColor = ref('linear-gradient(90deg, rgba(245, 182, 76, 0) 0%, #F5B64C 50%, rgba(245, 182, 76, 0) 100%)');
	const activeStyle = ref({
		color: '#FFF0CF',
		fontWeight: 'bold',
		fontSize: '32rpx',
		transform: 'scale(1.05)'
	});
	const inactiveStyle = ref({
		color: 'rgba(255, 240, 207, 0.58)',
		transform: 'scale(1)',
		fontSize: '28rpx',
	});

	const statusMap = {
		0: null,
		1: 1,
		2: 2,
		3: null
	};

	const loadOrders = async () => {
		try {
			const result = await fetchOrderPage({
				page: 1,
				limit: 50,
				status: statusMap[current.value]
			});
			let records = result.records || [];
			records = records.filter(item => item.status !== 4);
			if (current.value === 3) {
				records = records.filter(item => item.refundStatus != null || item.status === 5 || item.status === 6);
			}
			displayList.value = records;
		} catch (error) {
			displayList.value = [];
		}
	};

	onLoad(option => {
		if (option.status !== undefined) {
			current.value = Number(option.status);
		}
	});
	onShow(() => {
		loadOrders();
	});

	const click = item => {
		current.value = item.index;
		loadOrders();
	};

	const statusText = status => formatOrderStatus(status);
	const refundStatusText = item => formatRefundStatus(item.refundStatus, item.refundStatusText);

	const actionList = item => {
		const actions = [];
		if (canPayOrder(item)) {
			actions.push({
				key: 'pay',
				label: '去支付'
			});
		}
		if (canCancelOrder(item)) {
			actions.push({
				key: 'cancel',
				label: '取消订单',
				ghost: true
			});
		}
		if (canRemindShip(item)) {
			actions.push({
				key: 'remind',
				label: '提醒发货',
				ghost: true
			});
		}
		if (canApplyRefund(item)) {
			actions.push({
				key: 'refund',
				label: '申请售后',
				ghost: true
			});
		}
		if (canConfirmOrder(item)) {
			actions.push({
				key: 'confirm',
				label: '确认收货'
			});
		}
		if (canViewOrderLogistics(item)) {
			actions.push({
				key: 'logistics',
				label: '查看物流',
				ghost: true
			});
		}
		return actions;
	};

	/** 操作按钮较多时不展示「查看详情」，点击卡片仍可进入详情 */
	const showDetailButton = item => actionList(item).length < 2;

	const handleAction = async (item, key) => {
		if (actionLoading.value) {
			return;
		}
		actionLoading.value = true;
		try {
			if (key === 'pay') {
				const payResult = await requestPayment({
					amount: item.payAmount ?? item.totalAmount,
					orderNo: item.orderNo,
					businessType: PAY_BUSINESS_TYPE.MALL_ORDER,
					redirectUrl: `/my/order/detail?id=${item.id}`
				});
				if (isPayPending(payResult)) {
					uni.showToast({
						title: PAY_PENDING_TIP,
						icon: 'none'
					});
					return;
				}
				if (!isPayCompleted(payResult)) {
					return;
				}
				uni.showToast({
					title: '支付成功',
					icon: 'success'
				});
				loadOrders();
				return;
			}
			if (key === 'cancel') {
				const previousStatus = item.status;
				const confirmed = await confirmCancelOrder(previousStatus);
				if (!confirmed) {
					return;
				}
				uni.showLoading({
					title: '处理中...',
					mask: true
				});
				await cancelOrder(item.id);
				uni.showToast({
					title: getCancelSuccessTip(previousStatus),
					icon: 'none'
				});
				loadOrders();
				return;
			}
			if (key === 'remind') {
				await remindShip(item.id);
				uni.showToast({
					title: '已提醒商家尽快发货',
					icon: 'none'
				});
				loadOrders();
				return;
			}
			if (key === 'refund') {
				uni.navigateTo({
					url: `/my/order/refundApply?orderId=${item.id}`
				});
				return;
			}
			if (key === 'confirm') {
				await confirmOrder(item.id);
				uni.showToast({
					title: '已确认收货',
					icon: 'none'
				});
				loadOrders();
				return;
			}
			if (key === 'logistics') {
				uni.navigateTo({
					url: `/my/order/logistics?id=${item.id}&type=order`
				});
			}
		} catch (error) {
			if (error?.message === '已取消支付') {
				return;
			}
			uni.showToast({
				title: error.message || '操作失败',
				icon: 'none'
			});
		} finally {
			actionLoading.value = false;
			uni.hideLoading();
		}
	};

	const goDetail = id => {
		uni.navigateTo({
			url: `/my/order/detail?id=${id}`
		});
	};
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.order-page {
		min-height: 100vh;
		background: #1A1A1A;
	}

	.tabTop {
		background: #1A1A1A;
	}

	.orderInfo {
		.InfoIte {
			margin: 20rpx 30rpx;
			background: #202324;
			border-radius: 16rpx;
			padding: 30rpx;
		}

		.InfoIte_it {
			display: flex;
			border-bottom: 1px solid rgba(255, 255, 255, 0.2);
			padding-bottom: 27rpx;

			image {
				width: 142rpx;
				height: 142rpx;
				background: #FFFFFF;
				border-radius: 8rpx;
				flex-shrink: 0;
			}

			.InfoIte_itCot {
				flex: 1;
				margin-left: 20rpx;
			}

			.InfoIte_itCot_title {
				font-weight: bold;
				font-size: 32rpx;
				color: #FFF0CF;
			}

			.InfoIte_itCot_tags {
				margin-top: 10rpx;
			}

			.InfoIte_itCot_tag {
				display: inline-flex;
				align-items: center;
				max-width: 100%;
				padding: 4rpx 12rpx;
				border-radius: 999rpx;
				background: rgba(243, 182, 77, 0.16);
				font-size: 22rpx;
				line-height: 1.4;
				color: #fff0cf;
				word-break: break-all;
			}

			.InfoIte_itCot_tit,
			.InfoIte_itCot_tits {
				font-size: 24rpx;
				color: #FFF8EA;
			}
		}

		.statuName {
			font-size: 26rpx;
			color: #FFF0CF;
			flex-shrink: 0;
		}

		.action-row {
			flex-wrap: wrap;
			justify-content: flex-end;
			gap: 16rpx;
		}

		.btnbai {
			min-width: 140rpx;
			height: 65rpx;
			padding: 0 18rpx;
			background-image: url('/static/image/btnbg.png');
			background-size: 100% 100%;
			display: flex;
			align-items: center;
			justify-content: center;
			font-weight: bold;
			font-size: 24rpx;
			color: #685845;
			box-sizing: border-box;
		}

		.btnbai--disabled {
			opacity: 0.55;
			pointer-events: none;
		}

	}
</style>

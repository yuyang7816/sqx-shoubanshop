<template>
	<view v-if="order" class="order-detail-page">
		<view class="orderState">
			<view class="stateInfo">
				<view class="stateInfo_tag">订单状态</view>
				<view class="stateInfo_title">{{ statusText }}</view>
				<view class="stateInfo_tit">{{ statusDesc }}</view>
			</view>
			<image class="orderState_image" src="/my/static/order.png" mode="widthFix"></image>
		</view>

		<view class="refund-banner" v-if="order.refundStatus != null && order.refundStatus !== ''">
			<view class="refund-banner__title">{{ refundStatusText }}</view>
			<view class="refund-banner__desc" v-if="order.refundReason">申请原因：{{ order.refundReason }}</view>
			<view class="refund-banner__desc" v-if="order.refundStatus === 2 && order.refundAuditRemark">
				拒绝原因：{{ order.refundAuditRemark }}
			</view>
		</view>

		<view class="addbox" v-if="order.address">
			<view class="section-title">收货信息</view>
			<view class="addbox_tit">
				{{ order.address.name }} <text>{{ maskPhone(order.address.phone) }}</text>
			</view>
			<view class="addbox_tits">{{ order.address.province }}{{ order.address.city }}{{ order.address.district }}{{ order.address.detail }}</view>
		</view>

		<view class="info">
			<view class="section-title">商品信息</view>
			<view class="infoIte">
				<image :src="order.goodsImage" mode="aspectFill"></image>
				<view class="infoIte_Cot">
					<view class="infoIte_CotTitle">{{ order.goodsName }}</view>
					<view class="infoIte_metaRow">
						<view class="infoIte_CotTit">数量 {{ order.quantity }} 件</view>
						<view class="infoIte_CotTit">单价：¥{{ formatAmount(order.price) }}</view>
					</view>
				</view>
			</view>

			<view class="price-summary">
				<view class="infoItem infoItem--first">
					<view class="infoItems_tit">商品金额</view>
					<view class="infoItems_tit infoItems_tit--value">¥<text>{{ goodsAmount }}</text></view>
				</view>
				<view class="infoItem">
					<view class="infoItems_tit">商品优惠</view>
					<view class="infoItems_tit infoItems_tit--discount">-¥{{ formatAmount(order.discount || 0) }}</view>
				</view>
				<view class="infoItem">
					<view class="infoItems_tit">运费</view>
					<view class="infoItems_tit infoItems_tit--value">¥{{ formatAmount(order.freight) }}</view>
				</view>
				<view class="infoItem" v-if="order.plusCoinUsed">
					<view class="infoItems_tit">PLUS币抵扣</view>
					<view class="infoItems_tit infoItems_tit--discount">-{{ order.plusCoinUsed }}币（-¥{{ formatAmount(order.plusCoinDeduct) }}）</view>
				</view>
				<view class="infoItems padding-bottom-xs">
					<view class="infoItems_tit">实付款</view>
					<view class="infoItems_tits">¥<text>{{ formatAmount(order.totalAmount) }}</text></view>
				</view>
			</view>
		</view>

		<view class="orderinfo">
			<view class="section-title">订单信息</view>
			<view class="orderinfo_Ite">
				<view class="orderinfo_label">订单编号</view>
				<view class="orderinfo_value orderinfo_value--copy">
					<text>{{ order.orderNo }}</text>
				<view class="copy" @click="copyOrderNumber">复制</view>
				</view>
			</view>
			<view class="orderinfo_Ite">
				<view class="orderinfo_label">创建时间</view>
				<text class="orderinfo_value">{{ order.createTime }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.payTime">
				<view class="orderinfo_label">付款时间</view>
				<text class="orderinfo_value">{{ order.payTime }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.payType">
				<view class="orderinfo_label">支付方式</view>
				<text class="orderinfo_value">{{ payTypeText }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.deliveryType">
				<view class="orderinfo_label">配送方式</view>
				<text class="orderinfo_value">{{ deliveryTypeText }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.expressCompany">
				<view class="orderinfo_label">物流公司</view>
				<text class="orderinfo_value">{{ order.expressCompany }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.expressNo">
				<view class="orderinfo_label">物流单号</view>
				<text class="orderinfo_value">{{ order.expressNo }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.shipTime">
				<view class="orderinfo_label">发货时间</view>
				<text class="orderinfo_value">{{ order.shipTime }}</text>
			</view>
			<view class="orderinfo_Ite" v-if="order.finishTime">
				<view class="orderinfo_label">完成时间</view>
				<text class="orderinfo_value">{{ order.finishTime }}</text>
			</view>
		</view>

		<view class="action-bar">
			<view
				v-for="action in actionList"
				:key="action.key"
				class="btnbai"
				:class="{ 'btnbai--disabled': actionLoading }"
				@click="handleAction(action.key)"
			>
				{{ action.label }}
			</view>
		</view>

		<AppModalHost />
		<PayMethodPickerHost />
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue';
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app';
	import {
		fetchOrderInfo,
		confirmOrder,
		cancelOrder,
		remindShip
	} from '@/common/mallApi.js';
	import {
		requestPayment,
		PAY_BUSINESS_TYPE,
		isPayCompleted,
		isPayPending,
		PAY_PENDING_TIP
	} from '@/common/payment.js';
	import {
		confirmCancelOrder,
		getCancelSuccessTip
	} from '@/common/orderAction.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';
	import {
		formatOrderPayType,
		formatOrderStatus,
		formatRefundStatus,
		formatDeliveryType,
		canCancelOrder,
		canApplyRefund,
		canViewOrderLogistics,
		canRemindShip,
		canConfirmOrder,
		canPayOrder
	} from '@/common/orderFormat.js';

	const order = ref(null);
	const orderId = ref('');
	const actionLoading = ref(false);

	const statusText = computed(() => formatOrderStatus(order.value?.status));
	const payTypeText = computed(() => formatOrderPayType(order.value?.payType));
	const deliveryTypeText = computed(() => formatDeliveryType(order.value?.deliveryType));
	const refundStatusText = computed(() => formatRefundStatus(
		order.value?.refundStatus,
		order.value?.refundStatusText
	));

	const formatAmount = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const goodsAmount = computed(() => formatAmount(Number(order.value?.price || 0) * Number(order.value?.quantity || 0)));

	const statusDesc = computed(() => {
		if (order.value?.refundStatus === 0) {
			return '售后申请已提交，请等待商家审核';
		}
		if (order.value?.status === 2) {
			return '你的宝贝在路上啦~';
		}
		if (order.value?.status === 3) {
			return '交易已完成，欢迎再次购买';
		}
		if (order.value?.status === 0) {
			return '请尽快完成支付';
		}
		if (order.value?.status === 4) {
			return '订单已取消';
		}
		return '商家正在为你备货';
	});

	const actionList = computed(() => {
		const current = order.value;
		if (!current) {
			return [];
		}
		const actions = [];
		if (canPayOrder(current)) {
			actions.push({
				key: 'pay',
				label: '去支付'
			});
		}
		if (canCancelOrder(current)) {
			actions.push({
				key: 'cancel',
				label: '取消订单',
				ghost: true
			});
		}
		if (canRemindShip(current)) {
			actions.push({
				key: 'remind',
				label: '提醒发货',
				ghost: true
			});
		}
		if (canApplyRefund(current)) {
			actions.push({
				key: 'refund',
				label: '申请售后',
				ghost: true
			});
		}
		if (canViewOrderLogistics(current)) {
			actions.push({
				key: 'logistics',
				label: '查看物流',
				ghost: true
			});
		}
		if (canConfirmOrder(current)) {
			actions.push({
				key: 'confirm',
				label: '确认收货'
			});
		}
		return actions;
	});

	onLoad(option => {
		orderId.value = option.id || '';
	});

	onShow(async () => {
		if (!orderId.value) {
			return;
		}
		try {
			order.value = await fetchOrderInfo(orderId.value);
		} catch (error) {
			order.value = null;
		}
	});

	const reloadOrder = async () => {
		order.value = await fetchOrderInfo(orderId.value);
	};

	const maskPhone = phone => String(phone || '').replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');

	const copyOrderNumber = () => {
		uni.setClipboardData({
			data: String(order.value.orderNo),
			success: () => {
				uni.showToast({
					title: '复制成功',
					icon: 'success'
				});
			}
		});
	};

	const handleAction = async key => {
		if (!order.value || actionLoading.value) {
			return;
		}
		actionLoading.value = true;
		try {
			if (key === 'pay') {
				const payResult = await requestPayment({
					amount: order.value.payAmount,
					orderNo: order.value.orderNo,
					businessType: PAY_BUSINESS_TYPE.MALL_ORDER,
					redirectUrl: `/my/order/detail?id=${orderId.value}`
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
				await reloadOrder();
				uni.showToast({
					title: '支付成功',
					icon: 'success'
				});
				return;
			}
			if (key === 'cancel') {
				const previousStatus = order.value.status;
				const confirmed = await confirmCancelOrder(previousStatus);
				if (!confirmed) {
					return;
				}
				uni.showLoading({
					title: '处理中...',
					mask: true
				});
				await cancelOrder(order.value.id);
				await reloadOrder();
				uni.showToast({
					title: getCancelSuccessTip(previousStatus),
					icon: 'none'
				});
				return;
			}
			if (key === 'remind') {
				await remindShip(order.value.id);
				await reloadOrder();
				uni.showToast({
					title: '已提醒商家尽快发货',
					icon: 'none'
				});
				return;
			}
			if (key === 'refund') {
				uni.navigateTo({
					url: `/my/order/refundApply?orderId=${order.value.id}`
				});
				return;
			}
			if (key === 'logistics') {
				uni.navigateTo({
					url: `/my/order/logistics?id=${order.value.id}&type=order`
				});
				return;
			}
			if (key === 'confirm') {
				await confirmOrder(order.value.id);
				await reloadOrder();
				uni.showToast({
					title: '已确认收货',
					icon: 'none'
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
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.order-detail-page {
		padding-bottom: calc(150rpx + env(safe-area-inset-bottom, 0px));
	}

	.orderState,
	.addbox,
	.info,
	.orderinfo,
	.refund-banner {
		margin: 20rpx 30rpx;
	}

	.orderState {
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		min-height: 220rpx;
		padding: 10rpx 8rpx 8rpx 0;
		background: transparent;
		border: none;
		box-sizing: border-box;
	}

	.orderState_image {
		width: 200rpx;
		flex-shrink: 0;
		opacity: 0.98;
	}

	.stateInfo {
		flex: 1;
		min-width: 0;
		padding: 0 0 18rpx 14rpx;
	}

	.stateInfo_tag {
		display: inline-flex;
		align-items: center;
		padding: 6rpx 16rpx;
		border-radius: 999rpx;
		background: rgba(255, 240, 207, 0.12);
		font-size: 20rpx;
		color: rgba(255, 240, 207, 0.88);
		margin-bottom: 18rpx;
	}

	.stateInfo_title {
		font-weight: 800;
		font-size: 40rpx;
		color: #FFF0CF;
		line-height: 1.15;
	}

	.stateInfo_tit {
		margin-top: 12rpx;
		font-size: 22rpx;
		line-height: 1.5;
		color: rgba(245, 238, 225, 0.9);
		max-width: 220rpx;
	}

	.refund-banner {
		background: rgba(243, 182, 77, 0.12);
		border: 1rpx solid rgba(243, 182, 77, 0.28);
		border-radius: 18rpx;
		padding: 24rpx;
		color: #fff8ea;
	}

	.refund-banner__title {
		font-size: 28rpx;
		font-weight: 700;
		color: #FFF0CF;
	}

	.refund-banner__desc {
		margin-top: 10rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: rgba(255, 248, 234, 0.78);
	}

	.addbox,
	.info,
	.orderinfo {
		background: linear-gradient(180deg, rgba(34, 36, 38, 0.98) 0%, rgba(29, 31, 33, 0.98) 100%);
		padding: 26rpx;
		border-radius: 18rpx;
		border: 1rpx solid rgba(255, 248, 234, 0.06);
		color: #fff8ea;
		box-sizing: border-box;
		box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.12);
	}

	.section-title {
		margin-bottom: 22rpx;
		font-size: 28rpx;
		font-weight: 700;
		color: #fff0cf;
		line-height: 1.2;
	}

	.addbox_tit {
		font-size: 30rpx;
		font-weight: 700;
		color: #fff8ea;

		text {
			margin-left: 12rpx;
			font-size: 26rpx;
			font-weight: 500;
			color: rgba(255, 248, 234, 0.78);
		}
	}

	.addbox_tits {
		margin-top: 14rpx;
		font-size: 25rpx;
		line-height: 1.7;
		color: rgba(255, 248, 234, 0.74);
	}

	.infoIte {
		display: flex;
		align-items: flex-start;

		image {
			width: 142rpx;
			height: 142rpx;
			border-radius: 14rpx;
			flex-shrink: 0;
			background: rgba(255, 248, 234, 0.06);
		}
	}

	.infoIte_Cot {
		flex: 1;
		margin-left: 20rpx;
		min-width: 0;
	}

	.infoIte_CotTitle {
		font-size: 28rpx;
		line-height: 1.5;
		font-weight: 600;
		color: #fff8ea;
	}

	.infoIte_metaRow {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		margin-top: 18rpx;
	}

	.infoIte_CotTit {
		font-size: 24rpx;
		line-height: 1.4;
		color: rgba(255, 248, 234, 0.72);
	}

	.price-summary {
		margin-top: 28rpx;
		padding-top: 22rpx;
		border-top: 1rpx solid rgba(255, 248, 234, 0.08);
	}

	.infoItem,
	.infoItems,
	.orderinfo_Ite {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 20rpx;
		gap: 20rpx;
	}

	.infoItem--first {
		margin-top: 0;
	}

	.infoItems_tit {
		font-size: 25rpx;
		color: rgba(255, 248, 234, 0.72);
		line-height: 1.4;
	}

	.infoItems_tit--value {
		color: #fff8ea;

		text {
			font-size: 31rpx;
			font-weight: 700;
			margin-left: 4rpx;
		}
	}

	.infoItems_tit--discount {
		color: #f0c675;
	}

	.infoItems_tits {
		font-size: 28rpx;
		font-weight: 700;
		color: #fff0cf;
		line-height: 1.2;

		text {
			font-size: 40rpx;
			margin-left: 4rpx;
		}
	}

	.orderinfo_Ite {
		padding: 18rpx 0;
		margin-top: 0;
		border-top: 1rpx solid rgba(255, 248, 234, 0.06);
	}

	.orderinfo_Ite:first-of-type {
		padding-top: 0;
		border-top: none;
	}

	.orderinfo_label {
		flex-shrink: 0;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.62);
	}

	.orderinfo_value {
		flex: 1;
		text-align: right;
		font-size: 24rpx;
		line-height: 1.5;
		color: #fff8ea;
		word-break: break-all;
	}

	.orderinfo_value--copy {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		gap: 12rpx;
	}

	.copy {
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 240, 207, 0.12);
		border: 1rpx solid rgba(255, 240, 207, 0.18);
		font-size: 22rpx;
		color: #fff0cf;
		line-height: 1.2;
	}

	.action-bar {
		display: flex;
		flex-wrap: wrap;
		justify-content: flex-end;
		gap: 18rpx;
		margin: 32rpx 30rpx 0;
		padding: 24rpx 0 0;
		border-top: 1rpx solid rgba(255, 248, 234, 0.08);
	}

	.btnbai {
		min-width: 165rpx;
		height: 72rpx;
		padding: 0 28rpx;
		background-image: url('/static/image/btnbg.png');
		background-size: 100% 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-weight: 700;
		font-size: 26rpx;
		color: #685845;
		box-sizing: border-box;
	}

	.btnbai--disabled {
		opacity: 0.55;
		pointer-events: none;
	}

</style>

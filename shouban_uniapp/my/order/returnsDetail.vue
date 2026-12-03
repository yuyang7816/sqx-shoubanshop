<template>
	<view v-if="refund" class="detail-page">
		<view class="orderState">
			<view class="stateInfo">
				<view class="stateInfo_tag">售后状态</view>
				<view class="stateInfo_title">{{ refund.statusText || formatRefundStatus(refund.status) }}</view>
				<view class="stateInfo_tit">{{ statusDesc }}</view>
			</view>
			<image class="orderState_image" src="/my/static/order.png" mode="widthFix"></image>
		</view>

		<view class="addbox" v-if="refund.address">
			<view class="section-title">收货信息</view>
			<view class="addbox_tit">{{ refund.address.name }} <text>{{ maskPhone(refund.address.phone) }}</text></view>
			<view class="addbox_tits">{{ refund.address.province }}{{ refund.address.city }}{{ refund.address.district }}{{ refund.address.detail }}</view>
		</view>

		<view class="info">
			<view class="section-title">商品信息</view>
			<view class="infoIte">
				<image :src="refund.goodsImage || '/static/image/index/default.png'" mode="aspectFill"></image>
				<view class="infoIte_Cot">
					<view class="infoIte_CotTitle">{{ refund.goodsName }}</view>
					<view class="infoIte_metaRow">
						<view class="infoIte_CotTit">数量 {{ refund.quantity || 0 }} 件</view>
						<view class="infoIte_CotTit">单价：¥{{ formatAmount(refund.price) }}</view>
					</view>
				</view>
			</view>
			<view class="price-summary">
				<view class="infoItem"><view class="infoItems_tit">商品金额</view><view class="infoItems_tit">¥{{ formatAmount(refund.goodsAmount) }}</view></view>
				<view class="infoItem"><view class="infoItems_tit">商品优惠</view><view class="infoItems_tit infoItems_tit--discount">-¥{{ formatAmount(refund.couponAmount) }}</view></view>
				<view class="infoItem"><view class="infoItems_tit">运费</view><view class="infoItems_tit">¥{{ formatAmount(refund.freightAmount) }}</view></view>
				<view class="infoItem"><view class="infoItems_tit">实付款</view><view class="infoItems_tits">¥{{ formatAmount(refund.payAmount) }}</view></view>
				<view class="infoItem"><view class="infoItems_tit">退款金额</view><view class="infoItems_tits">¥{{ formatAmount(refund.refundAmount) }}</view></view>
			</view>
		</view>

		<view class="orderinfo">
			<view class="section-title">售后信息</view>
			<view class="orderinfo_Ite">
				<view class="orderinfo_label">售后单号</view>
				<view class="orderinfo_main">
					<text class="orderinfo_value">{{ refund.refundNo }}</text>
					<view class="copy-btn" @click="copyText(refund.refundNo)">复制</view>
				</view>
			</view>
			<view class="orderinfo_Ite">
				<view class="orderinfo_label">订单编号</view>
				<view class="orderinfo_main">
					<text class="orderinfo_value">{{ refund.orderNo }}</text>
					<view class="copy-btn" @click="copyText(refund.orderNo)">复制</view>
				</view>
			</view>
			<view class="orderinfo_Ite" v-if="refund.payTypeLabel"><view class="orderinfo_label">支付方式</view><text class="orderinfo_value">{{ refund.payTypeLabel }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.reason"><view class="orderinfo_label">申请原因</view><text class="orderinfo_value">{{ refund.reason }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.description"><view class="orderinfo_label">问题描述</view><text class="orderinfo_value">{{ refund.description }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.auditRemark"><view class="orderinfo_label">审核备注</view><text class="orderinfo_value">{{ refund.auditRemark }}</text></view>
			<view class="orderinfo_Ite"><view class="orderinfo_label">申请时间</view><text class="orderinfo_value">{{ refund.createTime }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.auditTime"><view class="orderinfo_label">审核时间</view><text class="orderinfo_value">{{ refund.auditTime }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.refundTime"><view class="orderinfo_label">退款时间</view><text class="orderinfo_value">{{ refund.refundTime }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.payTime"><view class="orderinfo_label">支付时间</view><text class="orderinfo_value">{{ refund.payTime }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.shipTime"><view class="orderinfo_label">发货时间</view><text class="orderinfo_value">{{ refund.shipTime }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.expressCompany"><view class="orderinfo_label">物流公司</view><text class="orderinfo_value">{{ refund.expressCompany }}</text></view>
			<view class="orderinfo_Ite" v-if="refund.expressNo">
				<view class="orderinfo_label">物流单号</view>
				<view class="orderinfo_main">
					<text class="orderinfo_value">{{ refund.expressNo }}</text>
					<view class="copy-btn" @click="copyText(refund.expressNo)">复制</view>
				</view>
			</view>
		</view>

		<view class="action-bar">
			<view class="btnbai" @click="goOrderDetail">订单详情</view>
			<view v-if="canViewRefundLogistics(refund)" class="btnbai" @click="goLogistics">查看物流</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed } from 'vue';
	import { onLoad, onShow } from '@dcloudio/uni-app';
	import { fetchRefundInfo } from '@/common/mallApi.js';
	import {
		formatRefundStatus,
		formatDeliveryType,
		canViewRefundLogistics
	} from '@/common/orderFormat.js';

	const refund = ref(null);
	const refundId = ref('');

	const statusDesc = computed(() => {
		if (refund.value?.status === 0) return '售后申请已提交，请等待审核';
		if (refund.value?.status === 1) return '售后已通过，退款处理中';
		if (refund.value?.status === 2) return '售后申请未通过';
		if (refund.value?.status === 3) return '退款已完成';
		return '售后处理中';
	});

	const formatAmount = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const maskPhone = phone => String(phone || '').replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');

	const loadDetail = async () => {
		if (!refundId.value) return;
		try {
			refund.value = await fetchRefundInfo(refundId.value);
		} catch (error) {
			refund.value = null;
		}
	};

	onLoad(option => { refundId.value = option.id || ''; });
	onShow(loadDetail);

	const goOrderDetail = () => {
		if (!refund.value?.orderId) return;
		uni.navigateTo({ url: `/my/order/detail?id=${refund.value.orderId}` });
	};

	const goLogistics = () => {
		if (!refund.value?.orderId) return;
		uni.navigateTo({ url: `/my/order/logistics?id=${refund.value.orderId}&type=order` });
	};

	const copyText = value => {
		const text = String(value || '').trim();
		if (!text) return;
		uni.setClipboardData({
			data: text,
			success: () => {
				uni.showToast({ title: '复制成功', icon: 'success' });
			}
		});
	};
</script>

<style lang="scss">
	page { background: #071015; }
	.detail-page { padding-bottom: calc(140rpx + env(safe-area-inset-bottom)); }
	.orderState, .addbox, .info, .orderinfo {
		margin: 20rpx 30rpx;
		background: #202324;
		border-radius: 16rpx;
		padding: 30rpx;
		color: #fff8ea;
	}
	.orderState {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}
	.orderState_image {
		width: 128rpx;
		flex: 0 0 128rpx;
		margin-left: 24rpx;
	}
	.stateInfo_tag { font-size: 24rpx; color: rgba(255,248,234,.68); }
	.stateInfo_title { margin-top: 8rpx; font-size: 40rpx; font-weight: 700; color: #fff0cf; }
	.stateInfo_tit { margin-top: 12rpx; font-size: 26rpx; }
	.section-title { font-size: 30rpx; font-weight: 700; color: #fff0cf; margin-bottom: 20rpx; }
	.infoIte { display: flex; gap: 20rpx; image { width: 142rpx; height: 142rpx; border-radius: 8rpx; } }
	.infoIte_CotTitle { font-size: 30rpx; color: #fff0cf; font-weight: 700; }
	.infoIte_CotTit { font-size: 24rpx; margin-top: 8rpx; }
	.price-summary, .orderinfo_Ite { margin-top: 16rpx; }
	.infoItem, .orderinfo_Ite { display: flex; justify-content: space-between; margin-top: 12rpx; font-size: 26rpx; }
	.infoItems_tit--discount { color: #f3b64d; }
	.infoItems_tits { color: #fff0cf; font-weight: 700; }
	.orderinfo_label { color: rgba(255,248,234,.68); }
	.orderinfo_main {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		gap: 16rpx;
		min-width: 0;
	}
	.orderinfo_value {
		max-width: 360rpx;
		text-align: right;
		word-break: break-all;
	}
	.copy-btn {
		flex: 0 0 auto;
		padding: 6rpx 16rpx;
		border-radius: 999rpx;
		border: 1px solid rgba(255, 240, 207, 0.32);
		font-size: 22rpx;
		line-height: 1.2;
		color: #fff0cf;
	}
	.action-bar {
		position: fixed;
		left: 0; right: 0; bottom: 0;
		display: flex; justify-content: flex-end; gap: 16rpx;
		padding: 20rpx 30rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(7,16,21,.96);
	}
	.btnbai {
		min-width: 160rpx; height: 72rpx; padding: 0 24rpx;
		background-image: url('/static/image/btnbg.png');
		background-size: 100% 100%;
		display: flex; align-items: center; justify-content: center;
		font-size: 26rpx; font-weight: 700; color: #685845;
	}
</style>

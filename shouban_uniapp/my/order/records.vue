<template>
	<view class="records-page">
		<up-sticky :customNavHeight="0">
			<view class="tab-wrap">
				<view class="main-tab">
					<view
						v-for="(item, index) in mainTabs"
						:key="index"
						class="main-tab-item"
						:class="{ 'main-tab-item--active': mainCurrent === index }"
						@click="clickMainTab({ index })"
					>
						<text>{{ item.name }}</text>
						<view v-if="mainCurrent === index" class="main-tab-item__line"></view>
					</view>
				</view>
				<view class="sub-tab">
					<up-tabs
						:list="subTabs"
						lineWidth="30"
						:lineColor="lineColor"
						:activeStyle="subActiveStyle"
						:inactiveStyle="subInactiveStyle"
						itemStyle="height: 42px;"
						:current="subCurrent"
						@click="clickSubTab"
					></up-tabs>
				</view>
			</view>
		</up-sticky>

		<view v-if="mainCurrent === 0">
			<view class="orderInfo" v-if="deliveryDisplayList.length">
				<view class="InfoIte" v-for="item in deliveryDisplayList" :key="'d-' + item.id">
					<view class="card-head">
						<text class="card-head__no">{{ item.applyNo }}</text>
						<text class="card-head__status">{{ item.status }}</text>
					</view>

					<view class="InfoIte_it" @click="goDeliveryDetail(item.id)">
						<image :src="getDeliveryCover(item)" mode="aspectFill"></image>
						<view class="InfoIte_itCot">
							<view class="InfoIte_itCot_title">{{ getDeliveryName(item) }}</view>
							<view class="InfoIte_itCot_count">共 {{ item.itemCount || 0 }} 件</view>
							<view class="InfoIte_itCot_freight">运费：¥{{ formatAmount(item.freightAmount) }}</view>
						</view>
					</view>

					<view class="card-foot">
						<view class="card-foot__amount">
							<text v-if="item.needPayFreight">应付 ¥{{ formatAmount(item.freightAmount) }}</text>
						</view>
						<view class="action-row">
							<view
								v-for="action in deliveryActions(item)"
								:key="action.key"
								class="btnbai"
								@click.stop="handleDeliveryAction(item, action.key)"
							>{{ action.label }}</view>
						</view>
					</view>
				</view>
			</view>
			<empty v-else></empty>
		</view>

		<view v-else>
			<view class="orderInfo" v-if="returnsDisplayList.length">
				<view class="InfoIte" v-for="item in returnsDisplayList" :key="'r-' + item.id">
					<view class="card-head">
						<text class="card-head__no">{{ item.refundNo }}</text>
						<text class="card-head__status">{{ item.statusText || formatRefundStatus(item.status) }}</text>
					</view>

					<view class="InfoIte_it" @click="goReturnsDetail(item.id)">
						<image :src="item.goodsImage || '/static/image/index/default.png'" mode="aspectFill"></image>
						<view class="InfoIte_itCot">
							<view class="InfoIte_itCot_title">{{ item.goodsName || '商城订单' }}</view>
							<view class="InfoIte_itCot_row">
								<text class="InfoIte_itCot_tit">单价：¥{{ formatAmount(item.price) }}</text>
								<text class="InfoIte_itCot_tit">运费：¥{{ formatAmount(item.freightAmount) }}</text>
							</view>
							<view class="InfoIte_itCot_count">共 {{ item.quantity || 0 }} 件</view>
						</view>
					</view>

					<view class="card-foot">
						<view class="card-foot__amount">退款 ¥{{ formatAmount(item.refundAmount) }}</view>
						<view class="action-row">
							<view
								v-for="action in returnsActions(item)"
								:key="action.key"
								class="btnbai"
								@click.stop="handleReturnsAction(item, action.key)"
							>{{ action.label }}</view>
						</view>
					</view>
				</view>
			</view>
			<empty v-else></empty>
		</view>

		<AppModalHost />
		<PayMethodPickerHost />
	</view>
</template>

<script setup>
	import { ref, reactive, computed } from 'vue';
	import { onLoad, onShow } from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchDeliveryPage,
		fetchRefundPage
	} from '@/common/mallApi.js';
	import {
		formatRefundStatus,
		canViewDeliveryLogistics,
		canViewRefundLogistics
	} from '@/common/orderFormat.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import PayMethodPickerHost from '@/components/pay-method/PayMethodPickerHost.vue';

	const mainCurrent = ref(0);
	const subCurrent = ref(0);
	const deliveryList = ref([]);
	const returnsList = ref([]);

	const mainTabs = reactive([
		{ name: '发货记录' },
		{ name: '退货记录' }
	]);

	const deliverySubTabs = reactive([
		{ name: '全部' },
		{ name: '待支付' },
		{ name: '待发货' },
		{ name: '已发货' },
		{ name: '已完成' }
	]);

	const returnsSubTabs = reactive([
		{ name: '全部' },
		{ name: '待审核' },
		{ name: '已通过' },
		{ name: '已拒绝' },
		{ name: '已退款' }
	]);

	const subTabs = computed(() => (mainCurrent.value === 0 ? deliverySubTabs : returnsSubTabs));

	const lineColor = ref('linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%)');
	const mainActiveStyle = ref({
		color: '#FFF0CF',
		fontWeight: 'bold',
		fontSize: '32rpx'
	});
	const mainInactiveStyle = ref({
		color: 'rgba(255, 248, 234, 0.72)',
		fontSize: '28rpx'
	});
	const subActiveStyle = ref({
		color: '#FFFFE8',
		fontWeight: 'bold',
		fontSize: '30rpx',
		transform: 'scale(1.05)'
	});
	const subInactiveStyle = ref({
		color: '#FFFFE8',
		transform: 'scale(1)',
		fontSize: '26rpx'
	});

	const formatAmount = value => {
		const amount = Number(value || 0);
		return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
	};

	const deliveryDisplayList = computed(() => {
		const records = deliveryList.value || [];
		if (subCurrent.value === 0) {
			return records.filter(item => item.statusCode !== 3);
		}
		if (subCurrent.value === 1) {
			return records.filter(item => item.needPayFreight);
		}
		if (subCurrent.value === 2) {
			return records.filter(item => !item.needPayFreight && item.statusCode === 0);
		}
		if (subCurrent.value === 3) {
			return records.filter(item => item.statusCode === 1);
		}
		if (subCurrent.value === 4) {
			return records.filter(item => item.statusCode === 2);
		}
		return records;
	});

	const returnsDisplayList = computed(() => {
		const records = returnsList.value || [];
		if (subCurrent.value === 0) {
			return records;
		}
		if (subCurrent.value === 1) {
			return records.filter(item => item.status === 0);
		}
		if (subCurrent.value === 2) {
			return records.filter(item => item.status === 1);
		}
		if (subCurrent.value === 3) {
			return records.filter(item => item.status === 2);
		}
		if (subCurrent.value === 4) {
			return records.filter(item => item.status === 3);
		}
		return records;
	});

	const getDeliveryName = item => {
		const text = item.itemNamesText || item.items?.map(row => row.name).filter(Boolean).join('、') || '';
		if (text) {
			return text.split('、')[0];
		}
		return '赏品发货';
	};

	const getDeliveryCover = item => {
		return item.coverImageUrl
			|| item.items?.[0]?.imageUrl
			|| '/static/image/index/default.png';
	};

	const loadDeliveryList = async () => {
		try {
			const data = await fetchDeliveryPage({ page: 1, limit: 50 });
			deliveryList.value = data.records || [];
		} catch (error) {
			deliveryList.value = [];
		}
	};

	const loadReturnsList = async () => {
		try {
			const result = await fetchRefundPage({ page: 1, limit: 50 });
			returnsList.value = result.records || [];
		} catch (error) {
			returnsList.value = [];
		}
	};

	const loadCurrentList = () => {
		if (mainCurrent.value === 0) {
			return loadDeliveryList();
		}
		return loadReturnsList();
	};

	onLoad(option => {
		if (option.type === 'returns') {
			mainCurrent.value = 1;
		} else if (option.type === 'delivery') {
			mainCurrent.value = 0;
		}
		const tab = Number(option.tab);
		if (!Number.isNaN(tab) && tab >= 0 && tab <= 4) {
			subCurrent.value = tab;
		}
	});

	onShow(loadCurrentList);

	const clickMainTab = item => {
		if (mainCurrent.value === item.index) {
			return;
		}
		mainCurrent.value = item.index;
		subCurrent.value = 0;
		loadCurrentList();
	};

	const clickSubTab = item => {
		subCurrent.value = item.index;
	};

	const deliveryActions = item => {
		const actions = [{ key: 'detail', label: '查看详情' }];
		if (item.needPayFreight) {
			actions.unshift({ key: 'pay', label: '支付运费' });
		}
		if (canViewDeliveryLogistics(item)) {
			actions.push({ key: 'logistics', label: '查看物流' });
		}
		return actions;
	};

	const returnsActions = item => {
		const actions = [{
			key: 'refundDetail',
			label: '售后详情'
		}, {
			key: 'orderDetail',
			label: '订单详情'
		}];
		if (canViewRefundLogistics(item)) {
			actions.push({ key: 'logistics', label: '查看物流' });
		}
		return actions;
	};

	const goDeliveryDetail = id => {
		if (!id) return;
		uni.navigateTo({ url: `/my/order/deliveryDetail?id=${id}` });
	};

	const goReturnsDetail = id => {
		if (!id) return;
		uni.navigateTo({ url: `/my/order/returnsDetail?id=${id}` });
	};

	const handleDeliveryAction = (item, key) => {
		if (key === 'pay' || key === 'detail') {
			goDeliveryDetail(item.id);
			return;
		}
		if (key === 'logistics') {
			uni.navigateTo({ url: `/my/order/logistics?id=${item.id}&type=delivery` });
		}
	};

	const handleReturnsAction = (item, key) => {
		if (key === 'refundDetail') {
			goReturnsDetail(item.id);
			return;
		}
		if (key === 'orderDetail' && item.orderId) {
			uni.navigateTo({ url: `/my/order/detail?id=${item.orderId}` });
			return;
		}
		if (key === 'logistics' && item.orderId) {
			uni.navigateTo({ url: `/my/order/logistics?id=${item.orderId}&type=order` });
		}
	};
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.tab-wrap {
		background: #1A1A1A;
	}

	.main-tab {
		display: flex;
		align-items: stretch;
		width: 100%;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);
	}

	.main-tab-item {
		flex: 1;
		position: relative;
		height: 88rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		color: rgba(255, 248, 234, 0.72);

		&--active {
			font-size: 32rpx;
			font-weight: bold;
			color: #FFF0CF;
		}

		&__line {
			position: absolute;
			left: 50%;
			bottom: 0;
			width: 72rpx;
			height: 6rpx;
			transform: translateX(-50%);
			border-radius: 999rpx;
			background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%);
		}
	}

	.sub-tab {
		background: #1A1A1A;
	}

	.orderInfo .InfoIte {
		margin: 20rpx 30rpx;
		background: #202324;
		border-radius: 16rpx;
		padding: 24rpx 30rpx 30rpx;
	}

	.card-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.12);
	}

	.card-head__no {
		flex: 1;
		min-width: 0;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.82);
		word-break: break-all;
	}

	.card-head__status {
		flex-shrink: 0;
		font-size: 24rpx;
		font-weight: 700;
		color: #fff0cf;
	}

	.InfoIte_it {
		display: flex;
		padding: 24rpx 0;

		image {
			width: 142rpx;
			height: 142rpx;
			background: rgba(255, 255, 255, 0.06);
			border-radius: 8rpx;
			flex-shrink: 0;
		}
	}

	.InfoIte_itCot {
		flex: 1;
		min-width: 0;
		margin-left: 20rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.InfoIte_itCot_title {
		font-weight: bold;
		font-size: 30rpx;
		color: #FFF0CF;
		line-height: 1.45;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.InfoIte_itCot_count {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.72);
	}

	.InfoIte_itCot_freight,
	.InfoIte_itCot_tit {
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #FFF8EA;
	}

	.InfoIte_itCot_row {
		display: flex;
		justify-content: space-between;
		gap: 16rpx;
		margin-top: 12rpx;
	}

	.card-foot {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		padding-top: 20rpx;
		border-top: 1rpx solid rgba(255, 255, 255, 0.12);
	}

	.card-foot__amount {
		flex: 1;
		min-width: 0;
		font-size: 28rpx;
		font-weight: 700;
		color: #fff0cf;
	}

	.action-row {
		display: flex;
		flex-wrap: wrap;
		justify-content: flex-end;
		gap: 16rpx;
		flex-shrink: 0;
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
</style>

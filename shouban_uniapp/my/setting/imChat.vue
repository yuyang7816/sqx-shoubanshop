<template>
	<view class="chat-page">
		<scroll-view scroll-y class="chat-list" :scroll-into-view="scrollIntoView" scroll-with-animation>
			<view class="chat-service-card">
				<view class="chat-service-card__avatar">
					<up-icon name="server-man" color="#FEF2DC" size="30"></up-icon>
				</view>
				<view class="chat-service-card__info">
					<view class="chat-service-card__name">在线客服</view>
					<view class="chat-service-card__status">
						<view class="chat-service-card__dot"></view>
						<text>为您服务中</text>
					</view>
				</view>
			</view>

			<view v-if="welcomeText" class="chat-tip">
				<view class="chat-tip__icon">
					<up-icon name="info-circle" color="#ffd58a" size="14"></up-icon>
				</view>
				<text class="chat-tip__text">{{ welcomeText }}</text>
			</view>

			<view
				v-for="item in messages"
				:key="item.id"
				:id="`msg-${item.id}`"
				class="chat-row"
				:class="item.senderType === 1 ? 'chat-row--mine' : 'chat-row--service'"
			>
				<view
					v-if="item.senderType !== 1"
					class="chat-avatar chat-avatar--service"
				>
					<up-icon name="server-man" color="#FEF2DC" size="24"></up-icon>
				</view>
				<view class="chat-bubble-wrap">
					<view v-if="getOrderCard(item)" class="chat-order-card" @click="openOrderCard(item)">
						<image
							v-if="getOrderCard(item).image"
							class="chat-order-card__image"
							:src="resolveMediaUrl(getOrderCard(item).image)"
							mode="aspectFill"
						></image>
						<view class="chat-order-card__tag">{{ getOrderCardLabel(item) }}</view>
						<view class="chat-order-card__title">{{ getOrderCard(item).title || '订单信息' }}</view>
						<view class="chat-order-card__meta">
							<text>{{ getOrderCard(item).orderNo }}</text>
							<text>{{ getOrderCard(item).statusText }}</text>
						</view>
						<view v-if="getOrderCard(item).amount" class="chat-order-card__amount">¥{{ getOrderCard(item).amount }}</view>
					</view>
					<view v-else class="chat-bubble">{{ item.content }}</view>
				</view>
				<image
					v-if="item.senderType === 1"
					class="chat-avatar chat-avatar--mine chat-avatar-img"
					:src="userAvatarUrl"
					mode="aspectFill"
				></image>
			</view>
		</scroll-view>

		<view class="chat-input-bar">
			<view class="chat-tool-btn" @click="openOrderPicker">
				<up-icon name="plus-circle" color="#ffd58a" size="24"></up-icon>
			</view>
			<input
				v-model="draft"
				class="chat-input"
				type="text"
				confirm-type="send"
				placeholder="请输入消息"
				placeholder-class="chat-input__placeholder"
				@confirm="handleSend"
			/>
			<view
				class="chat-send"
				:class="{ 'chat-send--disabled': !draft.trim() || sending }"
				@click="handleSend"
			>
				<text v-if="!sending">发送</text>
				<text v-else>...</text>
			</view>
		</view>

		<view v-if="orderPickerVisible" class="order-picker-mask" @click="closeOrderPicker">
			<view class="order-picker" @click.stop>
				<view class="order-picker__head">
					<text class="order-picker__title">发送订单</text>
					<up-icon name="close" color="#ffd58a" size="18" @click="closeOrderPicker"></up-icon>
				</view>
				<view class="order-picker__tabs">
					<view
						v-for="tab in orderTabs"
						:key="tab.value"
						class="order-picker__tab"
						:class="{ 'order-picker__tab--active': orderTab === tab.value }"
						@click="switchOrderTab(tab.value)"
					>{{ tab.label }}</view>
				</view>
				<scroll-view scroll-y class="order-picker__list">
					<view
						v-for="item in orderPickerList"
						:key="item.id"
						class="order-picker__item"
						@click="sendOrderItem(item)"
					>
						<image v-if="item.image" class="order-picker__image" :src="resolveMediaUrl(item.image)" mode="aspectFill"></image>
						<view class="order-picker__info">
							<view class="order-picker__name">{{ item.title }}</view>
							<view class="order-picker__meta">{{ item.orderNo }} · {{ item.statusText }}</view>
						</view>
					</view>
					<empty v-if="!orderPickerLoading && !orderPickerList.length"></empty>
					<view v-if="orderPickerLoading" class="order-picker__loading">加载中...</view>
				</scroll-view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		nextTick,
		onMounted,
		onUnmounted,
		ref
	} from 'vue';
	import {
		CHAT_MSG_TYPE,
		buildCustomerChatWsUrl,
		fetchCustomerChatHistory,
		parseChatOrderCard,
		sendCustomerChatMessage,
		sendCustomerChatOrder
	} from '@/common/customerChatApi.js';
	import {
		fetchDeliveryPage,
		fetchOrderPage,
		fetchRefundPage,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';
	import {
		getImWelcomeText,
		loadCustomerServiceConfig
	} from '@/common/customerService.js';
	import {
		goLoginPage,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		resolveUserAvatarUrl
	} from '@/common/userAvatar.js';

	const {
		proxy
	} = getCurrentInstance();

	const messages = ref([]);
	const draft = ref('');
	const sending = ref(false);
	const scrollIntoView = ref('');
	const welcomeText = ref(getImWelcomeText());
	const userAvatar = ref('');
	const userAvatarUrl = computed(() => resolveUserAvatarUrl(userAvatar.value));
	const orderPickerVisible = ref(false);
	const orderPickerLoading = ref(false);
	const orderTab = ref('mall');
	const orderPickerList = ref([]);
	const orderTabs = [{
		label: '商城订单',
		value: 'mall',
		msgType: CHAT_MSG_TYPE.MALL_ORDER
	}, {
		label: '发货订单',
		value: 'delivery',
		msgType: CHAT_MSG_TYPE.DELIVERY
	}, {
		label: '售后订单',
		value: 'refund',
		msgType: CHAT_MSG_TYPE.REFUND
	}];
	let socketTask = null;
	let pingTimer = null;
	let reconnectTimer = null;
	let closedByUser = false;

	const lastMessageId = computed(() => {
		if (!messages.value.length) {
			return null;
		}
		return messages.value[messages.value.length - 1].id;
	});

	const appendMessage = item => {
		if (!item?.id) {
			return;
		}
		if (messages.value.some(row => row.id === item.id)) {
			return;
		}
		messages.value.push(item);
		scrollIntoView.value = `msg-${item.id}`;
	};

	const loadHistory = async () => {
		const list = await fetchCustomerChatHistory();
		messages.value = Array.isArray(list) ? list : [];
		await nextTick();
		if (lastMessageId.value) {
			scrollIntoView.value = `msg-${lastMessageId.value}`;
		}
	};

	const loadUserAvatar = async () => {
		userAvatar.value = uni.getStorageSync('avatar') || '';
		try {
			const res = await proxy.$http.get('/app/base/user/info');
			if (res.code === 0 && res.data) {
				userAvatar.value = res.data.avatar || '';
				if (userAvatar.value) {
					uni.setStorageSync('avatar', userAvatar.value);
				}
			}
		} catch (e) {}
	};

	const getOrderCard = item => parseChatOrderCard(item);

	const getOrderCardLabel = item => {
		const type = Number(item?.msgType || 1);
		if (type === CHAT_MSG_TYPE.MALL_ORDER) return '商城订单';
		if (type === CHAT_MSG_TYPE.DELIVERY) return '发货订单';
		if (type === CHAT_MSG_TYPE.REFUND) return '售后订单';
		return '订单';
	};

	const openOrderCard = item => {
		const card = getOrderCard(item);
		if (!card?.refId) {
			return;
		}
		const type = Number(item?.msgType || 1);
		if (type === CHAT_MSG_TYPE.MALL_ORDER) {
			uni.navigateTo({
				url: `/my/order/detail?id=${card.refId}`
			});
			return;
		}
		if (type === CHAT_MSG_TYPE.DELIVERY) {
			uni.navigateTo({
				url: `/my/order/deliveryDetail?id=${card.refId}`
			});
			return;
		}
		if (type === CHAT_MSG_TYPE.REFUND) {
			uni.navigateTo({
				url: `/my/order/returnsDetail?id=${card.refId}`
			});
		}
	};

	const mapPickerItem = (item, type) => {
		if (type === 'mall') {
			return {
				id: item.id,
				msgType: CHAT_MSG_TYPE.MALL_ORDER,
				title: item.goodsName || '商城订单',
				orderNo: item.orderNo,
				statusText: item.statusText || item.statusLabel || '订单',
				image: item.goodsImage
			};
		}
		if (type === 'delivery') {
			return {
				id: item.id,
				msgType: CHAT_MSG_TYPE.DELIVERY,
				title: item.displayName || item.itemNamesText || '发货申请',
				orderNo: item.applyNo || item.orderNo,
				statusText: item.status || item.statusText || '发货',
				image: item.coverImageUrl
			};
		}
		return {
			id: item.id,
			msgType: CHAT_MSG_TYPE.REFUND,
			title: item.goodsName || '售后订单',
			orderNo: item.refundNo || item.orderNo,
			statusText: item.statusText || '售后',
			image: item.goodsImage
		};
	};

	const loadOrderPickerList = async () => {
		orderPickerLoading.value = true;
		try {
			if (orderTab.value === 'mall') {
				const data = await fetchOrderPage({
					page: 1,
					limit: 30
				});
				orderPickerList.value = (data.records || []).map(item => mapPickerItem(item, 'mall'));
				return;
			}
			if (orderTab.value === 'delivery') {
				const data = await fetchDeliveryPage({
					page: 1,
					limit: 30
				});
				orderPickerList.value = (data.records || []).map(item => mapPickerItem(item, 'delivery'));
				return;
			}
			const data = await fetchRefundPage({
				page: 1,
				limit: 30
			});
			orderPickerList.value = (data.records || []).map(item => mapPickerItem(item, 'refund'));
		} catch (e) {
			orderPickerList.value = [];
		} finally {
			orderPickerLoading.value = false;
		}
	};

	const openOrderPicker = async () => {
		orderPickerVisible.value = true;
		await loadOrderPickerList();
	};

	const closeOrderPicker = () => {
		orderPickerVisible.value = false;
	};

	const switchOrderTab = async tab => {
		if (orderTab.value === tab) {
			return;
		}
		orderTab.value = tab;
		await loadOrderPickerList();
	};

	const sendOrderItem = async item => {
		if (!item?.id || sending.value) {
			return;
		}
		sending.value = true;
		try {
			const message = await sendCustomerChatOrder(item.msgType, item.id);
			appendMessage(message);
			closeOrderPicker();
		} catch (error) {
			uni.showToast({
				title: error?.message || '发送失败',
				icon: 'none'
			});
		} finally {
			sending.value = false;
		}
	};

	const connectSocket = () => {
		if (!isLoggedIn()) {
			goLoginPage('/my/setting/imChat');
			return;
		}
		socketTask = uni.connectSocket({
			url: buildCustomerChatWsUrl(),
			success: () => {}
		});
		socketTask.onOpen(() => {
			pingTimer = setInterval(() => {
				socketTask?.send({
					data: 'ping'
				});
			}, 25000);
		});
		socketTask.onMessage(res => {
			try {
				const payload = JSON.parse(res.data);
				if (payload?.type === 'chat' && payload.data) {
					appendMessage(payload.data);
				}
			} catch (e) {}
		});
		socketTask.onClose(() => {
			clearInterval(pingTimer);
			pingTimer = null;
			if (!closedByUser) {
				reconnectTimer = setTimeout(connectSocket, 3000);
			}
		});
	};

	const handleSend = async () => {
		const content = String(draft.value || '').trim();
		if (!content || sending.value) {
			return;
		}
		sending.value = true;
		try {
			const message = await sendCustomerChatMessage(content);
			appendMessage(message);
			draft.value = '';
		} catch (error) {
			uni.showToast({
				title: error?.message || '发送失败',
				icon: 'none'
			});
		} finally {
			sending.value = false;
		}
	};

	onMounted(async () => {
		if (!isLoggedIn()) {
			goLoginPage('/my/setting/imChat');
			return;
		}
		await loadCustomerServiceConfig();
		welcomeText.value = getImWelcomeText();
		await loadUserAvatar();
		try {
			await loadHistory();
		} catch (error) {
			uni.showToast({
				title: error?.message || '加载聊天记录失败',
				icon: 'none'
			});
		}
		connectSocket();
	});

	onUnmounted(() => {
		closedByUser = true;
		clearInterval(pingTimer);
		clearTimeout(reconnectTimer);
		socketTask?.close({});
	});
</script>

<style lang="scss" scoped>
	.chat-page {
		display: flex;
		flex-direction: column;
		height: 100vh;
		overflow: hidden;
		background: linear-gradient(180deg, #1a1a1a 0%, #141416 100%);
		box-sizing: border-box;
	}

	.chat-list {
		flex: 1;
		height: 0;
		min-height: 0;
		padding: 24rpx 30rpx;
		padding-bottom: calc(24rpx + 116rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.chat-service-card {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 28rpx;
		padding: 28rpx 30rpx;
		border-radius: 20rpx;
		background: linear-gradient(135deg, rgba(255, 232, 176, 0.14) 0%, rgba(32, 35, 36, 0.95) 100%);
		border: 1rpx solid rgba(255, 213, 138, 0.22);
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.18);
	}

	.chat-service-card__avatar {
		width: 88rpx;
		height: 88rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		line-height: 1;
		border-radius: 50%;
		flex-shrink: 0;
		overflow: hidden;
		background: rgba(255, 232, 176, 0.12);
	}

	.chat-tip {
		display: flex;
		align-items: center;
		gap: 12rpx;
		margin-bottom: 28rpx;
		padding: 20rpx 24rpx;
		border-radius: 16rpx;
		background: rgba(255, 213, 138, 0.08);
		border: 1rpx solid rgba(255, 213, 138, 0.16);
	}

	.chat-tip__icon {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		line-height: 1;
	}

	.chat-tip__text {
		flex: 1;
		min-width: 0;
		font-size: 24rpx;
		line-height: 1.7;
		color: rgba(255, 240, 207, 0.78);
	}

	.chat-service-card__info {
		flex: 1;
		min-width: 0;
	}

	.chat-service-card__name {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff0cf;
		margin-bottom: 8rpx;
	}

	.chat-service-card__status {
		display: flex;
		align-items: center;
		gap: 10rpx;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.55);
	}

	.chat-service-card__dot {
		width: 12rpx;
		height: 12rpx;
		border-radius: 50%;
		background: #6dd58a;
		box-shadow: 0 0 10rpx rgba(109, 213, 138, 0.6);
	}

	.chat-avatar-img {
		width: 100%;
		height: 100%;
		border-radius: 50%;
	}

	.chat-row {
		display: flex;
		align-items: flex-end;
		gap: 16rpx;
		margin-bottom: 28rpx;
	}

	.chat-row--mine {
		justify-content: flex-end;
	}

	.chat-row--service {
		justify-content: flex-start;
	}

	.chat-avatar {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		font-size: 24rpx;
		font-weight: 600;
		flex-shrink: 0;
	}

	.chat-avatar--service {
		display: flex;
		align-items: center;
		justify-content: center;
		line-height: 1;
		color: #2f2b24;
		background: linear-gradient(135deg, #ffe8b0, #ffd58a);
	}

	.chat-avatar--mine {
		color: #fff0cf;
		background: rgba(255, 255, 255, 0.08);
		border: 1rpx solid rgba(255, 213, 138, 0.18);
	}

	.chat-bubble-wrap {
		max-width: calc(100% - 160rpx);
	}

	.chat-bubble {
		padding: 22rpx 28rpx;
		border-radius: 24rpx;
		font-size: 28rpx;
		line-height: 1.6;
		word-break: break-word;
	}

	.chat-row--mine .chat-bubble {
		background: linear-gradient(135deg, #ffe8b0, #ffd58a);
		color: #2f2b24;
		border-bottom-right-radius: 8rpx;
		box-shadow: 0 6rpx 18rpx rgba(255, 213, 138, 0.18);
	}

	.chat-row--service .chat-bubble {
		background: #202324;
		color: rgba(255, 248, 234, 0.9);
		border: 1rpx solid rgba(255, 213, 138, 0.12);
		border-bottom-left-radius: 8rpx;
	}

	.chat-order-card {
		min-width: 420rpx;
		padding: 22rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, 0.06);
		border: 1rpx solid rgba(255, 213, 138, 0.18);
		cursor: pointer;
	}

	.chat-row--mine .chat-order-card {
		background: linear-gradient(135deg, #ffe8b0, #ffd58a);
		border-color: rgba(255, 213, 138, 0.28);
	}

	.chat-order-card__image {
		width: 100%;
		height: 180rpx;
		border-radius: 16rpx;
		margin-bottom: 16rpx;
		background: rgba(0, 0, 0, 0.12);
	}

	.chat-order-card__tag {
		display: inline-block;
		padding: 4rpx 14rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		color: #2f2b24;
		background: rgba(255, 255, 255, 0.55);
		margin-bottom: 12rpx;
	}

	.chat-order-card__title {
		font-size: 28rpx;
		font-weight: 600;
		color: #fff0cf;
		margin-bottom: 10rpx;
	}

	.chat-row--mine .chat-order-card__title,
	.chat-row--mine .chat-order-card__meta,
	.chat-row--mine .chat-order-card__amount {
		color: #2f2b24;
	}

	.chat-order-card__meta {
		display: flex;
		justify-content: space-between;
		gap: 12rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.62);
		margin-bottom: 8rpx;
	}

	.chat-order-card__amount {
		font-size: 30rpx;
		font-weight: 700;
		color: #ffd58a;
	}

	.chat-tool-btn {
		width: 76rpx;
		height: 76rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.order-picker-mask {
		position: fixed;
		left: 0;
		right: 0;
		top: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.55);
		display: flex;
		align-items: flex-end;
		z-index: 99;
	}

	.order-picker {
		width: 100%;
		max-height: 72vh;
		padding: 28rpx 30rpx calc(28rpx + env(safe-area-inset-bottom));
		border-radius: 28rpx 28rpx 0 0;
		background: #202324;
		box-sizing: border-box;
	}

	.order-picker__head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
	}

	.order-picker__title {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff0cf;
	}

	.order-picker__tabs {
		display: flex;
		gap: 16rpx;
		margin-bottom: 20rpx;
	}

	.order-picker__tab {
		padding: 10rpx 24rpx;
		border-radius: 999rpx;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.68);
		background: rgba(255, 255, 255, 0.06);
	}

	.order-picker__tab--active {
		color: #2f2b24;
		background: linear-gradient(90deg, #ffe8b0, #ffd58a);
		font-weight: 600;
	}

	.order-picker__list {
		max-height: 52vh;
	}

	.order-picker__item {
		display: flex;
		gap: 18rpx;
		padding: 20rpx 0;
		border-bottom: 1rpx solid rgba(255, 213, 138, 0.1);
	}

	.order-picker__image {
		width: 96rpx;
		height: 96rpx;
		border-radius: 12rpx;
		background: rgba(255, 255, 255, 0.06);
		flex-shrink: 0;
	}

	.order-picker__info {
		flex: 1;
		min-width: 0;
	}

	.order-picker__name {
		font-size: 28rpx;
		color: #fff0cf;
		margin-bottom: 8rpx;
	}

	.order-picker__meta {
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.55);
	}

	.order-picker__loading {
		padding: 40rpx;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.45);
	}

	.chat-input-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 20;
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 20rpx 30rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(26, 26, 26, 0.96);
		border-top: 1rpx solid rgba(255, 213, 138, 0.12);
		backdrop-filter: blur(12px);
		box-sizing: border-box;
	}

	.chat-input {
		flex: 1;
		height: 76rpx;
		padding: 0 28rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.06);
		border: 1rpx solid rgba(255, 213, 138, 0.14);
		font-size: 28rpx;
		color: #fff0cf;
	}

	.chat-input__placeholder {
		color: rgba(255, 248, 234, 0.35);
	}

	.chat-send {
		min-width: 128rpx;
		height: 76rpx;
		padding: 0 28rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		font-weight: 600;
		color: #2f2b24;
		background: linear-gradient(90deg, #ffe8b0, #ffd58a);
		box-shadow: 0 6rpx 16rpx rgba(255, 213, 138, 0.22);
	}

	.chat-send--disabled {
		opacity: 0.45;
		box-shadow: none;
	}
</style>

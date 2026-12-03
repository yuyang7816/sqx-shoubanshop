<template>
	<view class="message-page">
		<view class="entry-card chat-service-card" @click="openImChat">
			<view class="chat-service-card__avatar">
				<up-icon name="server-man" color="#FEF2DC" size="30"></up-icon>
			</view>
			<view class="chat-service-card__info">
				<view class="chat-service-card__name-row">
					<view class="chat-service-card__name">在线客服</view>
					<view v-if="chatUnreadBadge" class="entry-badge">{{ chatUnreadBadge }}</view>
				</view>
				<view class="chat-service-card__preview">{{ chatPreview }}</view>
				<view v-if="chatSummary.lastTime" class="chat-service-card__time">{{ chatSummary.lastTime }}</view>
			</view>
			<up-icon name="arrow-right" color="#ffd58a" size="16"></up-icon>
		</view>

		<view class="entry-card system-entry" @click="openSystemMessages">
			<view class="system-entry__icon">
				<up-icon name="bell" color="#ffd58a" size="24"></up-icon>
			</view>
			<view class="system-entry__info">
				<view class="system-entry__name-row">
					<view class="system-entry__name">系统消息</view>
					<view v-if="systemUnreadBadge" class="entry-badge">{{ systemUnreadBadge }}</view>
				</view>
				<view class="system-entry__preview">{{ systemPreview }}</view>
			</view>
			<up-icon name="arrow-right" color="#ffd58a" size="16"></up-icon>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		ref
	} from 'vue';
	import {
		onShow,
		onPullDownRefresh
	} from '@dcloudio/uni-app';
	import {
		fetchMessagePage,
		fetchUnreadMessageCount
	} from '@/common/mallApi.js';
	import {
		fetchCustomerChatSummary,
		markCustomerChatRead
	} from '@/common/customerChatApi.js';
	import {
		refreshMessageTabBadge
	} from '@/common/messageBadge.js';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';

	const formatTime = value => {
		if (!value) {
			return '';
		}
		return String(value).replace('T', ' ').slice(0, 16);
	};

	const chatSummary = ref({});
	const systemUnread = ref(0);
	const systemPreview = ref('订单通知、活动公告等消息');

	const chatUnreadBadge = computed(() => {
		const count = Number(chatSummary.value?.unreadCount || 0);
		if (count <= 0) {
			return '';
		}
		return count > 99 ? '99+' : String(count);
	});

	const systemUnreadBadge = computed(() => {
		if (systemUnread.value <= 0) {
			return '';
		}
		return systemUnread.value > 99 ? '99+' : String(systemUnread.value);
	});

	const chatPreview = computed(() => chatSummary.value?.lastContent || '有问题随时咨询在线客服');

	const loadHub = async () => {
		const [summary, unread, messagePage] = await Promise.all([
			fetchCustomerChatSummary().catch(() => ({})),
			fetchUnreadMessageCount().catch(() => 0),
			fetchMessagePage({
				page: 1,
				limit: 1,
				excludeImChat: true
			}).catch(() => ({
				records: []
			}))
		]);
		chatSummary.value = summary || {};
		systemUnread.value = Number(unread || 0);
		const latest = messagePage.records?.[0];
		if (latest?.title && !latest.content?.includes('在线客服')) {
			systemPreview.value = latest.title;
		} else if (latest?.content) {
			systemPreview.value = latest.content;
		} else {
			systemPreview.value = '订单通知、活动公告等消息';
		}
	};

	const openImChat = async () => {
		try {
			await markCustomerChatRead();
		} catch (e) {}
		uni.navigateTo({
			url: '/my/setting/imChat'
		});
	};

	const openSystemMessages = () => {
		uni.navigateTo({
			url: '/my/message/system'
		});
	};

	onShow(async () => {
		if (!ensureLoggedIn()) {
			chatSummary.value = {};
			systemUnread.value = 0;
			return;
		}
		await loadHub();
		await refreshMessageTabBadge();
	});

	onPullDownRefresh(async () => {
		await loadHub();
		await refreshMessageTabBadge();
		uni.stopPullDownRefresh();
	});
</script>

<style lang="scss">
	.message-page {
		min-height: 100vh;
		padding: 24rpx 30rpx 40rpx;
		box-sizing: border-box;
	}

	.entry-card {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 24rpx;
		padding: 28rpx 30rpx;
		border-radius: 20rpx;
		background: #202324;
		border: 1rpx solid rgba(255, 213, 138, 0.14);
	}

	.chat-service-card {
		background: linear-gradient(135deg, rgba(255, 232, 176, 0.14) 0%, rgba(32, 35, 36, 0.95) 100%);
		border-color: rgba(255, 213, 138, 0.22);
	}

	.chat-service-card__avatar {
		width: 88rpx;
		height: 88rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		line-height: 1;
		border-radius: 50%;
		overflow: hidden;
		flex-shrink: 0;
		background: rgba(255, 232, 176, 0.12);
	}

	.chat-avatar-img {
		width: 100%;
		height: 100%;
	}

	.chat-service-card__info,
	.system-entry__info {
		flex: 1;
		min-width: 0;
	}

	.chat-service-card__name-row,
	.system-entry__name-row {
		display: flex;
		align-items: center;
		gap: 12rpx;
		margin-bottom: 8rpx;
	}

	.chat-service-card__name,
	.system-entry__name {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff0cf;
	}

	.entry-badge {
		min-width: 32rpx;
		height: 32rpx;
		padding: 0 10rpx;
		border-radius: 999rpx;
		background: #ff6b6b;
		color: #fff;
		font-size: 20rpx;
		line-height: 32rpx;
		text-align: center;
	}

	.chat-service-card__preview,
	.system-entry__preview {
		font-size: 26rpx;
		line-height: 1.5;
		color: rgba(255, 248, 234, 0.68);
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.chat-service-card__time {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 248, 234, 0.42);
	}

	.system-entry__icon {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		background: rgba(255, 213, 138, 0.12);
		flex-shrink: 0;
	}
</style>

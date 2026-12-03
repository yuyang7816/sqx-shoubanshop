<template>
	<view class="message-page">
		<view class="message-toolbar">
			<scroll-view scroll-x class="message-tabs" :show-scrollbar="false">
				<view
					v-for="tab in tabs"
					:key="tab.value"
					class="message-tab"
					:class="{ 'message-tab--active': activeTab === tab.value }"
					@click="switchTab(tab.value)"
				>{{ tab.label }}</view>
			</scroll-view>
			<view class="message-read-all" @click="handleReadAll">全部已读</view>
		</view>

		<view
			class="message-item card-panel"
			v-for="item in list"
			:key="item.id"
			@click="openDetail(item)"
		>
			<view class="message-item__head">
				<view class="message-item__title-wrap">
					<view v-if="!item.isRead" class="message-item__dot"></view>
					<view class="message-item__title">{{ item.title }}</view>
				</view>
				<view class="message-item__type">{{ item.typeLabel }}</view>
			</view>
			<view class="message-item__content">{{ item.content || '暂无内容' }}</view>
			<view class="message-item__foot">
				<text>{{ item.createTime }}</text>
				<view class="message-item__link">
					<text>查看详情</text>
					<up-icon name="arrow-right" color="#ffd58a" size="14"></up-icon>
				</view>
			</view>
		</view>

		<empty v-if="!loading && !list.length"></empty>
		<view v-if="loading" class="state-tip">加载中...</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import empty from '@/components/empty/empty.vue';
	import {
		fetchMessagePage,
		markAllMessagesRead,
		markMessageRead,
		isImChatMessage
	} from '@/common/mallApi.js';
	import {
		refreshMessageTabBadge
	} from '@/common/messageBadge.js';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';

	const tabs = [{
		label: '全部',
		value: 'all'
	}, {
		label: '未读',
		value: 'unread'
	}, {
		label: '系统公告',
		value: 'system'
	}, {
		label: '个人消息',
		value: 'personal'
	}];

	const list = ref([]);
	const loading = ref(false);
	const activeTab = ref('all');
	const page = ref(1);
	const hasMore = ref(true);

	const buildQuery = () => {
		const query = {
			page: page.value,
			limit: 20,
			excludeImChat: true
		};
		if (activeTab.value === 'unread') {
			query.isRead = 0;
		}
		if (activeTab.value === 'system') {
			query.type = 1;
		}
		if (activeTab.value === 'personal') {
			query.type = 2;
		}
		return query;
	};

	const loadList = async (reset = false) => {
		if (loading.value) {
			return;
		}
		if (reset) {
			page.value = 1;
			hasMore.value = true;
		}
		if (!hasMore.value) {
			return;
		}

		loading.value = true;
		try {
			const data = await fetchMessagePage(buildQuery());
			const records = (data.records || []).filter(item => !isImChatMessage(item));
			list.value = reset ? records : list.value.concat(records);
			hasMore.value = records.length >= 20;
			if (hasMore.value) {
				page.value += 1;
			}
		} catch (e) {
			if (reset) {
				list.value = [];
			}
		} finally {
			loading.value = false;
		}
	};

	const switchTab = tab => {
		if (activeTab.value === tab) {
			return;
		}
		activeTab.value = tab;
		loadList(true);
	};

	const openDetail = async item => {
		if (!item.isRead) {
			try {
				await markMessageRead(item.id);
				item.isRead = true;
				await refreshMessageTabBadge();
			} catch (e) {}
		}
		uni.navigateTo({
			url: `/my/message/detail?id=${item.id}`
		});
	};

	const handleReadAll = async () => {
		try {
			await markAllMessagesRead();
			await loadList(true);
			await refreshMessageTabBadge();
			uni.showToast({
				title: '已全部标记为已读',
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: e?.message || '操作失败',
				icon: 'none'
			});
		}
	};

	onShow(async () => {
		if (!ensureLoggedIn()) {
			list.value = [];
			return;
		}
		await loadList(true);
		await refreshMessageTabBadge();
	});

	onPullDownRefresh(async () => {
		await loadList(true);
		await refreshMessageTabBadge();
		uni.stopPullDownRefresh();
	});

	onReachBottom(() => {
		loadList(false);
	});
</script>

<style lang="scss">
	.message-page {
		min-height: 100vh;
		padding-bottom: 30rpx;
	}

	.message-toolbar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx 30rpx 10rpx;
		gap: 16rpx;
	}

	.message-tabs {
		flex: 1;
		white-space: nowrap;
	}

	.message-tab {
		display: inline-block;
		margin-right: 16rpx;
		padding: 10rpx 28rpx;
		border-radius: 999rpx;
		font-size: 26rpx;
		color: rgba(255, 248, 234, 0.65);
		background: rgba(255, 255, 255, 0.06);
	}

	.message-tab--active {
		color: #2f2b24;
		background: linear-gradient(90deg, #ffe8b0, #ffd58a);
		font-weight: 600;
	}

	.message-read-all {
		flex-shrink: 0;
		font-size: 24rpx;
		color: #ffd58a;
	}

	.card-panel {
		margin: 20rpx 30rpx;
		padding: 30rpx;
		background: #202324;
		border-radius: 16rpx;
	}

	.message-item__head {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		gap: 20rpx;
		margin-bottom: 16rpx;
	}

	.message-item__title-wrap {
		display: flex;
		align-items: center;
		gap: 12rpx;
		flex: 1;
		min-width: 0;
	}

	.message-item__dot {
		width: 12rpx;
		height: 12rpx;
		border-radius: 50%;
		background: #ff6b6b;
		flex-shrink: 0;
	}

	.message-item__title {
		font-size: 30rpx;
		color: #fff0cf;
		font-weight: 600;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.message-item__type {
		font-size: 22rpx;
		color: #ffd58a;
		flex-shrink: 0;
	}

	.message-item__content {
		font-size: 26rpx;
		line-height: 1.6;
		color: rgba(255, 248, 234, 0.72);
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
		margin-bottom: 20rpx;
	}

	.message-item__foot {
		display: flex;
		justify-content: space-between;
		align-items: center;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.45);
	}

	.message-item__link {
		display: flex;
		align-items: center;
		gap: 4rpx;
		color: #ffd58a;
	}

	.state-tip {
		padding: 40rpx;
		text-align: center;
		font-size: 26rpx;
		color: rgba(255, 248, 234, 0.45);
	}
</style>

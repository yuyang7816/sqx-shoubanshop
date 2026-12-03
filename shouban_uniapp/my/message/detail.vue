<template>
	<view class="message-detail-page">
		<view v-if="loading" class="state-tip">加载中...</view>
		<template v-else-if="detail">
			<view class="detail-card">
				<view class="detail-title">{{ detail.title }}</view>
				<view class="detail-meta">
					<text>{{ detail.typeLabel }}</text>
					<text>{{ detail.createTime }}</text>
				</view>
				<view class="detail-content">{{ detail.content || '暂无内容' }}</view>
				<view v-if="detail.imageUrls.length" class="detail-images">
					<image
						v-for="(img, index) in detail.imageUrls"
						:key="`${img}-${index}`"
						:src="resolveMediaUrl(img)"
						mode="widthFix"
						@click="previewImage(index)"
					></image>
				</view>
				<view v-if="detail.url" class="detail-action" @click="openLink">查看相关详情</view>
			</view>
		</template>
		<view v-else class="state-tip">消息不存在或已删除</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onLoad,
		onPullDownRefresh
	} from '@dcloudio/uni-app';
	import {
		fetchMessageInfo,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import {
		refreshMessageTabBadge
	} from '@/common/messageBadge.js';

	const messageId = ref('');
	const loading = ref(true);
	const detail = ref(null);

	const loadDetail = async () => {
		if (!messageId.value) {
			loading.value = false;
			return;
		}
		loading.value = true;
		try {
			detail.value = await fetchMessageInfo(messageId.value);
			if (detail.value?.title) {
				uni.setNavigationBarTitle({
					title: detail.value.title
				});
			}
			await refreshMessageTabBadge();
		} catch (e) {
			detail.value = null;
			uni.showToast({
				title: e?.message || '消息加载失败',
				icon: 'none'
			});
		} finally {
			loading.value = false;
		}
	};

	const previewImage = index => {
		if (!detail.value?.imageUrls?.length) {
			return;
		}
		uni.previewImage({
			current: index,
			urls: detail.value.imageUrls.map(resolveMediaUrl)
		});
	};

	const TAB_PAGE_PATHS = [
		'/pages/index/index',
		'/pages/index/plus',
		'/pages/index/welfare',
		'/pages/Mall/index',
		'/pages/my/index'
	];

	const openLink = () => {
		const url = String(detail.value?.url || '').trim();
		if (!url) {
			return;
		}
		if (/^https?:\/\//i.test(url)) {
			uni.navigateTo({
				url: `/pages/index/webView?url=${encodeURIComponent(url)}`
			});
			return;
		}
		const path = url.startsWith('/') ? url : `/${url}`;
		const tabPath = TAB_PAGE_PATHS.find(item => path === item || path.startsWith(`${item}?`));
		if (tabPath) {
			uni.switchTab({
				url: tabPath,
				fail: () => {
					uni.showToast({
						title: '暂无法打开链接',
						icon: 'none'
					});
				}
			});
			return;
		}
		uni.navigateTo({
			url: path,
			fail: () => {
				uni.showToast({
					title: '暂无法打开链接',
					icon: 'none'
				});
			}
		});
	};

	onLoad(options => {
		messageId.value = options.id || '';
		loadDetail();
	});

	onPullDownRefresh(async () => {
		await loadDetail();
		uni.stopPullDownRefresh();
	});
</script>

<style lang="scss">
	.message-detail-page {
		min-height: 100vh;
		padding: 24rpx 30rpx 40rpx;
	}

	.detail-card {
		padding: 32rpx;
		background: #202324;
		border-radius: 16rpx;
	}

	.detail-title {
		font-size: 34rpx;
		line-height: 1.5;
		color: #fff0cf;
		font-weight: 600;
	}

	.detail-meta {
		display: flex;
		justify-content: space-between;
		gap: 20rpx;
		margin: 20rpx 0 28rpx;
		font-size: 24rpx;
		color: rgba(255, 248, 234, 0.45);
	}

	.detail-content {
		font-size: 28rpx;
		line-height: 1.8;
		color: rgba(255, 248, 234, 0.86);
		white-space: pre-wrap;
		word-break: break-word;
	}

	.detail-images {
		margin-top: 24rpx;
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.detail-images image {
		width: 100%;
		border-radius: 12rpx;
	}

	.detail-action {
		margin-top: 32rpx;
		padding: 22rpx 0;
		text-align: center;
		border-radius: 999rpx;
		font-size: 28rpx;
		color: #2f2b24;
		font-weight: 600;
		background: linear-gradient(90deg, #ffe8b0, #ffd58a);
	}

	.state-tip {
		padding: 80rpx 40rpx;
		text-align: center;
		font-size: 26rpx;
		color: rgba(255, 248, 234, 0.45);
	}
</style>

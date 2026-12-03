<template>
	<view class="invite-page">
		<view class="stats-card">
			<view class="stats-card__item stats-card__item--link" @click="goInviteRecord">
				<view class="stats-card__value">{{ stats.inviteCount }}</view>
				<view class="stats-card__label">累计邀请</view>
			</view>
			<view class="stats-card__item stats-card__item--link" @click="goPlusHistory">
				<view class="stats-card__value">{{ stats.earnedPlusCoins }}</view>
				<view class="stats-card__label">已获得PLUS币</view>
			</view>
		</view>

		<view class="invite-banner-wrap">
			<image class="invite-banner" :src="activity.banner" mode="widthFix"></image>
		</view>

		<view class="user-card">
			<view class="user-card__left">
				<image class="user-card__avatar" :src="avatar || '/static/logo.png'" mode="aspectFill"></image>
				<view>
					<view class="user-card__name">{{ userName || '潮玩体验官' }}</view>
					<view class="user-card__code">我的邀请码：{{ invitationCode || '--' }}</view>
				</view>
			</view>
			<image class="user-card__qr" v-if="qrImg" :src="qrImg" mode="aspectFill" show-menu-by-longpress></image>
		</view>

		<view class="section">
			<view class="share-actions">
				<view class="share-actions__btn share-actions__btn--ghost" @click="shareText">文案推广</view>
				<view class="share-actions__btn" @click="getShareImg">分享海报</view>
			</view>
			<!-- #ifdef MP-WEIXIN -->
			<button class="share-actions__wx" open-type="share">转发给好友</button>
			<!-- #endif -->
		</view>

		<view class="qrcode-box" v-if="qrCodeUrl">
			<up-qrcode ref="qrCodeRef" :size="200" @result="resultQr" :val="qrCodeUrl"></up-qrcode>
		</view>
		<canvas canvas-id="myShareImg" id="myShareImg" :style="{width: shareImgWidth + 'px', height: shareImgHeight + 'px'}"
			class="share-canvas"></canvas>

		<up-popup :show="showShareImg" @close="closeShareImg" mode="center" :safeAreaInsetBottom="false">
			<view class="poster-popup">
				<image class="poster-popup__img" :src="canvasImgSrc"
					:style="{width: shareImgWidth + 'px', height: shareImgHeight + 'px'}" mode="aspectFit"
					show-menu-by-longpress></image>
				<view class="poster-popup__actions">
					<view class="poster-popup__btn" @click="savePoster">保存海报</view>
				</view>
				<!-- #ifdef H5 -->
				<view class="poster-popup__tip">也可长按图片保存到相册</view>
				<!-- #endif -->
			</view>
		</up-popup>

		<AppModalHost />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		nextTick,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onShareAppMessage
	} from '@dcloudio/uni-app';
	import {
		buildInviteRegisterUrl,
		buildInviteSharePath
	} from '@/common/invite.js';
	import {
		loadInviteConfig,
		fetchInviteH5Domain,
		INVITE_DEFAULTS
	} from '@/common/inviteConfig.js';
	import {
		fetchReferralData,
		fetchPlusCoinBalance,
		fetchInviteWxacode
	} from '@/common/mallApi.js';
	import {
		buildInvitePoster,
		ensureInviteQrImage,
		resolvePosterBackground
	} from '@/common/invitePoster.js';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';
	import {
		showAppModal
	} from '@/common/appModal.js';
	import {
		get
	} from '@/common/httpRequest.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';

	const activity = reactive({
		banner: INVITE_DEFAULTS.banner,
		poster: INVITE_DEFAULTS.poster,
		subtitle: INVITE_DEFAULTS.subtitle,
		title: INVITE_DEFAULTS.title,
		intro: INVITE_DEFAULTS.intro,
		inviteeReward: INVITE_DEFAULTS.inviteeReward,
		shareText: INVITE_DEFAULTS.shareText,
		registerReward: '100',
		firstOrderReward: '50',
		plusDrawReward: '30'
	});
	const stats = reactive({
		inviteCount: 0,
		earnedPlusCoins: 0
	});
	const posterImage = ref(activity.poster);
	const invitationCode = ref('');
	const userName = ref('');
	const avatar = ref('');
	const shareDomain = ref('');
	const qrImg = ref('');
	const qrCodeUrl = ref('');
	const shareImgWidth = ref(uni.rpx2px(686));
	const shareImgHeight = ref(uni.rpx2px(632));
	const canvasImgSrc = ref('');
	const showShareImg = ref(false);
	const posterReady = ref(false);
	const qrCodeRef = ref(null);
	const pageInstance = getCurrentInstance();

	const refreshInviteData = async () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		try {
			const [referral, plusCoin] = await Promise.all([
				fetchReferralData(),
				fetchPlusCoinBalance()
			]);
			stats.inviteCount = referral.inviteCount || 0;
			stats.earnedPlusCoins = plusCoin.totalIncome || 0;
		} catch (e) {
			stats.inviteCount = 0;
			stats.earnedPlusCoins = 0;
		}
	};

	const goInviteRecord = () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		uni.navigateTo({
			url: '/my/inviteRecord'
		});
	};

	const goPlusHistory = () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		uni.navigateTo({
			url: '/my/invitePlusHistory'
		});
	};

	const applyInviteConfig = config => {
		Object.assign(activity, config);
		posterImage.value = config.poster || config.banner || INVITE_DEFAULTS.poster;
	};

	const updatePosterSize = async () => {
		if (!posterImage.value) {
			return;
		}
		try {
			const imgInfo = await new Promise((resolve, reject) => {
				uni.getImageInfo({
					src: resolvePosterBackground(posterImage.value) || posterImage.value,
					success: resolve,
					fail: reject
				});
			});
			shareImgHeight.value = (shareImgWidth.value * imgInfo.height) / imgInfo.width;
			posterReady.value = true;
		} catch (e) {
			posterReady.value = false;
		}
	};

	const loadPageConfig = async () => {
		const [config, domain] = await Promise.all([
			loadInviteConfig(),
			fetchInviteH5Domain()
		]);
		applyInviteConfig(config);
		shareDomain.value = domain;
		updateShareUrl();
		await updatePosterSize();
	};

	const normalizeBase64Image = base64 => {
		const text = String(base64 || '').trim();
		if (!text) {
			return '';
		}
		return text.startsWith('data:') ? text : `data:image/png;base64,${text}`;
	};

	const refreshQrImage = async () => ensureInviteQrImage({
		qrCodeRef,
		qrCodeUrl,
		qrImg
	});

	const updateShareUrl = async () => {
		qrCodeUrl.value = buildInviteRegisterUrl(shareDomain.value, invitationCode.value);
		canvasImgSrc.value = '';
		await loadInviteQrCode();
	};

	const loadInviteQrCode = async () => {
		qrImg.value = '';
		if (!invitationCode.value) {
			qrCodeUrl.value = '';
			return;
		}
		// #ifdef MP-WEIXIN
		try {
			const wxacode = await fetchInviteWxacode();
			const wxacodeImage = normalizeBase64Image(wxacode.imageBase64);
			if (wxacodeImage) {
				qrImg.value = wxacodeImage;
				return;
			}
		} catch (e) {
			// 降级为 H5 链接二维码
		}
		// #endif
		qrCodeUrl.value = buildInviteRegisterUrl(shareDomain.value, invitationCode.value);
		await nextTick();
		try {
			const path = await refreshQrImage();
			if (path) {
				qrImg.value = path;
			}
		} catch (e) {
			// 分享海报时会再次尝试导出
		}
	};

	const loadUserInfo = async () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		try {
			const res = await get('/app/base/user/info');
			if (res.code !== 0 || !res.data) {
				return;
			}
			invitationCode.value = res.data.invitationCode || '';
			userName.value = res.data.userName || res.data.nickName || '';
			avatar.value = res.data.avatar || '';
			await updateShareUrl();
		} catch (e) {
			// ignore
		}
	};

	const closeShareImg = () => {
		showShareImg.value = false;
	};

	const waitForQrImage = async () => {
		if (qrImg.value) {
			return qrImg.value;
		}
		return refreshQrImage();
	};

	const getShareImg = async () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		if (!invitationCode.value) {
			await showAppModal({
				title: '提示',
				content: '请先登录并获取邀请码后再分享',
				showCancel: false
			});
			return;
		}
		if (canvasImgSrc.value) {
			showShareImg.value = true;
			return;
		}
		await shareImg();
	};

	const shareImg = async () => {
		if (!posterImage.value) {
			uni.showToast({
				title: '海报背景未配置',
				icon: 'none'
			});
			return;
		}
		uni.showLoading({
			title: '生成中...'
		});
		try {
			if (!posterReady.value) {
				await updatePosterSize();
			}
			const qrSrc = await waitForQrImage();
			const posterPath = await buildInvitePoster({
				width: shareImgWidth.value,
				height: shareImgHeight.value,
				posterUrl: posterImage.value,
				avatarUrl: avatar.value || '/static/logo.png',
				userName: userName.value,
				invitationCode: invitationCode.value,
				qrSrc,
				componentInstance: pageInstance?.proxy
			});
			canvasImgSrc.value = posterPath;
			showShareImg.value = true;
		} catch (e) {
			uni.showToast({
				title: e?.message || '海报生成失败',
				icon: 'none'
			});
		} finally {
			uni.hideLoading();
		}
	};

	const resultQr = value => {
		const path = typeof value === 'string'
			? value.trim()
			: String(value?.tempFilePath || '').trim();
		if (path) {
			qrImg.value = path;
		}
	};

	const shareText = async () => {
		if (!ensureLoggedIn('/pages/my/invitationUser')) {
			return;
		}
		if (!invitationCode.value) {
			await showAppModal({
				title: '提示',
				content: '请先登录并获取邀请码后再分享',
				showCancel: false
			});
			return;
		}
		const shareUrl = buildInviteRegisterUrl(shareDomain.value, invitationCode.value);
		const content = `${activity.shareText}${invitationCode.value}\n${shareUrl}`;
		const result = await showAppModal({
			title: '文案推广',
			content,
			cancelText: '关闭',
			confirmText: '一键复制',
			showCancel: true
		});
		if (result.confirm) {
			uni.setClipboardData({
				data: content,
				success: () => {
					uni.showToast({
						title: '复制成功',
						icon: 'none'
					});
				}
			});
		}
	};

	const savePoster = async () => {
		if (!canvasImgSrc.value) {
			uni.showToast({
				title: '请先生成海报',
				icon: 'none'
			});
			return;
		}
		// #ifdef H5
		try {
			const link = document.createElement('a');
			link.href = canvasImgSrc.value;
			link.download = `invite-poster-${invitationCode.value || 'share'}.png`;
			link.click();
			uni.showToast({
				title: '已开始下载',
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: '请长按图片保存',
				icon: 'none'
			});
		}
		return;
		// #endif

		// #ifdef MP-WEIXIN || APP-PLUS
		uni.saveImageToPhotosAlbum({
			filePath: canvasImgSrc.value,
			success: () => {
				uni.showToast({
					title: '已保存到相册',
					icon: 'success'
				});
			},
			fail: async err => {
				const msg = String(err?.errMsg || '');
				if (msg.includes('auth deny') || msg.includes('authorize')) {
					await showAppModal({
						title: '提示',
						content: '需要相册权限才能保存海报，请在设置中开启',
						showCancel: false
					});
					return;
				}
				uni.showToast({
					title: '保存失败，请长按图片保存',
					icon: 'none'
				});
			}
		});
		// #endif
	};

	onLoad(async () => {
		await loadPageConfig();
		await loadUserInfo();
		await refreshInviteData();
	});

	onShow(async () => {
		await refreshInviteData();
	});

	// #ifdef MP-WEIXIN
	onShareAppMessage(() => ({
		title: `${activity.title} · ${activity.subtitle}`,
		path: buildInviteSharePath(invitationCode.value, 'register'),
		imageUrl: activity.banner
	}));
	// #endif
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.invite-page {
		padding-bottom: 40rpx;
	}

	.stats-card,
	.invite-banner-wrap,
	.user-card,
	.section,
	.invite-intro {
		margin: 24rpx 30rpx 0;
	}

	.stats-card {
		display: flex;
		padding: 24rpx 0;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.stats-card__item {
		flex: 1;
		text-align: center;
	}

	.stats-card__item--link:active {
		opacity: 0.75;
	}

	.stats-card__value {
		font-size: 36rpx;
		font-weight: bold;
		color: #FFE8C7;
	}

	.stats-card__label {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: rgba(255, 244, 227, 0.7);
	}

	.invite-banner-wrap {
		position: relative;
		border-radius: 16rpx;
		overflow: hidden;
	}

	.invite-banner {
		width: 100%;
		height: auto;
		display: block;
	}

	.user-card {
		position: relative;
		z-index: 2;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx;
		margin: -150rpx 30rpx 0;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.user-card__left {
		display: flex;
		align-items: center;
	}

	.user-card__avatar {
		width: 96rpx;
		height: 96rpx;
		border-radius: 50%;
		margin-right: 20rpx;
	}

	.user-card__name {
		font-size: 30rpx;
		font-weight: bold;
		color: #FFFFE8;
	}

	.user-card__code {
		margin-top: 8rpx;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.75);
	}

	.user-card__qr {
		width: 100rpx;
		height: 100rpx;
		border-radius: 8rpx;
		background: #fff;
	}

	.section__title {
		margin-bottom: 20rpx;
		font-size: 32rpx;
		font-weight: bold;
		color: #FFFFE8;
	}

	.share-actions {
		display: flex;
		justify-content: space-between;
		gap: 20rpx;
	}

	.share-actions__btn {
		flex: 1;
		min-width: 0;
		height: 80rpx;
		border-radius: 14rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-size: 28rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.share-actions__btn--ghost {
		background: transparent;
		color: #FFE8C7;
		border: 1px solid rgba(255, 232, 199, 0.5);
	}

	.share-actions__wx {
		margin-top: 20rpx;
		height: 80rpx;
		line-height: 80rpx;
		border-radius: 14rpx;
		background: rgba(255, 232, 199, 0.12);
		color: #FFE8C7;
		font-size: 28rpx;
	}

	.invite-intro {
		padding: 28rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.invite-intro__tag {
		display: inline-block;
		padding: 6rpx 16rpx;
		border-radius: 8rpx;
		background: rgba(255, 232, 199, 0.16);
		font-size: 22rpx;
		color: #FFE8C7;
	}

	.invite-intro__title {
		margin-top: 16rpx;
		font-size: 40rpx;
		font-weight: bold;
		color: #FFFFE8;
	}

	.invite-intro__desc,
	.invite-intro__tip,
	.invite-intro__reward {
		margin-top: 12rpx;
		font-size: 26rpx;
		line-height: 1.8;
		color: rgba(255, 244, 227, 0.82);
	}

	.qrcode-box,
	.share-canvas {
		position: fixed;
		left: -1000px;
		top: -1000px;
	}

	.poster-popup {
		padding: 20rpx;
	}

	.poster-popup__img {
		display: block;
		border-radius: 12rpx;
	}

	.poster-popup__actions {
		margin-top: 24rpx;
		display: flex;
		justify-content: center;
	}

	.poster-popup__btn {
		min-width: 280rpx;
		height: 72rpx;
		line-height: 72rpx;
		text-align: center;
		border-radius: 12rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-size: 28rpx;
	}

	.poster-popup__tip {
		margin-top: 16rpx;
		text-align: center;
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.65);
	}
</style>

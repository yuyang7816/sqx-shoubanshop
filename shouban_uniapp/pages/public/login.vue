<template>
	<view class="page-entry">
		<view class="entry-bg" />

		<view class="entry-content">
			<view class="brand-section">
				<view class="brand-glow" />
				<image class="brand-logo" src="/static/logo.png" mode="aspectFit" />
				<view class="brand-title">手办商城</view>
				<view class="brand-subtitle">正版手办 · 收藏热爱</view>
			</view>

			<view class="method-card">
				<view class="method-title">{{ isMpWeixin ? '微信快捷登录' : '选择登录方式' }}</view>

				<!-- #ifdef MP-WEIXIN -->
				<view class="method-list">
					<button
						v-if="mpNeedBindPhone"
						class="method-btn primary mp-native-btn"
						open-type="getPhoneNumber"
						@getphonenumber="onGetPhoneNumber"
					>
						<u-icon class="method-icon" name="phone-fill" color="#2F2B24" size="20px" />
						<text class="method-label">授权手机号完成登录</text>
					</button>
					<view
						v-else
						class="method-btn primary"
						@click="handleLogin('mp-weixin')"
					>
						<u-icon class="method-icon" name="weixin-fill" color="#07C160" size="20px" />
						<text class="method-label">微信一键登录</text>
					</view>
					<view class="mp-bind-tip" v-if="mpNeedBindPhone">首次登录需授权微信绑定手机号</view>
				</view>
				<!-- #endif -->

				<!-- #ifndef MP-WEIXIN -->
				<view class="method-list">
					<view
						v-for="item in loginMethods"
						:key="item.key"
						class="method-btn"
						:class="{ primary: item.primary, plain: !item.primary }"
						@click="handleLogin(item.key)"
					>
						<u-icon class="method-icon" :name="methodIcon(item.key)" :color="methodIconColor(item.key)" size="20px" />
						<text class="method-label">{{ item.label }}</text>
					</view>
				</view>
				<!-- #endif -->
			</view>

			<view class="agreement-row" @click="check = !check">
				<view class="checkbox" :class="{ checked: check }">
					<u-icon v-if="check" class="check-icon" name="checkmark" size="14px" color="#2F2B24" />
				</view>
				<view class="agreement-text">
					登录即代表同意
					<text class="agreement-link" @click.stop="goNav('/my/setting/xieyi')">《用户服务协议》</text>
					及
					<text class="agreement-link" @click.stop="goNav('/my/setting/mimi')">《隐私政策》</text>
				</view>
			</view>

			<!-- #ifndef MP-WEIXIN -->
			<view class="bottom-bar">
				<text class="bottom-text">还没有账号?</text>
				<text class="bottom-link" @click="goRegister">立即注册</text>
			</view>
			<!-- #endif -->
		</view>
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
		getLoginMethods,
		performLogin,
		handleOAuthReturn,
		bindMpWeixinPhone
	} from '@/common/auth.js';
	import {
		getRuntimePlatform,
		isLoggedIn,
		finishLoginNavigation,
		setLoginRedirect
	} from '@/common/platform.js';
	import {
		loadOaOAuthConfig
	} from '@/common/oaOAuthConfig.js';

	const check = ref(false);
	const loginMethods = ref([]);
	const mpNeedBindPhone = ref(false);
	const wxOpenId = ref('');
	const isMpWeixin = computed(() => getRuntimePlatform() === 'mp-weixin');

	const refreshPageState = () => {
		loginMethods.value = getLoginMethods();
		const cachedOpenId = uni.getStorageSync('wxBindOpenId');
		if (cachedOpenId) {
			mpNeedBindPhone.value = true;
			wxOpenId.value = cachedOpenId;
		}
	};

	const methodIcon = key => {
		const map = {
			'mp-weixin': 'weixin-fill',
			'app-weixin': 'weixin-fill',
			'oa-oauth': 'weixin-fill',
			'password': 'lock-fill',
			'phone-code': 'phone-fill'
		};
		return map[key] || 'lock-fill';
	};

	const methodIconColor = key => {
		if (['mp-weixin', 'app-weixin', 'oa-oauth'].includes(key)) {
			return '#07C160';
		}
		return '';
	};

	onLoad(option => {
		if (option.redirect) {
			setLoginRedirect(decodeURIComponent(option.redirect));
		}
	});

	onShow(async () => {
		await loadOaOAuthConfig();
		refreshPageState();
		if (isLoggedIn()) {
			finishLoginNavigation();
			return;
		}
		await handleOAuthReturn();
	});

	const ensureAgreed = () => {
		if (!check.value) {
			uni.showToast({
				title: '请阅读并同意协议',
				icon: 'none'
			});
			return false;
		}
		return true;
	};

	const handleLogin = async method => {
		if (!ensureAgreed()) return;
		try {
			uni.showLoading({
				title: '登录中...'
			});
			const result = await performLogin(method);
			uni.hideLoading();
			if (result?.needBindPhone) {
				mpNeedBindPhone.value = true;
				wxOpenId.value = result.openId || '';
				uni.showToast({
					title: '请授权手机号完成登录',
					icon: 'none'
				});
				return;
			}
			if (result?.navigated || result?.redirecting) {
				return;
			}
			uni.showToast({
				title: '登录成功'
			});
		} catch (error) {
			uni.hideLoading();
			uni.showToast({
				title: error?.msg || error?.message || '登录失败',
				icon: 'none'
			});
		}
	};

	const onGetPhoneNumber = async event => {
		if (!ensureAgreed()) return;
		const detail = event?.detail || {};
		if (detail.errMsg && !detail.errMsg.includes('ok')) {
			if (!detail.errMsg.includes('deny') && !detail.errMsg.includes('cancel')) {
				uni.showToast({
					title: '授权已取消',
					icon: 'none'
				});
			}
			return;
		}
		const phoneCode = detail.code;
		const openId = wxOpenId.value || uni.getStorageSync('wxBindOpenId');
		if (!phoneCode || !openId) {
			uni.showToast({
				title: '授权信息无效，请重新登录',
				icon: 'none'
			});
			mpNeedBindPhone.value = false;
			return;
		}
		try {
			uni.showLoading({
				title: '登录中...'
			});
			await bindMpWeixinPhone(phoneCode, openId);
			uni.hideLoading();
			mpNeedBindPhone.value = false;
			wxOpenId.value = '';
			uni.showToast({
				title: '登录成功'
			});
			finishLoginNavigation();
		} catch (error) {
			uni.hideLoading();
			uni.showToast({
				title: error?.msg || error?.message || '登录失败',
				icon: 'none'
			});
		}
	};

	const goNav = url => {
		uni.navigateTo({
			url
		});
	};

	const goRegister = () => {
		uni.navigateTo({
			url: '/pages/public/register'
		});
	};
</script>

<style lang="scss">
	page {
		background: #0d0d0d;
	}

	.page-entry {
		min-height: 100vh;
		position: relative;
		overflow: hidden;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.entry-bg {
		position: absolute;
		inset: 0;
		background: radial-gradient(circle at 50% 20%, #2a2018 0%, #0d0d0d 55%);
		z-index: 0;

		&::before {
			content: '';
			position: absolute;
			left: 50%;
			top: 10%;
			transform: translateX(-50%);
			width: 600rpx;
			height: 600rpx;
			border-radius: 50%;
			background: radial-gradient(circle, rgba(254, 228, 191, 0.12) 0%, transparent 70%);
			filter: blur(40rpx);
		}
	}

	.entry-content {
		position: relative;
		z-index: 1;
		min-height: 100vh;
		padding: 0 48rpx 60rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
	}

	.brand-section {
		padding-top: 180rpx;
		padding-bottom: 80rpx;
		text-align: center;
		position: relative;
	}

	.brand-glow {
		position: absolute;
		left: 50%;
		top: 180rpx;
		transform: translateX(-50%);
		width: 220rpx;
		height: 220rpx;
		border-radius: 50%;
		background: radial-gradient(circle, rgba(254, 228, 191, 0.22) 0%, transparent 70%);
		filter: blur(30rpx);
	}

	.brand-logo {
		width: 180rpx;
		height: 180rpx;
		border-radius: 48rpx;
		background: linear-gradient(135deg, #2a2520 0%, #1a1714 100%);
		box-shadow: 0 20rpx 50rpx rgba(254, 228, 191, 0.15);
		margin-bottom: 36rpx;
		position: relative;
		z-index: 1;
	}

	.brand-title {
		font-size: 52rpx;
		font-weight: 800;
		color: #FFF8EA;
		letter-spacing: 6rpx;
		margin-bottom: 14rpx;
	}

	.brand-subtitle {
		font-size: 26rpx;
		color: #8a8279;
		margin-bottom: 24rpx;
	}

	.method-card {
		background: rgba(255, 255, 255, 0.04);
		border: 1px solid rgba(254, 228, 191, 0.12);
		border-radius: 40rpx;
		padding: 44rpx 36rpx;
		backdrop-filter: blur(12rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.35);
		margin-bottom: 36rpx;
	}

	.method-title {
		font-size: 30rpx;
		color: #a8a098;
		margin-bottom: 32rpx;
		text-align: center;
	}

	.method-list {
		display: flex;
		flex-direction: column;
		gap: 24rpx;
	}

	.method-btn {
		width: 100%;
		height: 96rpx;
		border-radius: 28rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 16rpx;
		transition: transform 0.15s ease, opacity 0.2s ease;

		&:active {
			transform: scale(0.985);
		}
	}

	.mp-native-btn {
		margin: 0;
		padding: 0;
		border: none;
		line-height: 96rpx;

		&::after {
			border: none;
		}
	}

	.method-btn.primary {
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		box-shadow: 0 12rpx 36rpx rgba(254, 228, 191, 0.25);

		.method-icon,
		.method-label {
			color: #2F2B24;
		}
	}

	.method-btn.plain {
		background: rgba(255, 255, 255, 0.06);
		border: 1px solid rgba(255, 255, 255, 0.1);

		.method-icon,
		.method-label {
			color: #FFF8EA;
		}
	}

	.method-icon {
		display: flex;
		align-items: center;
	}

	.method-label {
		font-size: 30rpx;
		font-weight: 600;
	}

	.mp-bind-tip {
		font-size: 22rpx;
		color: #8a8279;
		text-align: center;
		line-height: 1.5;
	}

	.agreement-row {
		display: flex;
		align-items: flex-start;
		justify-content: center;
		margin-bottom: 32rpx;
		padding: 0 24rpx;
	}

	.checkbox {
		width: 32rpx;
		height: 32rpx;
		border-radius: 8rpx;
		border: 1px solid rgba(254, 228, 191, 0.35);
		margin-right: 16rpx;
		margin-top: 4rpx;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		transition: all 0.2s ease;

		&.checked {
			background: linear-gradient(135deg, #FEF2DC 0%, #FEE4BF 100%);
			border-color: transparent;
		}
	}

	.check-icon {
		display: flex;
		align-items: center;
	}

	.agreement-text {
		font-size: 24rpx;
		color: #7a746c;
		line-height: 1.6;
	}

	.agreement-link {
		color: #FEE4BF;
	}

	.bottom-bar {
		margin-top: auto;
		padding-top: 48rpx;
		text-align: center;
	}

	.bottom-text {
		font-size: 26rpx;
		color: #7a746c;
	}

	.bottom-link {
		font-size: 26rpx;
		color: #FEE4BF;
		font-weight: 600;
		margin-left: 8rpx;
	}
</style>

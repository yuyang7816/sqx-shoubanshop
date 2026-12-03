<template>
	<view class="page-login">
		<!-- 顶部装饰与标题 -->
		<view class="login-header">
			<view class="brand-logo">
				<image class="logo-image" src="/static/logo.png" mode="aspectFit" />
			</view>
			<view class="brand-title">欢迎回来</view>
			<view class="brand-subtitle">登录后继续探索手办商城</view>
		</view>

		<!-- 登录方式切换 -->
		<view class="login-card">
			<view class="tab-bar">
				<view
					class="tab-item"
					:class="{ active: loginMode === 'password' }"
					@click="switchMode('password')"
				>
					<view class="tab-label">密码登录</view>
					<view v-if="loginMode === 'password'" class="tab-line" />
				</view>
				<view
					class="tab-item"
					:class="{ active: loginMode === 'code' }"
					@click="switchMode('code')"
				>
					<view class="tab-label">验证码登录</view>
					<view v-if="loginMode === 'code'" class="tab-line" />
				</view>
			</view>

			<view class="form-body">
				<!-- 手机号 -->
				<view class="input-group">
					<text class="input-label">手机号</text>
				<view class="input-wrap">
					<up-input
						v-model="phone"
						class="input-core"
						color="#FFF8EA"
						maxlength="11"
							type="number"
							border="none"
							placeholder="请输入手机号"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>

				<!-- 密码 -->
				<view v-if="loginMode === 'password'" class="input-group">
					<text class="input-label">密码</text>
					<view class="input-wrap">
						<up-input
							v-model="password"
							class="input-core"
							color="#FFF8EA"
							maxlength="20"
							border="none"
							type="password"
							placeholder="请输入密码"
							placeholder-class="input-placeholder"
						/>
					</view>
					<view class="input-extra">
						<text class="link-text" @click="forget">忘记密码?</text>
					</view>
				</view>

				<!-- 验证码 -->
				<view v-else class="input-group">
					<text class="input-label">验证码</text>
					<view class="input-wrap code-wrap">
						<up-input
							v-model="code"
							class="input-core"
							color="#FFF8EA"
							maxlength="6"
							border="none"
							type="number"
							placeholder="请输入验证码"
							placeholder-class="input-placeholder"
						/>
						<view
							class="code-btn"
							:class="{ disabled: !!timer }"
							@click="getCode"
						>
							{{ codeText }}
						</view>
					</view>
				</view>
			</view>

			<!-- 提交按钮 -->
			<view class="submit-btn" :class="{ loading: submitting }" @click="submitLogin">
				<text class="submit-text">{{ loginMode === 'password' ? '登 录' : '验证码登录' }}</text>
			</view>
		</view>

		<!-- 底部引导 -->
		<view class="bottom-bar">
			<text class="bottom-text">还没有账号?</text>
			<text class="bottom-link" @click="goRegister">立即注册</text>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	import {
		loginWithPassword,
		loginWithPhoneCode
	} from '@/common/auth.js';
	import {
		finishLoginNavigation
	} from '@/common/platform.js';
	import {
		createCountdown,
		requestPhoneVerifyCode,
		validatePhone
	} from '@/common/verifyCode.js';

	const phone = ref('');
	const password = ref('');
	const code = ref('');
	const loginMode = ref('password');
	const timer = ref(null);
	const codeText = ref('获取验证码');
	const submitting = ref(false);

	const switchMode = mode => {
		loginMode.value = mode;
	};

	const goRegister = () => {
		uni.navigateTo({
			url: '/pages/public/register'
		});
	};

	const forget = () => {
		uni.navigateTo({
			url: '/pages/public/forgetPwd'
		});
	};

	const startCodeCountdown = () => {
		if (timer.value) {
			clearInterval(timer.value);
		}
		codeText.value = '60s后重新获取';
		timer.value = createCountdown({
			onTick: remain => {
				codeText.value = `${remain}s后重新获取`;
			},
			onFinish: () => {
				timer.value = null;
				codeText.value = '获取验证码';
			}
		});
	};

	const getCode = async () => {
		if (timer.value) {
			return;
		}
		const sent = await requestPhoneVerifyCode({
			phone: phone.value,
			bizCode: 'login',
			onCode: value => {
				code.value = value;
			}
		});
		if (sent) {
			startCodeCountdown();
		}
	};

	const submitLogin = () => {
		if (!phone.value) {
			uni.showToast({
				title: '请输入手机号',
				icon: 'none'
			});
			return;
		}
		if (!validatePhone(phone.value)) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			});
			return;
		}

		if (loginMode.value === 'password') {
			if (!password.value) {
				uni.showToast({
					title: '请输入密码',
					icon: 'none'
				});
				return;
			}
			if (submitting.value) {
				return;
			}
			submitting.value = true;
			uni.showLoading({
				title: '登录中...'
			});
			loginWithPassword({
				password: password.value,
				phoneNo: phone.value
			}).then(() => {
				uni.hideLoading();
				uni.showToast({
					title: '登录成功'
				});
				setTimeout(() => {
					finishLoginNavigation();
				}, 600);
			}).catch(res => {
				uni.hideLoading();
				submitting.value = false;
				uni.showToast({
					title: res?.msg || '登录失败',
					icon: 'none'
				});
			});
			return;
		}

		if (!code.value) {
			uni.showToast({
				title: '请输入验证码',
				icon: 'none'
			});
			return;
		}
		if (submitting.value) {
			return;
		}
		submitting.value = true;
		uni.showLoading({
			title: '登录中...'
		});
		loginWithPhoneCode({
			phoneNo: phone.value,
			verifyCode: code.value
		}).then(() => {
			uni.hideLoading();
			uni.showToast({
				title: '登录成功'
			});
			setTimeout(() => {
				finishLoginNavigation();
			}, 600);
		}).catch(res => {
			uni.hideLoading();
			submitting.value = false;
			uni.showToast({
				title: res?.msg || '登录失败',
				icon: 'none'
			});
		});
	};

	onLoad(option => {
		if (option.mode === 'code') {
			loginMode.value = 'code';
		}
	});
</script>

<style lang="scss">
	page {
		background: #0d0d0d;
	}

	.page-login {
		min-height: 100vh;
		padding: 0 40rpx 60rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		background: linear-gradient(180deg, #1a1512 0%, #0d0d0d 45%);
	}

	.login-header {
		padding-top: 140rpx;
		padding-bottom: 60rpx;
		text-align: center;
	}

	.brand-logo {
		width: 160rpx;
		height: 160rpx;
		margin: 0 auto 32rpx;
		border-radius: 40rpx;
		background: linear-gradient(135deg, #2a2520 0%, #1a1714 100%);
		box-shadow: 0 16rpx 40rpx rgba(254, 228, 191, 0.12);
		display: flex;
		align-items: center;
		justify-content: center;
		overflow: hidden;

		.logo-image {
			width: 110rpx;
			height: 110rpx;
			border-radius: 24rpx;
		}
	}

	.brand-title {
		font-size: 48rpx;
		font-weight: 700;
		color: #FFF8EA;
		letter-spacing: 2rpx;
		margin-bottom: 16rpx;
	}

	.brand-subtitle {
		font-size: 26rpx;
		color: #8a8279;
	}

	.login-card {
		background: rgba(255, 255, 255, 0.04);
		border: 1px solid rgba(254, 228, 191, 0.12);
		border-radius: 40rpx;
		padding: 48rpx 36rpx 56rpx;
		backdrop-filter: blur(12rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.35);
	}

	.tab-bar {
		display: flex;
		align-items: center;
		margin-bottom: 48rpx;
		border-bottom: 1px solid rgba(255, 255, 255, 0.06);
	}

	.tab-item {
		flex: 1;
		padding-bottom: 24rpx;
		position: relative;
		text-align: center;
		cursor: pointer;
	}

	.tab-label {
		font-size: 30rpx;
		color: #7a746c;
		font-weight: 500;
		transition: color 0.25s ease;
	}

	.tab-item.active .tab-label {
		color: #FEE4BF;
		font-weight: 600;
	}

	.tab-line {
		position: absolute;
		bottom: -1px;
		left: 50%;
		transform: translateX(-50%);
		width: 48rpx;
		height: 4rpx;
		border-radius: 2rpx;
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		box-shadow: 0 0 12rpx rgba(254, 228, 191, 0.45);
	}

	.form-body {
		margin-bottom: 48rpx;
	}

	.input-group {
		margin-bottom: 36rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.input-label {
		display: block;
		font-size: 26rpx;
		color: #a8a098;
		margin-bottom: 18rpx;
		padding-left: 8rpx;
	}

	.input-wrap {
		display: flex;
		align-items: center;
		background: rgba(255, 248, 234, 0.1);
		border: 1px solid rgba(255, 248, 234, 0.18);
		border-radius: 24rpx;
		padding: 0 24rpx;
		height: 96rpx;
		transition: border-color 0.25s ease, box-shadow 0.25s ease;

		&:focus-within {
			border-color: rgba(254, 228, 191, 0.35);
			box-shadow: 0 0 0 3rpx rgba(254, 228, 191, 0.08);
		}
	}

	.input-core {
		flex: 1;
		min-width: 0;
		font-size: 28rpx;
		color: #FFF8EA;
	}

	:deep(.u-input__input) {
		color: #FFF8EA !important;
	}

	:deep(.input-placeholder) {
		color: rgba(255, 248, 234, 0.72) !important;
		font-size: 28rpx !important;
	}

	.code-wrap {
		padding-right: 12rpx;

		.input-core {
			margin-right: 12rpx;
		}
	}

	.code-btn {
		flex-shrink: 0;
		padding: 0 24rpx;
		height: 68rpx;
		border-radius: 18rpx;
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		color: #2F2B24;
		font-size: 24rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		white-space: nowrap;
		box-shadow: 0 6rpx 18rpx rgba(254, 228, 191, 0.22);
	}

	.code-btn.disabled {
		background: rgba(254, 228, 191, 0.25);
		color: #7a746c;
		box-shadow: none;
	}

	.input-extra {
		display: flex;
		justify-content: flex-end;
		margin-top: 16rpx;
		padding-right: 8rpx;
	}

	.link-text {
		font-size: 24rpx;
		color: #FEE4BF;
	}

	.submit-btn {
		width: 100%;
		height: 96rpx;
		border-radius: 28rpx;
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 12rpx 36rpx rgba(254, 228, 191, 0.28);
		transition: transform 0.15s ease, opacity 0.2s ease;

		&:active {
			transform: scale(0.985);
		}
	}

	.submit-btn.loading {
		opacity: 0.75;
	}

	.submit-text {
		font-size: 32rpx;
		font-weight: 700;
		color: #2F2B24;
		letter-spacing: 4rpx;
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

<template>
	<view class="page-forget">
		<!-- 顶部返回与标题 -->
		<view class="forget-header">
			<view class="back-btn" @click="goBack">
				<u-icon class="back-icon" name="arrow-left" size="20px" color="#FFF8EA" />
			</view>
			<view class="header-title">找回密码</view>
			<view class="header-subtitle">验证手机号后重置密码</view>
		</view>

		<!-- 进度指示 -->
		<view class="step-bar">
			<view class="step-item active">
				<view class="step-num">1</view>
				<text class="step-label">验证</text>
			</view>
			<view class="step-connector" />
			<view class="step-item">
				<view class="step-num">2</view>
				<text class="step-label">重置</text>
			</view>
			<view class="step-connector" />
			<view class="step-item">
				<view class="step-num">3</view>
				<text class="step-label">完成</text>
			</view>
		</view>

		<!-- 表单卡片 -->
		<view class="forget-card">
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
							placeholder="请输入注册手机号"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>

				<!-- 验证码 -->
				<view class="input-group">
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
							{{ text }}
						</view>
					</view>
				</view>

				<!-- 新密码 -->
				<view class="input-group">
					<text class="input-label">新密码</text>
					<view class="input-wrap">
						<up-input
							v-model="password"
							class="input-core"
							color="#FFF8EA"
							maxlength="20"
							border="none"
							type="password"
							placeholder="请设置6-20位新密码"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>
			</view>

			<!-- 提交按钮 -->
			<view class="submit-btn" :class="{ loading: submitting }" @click="submitReset">
				<text class="submit-text">确认重置</text>
			</view>
		</view>

		<!-- 底部引导 -->
		<view class="bottom-bar">
			<text class="bottom-text">想起密码了?</text>
			<text class="bottom-link" @click="goLogin">返回登录</text>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		createCountdown,
		requestPhoneVerifyCode,
		validatePhone
	} from '@/common/verifyCode.js';
	import {
		postJson
	} from '@/common/httpRequest.js';

	const phone = ref('');
	const password = ref('');
	const code = ref('');
	const timer = ref(null);
	const text = ref('获取验证码');
	const submitting = ref(false);

	const goBack = () => {
		uni.navigateBack();
	};

	const goLogin = () => {
		uni.navigateTo({
			url: '/pages/public/loginphone?mode=password'
		});
	};

	const startCodeCountdown = () => {
		if (timer.value) {
			clearInterval(timer.value);
		}
		text.value = '60s后重新获取';
		timer.value = createCountdown({
			onTick: remain => {
				text.value = `${remain}s后重新获取`;
			},
			onFinish: () => {
				timer.value = null;
				text.value = '获取验证码';
			}
		});
	};

	const getCode = async () => {
		if (timer.value) {
			return;
		}
		const sent = await requestPhoneVerifyCode({
			phone: phone.value,
			bizCode: 'forget',
			onCode: value => {
				code.value = value;
			}
		});
		if (sent) {
			startCodeCountdown();
		}
	};

	const submitReset = () => {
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
		if (!code.value) {
			uni.showToast({
				title: '请输入验证码',
				icon: 'none'
			});
			return;
		}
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
			title: '重置中...'
		});
		postJson('/app/base/auth/resetPassword', {
			phone: phone.value,
			code: code.value,
			password: password.value
		}).then(res => {
			uni.hideLoading();
			submitting.value = false;
			if (res.code === 0) {
				uni.showToast({
					title: '重置成功'
				});
				setTimeout(() => {
					goLogin();
				}, 1000);
				return;
			}
			uni.showToast({
				title: res.msg || '重置失败',
				icon: 'none'
			});
		}).catch(error => {
			uni.hideLoading();
			submitting.value = false;
			uni.showToast({
				title: error?.msg || error?.message || '重置失败',
				icon: 'none'
			});
		});
	};
</script>

<style lang="scss">
	page {
		background: #0d0d0d;
	}

	.page-forget {
		min-height: 100vh;
		padding: 0 40rpx 60rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		background: linear-gradient(180deg, #1a1512 0%, #0d0d0d 45%);
	}

	.forget-header {
		padding-top: 100rpx;
		padding-bottom: 40rpx;
		position: relative;
	}

	.back-btn {
		position: absolute;
		left: -8rpx;
		top: 100rpx;
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.06);
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.back-icon {
		display: flex;
		align-items: center;
	}

	.header-title {
		font-size: 48rpx;
		font-weight: 700;
		color: #FFF8EA;
		letter-spacing: 2rpx;
		margin-top: 24rpx;
		margin-bottom: 16rpx;
	}

	.header-subtitle {
		font-size: 26rpx;
		color: #8a8279;
	}

	.step-bar {
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 48rpx;
	}

	.step-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 10rpx;
	}

	.step-num {
		width: 48rpx;
		height: 48rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.08);
		border: 1px solid rgba(255, 255, 255, 0.12);
		font-size: 26rpx;
		color: #7a746c;
		display: flex;
		align-items: center;
		justify-content: center;
		font-weight: 600;
		transition: all 0.3s ease;
	}

	.step-item.active .step-num {
		background: linear-gradient(135deg, #FEF2DC 0%, #FEE4BF 100%);
		color: #2F2B24;
		border-color: transparent;
		box-shadow: 0 0 18rpx rgba(254, 228, 191, 0.4);
	}

	.step-label {
		font-size: 22rpx;
		color: #7a746c;
	}

	.step-item.active .step-label {
		color: #FEE4BF;
	}

	.step-connector {
		width: 60rpx;
		height: 2rpx;
		background: rgba(254, 228, 191, 0.15);
		margin: 0 20rpx 16rpx;
	}

	.forget-card {
		background: rgba(255, 255, 255, 0.04);
		border: 1px solid rgba(254, 228, 191, 0.12);
		border-radius: 40rpx;
		padding: 48rpx 36rpx 56rpx;
		backdrop-filter: blur(12rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.35);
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

<template>
	<view class="page-register">
		<!-- 顶部返回与标题 -->
		<view class="register-header">
			<view class="back-btn" @click="goBack">
				<u-icon class="back-icon" name="arrow-left" size="20px" color="#FFF8EA" />
			</view>
			<view class="header-title">创建账号</view>
			<view class="header-subtitle">开启你的手办收藏之旅</view>
		</view>

		<!-- 注册卡片 -->
		<view class="register-card">
			<view class="progress-hint">
				<view class="step-dot active" />
				<view class="step-line" />
				<view class="step-dot" />
				<text class="step-text">仅需两步，快速注册</text>
			</view>

			<view class="form-body">
				<!-- 用户名 -->
				<view class="input-group">
					<text class="input-label">用户名</text>
					<view class="input-wrap">
						<up-input
							v-model="userName"
							class="input-core"
							color="#FFF8EA"
							border="none"
							placeholder="请输入用户名"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>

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
							{{ codeText }}
						</view>
					</view>
				</view>

				<!-- 密码 -->
				<view class="input-group">
					<text class="input-label">设置密码</text>
					<view class="input-wrap">
						<up-input
							v-model="password"
							class="input-core"
							color="#FFF8EA"
							maxlength="20"
							border="none"
							type="password"
							placeholder="请设置6-20位密码"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>

				<!-- 邀请码 -->
				<view class="input-group optional">
					<text class="input-label">邀请码 <text class="optional-tag">选填</text></text>
					<view class="input-wrap">
						<up-input
							v-model="invitation"
							class="input-core"
							color="#FFF8EA"
							maxlength="6"
							border="none"
							placeholder="如有邀请码请填写"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>
			</view>

			<!-- 协议勾选 -->
			<view class="agreement-row" @click="agreed = !agreed">
				<view class="checkbox" :class="{ checked: agreed }">
					<u-icon v-if="agreed" class="check-icon" name="checkmark" size="14px" color="#2F2B24" />
				</view>
				<view class="agreement-text">
					注册即代表同意
					<text class="agreement-link" @click.stop="goAgreement('/my/setting/xieyi')">《用户服务协议》</text>
					及
					<text class="agreement-link" @click.stop="goAgreement('/my/setting/mimi')">《隐私政策》</text>
				</view>
			</view>

			<!-- 提交按钮 -->
			<view class="submit-btn" :class="{ loading: submitting, disabled: !agreed }" @click="submitRegister">
				<text class="submit-text">立即注册</text>
			</view>
		</view>

		<!-- 底部引导 -->
		<view class="bottom-bar">
			<text class="bottom-text">已有账号?</text>
			<text class="bottom-link" @click="goLogin">直接登录</text>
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
		saveAuthSession
	} from '@/common/auth.js';
	import {
		finishLoginNavigation,
		getRuntimePlatform
	} from '@/common/platform.js';
	import {
		getInviterCode,
		captureInviterCode
	} from '@/common/invite.js';
	import {
		createCountdown,
		requestPhoneVerifyCode,
		validatePhone
	} from '@/common/verifyCode.js';
	import {
		postJson
	} from '@/common/httpRequest.js';

	const userName = ref('');
	const phone = ref('');
	const password = ref('');
	const code = ref('');
	const invitation = ref('');
	const agreed = ref(false);
	const timer = ref(null);
	const codeText = ref('获取验证码');
	const submitting = ref(false);

	const goBack = () => {
		uni.navigateBack();
	};

	const goLogin = () => {
		uni.navigateTo({
			url: '/pages/public/loginphone'
		});
	};

	const goAgreement = url => {
		uni.navigateTo({
			url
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
			bizCode: 'register',
			successText: '验证码发送成功，请注意查收',
			onCode: value => {
				code.value = value;
			}
		});
		if (sent) {
			startCodeCountdown();
		}
	};

	const submitRegister = () => {
		if (!agreed.value) {
			uni.showToast({
				title: '请阅读并同意协议',
				icon: 'none'
			});
			return;
		}
		if (!userName.value) {
			uni.showToast({
				title: '请输入用户名',
				icon: 'none'
			});
			return;
		}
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
			title: '注册中...'
		});
		postJson('/app/base/auth/phoneRegister', {
			password: password.value,
			phoneNo: phone.value,
			code: code.value,
			username: userName.value,
			superiorInvitationCode: invitation.value,
			platform: getRuntimePlatform()
		}).then(res => {
			uni.hideLoading();
			submitting.value = false;
			if (res.code === 0) {
				saveAuthSession(res.data || {});
				uni.showToast({
					title: '注册成功'
				});
				setTimeout(() => {
					finishLoginNavigation();
				}, 600);
				return;
			}
			uni.showToast({
				title: res.msg || '注册失败',
				icon: 'none'
			});
		}).catch(error => {
			uni.hideLoading();
			submitting.value = false;
			uni.showToast({
				title: error?.msg || error?.message || '注册失败',
				icon: 'none'
			});
		});
	};

	onLoad(option => {
		captureInviterCode(option || {});
		invitation.value = option.inviterCode || getInviterCode() || '';
	});
</script>

<style lang="scss">
	page {
		background: #0d0d0d;
	}

	.page-register {
		min-height: 100vh;
		padding: 0 40rpx 60rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		background: linear-gradient(180deg, #1a1512 0%, #0d0d0d 45%);
	}

	.register-header {
		padding-top: 100rpx;
		padding-bottom: 48rpx;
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

	.register-card {
		background: rgba(255, 255, 255, 0.04);
		border: 1px solid rgba(254, 228, 191, 0.12);
		border-radius: 40rpx;
		padding: 40rpx 36rpx 56rpx;
		backdrop-filter: blur(12rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.35);
	}

	.progress-hint {
		display: flex;
		align-items: center;
		margin-bottom: 40rpx;
	}

	.step-dot {
		width: 16rpx;
		height: 16rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.12);

		&.active {
			background: #FEE4BF;
			box-shadow: 0 0 12rpx rgba(254, 228, 191, 0.5);
		}
	}

	.step-line {
		width: 40rpx;
		height: 2rpx;
		background: rgba(254, 228, 191, 0.25);
		margin: 0 12rpx;
	}

	.step-text {
		font-size: 24rpx;
		color: #7a746c;
		margin-left: 12rpx;
	}

	.form-body {
		margin-bottom: 36rpx;
	}

	.input-group {
		margin-bottom: 32rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.input-label {
		display: block;
		font-size: 26rpx;
		color: #a8a098;
		margin-bottom: 16rpx;
		padding-left: 8rpx;
	}

	.optional-tag {
		font-size: 22rpx;
		color: #5c554e;
		margin-left: 8rpx;
	}

	.input-wrap {
		display: flex;
		align-items: center;
		background: rgba(255, 248, 234, 0.1);
		border: 1px solid rgba(255, 248, 234, 0.18);
		border-radius: 24rpx;
		padding: 0 24rpx;
		height: 92rpx;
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
		height: 66rpx;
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

	.agreement-row {
		display: flex;
		align-items: flex-start;
		margin-bottom: 44rpx;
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

	.submit-btn.disabled,
	.submit-btn.loading {
		opacity: 0.55;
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

<template>
	<view class="account-page">
		<view class="form-card">
			<view class="form-label">账户类型</view>
			<view class="type-name">{{ typeLabel }}</view>

			<template v-if="isAlipay">
				<view class="form-label mt">真实姓名</view>
				<input
					class="form-input"
					v-model="accountName"
					placeholder="请输入支付宝实名认证姓名"
				/>
				<view class="form-label mt">支付宝账号</view>
				<input
					class="form-input"
					v-model="accountNumber"
					placeholder="请输入手机号或邮箱"
				/>
				<view class="form-tip">请填写与支付宝实名认证一致的姓名和账号，便于平台打款。</view>
			</template>

			<template v-else>
				<view class="form-label mt">微信收款码</view>
				<view class="qr-box" @click="chooseQr">
					<image v-if="accountNumber" :src="resolveMediaUrl(accountNumber)" mode="aspectFill"></image>
					<view v-else class="qr-placeholder">点击上传微信收款码</view>
				</view>
				<view class="form-tip">请上传清晰的微信收款码图片，提现时将打款至该二维码账户。</view>
			</template>
		</view>
		<view class="submit-btn" @click="submitAccount">保存</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	import {
		fetchWithdrawalAccount,
		saveWithdrawalAccount,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import {
		uploadImageFile
	} from '@/common/upload.js';

	const accountType = ref(1);
	const accountName = ref('');
	const accountNumber = ref('');

	const isAlipay = computed(() => accountType.value === 1);
	const typeLabel = computed(() => (isAlipay.value ? '支付宝' : '微信'));

	const loadAccount = async () => {
		try {
			const account = await fetchWithdrawalAccount(accountType.value);
			if (account) {
				accountName.value = account.accountName || '';
				accountNumber.value = account.accountNumber || '';
			}
		} catch (e) {
			accountName.value = '';
			accountNumber.value = '';
		}
	};

	const chooseQr = () => {
		uni.chooseImage({
			count: 1,
			success: async res => {
				const filePath = res.tempFilePaths?.[0];
				if (!filePath) {
					return;
				}
				try {
					uni.showLoading({
						title: '上传中...'
					});
					accountNumber.value = await uploadImageFile(filePath);
				} catch (e) {
					uni.showToast({
						title: e?.message || '上传失败',
						icon: 'none'
					});
				} finally {
					uni.hideLoading();
				}
			}
		});
	};

	const submitAccount = async () => {
		if (isAlipay.value) {
			if (!accountName.value.trim()) {
				uni.showToast({
					title: '请输入真实姓名',
					icon: 'none'
				});
				return;
			}
			if (!accountNumber.value.trim()) {
				uni.showToast({
					title: '请输入支付宝账号',
					icon: 'none'
				});
				return;
			}
		} else if (!accountNumber.value) {
			uni.showToast({
				title: '请上传微信收款码',
				icon: 'none'
			});
			return;
		}

		try {
			await saveWithdrawalAccount({
				accountName: isAlipay.value ? accountName.value.trim() : undefined,
				accountNumber: accountNumber.value.trim(),
				type: accountType.value
			});
			uni.setStorageSync('wallet_account_bind_success', accountType.value);
			uni.showToast({
				title: '保存成功',
				icon: 'success'
			});
			setTimeout(() => {
				uni.navigateBack();
			}, 800);
		} catch (e) {
			uni.showToast({
				title: e?.message || '保存失败',
				icon: 'none'
			});
		}
	};

	onLoad(options => {
		accountType.value = Number(options.type || 1);
		uni.setNavigationBarTitle({
			title: accountType.value === 1 ? '绑定支付宝账户' : '绑定微信收款码'
		});
		loadAccount();
	});
</script>

<style lang="scss" scoped>
	page {
		background: #1A1A1A;
	}

	.account-page {
		padding: 30rpx;
	}

	.form-card {
		padding: 30rpx;
		border-radius: 16rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.1);
	}

	.form-label {
		font-size: 28rpx;
		color: #FFF5E4;
	}

	.form-label.mt {
		margin-top: 24rpx;
	}

	.type-name {
		margin-top: 12rpx;
		font-size: 32rpx;
		color: #FFE8C7;
		font-weight: bold;
	}

	.form-input {
		margin-top: 20rpx;
		height: 88rpx;
		padding: 0 24rpx;
		border-radius: 12rpx;
		background: #1A1A1A;
		color: #FFFFE8;
		font-size: 28rpx;
	}

	.form-tip {
		margin-top: 16rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: rgba(255, 244, 227, 0.65);
	}

	.qr-box {
		margin-top: 20rpx;
		width: 320rpx;
		height: 320rpx;
		border-radius: 16rpx;
		background: #1A1A1A;
		overflow: hidden;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.qr-box image {
		width: 100%;
		height: 100%;
	}

	.qr-placeholder {
		font-size: 24rpx;
		color: rgba(255, 244, 227, 0.65);
	}

	.submit-btn {
		margin-top: 40rpx;
		height: 88rpx;
		line-height: 88rpx;
		text-align: center;
		border-radius: 44rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		color: #1A1A1A;
		font-size: 30rpx;
		font-weight: bold;
	}
</style>

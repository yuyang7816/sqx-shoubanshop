<template>
	<view>
		<view style="width: 100%;text-align: center;margin: 20rpx 0rpx;">
			<view style="font-size: 28rpx;color: #FFFFFF;">很抱歉，我们在这里见面</view>
			<view style="margin-top: 20rpx;font-size: 24rpx;color: #efefef;">如果您是误操作，请取消申请</view>
		</view>

		<view style="margin: 0rpx 10rpx;background: #242426;padding: 20rpx 30rpx;border-radius: 10rpx;">
			<view style="color: #FFFFFF;">注销提示：</view>
			<view style="color: #FFFFFF;margin-top: 15rpx;font-size: 24rpx;">提交后将进入3天冷静期，冷静期内账号仍可正常使用</view>
			<view style="color: #FFFFFF;margin-top: 20rpx;font-size: 24rpx;">冷静期结束后账号将自动注销，管理员也可提前审核</view>
			<view style="color: #FFFFFF;margin-top: 20rpx;font-size: 24rpx;">一旦账号注销成功</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您的账号将无法登陆与使用</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您的账号信息将会永久清除且无法恢复</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您的收益将被永久清空且无法恢复</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您的账号所关联的订单将无法查询与找回</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您的上门回收将无法进行下去</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">您在上门回收的账号信息将会永久清除且无法恢复</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title" style="color: #FEE4BF;">您所绑定的手机号码3个月内将无法再次注册手办商城</view>
			</view>
		</view>


		<view style="margin-top: 100rpx;display: flex;padding: 20rpx;">
			<view @tap="send()"
				style="flex: 1;background: #B2B2B2;color: #FFFFFF;height: 80rpx;line-height: 80rpx;border-radius: 50rpx;text-align: center;">
				继续注销</view>
			<view @click="back()"
				style="margin-left: 10rpx;flex: 1;background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);color: #333333;height: 80rpx;line-height: 80rpx;border-radius: 50rpx;text-align: center;">
				暂不注销</view>
		</view>
	</view>
</template>

<script setup>
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		commitCancelAccount
	} from '@/common/mallApi.js';

	// 暂不注销 返回
	const back = () => {
		uni.navigateBack();
	};

	const send = () => {
		const userId = uni.getStorageSync('userId');
		const userName = uni.getStorageSync('userName') || '';
		uni.showModal({
			title: '温馨提示',
			content: '提交后将进入3天冷静期，冷静期结束后账号将自动注销。冷静期内您仍可正常使用账号，确认继续提交注销申请吗？',
			showCancel: true,
			cancelText: '暂不注销',
			confirmText: '继续注销',
			success: async res => {
				if (!res.confirm) {
					return;
				}
				uni.showLoading({
					title: '提交中...'
				});
				try {
					await commitCancelAccount({
						title: userName || '注销账号',
						content: '我要注销账号！',
						userName,
						userId
					});
					uni.hideLoading();
					uni.showToast({
						title: '申请已提交'
					});
					setTimeout(function() {
						uni.navigateBack();
					}, 1000);
				} catch (error) {
					uni.hideLoading();
					uni.showModal({
						showCancel: false,
						title: '提交失败',
						content: error?.message || '提交失败'
					});
				}
			}
		});
	};

	onLoad(option => {
		
	});
	onShow(() => {

	});
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});
</script>



<style>
	

	.title_item {
		display: flex;
		align-items: center;
		margin-top: 15rpx;
	}

	.item_yuan {
		width: 10rpx;
		height: 10rpx;
		border-radius: 50rpx;
		color: #efefef;
	}

	.item_title {
		margin-left: 10rpx;
		font-size: 24rpx;
		color: #efefef;
	}
</style>
<template>
	<view>
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="transparent" title="我的" titleColor="#FFFFFF" leftIcon=""></up-navbar>
		<!-- #endif -->
		<!-- #ifdef H5 -->
		<view class="my-topbar">
			<view class="my-topbar__title">我的</view>
		</view>
		<!-- #endif -->
		<view class="userInfo">
			<view class="userInfo_main" @click="onUserAreaClick">
				<view class="userInfo_Avatr">
					<image :src="avatarUrl"></image>
				</view>
				<view class="userInfo_left" v-if="!islogin">
					<view class="userInfo_leftName">{{userName}}</view>
					<view class="userInfo_leftId">ID：{{invitationCode}}</view>
				</view>
				<view class="userInfo_login" v-else @click.stop="goLogin()">登录</view>
			</view>
			<view class="message-entry" @click.stop="goMessages">
				<image class="message-entry__icon" src="/static/image/my/xiaoxi.png" mode="aspectFit"></image>
				<view v-if="unreadBadge" class="message-badge">{{ unreadBadge }}</view>
			</view>
		</view>

		<view class="qbbox" @click="goNav('/my/gift/Cabinet')">
			<image src="/static/image/my/qianbao.png"></image>
		</view>
		<view class="typebox">
			<view class="typebox_ite" @click="goNav('/pages/plusCoin/index')">
				<view class="typebox_iteTit">{{ wallet.plusCoins }}<text>个</text></view>
			</view>
			<view class="typebox_ites" @click="goNav('/my/youhuijuan/index')">
				<view class="typebox_iteTit">{{ couponCount }}<text>张</text></view>
			</view>
		</view>

		<view class="boxs">
			<view class="boxTitle">商城订单</view>
			<view class="boxInfo  " style="padding: 10rpx 0 25rpx;">
				<view class="boxInfo_Ite" @click="goNav('/my/order/index?status=0')">
					<image src="/static/image/my/all.png"></image>
					<view class="boxInfo_IteTit">全部</view>
				</view>
				<view class="boxInfo_Ite" @click="goNav('/my/order/index?status=1')">
					<image src="/static/image/my/dfh.png"></image>
					<view class="boxInfo_IteTit">待发货</view>
				</view>
				<view class="boxInfo_Ite" @click="goNav('/my/order/index?status=2')">
					<image src="/static/image/my/yfh.png"></image>
					<view class="boxInfo_IteTit">已发货</view>
				</view>
				<view class="boxInfo_Ite" @click="goNav('/my/order/index?status=3')">
					<image src="/static/image/my/shouhou.png"></image>
					<view class="boxInfo_IteTit">售后</view>
				</view>
			</view>
		</view>


		<view class="box">
			<view class="boxTitle">服务与功能</view>
			<view class="boxInfo flex-wrap padding-top-xs">
				<view class="boxInfo_Ites" @click="goNav('/my/wallet/index')">
					<image src="/static/image/my/zhangdan.png"></image>
					<view class="boxInfo_IteTit">我的钱包</view>
				</view>
				<view class="boxInfo_Ites" @click="goNav('/my/order/records')">
					<image src="/static/image/my/fhjl.png"></image>
					<view class="boxInfo_IteTit">发退记录</view>
				</view>
				<view class="boxInfo_Ites" @click="goNav('/my/gift/myHouse')">
					<image src="/static/image/my/thjl.png"></image>
					<view class="boxInfo_IteTit">我的赏屋</view>
				</view>
				<view class="boxInfo_Ites" @click="goNav('/my/grid/shoucang')">
					<image src="/static/image/my/shouhou.png"></image>
					<view class="boxInfo_IteTit">我的收藏</view>
				</view>
				<view class="boxInfo_Ites" @click="goNav('/my/youhuijuan/center')">
					<image src="/static/image/my/juan.png"></image>
					<view class="boxInfo_IteTit">领券中心</view>
				</view>
				<view class="boxInfo_Ites" @click="goChat()">
					<image src="/static/image/my/kefu.png"></image>
					<view class="boxInfo_IteTit">联系客服</view>
				</view>
				<!-- <view class="boxInfo_Ites">
					<image src="/static/image/my/ysxy.png"></image>
					<view class="boxInfo_IteTit">隐私政策</view>
				</view>
				<view class="boxInfo_Ites">
					<image src="/static/image/my/yhxy.png"></image>
					<view class="boxInfo_IteTit">用户协议</view>
				</view> -->
				<view class="boxInfo_Ites" @click="goNav('/pages/my/invitationUser')">
					<image src="/static/image/my/yhxy.png"></image>
					<view class="boxInfo_IteTit">邀请好友</view>
				</view>
				<view class="boxInfo_Ites"  @click="goNav('/my/setting/index')">
					<image src="/static/image/my/yhxy.png"></image>
					<view class="boxInfo_IteTit">系统设置</view>
				</view>
				<view class="boxInfo_Ites"></view> 
			</view>
		</view>

	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		fetchWalletSummary
	} from '@/common/mallApi.js';
	import {
		goLoginPage,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		refreshMessageTabBadge
	} from '@/common/messageBadge.js';
	import {
		openCustomerService
	} from '@/common/customerService.js';
	import {
		resolveUserAvatarUrl
	} from '@/common/userAvatar.js';
	const {
		proxy
	} = getCurrentInstance();
	const islogin = ref(true);
	const userName = ref('');
	const invitationCode = ref('');
	const avatar = ref('');
	const wallet = ref({
		coins: 0,
		plusCoins: 0
	});
	const couponCount = ref(0);
	const unreadCount = ref(0);
	const unreadBadge = computed(() => {
		if (unreadCount.value <= 0) {
			return '';
		}
		return unreadCount.value > 99 ? '99+' : String(unreadCount.value);
	});
	const avatarUrl = computed(() => resolveUserAvatarUrl(avatar.value));

	onLoad(option => {

	});
	const resetGuestState = () => {
		islogin.value = true;
		userName.value = '';
		invitationCode.value = '';
		avatar.value = '';
		wallet.value = {
			coins: 0,
			plusCoins: 0
		};
		couponCount.value = 0;
	};

	onShow(async () => {
		unreadCount.value = await refreshMessageTabBadge();
		if (!isLoggedIn()) {
			resetGuestState();
			return;
		}

		islogin.value = false;
		getUserInfo();
		try {
			const summary = await fetchWalletSummary();
			wallet.value = {
				coins: summary.coins,
				plusCoins: summary.plusCoins
			};
			couponCount.value = summary.couponCount;
		} catch (e) {
			wallet.value = {
				coins: 0,
				plusCoins: 0
			};
			couponCount.value = 0;
		}
	});
	const goNav = (url) => {
		if (isLoggedIn()) {
			uni.navigateTo({
				url
			});
			return;
		}
		goLoginPage(url);
	};
	const onUserAreaClick = () => {
		if (isLoggedIn()) {
			uni.navigateTo({
				url: '/pages/my/userinfo'
			});
			return;
		}
		goLoginPage('/pages/my/index');
	};
	const goMessages = () => {
		goNav('/my/message/index');
	};
	// 登录
	const goLogin = () => {
		goLoginPage('/pages/my/index');
	};
	const getUserInfo = () => {
		proxy.$http.get("/app/base/user/info").then(res => {
			if (res.code == 0) {
				userName.value = res.data.userName
				invitationCode.value = res.data.invitationCode
				avatar.value = res.data.avatar
			}
		});
	};
	const goOrderTab = current => {
		const map = {
			0: '/my/order/bill',
			1: '/my/order/records?type=delivery',
			3: '/my/order/records?type=returns'
		};
		goNav(map[current] || '/my/order/index');
	};
	// 联系客服
	const goChat = () => {
		openCustomerService({
			requireLogin: false
		});
	};
	onPullDownRefresh(async () => {
		unreadCount.value = await refreshMessageTabBadge();
		if (isLoggedIn()) {
			getUserInfo();
			try {
				const summary = await fetchWalletSummary();
				wallet.value = {
					coins: summary.coins,
					plusCoins: summary.plusCoins
				};
				couponCount.value = summary.couponCount;
			} catch (e) {}
		}
		uni.stopPullDownRefresh();
	});
	onReachBottom(() => {

	});
</script>

<style lang="scss" scoped>
	.my-topbar {
		padding: 24rpx 32rpx 0;
	}

	.my-topbar__title {
		font-size: 34rpx;
		font-weight: 600;
		color: #FFFFFF;
	}

	.message-entry {
		position: relative;
		flex-shrink: 0;
		margin-left: 24rpx;
		padding: 4rpx;
	}

	.message-entry__icon {
		width: 52rpx;
		height: 52rpx;
		display: block;
	}

	.message-badge {
		position: absolute;
		top: -4rpx;
		right: -8rpx;
		min-width: 28rpx;
		height: 28rpx;
		padding: 0 6rpx;
		border-radius: 999rpx;
		background: #ff4d4f;
		color: #fff;
		font-size: 18rpx;
		line-height: 28rpx;
		text-align: center;
		box-sizing: border-box;
	}

	.userInfo {
		margin: 32rpx 32rpx 0;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.userInfo_main {
		display: flex;
		align-items: center;
		flex: 1;
		min-width: 0;
	}

	.userInfo_Avatr {
		width: 88rpx;
		height: 88rpx;
		background: #FFFFFF;
		border-radius: 88%;
		display: flex;
		align-items: center;
		justify-content: center;

		image {
			width: 80rpx;
			height: 80rpx;
			border-radius: 88%;
		}
	}

	.userInfo_login {
		flex: 1;
		margin-left: 20rpx;
		font-weight: 500;
		font-size: 32rpx;
		color: #FFFFFF;
		display: flex;
		align-items: center;
	}

	.userInfo_left {
		flex: 1;
		margin-left: 20rpx;

		.userInfo_leftName {
			font-size: 32rpx;
			font-weight: 500;
			color: #FFFFFF;
		}

		.userInfo_leftId {
			font-weight: 400;
			font-size: 24rpx;
			color: #FFF5E4;
		}
	}

	.qbbox {
		margin: 0 30rpx;
		height: 269rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.typebox {
		display: flex;
		justify-content: space-between;
		margin: 30rpx;

		.typebox_ite {
			display: flex;
			align-items: center;
			width: 333rpx;
			height: 135rpx;
			border-radius: 24rpx;
			background-image: url('/static/image/my/jinbi.png');
			background-size: cover;
			position: relative;
		}

		.typebox_ites {
			display: flex;
			align-items: center;
			width: 333rpx;
			height: 135rpx;
			border-radius: 24rpx;
			background-image: url('/static/image/my/yhq.png');
			background-size: cover;
			position: relative;
		}

		.typebox_iteTit {
			text {
				font-size: 28rpx;
			}

			font-weight: 400;
			font-size:38rpx;
			color: #FFF5E4;
			letter-spacing:4rpx;
			position: absolute;
			left: 120rpx;
			bottom: 18rpx;
		}
	}

	.boxs {
		background: linear-gradient(180deg, #0F0F11 0%, #4F4836 100%);
		border-radius: 24rpx;
		border: 1px solid rgba(133, 122, 105, 0.7);
		margin: 30rpx;
	}

	.box {
		background: linear-gradient(180deg, rgba(26, 26, 26, 0.7) 0%, rgba(26, 26, 26, 0.89) 62%, #1A1A1A 99%);
		border-radius: 24rpx;
		border: 1px solid rgba(133, 122, 105, 0.7);
		margin: 30rpx;
	}

	.boxTitle {
		font-weight: 800;
		font-size: 30rpx;
		color: #FFF5E4;
		font-style: italic;
		padding: 30rpx;
	}

	.boxInfo {
		display: flex;
		align-items: center;
		justify-content: space-between;

		.boxInfo_Ite {
			text-align: center;
			width: 25%;

			image {
				width: 52rpx;
				height: 52rpx;
			}
		}

		.boxInfo_IteTit {
			font-weight: 500;
			font-size: 26rpx;
			color: #FEF1DA;
		}

		.boxInfo_Ites {
			text-align: center;
			width: 25%;
			padding-bottom: 30rpx;

			image {
				width: 56rpx;
				height: 56rpx;
			}
		}
	}
</style>

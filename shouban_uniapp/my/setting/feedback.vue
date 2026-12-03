<template>
	<view>
		<view class="feedback-title">
			<text>问题和意见</text>
			<text @tap="chooseMsg">快速键入</text>
		</view>
		<view class="feedback-body">
			<textarea placeholder="请详细描述你的问题和意见..." v-model="sendDate.content" class="feedback-textare" />
		</view>
		<view class="feedback-title">联系方式</view>
		<view class="feedback-body">
			<input class="feedback-input" v-model="sendDate.contact" placeholder="方便我们联系你 " />
		</view>


		<view class="feedback-submit" @tap="send">提交</view>

		<!-- 快速选择 -->
		<up-action-sheet :actions="list" :show="show" bgColor="transparent" cancelText="取消" @close="show = false"
			@select="selectChange"></up-action-sheet>

	</view>
</template>

<script setup>
	import {
		ref,
		reactive
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		saveFeedback
	} from '@/common/mallApi.js';

	const XCXIsSelect = ref('是');

	const sendDate = reactive({
		score: 5,
		content: '',
		contact: ''
	});

	// 使用 ref 创建响应式数据   快速选择
	const show = ref(false);
	const list = ref([{
		name: '界面显示错乱',
		color: '#FFFFFF',
		fontSize: '14'
	}, {
		name: '启动缓慢',
		color: '#FFFFFF',
		fontSize: '14'
	}, {
		name: 'UI设计不好看',
		color: '#FFFFFF',
		fontSize: '14'
	}, {
		name: '偶发性崩溃',
		color: '#FFFFFF',
		fontSize: '14'
	}]);


	// 快速选择
	const chooseMsg = () => {
		show.value = true
	};
	// 选择展示
	const selectChange = (ite) => {
		sendDate.content = ite.name
	};

	// 提交
	const send = async () => {

		if (!sendDate.content) {
			uni.showToast({
				icon: 'none',
				title: '请输入反馈内容'
			});
			return;
		}
		if (!sendDate.contact) {
			uni.showToast({
				icon: 'none',
				title: '请输入联系方式'
			});
			return;
		}
		uni.showLoading({
			title: '提交中...'
		});

		try {
			await saveFeedback({
				contact: sendDate.contact,
				content: sendDate.content,
				opinion: JSON.stringify(sendDate)
			});
			uni.hideLoading();
			uni.showToast({
				title: '提交成功'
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
	};

	onLoad(option => {
		//#ifdef APP
		let deviceInfo = {
			appid: plus.runtime.appid,
			imei: plus.device.imei, //设备标识
			p: plus.os.name === 'Android' ? 'a' : 'i', //平台类型，i表示iOS平台，a表示Android平台。
			md: plus.device.model, //设备型号
			app_version: plus.runtime.version,
			plus_version: plus.runtime.innerVersion, //基座版本号
			os: plus.os.version,
			net: '' + plus.networkinfo.getCurrentType()
		};
		Object.assign(sendDate, deviceInfo);
		//#endif
		XCXIsSelect.value = uni.getStorageSync('XCXIsSelect')
	});
	onShow(() => {

	});
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});
</script>

<style>
	@font-face {
		font-weight: normal;
		font-style: normal;
		src: url('https://img-cdn-qiniu.dcloud.net.cn/fonts/uni.ttf') format('truetype');
	}

	page {
		background-color: #171717;
	}

	view {
		font-size: 28rpx;
	}

	.input-placeholder {
		color: #eeeeee;
	}

	/*问题反馈*/
	.feedback-title {
		display: flex;
		flex-direction: row;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx;
		color: #FFFFFF;
		font-size: 32rpx;
	}

	.feedback-body {
		margin: 16rpx;
		border-radius: 16rpx;
		background: #242727;
	}

	.feedback-textare {
		height: 200rpx;
		font-size: 28rpx;
		line-height: 50rpx;
		width: 100%;
		box-sizing: border-box;
		padding: 20rpx 25rpx 0;

	}

	.feedback-input {
		font-size: 28rpx;
		height: 60rpx;
		padding: 15rpx 25rpx;
		line-height: 50rpx;
	}


	.feedback-submit {
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		color: #333333;
		margin: 20rpx;
		margin-top: 32rpx;
		padding: 30rpx 0;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
</style>
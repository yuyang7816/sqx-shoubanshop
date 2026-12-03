<template>
	<view>
		<view class="usermain">
			<view class="usermain-item ">
				<view class="usermain-itemTit">头像</view>
				<view>
					<!-- #ifdef MP-WEIXIN -->
					<button open-type="chooseAvatar" @chooseavatar="onChooseAvatar"
						style="width: 111rpx;height: 111rpx;border-radius: 50%;">
						<image :src="avatar?avatar:'../../static/logo.png'" mode=""
							style="width: 111rpx;height: 111rpx;border-radius: 50%;">
						</image>
					</button>
					<!-- #endif -->
					<!-- #ifndef MP-WEIXIN -->
					<image @click="openSheet()" :src="avatar?avatar:'../../static/logo.png'" mode=""
						style="width: 111rpx;height: 111rpx;border-radius: 50%;">
					</image>
					<!-- #endif -->

				</view>
			</view>
			<view class="usermain-item  ">
				<view class="usermain-itemTit">用户名</view>
				<view class="cu-form-group">
					<input v-model="userName" placeholder="请输入用户名" />
				</view>
			</view>
			<view class="usermain-item  ">
				<view class="usermain-itemTit">年龄</view>
				<view>
					<view class="cu-form-group">
						<input v-model="age" placeholder="请输入年龄" />
					</view>
				</view>
			</view>

			<view class="usermain-item  ">
				<view class="usermain-itemTit">手机</view>
				<view>
					<view class="cu-form-group">
						<input v-model="phone" placeholder="请输入联系电话" disabled />
					</view>
				</view>
			</view>
			<view class="usermain-item  " style="border-bottom: none;">
				<view class="usermain-itemTit">性别</view>
				<view class="cu-form-group">
					<up-radio-group v-model="sex" placement="row">
						<up-radio activeColor="#FFF0CF" :name="1" label="男" labelColor="#efefef" iconColor="#333333"></up-radio>
						<up-radio activeColor="#FFF0CF" :name="2" label="女" labelColor="#efefef" iconColor="#333333"></up-radio>
					</up-radio-group>
				</view>
			</view>
		</view>
		<view class="usermain-btn" @click="messagebtn()">保存</view>

		<view v-if="confirmVisible" class="confirm-mask" @click="closeConfirm">
			<view class="confirm-dialog" @click.stop>
				<view class="confirm-dialog__title">温馨提示</view>
				<view class="confirm-dialog__content">确定保存信息</view>
				<view class="confirm-dialog__actions">
					<view class="confirm-dialog__btn confirm-dialog__btn--ghost" @click="closeConfirm">取消</view>
					<view class="confirm-dialog__btn" @click="submitUserInfo">确定</view>
				</view>
			</view>
		</view>


		<up-action-sheet bgColor="#333333" :actions="listsheet" :show="show" cancelText="取消" @close="show = false" @select="uploadImg"></up-action-sheet>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	const {
		proxy
	} = getCurrentInstance();
	import config from '@/common/config.js'

	const avatar = ref('');
	const userName = ref('');
	const age = ref('');
	const phone = ref('');
	const sex = ref(1);
	const userId = ref('');

	const show = ref(false);
	const confirmVisible = ref(false);
	const listsheet = ref([{
		id:1,
		name: '查看头像',
		color:'#ffffff',
	}, {
		id:2,
		name: '从相册选择图片',
		color:'#ffffff',
	}]);


	onLoad(option => {

	});
	onShow(() => {
		getUserInfo();
	});
	/* 获取用户信息 */
	const getUserInfo = () => {
		proxy.$http.get("/app/base/user/info").then(res => {
			if (res.code == 0) {
				userName.value = res.data.userName
				phone.value = res.data.phone
				age.value = res.data.age
				sex.value = res.data.sex
				avatar.value = res.data.avatar ? res.data.avatar : '../../static/logo.png'
				userId.value = res.data.userId

			}
		});
	};
	const submitUserInfo = () => {
		closeConfirm();
		proxy.$http.postJson("/app/base/user/update", {
			userName: userName.value,
			avatar: avatar.value,
			phone: phone.value,
			sex: sex.value,
			age: age.value,
			userId: userId.value

		}).then(res => {
			if (res.code === 0) {
				uni.showToast({
					title: '保存成功',
					icon: "none"
				})
				setTimeout(function() {
					uni.navigateBack()
				}, 1000)
			} else {
				uni.showToast({
					title: res.msg,
					icon: "none"
				})
			}
		})
	};
	const closeConfirm = () => {
		confirmVisible.value = false;
	};

	/* 修改个人信息 */
	const messagebtn = () => {
		if (!userName.value) {
			uni.showToast({
				title: "用户名不能为空",
				icon: "none"
			})
			return
		}
		if (!age.value) {
			uni.showToast({
				title: "请输入年龄",
				icon: "none"
			})
			return
		}
		if (!phone.value) {
			uni.showToast({
				title: "联系电话不能为空",
				icon: "none"
			})
			return
		}
		confirmVisible.value = true;
	};
	const openSheet=()=>{
		let token = uni.getStorageSync('token')
		
		if (!token) {
			goLoginInfo();
			return;
		}
		show.value = true
	};
	/* 上传头像 */
	const uploadImg = (e) => {
		console.log(e)
		var url = null;
		var index = e.id
		if (index === 1) {
			// 用户点击了预览当前图片
			// 可以自己实现当前头像链接的读取
			let url = avatar.value;
			let arr = []
			arr.push(url)
			uni.previewImage({
				// 预览功能图片也必须是数组的
				urls: arr
			})
		} else if (index === 2) {
			uni.chooseImage({
				count: 1, //默认9
				sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
				sourceType: ['album'], //从相册选择
				success: function(res) {
					uni.showLoading({
						title: '上传中...'
					});
					avatar.value = res.tempFilePaths[0];
					uni.hideLoading();
				}
			});
		}
	};
	// 微信头像能力
	const onChooseAvatar = (e) => {
		uni.showLoading({
			title: '上传中...'
		});
		avatar.value = e.detail.avatarUrl;
		uni.hideLoading();
	};
	const goLoginInfo = () => {
		uni.navigateTo({
			url: '/pages/public/login'
		})
	};
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});
</script>

<style lang="scss">
	button {
		padding: 0 !important;
	}

	button::after {
		border: none;
	}

	.input-placeholder {
		font-weight: 400;
		font-size: 26rpx;
		color: #efefef;
	}

	.usermain {
		background: #242426;
		margin: 20rpx 30rpx;
		padding: 30rpx;
		border-radius: 24rpx;

		.usermain-item {
			display: flex;
			align-items: center;
			justify-content: space-between;
			border-bottom: 1px solid #f2f2f2;
			padding: 30rpx 0;

			.usermain-itemTit {
				font-weight: bold;
				font-size: 28rpx;
				color: #FFFFFF;
			}

			.cu-form-group {
				text-align: right;
			}
		}
	}

	.usermain-btn {
		background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
		font-weight: bold;
		font-size: 28rpx;
		color: #2F2B24;
		margin: 120rpx 30rpx 30rpx;
		border-radius: 55rpx;
		text-align: center;
		padding:30rpx 20rpx;
	}

	.confirm-mask {
		position: fixed;
		left: 0;
		top: 0;
		width: 100%;
		height: 100%;
		padding: 0 48rpx;
		box-sizing: border-box;
		background: rgba(0, 0, 0, 0.68);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}

	.confirm-dialog {
		width: 100%;
		padding: 36rpx 32rpx 32rpx;
		border-radius: 20rpx;
		background: #242424;
		border: 1px solid rgba(255, 248, 234, 0.12);
		box-sizing: border-box;
	}

	.confirm-dialog__title {
		text-align: center;
		font-size: 32rpx;
		font-weight: 700;
		color: #FFF8ED;
	}

	.confirm-dialog__content {
		margin-top: 24rpx;
		text-align: center;
		font-size: 26rpx;
		line-height: 1.8;
		color: rgba(255, 248, 237, 0.82);
	}

	.confirm-dialog__actions {
		margin-top: 32rpx;
		display: flex;
		gap: 20rpx;
	}

	.confirm-dialog__btn {
		flex: 1;
		height: 80rpx;
		border-radius: 14rpx;
		background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%);
		font-size: 28rpx;
		color: #1A1A1A;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.confirm-dialog__btn--ghost {
		background: transparent;
		border: 1px solid rgba(255, 248, 237, 0.2);
		color: #FFF8ED;
	}
</style>

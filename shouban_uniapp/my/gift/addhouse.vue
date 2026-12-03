<template>
	<view class="page">
		<view class="Topbg">
			<image src="/static/image/addswbg.png" mode="widthFix"></image>
		</view>
		<view class="choujiang">
			<image class="choujiang__bg" src="/static/image/cjbg.png"></image>
			<view class="choujiang__body">
				<view class="info">
					<view class="info_avatr">
						<image :src="avatarUrl" mode="aspectFill"></image>
					</view>

					<view class="infostem ">
						<view class="infostem_title"> 赏屋名称</view>
						<view class="infostem_input">
							<up-input placeholder="请输入房间名称,最多12个汉字" border="none" v-model="name" color="#FFE8C7"></up-input>
						</view>
					</view>
					<view class="infostem ">
						<view class="infostem_title"> 赏屋简介</view>
						<view class="infostem_input">
							<up-input placeholder="请输入赏屋简介,最多26个汉字" border="none" v-model="intro" color="#FFE8C7"></up-input>
						</view>
					</view>
					<view class="infostem ">
						<view class="infostem_title"> 房间类型</view>
						<view class="infostem_radio">
							<up-radio-group v-model="roomTypeValue" placement="row">
								<up-radio v-for="(item, index) in radioType" :key="'room-' + index" :label="item.name" :name="item.id"
									iconColor="#000000" bgColor="#333433" inactiveColor="#FFF0CF" activeColor="#FFF0CF"
									labelColor="#FFF8EA" labelSize="13" size="16" iconSize="12">
								</up-radio>
							</up-radio-group>
						</view>
					</view>
					<view class="infostem" v-if="roomTypeValue === 2">
						<view class="infostem_title"> 房间密码</view>
						<view class="infostem_input">
							<up-input placeholder="请输入房间密码" border="none" v-model="roomPassword" password color="#FFE8C7"></up-input>
						</view>
					</view>
					<view class="infostem infostem--draw">
						<view class="infostem_title">开奖时间</view>
						<view class="infostem_data" @click="show = true">
							<image src="/my/static/data.png"></image>
							<text class="infostem_data__text">{{ DataTime ? DataTime : '选择开奖日期和时间' }}</text>
						</view>
					</view>

					<view class="infoImage ">
						<view class="infoImage_title"> 选择赏品</view>
						<view class="infoImage_tip">从魔王柜选择赏品作为赏屋奖品</view>
						<scroll-view class="infoImage-scroll" scroll-x :show-scrollbar="false">
							<view class="infoImage-track">
								<view v-for="(item, index) in displayPrizes" :key="index" class="infoImage_iteImg">
									<image :src="item.imageUrl" mode="aspectFill"></image>
									<view class="infoImage_iteCount" v-if="item.count > 1">x{{ item.count }}</view>
									<view class="infoImage_iteDel" @click.stop="removePrizeGroup(item)">
										<up-icon name="close" color="#FFF" size="10"></up-icon>
									</view>
								</view>
								<view class="infoImage_iteAdd" @click="goSelectPrizes">
									<up-icon name="plus" color="#FFF8ED" size="16"></up-icon>
								</view>
							</view>
						</scroll-view>
					</view>


					<view class="infobtn" @click="submitCreate">
						<image src="/static/image/submit.png"></image>
						<text>确认创建</text>
					</view>
				</view>
			</view>
		</view>

		<up-datetime-picker class="house-datetime-picker" :show="show" v-model="valueData" mode="datetime"
			:minDate="minDrawDate" bgColor="#000000" cancelColor="#FFE8C7" confirmColor="#FFF0CF" :maskStyle="pickerMaskStyle"
			maskClass="house-picker-mask" @cancel="show = false" @confirm="confirmData"></up-datetime-picker>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed
	} from 'vue';
	import {
		timeFormat
	} from '@/uni_modules/uview-plus';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		createWelfareHouse,
		getSelectedDemonPrizes,
		clearSelectedDemonPrizes
	} from '@/common/mallApi.js';
	import {
		resolveUserAvatarUrl
	} from '@/common/userAvatar.js';
	import {
		groupIdenticalPrizeItems
	} from '@/common/welfarePrizeDisplay.js';
	const name = ref('');
	const avatarUrl = ref(resolveUserAvatarUrl(uni.getStorageSync('avatar') || ''));
	const radioType = reactive([{
		id: 1,
		name: '无密码',
	}, {
		id: 2,
		name: '需密码',
	}]);
	const roomTypeValue = ref(1);
	const roomPassword = ref('');

	const selectedPrizes = reactive([]);
	const displayPrizes = computed(() => groupIdenticalPrizeItems(selectedPrizes));
	const show = ref(false);
	const valueData = ref(Date.now());
	const minDrawDate = Date.now();
	const pickerMaskStyle =
		'background: linear-gradient(180deg, #000000 0%, rgba(0, 0, 0, 0) 100%), linear-gradient(0deg, #000000 0%, rgba(0, 0, 0, 0) 100%);';
	const DataTime = ref('');
	const intro = ref('');

	onLoad(option => {

	});
	onShow(() => {
		avatarUrl.value = resolveUserAvatarUrl(uni.getStorageSync('avatar') || '');
		const picked = getSelectedDemonPrizes();
		if (picked.length) {
			picked.forEach(item => {
				if (!selectedPrizes.some(row => row.id === item.id)) {
					selectedPrizes.push(item);
				}
			});
			clearSelectedDemonPrizes();
		}
	});
	const confirmData = e => {
		DataTime.value = timeFormat(e.value, 'yyyy-mm-dd hh:MM');
		show.value = false;
	};
	const goSelectPrizes = () => {
		uni.navigateTo({
			url: '/my/gift/mowangCabinet?mode=select'
		});
	};
	const removePrizeGroup = group => {
		const removeId = group?.ids?.[group.ids.length - 1];
		if (removeId == null) {
			return;
		}
		const index = selectedPrizes.findIndex(item => item.id === removeId);
		if (index > -1) {
			selectedPrizes.splice(index, 1);
		}
	};
	const submitCreate = async () => {
		if (!name.value) {
			uni.showToast({
				title: '请输入赏屋名称',
				icon: 'none'
			});
			return;
		}
		if (!selectedPrizes.length) {
			uni.showToast({
				title: '请从魔王柜选择赏品',
				icon: 'none'
			});
			return;
		}
		if (roomTypeValue.value === 2 && !roomPassword.value.trim()) {
			uni.showToast({
				title: '请输入房间密码',
				icon: 'none'
			});
			return;
		}
		if (!DataTime.value) {
			uni.showToast({
				title: '请选择开奖时间',
				icon: 'none'
			});
			return;
		}
		try {
			const prizeIds = selectedPrizes.map(item => item.id);
			await createWelfareHouse({
				name: name.value,
				intro: intro.value,
				roomType: roomTypeValue.value,
				roomPassword: roomTypeValue.value === 2 ? roomPassword.value.trim() : undefined,
				openType: 1,
				drawTime: DataTime.value,
				demonItemIds: prizeIds
			});
			selectedPrizes.splice(0, selectedPrizes.length);
			uni.showToast({
				title: '创建成功',
				icon: 'success'
			});
			setTimeout(() => {
				uni.reLaunch({
					url: '/pages/index/plus'
				});
			}, 800);
		} catch (e) {
			uni.showToast({
				title: e.message || '创建失败',
				icon: 'none'
			});
		}
	};
	onPullDownRefresh(() => {

	});
	onReachBottom(() => {

	});
</script>

<style lang="scss">
	page {
		background: #000000;
	}

	.page {
		min-height: 100vh;
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.Topbg {
		width: 100%;
		height: 269rpx;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.choujiang {
		margin: 0 20rpx 0 10rpx;
		position: relative;
		overflow: visible;

		&__bg {
			width: 100%;
			height: 70vh;
			display: block;
		}

		&__body {
			position: absolute;
			top: 0;
			left: 0;
			right: 0;
			min-height: 100%;
			box-sizing: border-box;
			padding-bottom: 80rpx;
		}


		.info {
			padding: 120rpx 70rpx 40rpx 100rpx;


			.info_avatr {
				margin: 0 auto 80rpx;
				width: 110rpx;
				height: 110rpx;
				border-radius: 100%;
				background: #FFFFFF;
				display: flex;
				align-items: center;
				justify-content: center;

				image {
					width: 106rpx;
					height: 106rpx;
					border-radius: 100%;
				}
			}

			.infostem {
				display: flex;
				align-items: center;
				margin-top: 40rpx;

				.infostem_title {
					flex-shrink: 0;
					width: 130rpx;
					font-weight: 500;
					font-size: 26rpx;
					line-height: 1.3;
					color: #FFE8C7;
				}

				.infostem_input {
					background: rgba(0, 0, 0, 0.56);
					flex: 1;
					height: 66rpx;
					padding: 0 20rpx;
					display: flex;
					align-items: center;
					border-radius: 4rpx;
					margin-left: 15rpx;
					border: 1rpx solid rgba(255, 232, 199, 0.08);

				}

				.infostem_radio {
					flex: 1;
					min-height: 66rpx;
					padding: 0 10rpx;
					display: flex;
					align-items: center;
					border-radius: 4rpx;
					margin-left: 15rpx;
				}

				&.infostem--draw {
					align-items: center;

					.infostem_data {
						flex: 1;
						min-width: 0;
						display: flex;
						align-items: center;
						margin-left: 15rpx;
						font-weight: 400;
						font-size: 24rpx;
						color: #FFF8ED;

						image {
							width: 29rpx;
							height: 30rpx;
							margin-right: 10rpx;
							flex-shrink: 0;
						}

						.infostem_data__text {
							flex: 1;
							min-width: 0;
							line-height: 1.4;
							word-break: break-all;
						}
					}
				}
			}

			.infoImage {
				margin-top: 30rpx;

				.infoImage_title {
					font-weight: 500;
					font-size: 26rpx;
					color: #FFE8C7;
				}

				.infoImage_tip {
					margin-top: 8rpx;
					font-size: 22rpx;
					color: rgba(255, 232, 199, 0.6);
				}

				.infoImage-scroll {
					width: 100%;
					margin-top: 20rpx;
					white-space: nowrap;
				}

				.infoImage-track {
					display: inline-flex;
					align-items: flex-start;
					gap: 16rpx;
					padding-top: 10rpx;
				}

				.infoImage_iteImg {
					width: calc((100vw - 170rpx - 48rpx) / 4);
					flex: 0 0 calc((100vw - 170rpx - 48rpx) / 4);
					height: calc((100vw - 170rpx - 48rpx) / 4);
					border-radius: 4rpx;
					position: relative;
					overflow: visible;

					image {
						width: 100%;
						height: 100%;
						border-radius: 4rpx;
					}

					.infoImage_iteCount {
						position: absolute;
						left: 0;
						bottom: 0;
						min-width: 40rpx;
						height: 32rpx;
						padding: 0 8rpx;
						background: rgba(0, 0, 0, 0.55);
						border-radius: 4rpx 0 4rpx 0;
						font-size: 18rpx;
						color: #fff8ed;
						line-height: 32rpx;
						text-align: center;
					}

					.infoImage_iteDel {
						position: absolute;
						top: -10rpx;
						right: -10rpx;
						width: 32rpx;
						height: 32rpx;
						border-radius: 50%;
						background: rgba(0, 0, 0, 0.7);
						display: flex;
						align-items: center;
						justify-content: center;
					}
				}

				.infoImage_iteAdd {
					width: calc((100vw - 170rpx - 48rpx) / 4);
					flex: 0 0 calc((100vw - 170rpx - 48rpx) / 4);
					height: calc((100vw - 170rpx - 48rpx) / 4);
					background: rgba(0, 0, 0, 0.56);
					border-radius: 4rpx;
					display: flex;
					align-items: center;
					justify-content: center;
				}
			}

			.infobtn {
				width: 283rpx;
				height: 92rpx;
				position: relative;
				margin: 60rpx auto 0;

				image {
					width: 100%;
					height: 100%;
				}

				text {
					width: 283rpx;
					height: 92rpx;
					position: absolute;
					top: 0;
					left: 0;
					z-index: 9;
					display: flex;
					align-items: center;
					justify-content: center;
					font-weight: 500;
					font-size: 30rpx;
					color: #312203;
				}
			}
		}
	}

	::v-deep .input-placeholder {

		font-weight: 500;
		font-size: 24rpx;
		color: #6F675C !important;
	}

	::v-deep .u-input__content__field-wrapper__field {
		font-size: 22rpx;
		color: #ffe8c7 !important;
	}

	::v-deep .u-radio-group {
		display: flex;
		flex-wrap: nowrap;
		gap: 22rpx;
	}

	::v-deep .u-radio {
		margin-right: 0 !important;
		flex-shrink: 0;
	}

	::v-deep .u-radio__text {
		white-space: nowrap;
	}

	::v-deep .house-datetime-picker .u-popup,
	::v-deep .house-datetime-picker .u-popup__content,
	::v-deep .house-datetime-picker .u-picker,
	::v-deep .house-datetime-picker .u-toolbar,
	::v-deep .house-datetime-picker .u-picker__view {
		background: #000000 !important;
	}

	::v-deep .house-datetime-picker .u-toolbar {
		border-bottom: 1px solid rgba(255, 232, 199, 0.08);
	}

	::v-deep .house-datetime-picker .u-toolbar__title,
	::v-deep .house-datetime-picker .u-toolbar__wrapper__cancel,
	::v-deep .house-datetime-picker .u-toolbar__wrapper__confirm {
		color: #FFF8ED !important;
	}

	::v-deep .house-datetime-picker .u-picker__view__column__item {
		color: rgba(255, 248, 237, 0.42) !important;
		background: transparent !important;
	}

	::v-deep .house-datetime-picker .u-picker__view__column__item--selected {
		color: #FFF0CF !important;
		font-weight: 600;
		background: transparent !important;
	}
</style>
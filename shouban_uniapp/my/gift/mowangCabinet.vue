<template>
	<view class="page" :class="isSelectMode ? 'page-select' : ''">
		<!-- #ifndef H5 -->
		<up-navbar :placeholder="true" bgColor="transparent" leftIconColor="#FFFFFF" titleColor="#FFFFFF" :autoBack="true" title="魔王柜"></up-navbar>
		<!-- #endif -->

		<view class="notice" @click="showNotice">
			<up-icon name="info-circle" color="#7b5520" size="16"></up-icon>
			<text>抽奖重复或不想发货的赏品可存入此处，创建赏屋时作为奖品</text>
			<up-icon name="arrow-right" color="#433116" size="14"></up-icon>
		</view>

		<view class="cotbox">
			<view class="cotbox_num">
				<view class="cotbox_numTit">赏品共{{ totalItemCount }}个</view>
				<view v-if="isSelectMode">
					<up-checkbox :customStyle="{marginBottom: '8px'}" label="全选" name="agree" shape="circle" usedAlone
						v-model:checked="aloneChecked" activeColor="#5F4014" inactiveColor="#433116"
						labelColor="#433116" @change="toggleSelectAll">
					</up-checkbox>
				</view>
			</view>
			<view class="cotboxState">
				<view class="cotbox_tab">
					<view class="cotbox_tabIte" v-for="(item,index) in tabSate" :key="index"
						:class="tabIndex==index?'cotbox_tabIteAct':''" @click="switchTab(index)">
						{{item.name}}
					</view>
				</view>
				<view class="cotboxState_tit" v-if="!isSelectMode" @click="goCreateHouse">
					创建赏屋
					<up-icon name="arrow-right" color="#433116" size="18"></up-icon>
				</view>
			</view>
			<view class="cotbox_tip" v-if="selectedIds.length">已选择 {{ selectedIds.length }} 个赏品</view>
			<view class="cotbox_info" v-if="filteredPrizeList.length">
				<view class="cotbox_infoIte" v-for="item in filteredPrizeList" :key="item.ids.join('-')"
					:class="isCabinetGroupSelected(item, selectedIds)?'cotbox_infoIteAct':''"
					@click="toggleSelect(item)">
					<view class="cotbox_check"
						:class="isCabinetGroupSelected(item, selectedIds)?'cotbox_checkAct':''"></view>
					<view class="cotbox_infoIte_count" v-if="item.count > 1">x{{ item.count }}</view>
					<view class="cotbox_infoIte_img">
						<image :src="item.imageUrl" mode="aspectFill"></image>
					</view>
					<view class="cotbox_infoIte_tit">{{ item.name }}</view>
					<!-- <view class="cotbox_infoIte_source">{{ sourceText(item.source) }}</view> -->
				</view>
			</view>
			<view class="empty-wrap" v-else>
				<empty></empty>
			</view>
		</view>

		<view class="leftFot" v-if="!isSelectMode">
			<view class="leftFot_ite" @click="goCabinet">
				<image src="/static/image/shang.png"></image>
				<view class="leftFot_ite_tit">赏袋</view>
			</view>
		</view>

		<view class="bottomBar" v-if="isSelectMode">
			<view class="bottomBar_tip">已选 {{ selectedIds.length }} 件</view>
			<view class="bottomBar_btn" :class="selectedIds.length?'bottomBar_btnAct':''" @click="confirmSelect">
				确认选择
			</view>
		</view>

		<view class="bottomBar" v-else-if="selectedIds.length">
			<view class="bottomBar_tip">已选 {{ selectedIds.length }} 件</view>
			<view class="bottomBar_btn bottomBar_btnAct" @click="restoreToCabinet">取出到赏袋</view>
		</view>

		<AppThemeModal
			:show="noticeVisible"
			title="魔王柜说明"
			:content="noticeContent"
			:showCancel="false"
			confirmText="我知道了"
			contentAlign="left"
			@close="noticeVisible = false"
		/>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed
	} from 'vue';
	import AppThemeModal from '@/components/app-modal/AppThemeModal.vue';
	import empty from '@/components/empty/empty.vue';
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app';
	import {
		fetchDemonCabinetList,
		restoreFromDemonCabinet
	} from '@/common/mallApi.js';
	import {
		setSelectedDemonPrizes
	} from '@/common/mallApi.js';
	import {
		smartNavigate
	} from '@/common/navigate.js';
	import {
		groupIdenticalCabinetItems,
		isCabinetGroupSelected,
		toggleCabinetGroupSelection
	} from '@/common/cabinetDisplay.js';

	const isSelectMode = ref(false);
	const aloneChecked = ref(false);
	const tabIndex = ref(0);
	const selectedIds = ref([]);
	const prizeList = ref([]);
	const noticeVisible = ref(false);
	const noticeContent = '1. 抽奖抽到重复赏品时，可选择不购买并存入魔王柜。\n2. 赏袋中不想发货的赏品，也可手动存入魔王柜。\n3. 创建赏屋时，从魔王柜选择赏品作为房间奖品。\n4. 可随时将赏品取回赏袋申请发货。';
	const tabSate = reactive([{
		name: '全部'
	}, {
		name: '现货'
	}, {
		name: '预售'
	}]);

	const filteredPrizeList = computed(() => {
		let list = prizeList.value;
		if (tabIndex.value !== 0) {
			list = list.filter(item => item.type === tabSate[tabIndex.value].name);
		}
		return groupIdenticalCabinetItems(list);
	});

	const totalItemCount = computed(() => prizeList.value.length);

	const sourceText = source => {
		const map = {
			duplicate: '重复存入',
			cabinet: '赏袋转入',
			demon_restore: '赏袋取回'
		};
		return map[source] || '存入';
	};

	const loadList = async () => {
		try {
			const list = await fetchDemonCabinetList();
			prizeList.value = (list || []).map(item => ({
				...item,
				type: item.goodsType === 2 ? '预售' : '现货',
				source: 'cabinet'
			}));
		} catch (e) {
			prizeList.value = [];
		}
		selectedIds.value = selectedIds.value.filter(id => prizeList.value.some(item => item.id === id));
	};

	onLoad(option => {
		isSelectMode.value = option.mode === 'select';
		if (isSelectMode.value) {
			uni.setNavigationBarTitle({
				title: '选择魔王柜赏品'
			});
		}
	});

	onShow(() => {
		loadList();
	});

	const switchTab = index => {
		tabIndex.value = index;
	};
	const toggleSelect = group => {
		selectedIds.value = toggleCabinetGroupSelection(group, selectedIds.value);
		if (isSelectMode.value) {
			aloneChecked.value = filteredPrizeList.value.length > 0 && filteredPrizeList.value.every(item => isCabinetGroupSelected(item, selectedIds.value));
		}
	};
	const toggleSelectAll = () => {
		if (aloneChecked.value) {
			filteredPrizeList.value.forEach(group => {
				group.ids.forEach(id => {
					if (!selectedIds.value.includes(id)) selectedIds.value.push(id);
				});
			});
		} else {
			filteredPrizeList.value.forEach(group => {
				group.ids.forEach(id => {
					const index = selectedIds.value.indexOf(id);
					if (index > -1) selectedIds.value.splice(index, 1);
				});
			});
		}
	};
	const showNotice = () => {
		noticeVisible.value = true;
	};
	const goCabinet = () => {
		smartNavigate('/my/gift/Cabinet');
	};
	const goCreateHouse = () => {
		smartNavigate('/my/gift/addhouse');
	};
	const restoreToCabinet = async () => {
		if (!selectedIds.value.length) return;
		try {
			const count = await restoreFromDemonCabinet(selectedIds.value);
			selectedIds.value = [];
			await loadList();
			uni.showToast({
				title: `已取回 ${count} 件到赏袋`,
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '取回失败',
				icon: 'none'
			});
		}
	};
	const confirmSelect = () => {
		if (!selectedIds.value.length) {
			uni.showToast({
				title: '请至少选择一件赏品',
				icon: 'none'
			});
			return;
		}
		const selected = prizeList.value.filter(item => selectedIds.value.includes(item.id));
		setSelectedDemonPrizes(selected);
		uni.navigateBack();
	};
</script>

<style lang="scss">
	page {
		background: #1b1b1b;
	}

	.page {
		min-height: 100vh;
		padding: 0 14rpx calc(140rpx + env(safe-area-inset-bottom));
		background: #1b1b1b;
		box-sizing: border-box;
	}

	.page-select {
		min-height: 100vh;
		padding: 0 14rpx calc(180rpx + env(safe-area-inset-bottom));
		background: #1b1b1b;
		box-sizing: border-box;
	}

	.notice {
		margin: 18rpx 20rpx 0;
		padding: 14rpx 18rpx;
		border-radius: 18rpx;
		background: rgba(255, 236, 210, 0.12);
		border: 1rpx solid rgba(255, 245, 228, 0.08);
		display: flex;
		align-items: center;
		gap: 10rpx;
		font-size: 22rpx;
		color: rgba(255, 240, 212, 0.86);
		line-height: 1.45;

		text {
			flex: 1;
		}
	}

	.cotbox {
		margin: 12rpx 20rpx 0;
		padding: 12rpx 12rpx 18rpx;
		background: #f7efe5;
		box-shadow: 0 0 0 2rpx rgba(255, 245, 228, 0.75) inset;

		.cotbox_num {
			height: 82rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 0 34rpx 0 36rpx;
			background: linear-gradient(180deg, #ffe8c8 0%, #f8d49d 100%);
			color: #5b3f19;
			font-size: 26rpx;

			.cotbox_numTit {
				font-weight: 500;
				font-size: 26rpx;
				color: #5b3f19;
			}

			:deep(.u-checkbox) {
				margin-bottom: 0 !important;
			}
		}

		.cotboxState {
			height: 84rpx;
			background: linear-gradient(180deg, #ffe2b6 0%, #f5d19a 100%);
			border-top: 2rpx solid rgba(129, 84, 22, 0.08);
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 0 20rpx 0 18rpx;

			.cotbox_tab {
				display: flex;
				align-items: center;
				gap: 14rpx;

				.cotbox_tabIte {
					width: 119rpx;
					height: 63rpx;
					flex: 0 0 119rpx;
					background-image: url('/my/static/tabbg.png');
					background-size: 100% 100%;
					display: flex;
					align-items: center;
					justify-content: center;
					margin-right: 0;
					font-size: 22rpx;
					font-weight: 700;
					color: #6a491d;
				}

				.cotbox_tabIteAct {
					background-image: url('/my/static/tabAct.png');
					color: #fff3de;
				}
			}

			.cotboxState_tit {
				display: flex;
				align-items: center;
				gap: 4rpx;
				font-size: 22rpx;
				color: #644821;
				white-space: nowrap;
			}
		}

		.cotbox_tip {
			padding: 12rpx 22rpx 0;
			font-size: 22rpx;
			color: #775221;
			background: #1b1b1b;
		}

		.cotbox_info {
			background: linear-gradient(180deg, #262626 0%, #1a1a1a 100%);
			border-radius: 0 0 24rpx 24rpx;
			box-shadow: inset 0 0 28rpx rgba(255, 248, 231, 0.18), inset 0 -44rpx 72rpx rgba(0, 0, 0, 0.45);
			display: grid;
			grid-template-columns: repeat(2, minmax(0, 1fr));
			gap: 18rpx;
			padding: 18rpx 18rpx 28rpx;
			box-sizing: border-box;

			.cotbox_infoIte {
				width: 100%;
				height: 402rpx;
				position: relative;
				padding: 12rpx 12rpx 24rpx;
				border-radius: 24rpx;
				background-image: url('/my/static/guibg.png');
				background-size: 100% 100%;
				box-shadow: 0 12rpx 28rpx rgba(0, 0, 0, 0.26);
				box-sizing: border-box;

				&.cotbox_infoIteAct {
					filter: brightness(1.08);
				}

				.cotbox_infoIte_img {
					width: 100%;
					height: 258rpx;
					padding-top: 18rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					overflow: hidden;
					border-radius: 22rpx;

					image {
						width: 210rpx;
						height: 210rpx;
						border-radius: 20rpx;
					}
				}

				.cotbox_infoIte_tit {
					margin-top: 34rpx;
					padding: 0 8rpx;
					height: 60rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					text-align: center;
					font-size: 22rpx;
					line-height: 1.35;
					font-weight: 700;
					color: #fff6e8;
					overflow: hidden;
					white-space: nowrap;
					text-overflow: ellipsis;
				}

				.cotbox_infoIte_source {
					position: absolute;
					bottom: 20rpx;
					left: 0;
					right: 0;
					text-align: center;
					font-size: 20rpx;
					color: rgba(255, 244, 227, 0.75);
				}

				.cotbox_infoIte_count {
					position: absolute;
					top: 16rpx;
					right: 16rpx;
					min-width: 40rpx;
					height: 32rpx;
					padding: 0 10rpx;
					border-radius: 16rpx;
					font-size: 20rpx;
					font-weight: 700;
					line-height: 32rpx;
					color: #5b3f19;
					text-align: center;
					background: rgba(255, 231, 193, 0.95);
					z-index: 2;
				}

				.cotbox_check {
					position: absolute;
					top: 16rpx;
					left: 16rpx;
					width: 24rpx;
					height: 24rpx;
					border-radius: 50%;
					border: 2rpx solid #fff7e7;
					z-index: 2;
					box-sizing: border-box;
				}

				.cotbox_checkAct {
					background: radial-gradient(circle at center, #fff7e7 0 42%, transparent 43% 100%);
					border-color: #fff7e7;
				}
			}
		}
	}

	.empty-wrap {
		flex: 1;
		min-height: 980rpx;
		padding: 90rpx 44rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background: linear-gradient(180deg, #262626 0%, #1a1a1a 100%);
		border-radius: 0 0 24rpx 24rpx;
		box-shadow: inset 0 0 28rpx rgba(255, 248, 231, 0.18), inset 0 -44rpx 72rpx rgba(0, 0, 0, 0.45);
	}

	.leftFot {
		position: fixed;
		right: 50rpx;
		bottom: calc(300rpx + env(safe-area-inset-bottom));
		z-index: 15;

		.leftFot_ite {
			margin-top: 22rpx;
			text-align: center;

			image {
				width: 86rpx;
				height: 86rpx;
				display: block;
				border-radius: 50%;
				background: rgba(255, 251, 240, 0.92);
				box-shadow: inset 0 0 18rpx rgba(255, 255, 255, 0.5), 0 0 24rpx rgba(255, 250, 234, 0.56);
			}

			.leftFot_ite_tit {
				margin-top: 10rpx;
				font-size: 24rpx;
				line-height: 1.15;
				color: #fff0d4;
			}
		}
	}

	.bottomBar {
		position: fixed;
		left: 26rpx;
		right: 26rpx;
		bottom: calc(20rpx + env(safe-area-inset-bottom));
		z-index: 20;
		height: 100rpx;
		padding: 0 18rpx 0 26rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		border-radius: 20rpx;
		background: rgba(19, 19, 19, 0.96);
		border: 2rpx solid rgba(255, 245, 228, 0.08);
		box-shadow: 0 10rpx 28rpx rgba(0, 0, 0, 0.36);
		box-sizing: border-box;

		.bottomBar_tip {
			font-size: 24rpx;
			font-weight: 500;
			color: rgba(255, 240, 212, 0.92);
		}

		.bottomBar_btn {
			min-width: 248rpx;
			height: 70rpx;
			padding: 0 30rpx;
			border-radius: 999rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 28rpx;
			font-weight: 700;
			color: rgba(91, 63, 25, 0.36);
			background: rgba(255, 233, 200, 0.32);
		}

		.bottomBar_btnAct {
			color: #5b3f19;
			background: linear-gradient(180deg, #ffe9c8 0%, #f5b64c 100%);
		}
	}
</style>

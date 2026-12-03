	<template>
		<view class="page-wrap">
			<!-- #ifndef H5 -->
			<up-navbar :placeholder="true" bgColor="transparent" leftIconColor="#FFFFFF" titleColor="#FFFFFF" :autoBack="true" title="赏袋"></up-navbar>
			<!-- #endif -->

			<view class="top-panel">
				<view class="top-panel__actions">
					<view class="top-panel__btn" @click="applyDelivery">
						<image src="../static/dbfh.png" mode="scaleToFill"></image>
					</view>
					<view class="top-panel__btn" @click="goDemonCabinet">
						<image src="../static/cg.png" mode="scaleToFill"></image>
					</view>
				</view>
			</view>

			<view class="cabinet-shell">
				<view class="cabinet-card">
					<view class="cabinet-card__summary">
						<view class="cabinet-card__count">商品共{{ totalItemCount }}个</view>
						<view class="cabinet-card__select" @click="toggleSelectAllByTap">
							<view class="cabinet-card__radio" :class="aloneChecked ? 'cabinet-card__radio--active' : ''"></view>
							<text>全选</text>
						</view>
					</view>

					<view class="cabinet-card__toolbar">
						<view class="cabinet-tabs">
							<view
								v-for="(item,index) in tabSate"
								:key="index"
								class="cabinet-tabs__item"
								:class="tabIndex === index ? 'cabinet-tabs__item--active' : ''"
								@click="switchTab(index)"
							>
								<text>{{ item.name }}</text>
							</view>
						</view>
						<view class="cabinet-card__notice" @click="showNotice">
							<text>发货须知</text>
							<up-icon name="arrow-right" color="#644821" size="16"></up-icon>
						</view>
					</view>

					<view class="cabinet-card__tip" v-if="selectedIds.length">已选择 {{ selectedIds.length }} 个商品</view>

					<scroll-view class="cabinet-scroll" scroll-y>
						<view class="cabinet-grid" :class="selectedIds.length ? 'cabinet-grid--with-bar' : ''" v-if="filteredPrizeList.length">
						<view
							class="cabinet-item"
							v-for="item in filteredPrizeList"
							:key="item.ids.join('-')"
							@click="toggleSelect(item)"
						>
							<view class="cabinet-item__check" :class="isCabinetGroupSelected(item, selectedIds) ? 'cabinet-item__check--active' : ''"></view>
							<view class="cabinet-item__count" v-if="item.count > 1">x{{ item.count }}</view>
								<view class="cabinet-item__image">
									<image :src="item.imageUrl" mode="aspectFill"></image>
								</view>
								<view class="cabinet-item__name">{{ item.name }}</view>
								<view class="cabinet-item__tag" v-if="item.delivered">已申请</view>
							</view>
						</view>

						<view class="cabinet-empty" v-else>
							<empty></empty>
							<view class="cabinet-empty__btn" @click="goDemonCabinet">前往魔王柜</view>
						</view>
					</scroll-view>
				</view>
			</view>

			<view class="page-float-action" @click="goDemonCabinet">
				<image src="/my/static/mowanggui.png" mode="aspectFit"></image>
				<view class="page-float-action__text">魔王柜</view>
			</view>

		<view class="bottom-bar" v-if="selectedIds.length">
			<view class="bottom-bar__count">已选 {{ selectedIds.length }} 件</view>
			<view class="bottom-bar__btn" @click="storeToDemon">存入魔王柜</view>
		</view>

		<AppModalHost />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed,
		watch
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		fetchCabinetList,
		moveToDemonCabinet,
		getSelectedAddress,
		applyCabinetDelivery
	} from '@/common/mallApi.js';
	import {
		showAppModal
	} from '@/common/appModal.js';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import empty from '@/components/empty/empty.vue';
	import {
		smartNavigate
	} from '@/common/navigate.js';
	import {
		groupIdenticalCabinetItems,
		isCabinetGroupSelected,
		toggleCabinetGroupSelection
	} from '@/common/cabinetDisplay.js';

	const aloneChecked = ref(false);
	const tabIndex = ref(0);
	const selectedIds = ref([]);
	const tabSate = reactive([{
		name: '全部'
	}, {
		name: '现货'
	}, {
		name: '预售'
	}]);
	const prizeList = ref([]);

	const filteredPrizeList = computed(() => {
		let list = prizeList.value;
		if (tabIndex.value !== 0) {
			list = list.filter(item => item.type === tabSate[tabIndex.value].name);
		}
		return groupIdenticalCabinetItems(list);
	});

	const totalItemCount = computed(() => prizeList.value.length);

	watch([filteredPrizeList, selectedIds], () => {
		aloneChecked.value = filteredPrizeList.value.length > 0 && filteredPrizeList.value.every(item => isCabinetGroupSelected(item, selectedIds.value));
	}, {
		deep: true,
		immediate: true
	});

	const loadCabinet = async () => {
		try {
			const list = await fetchCabinetList();
			prizeList.value = (list || []).map(item => ({
				...item,
				type: item.goodsType === 2 ? '预售' : '现货',
				delivered: item.status === 1
			}));
		} catch (e) {
			prizeList.value = [];
		}
		selectedIds.value = selectedIds.value.filter(id => prizeList.value.some(item => item.id === id));
	};

	onShow(() => {
		loadCabinet();
	});

	const switchTab = index => {
		tabIndex.value = index;
	};
	const toggleSelect = group => {
		selectedIds.value = toggleCabinetGroupSelection(group, selectedIds.value);
	};
	const toggleSelectAll = checked => {
		if (checked) {
			filteredPrizeList.value.forEach(group => {
				group.ids.forEach(id => {
					if (!selectedIds.value.includes(id)) selectedIds.value.push(id);
				});
			});
			return;
		}
		filteredPrizeList.value.forEach(group => {
			group.ids.forEach(id => {
				const index = selectedIds.value.indexOf(id);
				if (index > -1) selectedIds.value.splice(index, 1);
			});
		});
	};
	const toggleSelectAllByTap = () => {
		toggleSelectAll(!aloneChecked.value);
	};
	const showNotice = () => {
		showAppModal({
			title: '发货须知',
			content: '在赏袋中选择赏品并提交发货申请，按平台规则支付运费（如有）后等待平台发货。',
			showCancel: false,
			confirmText: '我知道了',
			contentAlign: 'left'
		});
	};
	const applyDelivery = async () => {
		const movableIds = selectedIds.value.filter(id => {
			const item = prizeList.value.find(row => row.id === id);
			return item && !item.delivered;
		});
		if (!movableIds.length) {
			uni.showToast({
				title: '请选择未申请发货的商品',
				icon: 'none'
			});
			return;
		}
		try {
			const address = await getSelectedAddress();
			if (!address) {
				uni.showToast({
					title: '请先添加收货地址',
					icon: 'none'
				});
				smartNavigate('/my/address/index');
				return;
			}
			uni.showLoading({
				title: '提交中...'
			});
			const apply = await applyCabinetDelivery(movableIds, address.id);
			selectedIds.value = [];
			await loadCabinet();
			if (apply.needPayFreight) {
				uni.showToast({
					title: '申请已提交，请支付运费',
					icon: 'none'
				});
				setTimeout(() => {
					uni.navigateTo({
						url: `/my/order/deliveryDetail?id=${apply.id}`
					});
				}, 300);
				return;
			}
			uni.showToast({
				title: '发货申请已提交',
				icon: 'success'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '申请失败',
				icon: 'none'
			});
		} finally {
			uni.hideLoading();
		}
	};
	const goDemonCabinet = () => {
		smartNavigate('/my/gift/mowangCabinet');
	};
	const storeToDemon = async () => {
		const movableIds = selectedIds.value.filter(id => {
			const item = prizeList.value.find(row => row.id === id);
			return item && !item.delivered;
		});
		if (!movableIds.length) {
			uni.showToast({
				title: '请选择未申请发货的商品',
				icon: 'none'
			});
			return;
		}
		const result = await showAppModal({
			title: '存入魔王柜',
			content: `确认将 ${movableIds.length} 件赏品存入魔王柜？存入后可创建赏屋时使用，也可随时取回赏袋。`,
			confirmText: '确认存入',
			cancelText: '取消',
			contentAlign: 'left'
		});
		if (!result?.confirm) {
			return;
		}
		try {
			const count = await moveToDemonCabinet(movableIds);
			selectedIds.value = [];
			await loadCabinet();
			uni.showToast({
				title: `已存入魔王柜 ${count} 件`,
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '操作失败',
				icon: 'none'
			});
		}
	};
</script>

	<style lang="scss">
	page {
		background: #1b1b1b;
	}

	.page-wrap {
		height: 100vh;
		padding: 0 14rpx calc(20rpx + env(safe-area-inset-bottom));
		background: #1b1b1b;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		overflow: hidden;
	}

	.top-panel {
		margin-top: 18rpx;
		height: 130rpx;
		background: url('/my/static/guiTop.png') no-repeat center top;
		background-size: 100% 100%;

		&__actions {
			height: 100%;
			display: flex;
			align-items: center;
			justify-content: center;
			flex-wrap: nowrap;
			gap: 18rpx;
			padding-top: 6rpx;
		}

		&__btn {
			width: 218rpx;
			height: 65rpx;
			flex: 0 0 218rpx;
			overflow: hidden;

			image {
				width: 100%;
				height: 100%;
				display: block;
				object-fit: fill;
			}
		}
	}

	.cabinet-shell {
		flex: 1;
		min-height: 0;
		margin: 0 20rpx;
		padding: 12rpx 12rpx 18rpx;
		background: #f7efe5;
		box-shadow: 0 0 0 2rpx rgba(255, 245, 228, 0.75) inset;
	}

	.cabinet-card {
		height: 100%;
		display: flex;
		flex-direction: column;
		padding-bottom: 14rpx;
		border-radius: 22rpx 22rpx 24rpx 24rpx;
		overflow: hidden;
		background: linear-gradient(180deg, #ffe8c6 0%, #f8d29b 100%);

		&__summary {
			height: 82rpx;
			padding: 0 34rpx 0 36rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			background: linear-gradient(180deg, #ffe8c8 0%, #f8d49d 100%);
			color: #5b3f19;
			font-size: 26rpx;
		}

		&__count {
			font-weight: 500;
		}

		&__select {
			display: flex;
			align-items: center;
			gap: 10rpx;
			font-size: 26rpx;
			color: #5c3f16;
		}

		&__radio {
			width: 32rpx;
			height: 32rpx;
			border-radius: 50%;
			border: 3rpx solid #5a4018;
			box-sizing: border-box;

			&--active {
				background: radial-gradient(circle at center, #5a4018 0 44%, transparent 45% 100%);
			}
		}

		&__toolbar {
			height: 84rpx;
			padding: 0 20rpx 0 18rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			background: linear-gradient(180deg, #ffe2b6 0%, #f5d19a 100%);
			border-top: 2rpx solid rgba(129, 84, 22, 0.08);
		}

		&__notice {
			display: flex;
			align-items: center;
			font-size: 22rpx;
			color: #644821;
			white-space: nowrap;
			gap: 4rpx;
		}

		&__tip {
			padding: 12rpx 22rpx 0;
			font-size: 22rpx;
			color: #775221;
			background: #1b1b1b;
		}
	}

	.cabinet-scroll {
		flex: 1;
		min-height: 0;
		height: 0;
	}

	.cabinet-tabs {
		display: flex;
		align-items: center;
		gap: 14rpx;

		&__item {
			width: 119rpx;
			height: 63rpx;
			padding: 0;
			flex: 0 0 119rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background: url('/my/static/tabbg.png') no-repeat center;
			background-size: 100% 100%;

			text {
				font-size: 22rpx;
				font-weight: 700;
				color: #6a491d;
			}
		}

		&__item--active {
			background-image: url('/my/static/tabAct.png');

			text {
				color: #fff3de;
			}
		}
	}

	.cabinet-grid {
		position: relative;
		min-height: 980rpx;
		padding: 18rpx 24rpx 28rpx 18rpx;
		margin-bottom: 10rpx;
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 18rpx;
		background: linear-gradient(180deg, #262626 0%, #1a1a1a 100%);
		border-radius: 0 0 24rpx 24rpx;
		box-shadow: inset 0 0 28rpx rgba(255, 248, 231, 0.18), inset 0 -44rpx 72rpx rgba(0, 0, 0, 0.45);
	}

	.cabinet-grid--with-bar {
		padding-bottom: 148rpx;
	}

	.cabinet-item {
		position: relative;
		width: 100%;
		height: 402rpx;
		padding: 12rpx 12rpx 24rpx;
		border-radius: 24rpx;
		background: url('/my/static/guibg.png') no-repeat center;
		background-size: 100% 100%;
		box-shadow: 0 12rpx 28rpx rgba(0, 0, 0, 0.26);
		box-sizing: border-box;

		&__check {
			position: absolute;
			top: 16rpx;
			left: 16rpx;
			width: 24rpx;
			height: 24rpx;
			border-radius: 50%;
			border: 2rpx solid #fff7e7;
			box-sizing: border-box;

			&--active {
				background: radial-gradient(circle at center, #fff7e7 0 42%, transparent 43% 100%);
			}
		}

		&__image {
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
				display: block;
				border-radius: 20rpx;
			}
		}

		&__name {
			margin-top: 34rpx;
			padding: 0 8rpx;
			height: 60rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 22rpx;
			line-height: 1.35;
			font-weight: 700;
			color: #fff6e8;
			text-align: center;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
			word-break: break-all;
		}

		&__tag {
			position: absolute;
			top: auto;
			bottom: 96rpx;
			right: 14rpx;
			padding: 4rpx 12rpx;
			border-radius: 20rpx;
			font-size: 18rpx;
			color: #fff4e3;
			background: rgba(129, 84, 22, 0.88);
			z-index: 2;
		}

		&__count {
			position: absolute;
			top: 18rpx;
			right: 14rpx;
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
	}

	.page-float-action {
		position: fixed;
		right: 50rpx;
		bottom: calc(300rpx + env(safe-area-inset-bottom));
		z-index: 15;
		width: 92rpx;
		display: flex;
		flex-direction: column;
		align-items: center;

		image {
			width: 86rpx;
			height: 86rpx;
			display: block;
			border-radius: 50%;
			background: rgba(255, 251, 240, 0.92);
			box-shadow: inset 0 0 18rpx rgba(255, 255, 255, 0.5), 0 0 24rpx rgba(255, 250, 234, 0.56);
		}

		&__text {
			margin-top: 10rpx;
			font-size: 24rpx;
			line-height: 1.15;
			color: #fff0d4;
			text-align: center;
		}
	}

	.cabinet-empty {
		min-height: 980rpx;
		padding: 90rpx 44rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background: linear-gradient(180deg, #262626 0%, #1a1a1a 100%);
		border-radius: 0 0 24rpx 24rpx;
		color: #fff3dd;
		text-align: center;
		box-shadow: inset 0 0 28rpx rgba(255, 248, 231, 0.18), inset 0 -44rpx 72rpx rgba(0, 0, 0, 0.45);

		&__title {
			font-size: 30rpx;
			font-weight: 700;
		}

		&__desc {
			margin-top: 18rpx;
			font-size: 24rpx;
			line-height: 36rpx;
			color: rgba(255, 243, 221, 0.74);
		}

		&__btn {
			margin-top: 32rpx;
			padding: 18rpx 40rpx;
			border-radius: 999rpx;
			background: linear-gradient(180deg, #ffe9c7 0%, #f2b445 100%);
			font-size: 26rpx;
			color: #5b3f19;
		}
	}

	.bottom-bar {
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

		&__count {
			font-size: 24rpx;
			font-weight: 500;
			color: rgba(255, 240, 212, 0.92);
		}

		&__btn {
			min-width: 248rpx;
			height: 70rpx;
			padding: 0 30rpx;
			border-radius: 999rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background: linear-gradient(180deg, #ffe9c8 0%, #f5b64c 100%);
			font-size: 28rpx;
			font-weight: 700;
			color: #5b3f19;
		}
	}
</style>

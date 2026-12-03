<template>
	<view class="page-wrap">
		<view class="address-list" v-if="list.length">
			<view class="addr-item" v-for="item in list" :key="item.id" :class="selectedId === item.id ? 'addr-item--selected' : ''">
				<view class="addr-main" @click="chooseAddress(item)">
					<view class="addr-top">
						<view class="addr-name">{{ item.name }} <text>{{ maskPhone(item.phone) }}</text></view>
						<view class="addr-tags">
							<view class="addr-default" v-if="item.isDefault">默认</view>
							<view class="addr-pick" v-if="selectMode && selectedId === item.id">已选</view>
						</view>
					</view>
					<view class="addr-detail">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</view>
				</view>
				<view class="addr-actions">
					<view class="addr-action" @click.stop="editAddress(item.id)">编辑</view>
					<view class="addr-action addr-action--warn" @click.stop="removeAddress(item.id)">删除</view>
				</view>
			</view>
		</view>

		<empty v-else></empty>

		<view class="footer-bar">
			<view class="footer-bar__btn" @click="createAddress">新增地址</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		smartNavigate
	} from '@/common/navigate.js';
	import {
		fetchAddressList,
		deleteAddress,
		getSelectedAddressId,
		setSelectedAddressId
	} from '@/common/mallApi.js';
	import empty from '@/components/empty/empty.vue';

	const list = ref([]);
	const selectMode = ref(false);
	const selectedId = ref('');

	const loadList = async () => {
		const pages = getCurrentPages();
		const current = pages[pages.length - 1];
		selectMode.value = current?.options?.mode === 'select';
		try {
			list.value = await fetchAddressList();
		} catch (error) {
			list.value = [];
		}
		selectedId.value = getSelectedAddressId() || '';
		if (selectMode.value) {
			uni.setNavigationBarTitle({
				title: '选择收货地址'
			});
			return;
		}
		uni.setNavigationBarTitle({
			title: '收货地址'
		});
	};

	onShow(() => {
		loadList();
	});

	const maskPhone = phone => `${phone.slice(0, 3)}****${phone.slice(-4)}`;

	const chooseAddress = item => {
		setSelectedAddressId(item.id);
		selectedId.value = item.id;
		if (selectMode.value) {
			uni.navigateBack();
			return;
		}
		uni.showToast({
			title: '已设为当前地址',
			icon: 'none'
		});
	};

	const createAddress = () => {
		smartNavigate(`/my/address/edit${selectMode.value ? '?from=select' : ''}`);
	};

	const editAddress = id => {
		smartNavigate(`/my/address/edit?id=${id}${selectMode.value ? '&from=select' : ''}`);
	};

	const removeAddress = id => {
		uni.showModal({
			title: '删除地址',
			content: '确认删除这个收货地址吗？',
			success: async res => {
				if (!res.confirm) return;
				try {
					await deleteAddress(id);
					await loadList();
					uni.showToast({
						title: '地址已删除',
						icon: 'none'
					});
				} catch (error) {
					uni.showToast({
						title: error.message || '删除失败',
						icon: 'none'
					});
				}
			}
		});
	};
</script>

<style lang="scss">
	page {
		background: #161616;
	}

	.page-wrap {
		min-height: 100vh;
		padding: 24rpx 24rpx calc(140rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background: #161616;
	}

	.address-list {
		display: flex;
		flex-direction: column;
		gap: 18rpx;
	}

	.addr-item {
		padding: 28rpx;
		border-radius: 20rpx;
		background: linear-gradient(180deg, #262626 0%, #1d1d1d 100%);
		box-shadow: inset 0 0 1rpx rgba(255, 255, 255, 0.2);

		&--selected {
			box-shadow: inset 0 0 0 2rpx rgba(255, 210, 143, 0.5), 0 8rpx 20rpx rgba(0, 0, 0, 0.24);
		}
	}

	.addr-main {
		padding-bottom: 22rpx;
	}

	.addr-top {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		gap: 20rpx;
	}

	.addr-name {
		flex: 1;
		font-size: 30rpx;
		line-height: 42rpx;
		font-weight: 600;
		color: #fff8ea;

		text {
			margin-left: 18rpx;
			font-size: 26rpx;
			font-weight: 400;
			color: rgba(255, 248, 234, 0.7);
		}
	}

	.addr-tags {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}

	.addr-default,
	.addr-pick {
		padding: 6rpx 14rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		line-height: 1;
	}

	.addr-default {
		color: #6b4b1f;
		background: #ffe2b3;
	}

	.addr-pick {
		color: #fff8ea;
		background: rgba(255, 192, 95, 0.26);
	}

	.addr-detail {
		margin-top: 14rpx;
		font-size: 26rpx;
		line-height: 38rpx;
		color: rgba(255, 248, 234, 0.74);
	}

	.addr-actions {
		padding-top: 22rpx;
		border-top: 1rpx solid rgba(255, 255, 255, 0.08);
		display: flex;
		justify-content: flex-end;
		gap: 18rpx;
	}

	.addr-action {
		min-width: 108rpx;
		height: 52rpx;
		padding: 0 24rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24rpx;
		color: #fff0d2;
		background: rgba(255, 255, 255, 0.08);
		box-sizing: border-box;

		&--warn {
			color: #ffcfb3;
		}
	}

	.empty {
		padding-top: 220rpx;
		text-align: center;
	}

	.empty-title {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff8ea;
	}

	.empty-desc {
		margin-top: 18rpx;
		font-size: 24rpx;
		line-height: 36rpx;
		color: rgba(255, 248, 234, 0.56);
	}

	.footer-bar {
		position: fixed;
		left: 24rpx;
		right: 24rpx;
		bottom: calc(24rpx + env(safe-area-inset-bottom));

		&__btn {
			height: 88rpx;
			border-radius: 999rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background: linear-gradient(180deg, #ffe7c1 0%, #f0b14b 100%);
			font-size: 28rpx;
			font-weight: 600;
			color: #5d4118;
			box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.25);
		}
	}
</style>

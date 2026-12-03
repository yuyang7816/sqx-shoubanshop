<template>
	<view class="page-wrap">
		<view class="form-card">
			<view class="field-item">
				<view class="field-label">收货人</view>
				<up-input v-model="form.name" border="none" placeholder="请输入收货人姓名" color="#FFF8EA"></up-input>
			</view>
			<view class="field-item">
				<view class="field-label">手机号</view>
				<up-input v-model="form.phone" maxlength="11" type="number" border="none" placeholder="请输入手机号" color="#FFF8EA"></up-input>
			</view>
			<view class="field-item field-item--picker" @click="openRegionPicker">
				<view class="field-label">所在地区</view>
				<view class="field-picker">
					<text :class="{ 'field-picker__placeholder': !regionText }">{{ regionText || '请选择省/市/区' }}</text>
					<up-icon name="arrow-right" color="rgba(255,248,234,0.45)" size="16"></up-icon>
				</view>
			</view>
			<view class="field-item field-item--textarea">
				<view class="field-label">详细地址</view>
				<up-textarea
					v-model="form.detail"
					border="none"
					placeholder="街道、门牌号等详细信息"
					color="#FFF8EA"
					placeholderStyle="color: rgba(255,248,234,0.35)"
					count
				></up-textarea>
			</view>
			<view class="default-row" @click="toggleDefault">
				<view class="default-row__label">设为默认地址</view>
				<up-switch
					:modelValue="form.isDefault"
					@change="onDefaultChange"
					activeColor="#F3B64D"
					inactiveColor="#5A5A5A"
					@tap.stop
				></up-switch>
			</view>
		</view>

		<view class="footer-bar">
			<view class="footer-bar__btn footer-bar__btn--ghost" v-if="form.id" @click="removeCurrent">删除地址</view>
			<view class="footer-bar__btn" @click="submit">保存地址</view>
		</view>

		<view class="region-picker-wrap">
			<up-picker
				:show="regionPickerShow"
				:columns="regionColumns"
				keyName="text"
				:defaultIndex="regionDefaultIndex"
				bgColor="#262626"
				cancelColor="rgba(255,248,234,0.55)"
				confirmColor="#F3B64D"
				confirmText="完成"
				round="20"
				:maskStyle="pickerMaskStyle"
				maskClass="region-picker-mask"
				@confirm="onRegionPickerConfirm"
				@cancel="closeRegionPicker"
				@close="closeRegionPicker"
				@change="onRegionPickerChange"
			></up-picker>
		</view>
	</view>
</template>

<script setup>
	import {
		reactive,
		computed,
		ref
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	import {
		fetchAddressInfo,
		saveAddress,
		deleteAddress,
		setSelectedAddressId
	} from '@/common/mallApi.js';
	import {
		buildRegionColumns,
		findRegionIndices,
		formatRegionText,
		parseRegionChange
	} from '@/common/regionData.js';

	let fromSelect = false;

	const form = reactive({
		id: '',
		name: '',
		phone: '',
		province: '',
		city: '',
		district: '',
		detail: '',
		isDefault: false
	});

	const regionPickerShow = ref(false);
	const regionColumns = ref(buildRegionColumns());
	const regionDefaultIndex = ref([0, 0, 0]);
	const regionText = computed(() => formatRegionText(form.province, form.city, form.district));
	const pickerMaskStyle = 'background: linear-gradient(180deg, #262626 0%, rgba(38, 38, 38, 0) 100%), linear-gradient(0deg, #262626 0%, rgba(38, 38, 38, 0) 100%);';

	const fillForm = payload => {
		form.id = payload?.id || '';
		form.name = payload?.name || '';
		form.phone = payload?.phone || '';
		form.province = payload?.province || '';
		form.city = payload?.city || '';
		form.district = payload?.district || '';
		form.detail = payload?.detail || '';
		form.isDefault = !!payload?.isDefault;
	};

	onLoad(async option => {
		fromSelect = option?.from === 'select';
		if (!option?.id) {
			uni.setNavigationBarTitle({
				title: '新增地址'
			});
			return;
		}
		try {
			const current = await fetchAddressInfo(option.id);
			fillForm({
				...current,
				isDefault: current.isDefault === 1
			});
		} catch (error) {
			uni.showToast({
				title: '地址不存在',
				icon: 'none'
			});
			setTimeout(() => {
				uni.navigateBack();
			}, 500);
			return;
		}
		uni.setNavigationBarTitle({
			title: '编辑地址'
		});
	});

	const openRegionPicker = () => {
		const [provinceIndex, cityIndex, districtIndex] = findRegionIndices(
			form.province,
			form.city,
			form.district
		);
		regionColumns.value = buildRegionColumns(provinceIndex, cityIndex);
		regionDefaultIndex.value = [provinceIndex, cityIndex, districtIndex];
		regionPickerShow.value = true;
	};

	const closeRegionPicker = () => {
		regionPickerShow.value = false;
	};

	const onRegionPickerChange = event => {
		const { columnIndex, index, indexs = [] } = event;
		if (columnIndex === 0) {
			regionColumns.value = buildRegionColumns(index, 0);
			regionDefaultIndex.value = [index, 0, 0];
			return;
		}
		if (columnIndex === 1) {
			const provinceIndex = indexs[0] || 0;
			regionColumns.value = buildRegionColumns(provinceIndex, index);
			regionDefaultIndex.value = [provinceIndex, index, 0];
		}
	};

	const onRegionPickerConfirm = event => {
		const parsed = parseRegionChange(event);
		form.province = parsed.province;
		form.city = parsed.city;
		form.district = parsed.district;
		closeRegionPicker();
	};

	const onDefaultChange = value => {
		form.isDefault = !!value;
	};

	const toggleDefault = () => {
		form.isDefault = !form.isDefault;
	};

	const validate = () => {
		if (!form.name.trim()) return '请输入收货人姓名';
		if (!/^1\d{10}$/.test(form.phone)) return '请输入正确手机号';
		if (!form.province.trim()) return '请选择所在地区';
		if (!form.city.trim()) return '请选择所在地区';
		if (!form.district.trim()) return '请选择所在地区';
		if (!form.detail.trim()) return '请输入详细地址';
		return '';
	};

	const submit = async () => {
		const message = validate();
		if (message) {
			uni.showToast({
				title: message,
				icon: 'none'
			});
			return;
		}
		try {
			await saveAddress({
				id: form.id || undefined,
				name: form.name.trim(),
				phone: form.phone.trim(),
				province: form.province.trim(),
				city: form.city.trim(),
				district: form.district.trim(),
				detail: form.detail.trim(),
				isDefault: form.isDefault
			});
			uni.showToast({
				title: form.id ? '地址已更新' : '地址已新增',
				icon: 'none'
			});
			if (fromSelect && form.id) {
				setSelectedAddressId(form.id);
			}
			setTimeout(() => {
				uni.navigateBack({
					delta: fromSelect ? 2 : 1
				});
			}, 350);
		} catch (error) {
			uni.showToast({
				title: error.message || '保存失败',
				icon: 'none'
			});
		}
	};

	const removeCurrent = () => {
		uni.showModal({
			title: '删除地址',
			content: '确认删除当前收货地址吗？',
			success: async res => {
				if (!res.confirm) return;
				try {
					await deleteAddress(form.id);
					uni.showToast({
						title: '地址已删除',
						icon: 'none'
					});
					setTimeout(() => {
						uni.navigateBack();
					}, 350);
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

	.form-card {
		padding: 12rpx 28rpx;
		border-radius: 22rpx;
		background: linear-gradient(180deg, #262626 0%, #1d1d1d 100%);
		box-shadow: inset 0 0 1rpx rgba(255, 255, 255, 0.2);
	}

	.field-item {
		padding: 22rpx 0;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);

		&--textarea {
			padding-bottom: 10rpx;
		}

		&--picker {
			padding-bottom: 22rpx;
		}
	}

	.field-label {
		margin-bottom: 14rpx;
		font-size: 26rpx;
		font-weight: 600;
		color: #fff8ea;
	}

	.field-picker {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 48rpx;
		font-size: 28rpx;
		color: #fff8ea;

		&__placeholder {
			color: rgba(255, 248, 234, 0.35);
		}
	}

	:deep(.u-textarea),
	:deep(.u-textarea__field),
	:deep(.uni-textarea-wrapper),
	:deep(.uni-textarea-textarea),
	:deep(textarea) {
		background: rgba(255, 248, 234, 0.06) !important;
		color: #fff8ea !important;
	}

	:deep(.u-textarea__count) {
		background: transparent !important;
		color: rgba(255, 248, 234, 0.45) !important;
	}

	.default-row {
		padding: 26rpx 0 18rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		&__label {
			font-size: 28rpx;
			color: #fff8ea;
		}
	}

	.footer-bar {
		position: fixed;
		left: 24rpx;
		right: 24rpx;
		bottom: calc(24rpx + env(safe-area-inset-bottom));
		display: flex;
		gap: 18rpx;

		&__btn {
			flex: 1;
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

			&--ghost {
				flex: 0 0 220rpx;
				background: rgba(255, 255, 255, 0.08);
				color: #fff0d2;
			}
		}
	}

	:deep(.region-picker-wrap .u-popup),
	:deep(.region-picker-wrap .u-popup__content),
	:deep(.region-picker-wrap .u-picker),
	:deep(.region-picker-wrap .u-toolbar),
	:deep(.region-picker-wrap .u-picker__view) {
		background: #262626 !important;
	}

	:deep(.region-picker-wrap .u-picker__view::before),
	:deep(.region-picker-wrap .u-picker__view::after) {
		border-color: rgba(255, 248, 234, 0.1) !important;
	}

	:deep(.region-picker-wrap .u-toolbar) {
		border-bottom: 1rpx solid rgba(255, 248, 234, 0.08);
	}

	:deep(.region-picker-wrap .u-toolbar__title),
	:deep(.region-picker-wrap .u-toolbar__wrapper__cancel),
	:deep(.region-picker-wrap .u-toolbar__wrapper__confirm) {
		color: #fff8ea !important;
	}

	:deep(.region-picker-wrap .u-toolbar__wrapper__confirm) {
		color: #f3b64d !important;
		font-weight: 600;
	}

	:deep(.region-picker-wrap .u-picker__view__column__item) {
		color: rgba(255, 248, 234, 0.42) !important;
		background: transparent !important;
	}

	:deep(.region-picker-wrap .u-picker__view__column__item--selected) {
		color: #ffbf00 !important;
		font-size: 32rpx;
		font-weight: 700;
		background: transparent !important;
	}
</style>

<template>
	<view>
		<up-sticky :customNavHeight="0" bgColor="#1A1A1A">
			<view class="sticky-head">
				<up-tabs :list="listTab" lineWidth="40" :lineColor="lineColor" :activeStyle="activeStyle"
					:inactiveStyle="inactiveStyle" itemStyle="height: 42px;" @click="click" :current="current"></up-tabs>
			</view>
		</up-sticky>

		<view class="listbox">
			<view v-for="(item,index) in displayList" :key="item.id || index" @click="goDetail(item)">
				<figureItem :userData="item" />
			</view>
			<view style="width: 215rpx;height: 0;"></view>
		</view>
		<empty v-if="!displayList.length"></empty>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import figureItem from '@/components/figure/index'
	import empty from '@/components/empty/empty.vue';
	import {
		fetchCollectionDisplayList,
		setSelectedProduct
	} from '@/common/mallApi.js';
	import {
		ensureLoggedIn
	} from '@/common/platform.js';

	const listTab = reactive([{
		name: '全部',
		category: ''
	}, {
		name: '手办雕像',
		category: 'figure'
	}, {
		name: '机甲拼装',
		category: 'mecha'
	}, {
		name: '潮流萌物',
		category: 'cute'
	}, {
		name: '一番赏单品',
		category: 'prize'
	}, {
		name: '周边',
		category: 'peripheral'
	}]);
	const current = ref(0);
	const displayList = ref([]);
	const lineColor = ref('linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%)');
	const activeStyle = ref({
		color: '#FFFFE8',
		fontWeight: 'bold',
		fontSize: '32rpx',
		transform: 'scale(1.05)'
	});
	const inactiveStyle = ref({
		color: '#FFFFE8',
		transform: 'scale(1)',
		fontSize: '28rpx',
	});

	const loadList = async () => {
		if (!ensureLoggedIn('/my/grid/shoucang')) {
			displayList.value = [];
			return;
		}
		try {
			displayList.value = await fetchCollectionDisplayList(listTab[current.value].category);
		} catch (e) {
			displayList.value = [];
		}
	};

	onShow(() => {
		loadList();
	});

	const click = item => {
		current.value = item.index;
		loadList();
	};
	const goDetail = item => {
		setSelectedProduct(item);
		uni.navigateTo({
			url: `/pages/index/detail?id=${item.id}`
		});
	};
</script>

<style lang="scss">
	page {
		background: #1A1A1A;
	}

	.sticky-head {
		background: #1A1A1A;
		padding-bottom: 8rpx;
	}

	.listbox {
		margin: 30rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}
</style>

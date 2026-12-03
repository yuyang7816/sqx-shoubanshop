	<template>
		<view class="mall-page">
			<!-- #ifndef H5 -->
			<up-navbar :placeholder="true" bgColor="#1A1A1A" title="商城" titleColor="#FFFFFF" leftIcon=""></up-navbar>
			<!-- #endif -->
			<up-sticky :customNavHeight="0" bgColor="#1A1A1A">
			<view class="headTop">
				<up-search placeholder="搜索手办/雕像/周边" placeholderColor="rgba(255, 248, 234, 0.55)" searchIconSize="36"
					:showAction="false" bgColor="#333332" height="66rpx" :customStyle="{ width: '100%' }" v-model="keyword"></up-search>
			</view>
			<view class="category-row">
				<view
					v-for="(item, index) in listTab"
					:key="item.category || item.name"
					class="category-row__item"
					:class="{ 'category-row__item--active': categoryIndex === index }"
					@click="click(index)"
				>
					{{ item.name }}
				</view>
			</view>
			<view class="filterbox">
				<view class="filterbox_ite" :class="filterIndex==index?'filterbox_Actite':''" v-for="(item,index) in filter"
					:key="index" @click="bindFilter(item,index)">
					{{item.name}}
					<view class="filterbox_iteIcon" v-if="index==3">
						<up-icon name="arrow-up-fill" :color="item.isTop==1?'#FFF8EB':'#707070'" size="9"></up-icon>
						<up-icon name="arrow-down-fill" :color="item.isTop==2?'#FFF8EB':'#707070'" size="9"></up-icon>
					</view>
				</view>
			</view>
		</up-sticky>

		<view class="listbox">
			<view class="listbox__item" v-for="(item,index) in list" :key="item.id || index" @click="goDetail(item)">
				<figureItem :userData="item" :imageHeight="200" :titleWeight="400" :priceWeight="400" />
			</view>
		</view>
		<empty v-if="!list.length && status !== 'loading'"></empty>
		<view class="loadmore-wrap" v-if="list.length">
			<up-loadmore :status="status" color="#FFFFE8" />
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		watch
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onPageScroll
	} from '@dcloudio/uni-app';
	import figureItem from '@/components/figure/index'
	import empty from '@/components/empty/empty.vue'
	import {
		fetchGoodsPage,
		fetchMallCategoryList,
		setSelectedProduct
	} from '@/common/mallApi.js'

	const navBg = ref('transparent');
	const keyword = ref('');
	const listTab = reactive([{
		name: '全部',
		category: ''
	}]);
	const filter = reactive([{
		name: '推荐'
	}, {
		name: '新品'
	}, {
		name: '最热'
	}, {
		name: '价格',
		isTop: -1

	}]);
	const filterIndex = ref(0);
	const status = ref('loadmore');
	const categoryIndex = ref(0);
	const priceAsc = ref(true);
	const list = reactive([]);
	const page = ref(1);

	const loadCategories = async () => {
		try {
			const categories = await fetchMallCategoryList();
			listTab.splice(1, listTab.length - 1, ...categories.map(item => ({
				name: item.name,
				category: item.code
			})));
		} catch (error) {
			uni.showToast({
				title: error.message || '分类加载失败',
				icon: 'none'
			});
		}
	};

	onPageScroll(e => {
		navBg.value = e.scrollTop > 10 ? '#1A1A1A' : 'transparent';
	});

	const loadGoods = async (reset = false) => {
		if (reset) {
			page.value = 1;
			status.value = 'loading';
		}
		try {
			const result = await fetchGoodsPage({
				page: page.value,
				limit: 20,
				category: listTab[categoryIndex.value]?.category || undefined,
				keyword: keyword.value || undefined,
				sortField: filterIndex.value === 3 ? 'price' : undefined,
				sortOrder: filterIndex.value === 3 ? (priceAsc.value ? 'asc' : 'desc') : undefined
			});
			const records = result.records || [];
			if (reset) {
				list.splice(0, list.length, ...records);
			} else {
				const exists = new Set(list.map(item => item.id));
				list.push(...records.filter(item => !exists.has(item.id)));
			}
			status.value = records.length < 20 ? 'nomore' : 'loadmore';
		} catch (error) {
			if (reset) {
				list.splice(0, list.length);
			}
			status.value = 'nomore';
			if (!/数据库异常/.test(error.message || '')) {
				uni.showToast({
					title: error.message || '加载失败',
					icon: 'none'
				});
			}
		}
	};


	onLoad(async option => {
		await loadCategories();
		loadGoods(true);
	});
	onShow(() => {

	});
	const goDetail = item => {
		setSelectedProduct(item);
		uni.navigateTo({
			url: `/pages/index/detail?id=${item.id}`
		});
	};
	const applyFilter = () => {
		loadGoods(true);
	};
	const bindFilter = (item, index) => {
		filterIndex.value = index
		if (filterIndex.value == 3) {
			if (item.isTop == -1) {
				item.isTop = 1
				priceAsc.value = true
			} else if (item.isTop == 1) {
				item.isTop = 2
				priceAsc.value = false
			} else if (item.isTop == 2) {
				item.isTop = 1
				priceAsc.value = true
			}
		} else {
			filter[3].isTop = -1
		}
		applyFilter();
	};
	const click = index => {
		categoryIndex.value = index;
		applyFilter();
	};
	watch(keyword, () => {
		loadGoods(true);
	});
	onPullDownRefresh(async () => {
		await loadGoods(true);
		uni.stopPullDownRefresh();
	});
	onReachBottom(() => {
		if (status.value !== 'nomore') {
			page.value += 1;
			loadGoods(false);
		}
	});
</script>

<style lang="scss" >
	page {
		background: #1A1A1A;
	}

	.mall-page {
		min-height: 100vh;
		background: #1A1A1A;
	}

	.headTop {
		padding: 20rpx 16rpx 0;
		box-sizing: border-box;
		background: #1A1A1A;
	}

	.category-row {
		display: flex;
		align-items: center;
		gap: 28rpx;
		padding: 24rpx 16rpx 0;
		overflow-x: auto;
		white-space: nowrap;
		background: #1A1A1A;
		box-sizing: border-box;
		padding-right: 40rpx;

		&__item {
			flex-shrink: 0;
			font-size: 30rpx;
			line-height: 1.2;
			font-weight: 400;
			color: rgba(255, 248, 235, 0.72);
		}

		&__item--active {
			color: #FFF8EB;
			font-weight: 400;
		}
	}

	.filterbox {
		display: flex;
		align-items: center;
		gap: 34rpx;
		padding: 24rpx 16rpx 20rpx;
		background: #1A1A1A;
		box-sizing: border-box;

		.filterbox_Actite {
			color: #FFF8EB !important;
			font-weight: 400;
		}

		.filterbox_ite {
			display: flex;
			align-items: center;
			font-weight: 400;
			font-size: 28rpx;
			line-height: 1.2;
			color: #8E8E8E;
			flex-shrink: 0;

			.filterbox_iteIcon {
				margin-left: 6rpx;
				display: flex;
				flex-direction: column;
				align-items: center;
				justify-content: center;
				gap: 0;
				line-height: 1;
			}
		}
	}

	.listbox {
		padding: 0 16rpx;
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 12rpx;
		box-sizing: border-box;

		&__item {
			min-width: 0;
		}
	}

	.loadmore-wrap {
		width: 100%;
		padding: 24rpx 0 40rpx;
	}
</style>

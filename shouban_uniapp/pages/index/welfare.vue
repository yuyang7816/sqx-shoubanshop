<template>
		<view style="padding-bottom: 120rpx;">
			<!-- #ifndef H5 -->
			<up-navbar :placeholder="true" bgColor="transparent" title="福利" titleColor="#FFFFFF" leftIcon=""></up-navbar>
			<!-- #endif -->
		<view class="welfare-header">
			<image class="welfare-header__bg" :src="headerBgSrc" mode="aspectFill"></image>
			<view class="lablbox">
				<view class="itebox" v-for="(item,index) in navlist" :key="index" @click="submit(index)"
					:class="navIndex==index?'iteboxAct':''">
					<image :src="navIndex==index?item.imageAct:item.image" mode="aspectFill"></image>
					<text>{{item.name}}</text>
				</view>
			</view>
		</view>
		<view class="choujiang" v-if="navIndex==1">
			<image class="panel-bg" src="/static/image/dcjbg.png" mode="widthFix"></image>
			<view class="panel-body">
			<view class="promo-box">
				<view class="promo-title">PLUS 推广官计划</view>
				<view class="promo-desc">分享邀请好友注册，可获得 PLUS 币和专属优惠券奖励。</view>
				<view class="promo-card">
					<view>累计邀请：{{ inviteCount }} 人</view>
					<view>累计奖励：{{ wallet.plusCoins }} PLUS币</view>
				</view>
				<view class="infobtn" @click="goNav('/pages/my/invitationUser')">
					<image src="/static/image/submit.png" mode="widthFix"></image>
					<text>立即推广</text>
				</view>
			</view>
			</view>
		</view>

		<view class="choujiang" v-if="navIndex==0">
			<image class="panel-bg" src="/static/image/cjbg.png" mode="widthFix"></image>
			<view class="panel-body panel-body--house">
			<view class="tabHead">
				<view class="tabbox" :class="tabIndex==index?'tabboxAct':''" @click="clickTab(item,index)"
					v-for="(item,index) in tablist" :key="index">
					<image class="tabbox-bg" :src="tabIndex==index?'/static/image/btnbg.png':'/static/image/btnhbg.png'" mode="aspectFill"></image>
					<text>{{item.name}}</text>
				</view>
			</view>

			<view class="house-list margin-top-xl">
				<template v-if="houseList.length">
					<view class="itembox" v-for="item in houseList" :key="item.id" @click="goNav(`/my/gift/HouseDetail?id=${item.id}`)">
						<view class="itembox_title">{{ item.name }}</view>
						<view class="itembox_tit">{{ item.intro }}</view>
						<scroll-view
							v-if="getDisplayPrizes(item.prizeItems).length"
							class="itemboxImage-scroll margin-tb-sm"
							scroll-x
							:show-scrollbar="false"
						>
							<view class="itemboxImage-track">
								<view
									class="itemboxImage_ite"
									v-for="(prize, prizeIndex) in getDisplayPrizes(item.prizeItems)"
									:key="prizeIndex"
								>
									<image :src="prize.imageUrl" mode="aspectFill"></image>
									<view class="itemboxImage_count" v-if="prize.count > 1">x{{ prize.count }}</view>
								</view>
							</view>
						</scroll-view>
						<view class="itembox_tit">价值：{{ item.value }} <text>用户：{{ item.users }}</text></view>
					</view>
				</template>
				<empty v-else></empty>
			</view>
			<view class="footer">
				<view class="footer_btn" @click="goNav('/my/gift/zhongjiang')">中奖纪录</view>
				<view class="footer_add" @click="goNav('/my/gift/addhouse')">
					<image src="/static/image/chuangjian.png" mode="widthFix"></image>
					<text>创建赏屋</text>
				</view>
				<view class="footer_btn" @click="goNav('/my/gift/myHouse')">我的赏屋</view>
			</view>
			</view>
		</view>


		<view class="choujiang choujiang--scroll" v-if="navIndex==2">
			<image class="panel-bg" src="/static/image/cjbg.png" mode="widthFix"></image>
			<view class="panel-body panel-body--scroll">
			<view class="tabHead">
				<view class="tabbox" :class="turntableIndex==index?'tabboxAct':''" @click="clickTurntable(item,index)"
					v-for="(item,index) in turntableTabs" :key="index">
					<image class="tabbox-bg" :src="turntableIndex==index?'/static/image/btnbg.png':'/static/image/btnhbg.png'" mode="aspectFill"></image>
					<text>{{item.name}}</text>
				</view>
			</view>

			<view class="margin-top-xl turntable-wheel-wrap">
				<almost-lottery
					v-if="prizeList.length"
					:key="'turntable-' + currentTurntableType"
					:prize-list="prizeList"
					:ring-count="2"
					:duration="1"
					:canvas-width="canvasData.width"
					:canvas-height="canvasData.height"
					:prize-index="prizeIndex"
					:disabled="turntableChance <= 0"
					@reset-index="prizeIndex = -1"
					@draw-start="handleDrawStart"
					@draw-end="handleDrawEnd"
					@finish="handleDrawFinish"
					@action-blocked="onTurntableBlocked"
				/>
				<empty v-else></empty>
			</view>

			<view class="cynum">可用参与次数 {{ turntableChance }}</view>
			<view class="footbtn">
				<view class="footer_btn" @click="showRule">活动规则</view>
				<view class="footer_add" @click="startTask">
					<image src="/static/image/chuangjian.png" mode="widthFix"></image>
					<text>一键获得</text>
				</view>
				<view class="footer_btn" @click="goNav('/my/gift/zhongjiang')">中奖纪录</view>
			</view>

			<view class="buchong">
				<view class="buchong_title">补充次数</view>
				<view class="buchong_line"></view>
			</view>
			<view class="rwtit">完成相应每日任务即可获得相应免费参与次数。</view>
			<view class="infobtn infobtn--task-start" @click="startTask">
				<image src="/static/image/submit.png" mode="widthFix"></image>
				<text>开始任务</text>
			</view>
			</view>
		</view>



		<view class="choujiang choujiang--scroll" v-if="navIndex==3">
			<image class="panel-bg" src="/static/image/cjbg.png" mode="widthFix"></image>
			<view class="panel-body panel-body--scroll">
			<view class="tabHead">
				<view class="tabbox" :class="renwuIndex==index?'tabboxAct':''" @click="renwuTab(item,index)"
					v-for="(item,index) in renwu" :key="index">
					<image class="tabbox-bg" :src="renwuIndex==index?'/static/image/btnbg.png':'/static/image/btnhbg.png'" mode="aspectFill"></image>
					<text>{{item.name}}</text>
				</view>
			</view>

			<view class="margin-top-xl">
				<view
					v-for="item in taskList"
					:key="item.id"
					:class="taskCardClass(item)"
				>
					<view class="renwubox_state">{{ currentTaskCategoryName }}</view>
					<view class="renwuboxInfo">
						<view class="renwuboxInfo_img" :class="item.locked ? 'renwuboxInfo_img--locked' : ''">
							<image v-if="!item.locked && item.iconUrl" :src="item.iconUrl" mode="aspectFill"></image>
							<view v-else class="renwuboxInfo_lock">
								<text class="renwuboxInfo_lockIcon">🔒</text>
							</view>
						</view>
						<view class="renwuboxInfo_cot">
							<view class="flex justify-between">
								<view class="renwuboxInfo_cotTitle">{{ displayTaskTitle(item) }}</view>
								<view class="renwuboxInfo_cotbtn" :class="item.locked ? 'renwuboxInfo_cotbtn--locked' : ''">
									{{ taskStatusText(item) }}
								</view>
							</view>
							<view class="renwuboxInfo_cotnum">{{ item.locked ? '???' : item.rewardLabel }}</view>
							<view class="renwuboxInfo_cotLine" v-if="!item.locked">
								<view class="renwuboxInfo_cotLineAct" :style="{width: item.progress + '%'}"></view>
							</view>
						</view>
					</view>
				</view>
				<empty v-if="!taskList.length"></empty>
			</view>

			<view class="infobtn" :class="claimableTasks.length ? '' : 'infobtn--disabled'" @click="receiveReward">
				<image src="/static/image/submit.png" mode="widthFix"></image>
				<text>一键领取</text>
			</view>
			</view>
		</view>

		<view class="choujiangd" v-if="navIndex==4">
			<image class="panel-bg" src="/static/image/dcjbg.png" mode="widthFix"></image>
			<view class="panel-body">
			<view class="duihuan">
				<view class="duihuanIcon">
					<image src="/static/image/dhright.png" mode="widthFix"></image>
					<view class="duihuan_title">CDK礼包兑换</view>
					<image src="/static/image/dhleft.png" mode="widthFix"></image>
				</view>
				<view class="duihuan_item">
					<view class="duihuan_itemTitle">输入CDKEY</view>
					<view class="duihuan_itemInput">
						<up-input placeholder="输入CDK兑换码" border="none" v-model="code" color="#FFE8C7"></up-input>
					</view>
				</view>

				<view class="infobtn" @click="redeemCode">
					<image src="/static/image/submit.png" mode="widthFix"></image>
					<text>立即兑换</text>
				</view>
			</view>
			</view>
		</view>


		<view class="shangbox" @click="goNav('/my/gift/Cabinet')">
			<image src="/static/image/shang.png"></image>
			<view class="shangbox_tit">赏袋</view>
		</view>
		<AppModalHost />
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
	import empty from '@/components/empty/empty.vue';
	import AppModalHost from '@/components/app-modal/AppModalHost.vue';
	import {
		fetchWelfareHousePage,
		fetchWelfareTaskList,
		fetchWelfareTaskCategoryList,
		fetchTurntableTypeList,
		fetchTurntableChance,
		fetchTurntablePrizes,
		drawTurntable,
		claimWelfareTask,
		redeemWelfareCdk,
		fetchPlusCoinBalance,
		fetchPlusCoinExchangeConfig,
		exchangePlusCoinTurntable,
		fetchReferralData,
		resolveMediaUrl
	} from '@/common/mallApi.js';
	import {
		ensureLoggedIn,
		goLoginPage,
		isLoggedIn
	} from '@/common/platform.js';
	import {
		groupIdenticalPrizeItems
	} from '@/common/welfarePrizeDisplay.js';
	const {
		proxy
	} = getCurrentInstance();
	const navlist = reactive([{
		id: 1,
		name: '福利赏屋',
		image: '/static/image/renwu/tabo.png',
		imageAct: '/static/image/renwu/taboAct.png'
	}, {
		id: 2,
		name: 'PLUS推广官',
		image: '/static/image/renwu/tabt.png',
		imageAct: '/static/image/renwu/tabtAct.png'
	}, {
		id: 3,
		name: '福利转盘',
		image: '/static/image/renwu/tabth.png',
		imageAct: '/static/image/renwu/tabthAct.png'
	}, {
		id: 4,
		name: '福利任务',
		image: '/static/image/renwu/tabf.png',
		imageAct: '/static/image/renwu/tabfAct.png'
	}, {
		id: 5,
		name: 'cdk兑换',
		image: '/static/image/renwu/tabff.png',
		imageAct: '/static/image/renwu/tabffAct.png'
	}]);
	// 赏屋
	const navIndex = ref(0);
	const headerBgSrc = computed(() => {
		if (navIndex.value === 2) {
			return '/static/image/zpbg.png';
		}
		if (navIndex.value === 3) {
			return '/static/image/flbg.png';
		}
		if (navIndex.value === 4) {
			return '/static/image/fldh.png';
		}
		return '/static/image/swbg.png';
	});
	const tablist = reactive([{
		id: 1,
		name: '官方赏屋'
	}, {
		id: 2,
		name: '玩家赏屋'
	}, {
		id: 3,
		name: '已结束'
	}]);
	const tabIndex = ref(0)
	const turntableTabs = reactive([]);
	const turntableIndex = ref(0);
	const defaultTurntableTypes = [{
		id: 1,
		name: '秋之转盘'
	}, {
		id: 2,
		name: '超神转盘'
	}, {
		id: 3,
		name: '每周转盘'
	}];
	const prizeList = reactive([]);
	// canvas 宽高
	const canvasData = ref({
		width: 280,
		height: 280
	});
	// 中奖下标
	const prizeIndex = ref(-1);
	//任务
	const renwu = reactive([]);
	const renwuIndex = ref(0);
	const defaultTaskCategories = [{
		id: 1,
		name: '超神任务'
	}, {
		id: 2,
		name: '秋之日常'
	}, {
		id: 3,
		name: '每周任务'
	}];

	// 兑换
	const code = ref('');
	const houseList = ref([]);
	const taskList = ref([]);
	const turntableChance = ref(0);
	const wallet = ref({
		plusCoins: 0
	});
	const inviteCount = ref(0);
	const exchangeConfig = ref({
		balance: 0,
		turntableCost: 0,
		turntableDailyMax: 0,
		turntableTodayUsed: 0,
		turntableChance: 0,
		coupons: []
	});

	const canExchangeTurntable = computed(() => {
		const cost = exchangeConfig.value.turntableCost || 0;
		const balance = exchangeConfig.value.balance || 0;
		const dailyMax = exchangeConfig.value.turntableDailyMax || 0;
		const todayUsed = exchangeConfig.value.turntableTodayUsed || 0;
		if (cost <= 0) {
			return false;
		}
		if (balance < cost) {
			return false;
		}
		if (dailyMax > 0 && todayUsed >= dailyMax) {
			return false;
		}
		return true;
	});

	const exchangeDisabledReason = computed(() => {
		const cost = exchangeConfig.value.turntableCost || 0;
		const balance = exchangeConfig.value.balance || 0;
		const dailyMax = exchangeConfig.value.turntableDailyMax || 0;
		const todayUsed = exchangeConfig.value.turntableTodayUsed || 0;
		if (cost <= 0) {
			return '暂不可兑换';
		}
		if (balance < cost) {
			return 'PLUS币不足';
		}
		if (dailyMax > 0 && todayUsed >= dailyMax) {
			return '今日已达上限';
		}
		return '暂不可兑换';
	});

	const currentTurntableType = computed(() => turntableTabs[turntableIndex.value]?.id || 1);
	const currentTaskCategoryName = computed(() => renwu[renwuIndex.value]?.name || '福利任务');
	/** 转盘类型 -> 任务类型 id：1秋之->2，2超神->1，3每周->3 */
	const turntableTypeToCategoryId = type => ({
		1: 2,
		2: 1,
		3: 3
	}[type] ?? 2);

	const getDisplayPrizes = prizeItems => groupIdenticalPrizeItems(prizeItems || []);

	const syncTurntableTypes = (list = []) => {
		const normalized = (list.length ? list : defaultTurntableTypes).map(item => ({
			id: Number(item.id),
			name: item.name || ''
		})).sort((a, b) => a.id - b.id);
		turntableTabs.splice(0, turntableTabs.length, ...normalized);
		if (!turntableTabs.length) {
			turntableIndex.value = 0;
			return;
		}
		if (turntableIndex.value >= turntableTabs.length) {
			turntableIndex.value = 0;
		}
	};

	const loadTurntableTypes = async () => {
		try {
			const list = await fetchTurntableTypeList();
			syncTurntableTypes(list);
		} catch (e) {
			syncTurntableTypes(defaultTurntableTypes);
		}
	};

	const syncTaskCategories = (list = []) => {
		const normalized = (list.length ? list : defaultTaskCategories).map(item => ({
			id: Number(item.id),
			name: item.name || ''
		})).sort((a, b) => a.id - b.id);
		renwu.splice(0, renwu.length, ...normalized);
		if (!renwu.length) {
			renwuIndex.value = 0;
			return;
		}
		if (renwuIndex.value >= renwu.length) {
			renwuIndex.value = 0;
		}
	};

	const loadTaskCategories = async () => {
		try {
			const list = await fetchWelfareTaskCategoryList();
			syncTaskCategories(list);
		} catch (e) {
			syncTaskCategories(defaultTaskCategories);
		}
	};

	const normalizeTaskStatus = rawStatus => {
		const status = Number(rawStatus);
		if (status === 2) {
			return 'received';
		}
		if (status === 1) {
			return 'done';
		}
		return 'pending';
	};

	const mapTaskItem = item => {
		const locked = !!item.locked;
		const status = locked ? 'locked' : normalizeTaskStatus(item.status);
		return {
			id: item.id,
			title: item.title,
			description: item.description,
			iconUrl: item.iconUrl ? resolveMediaUrl(item.iconUrl) : '',
			rewardLabel: item.rewardLabel || item.rewardValue || '',
			locked,
			status,
			progress: !locked && Number(item.status) >= 1 ? 100 : 0
		};
	};

	const claimableTasks = computed(() => taskList.value.filter(item => !item.locked && item.status === 'done'));

	const taskCardClass = item => {
		if (item.locked) {
			return 'renwubox renwubox--locked';
		}
		return item.status === 'received' ? 'renwuboxAct' : 'renwubox';
	};


	onLoad(option => {

	});
	onShow(() => {
		loadWelfareData();
	});
	const resetAuthData = () => {
		taskList.value = [];
		turntableChance.value = 0;
		wallet.value = {
			plusCoins: 0
		};
		inviteCount.value = 0;
		exchangeConfig.value = {
			balance: 0,
			turntableCost: 0,
			turntableDailyMax: 0,
			turntableTodayUsed: 0,
			turntableChance: 0,
			coupons: []
		};
	};

	const loadWelfareData = async () => {
		await loadTurntableTypes();
		await loadTaskCategories();
		const typeMap = ['official', 'player', 'ended'];
		try {
			const page = await fetchWelfareHousePage({
				type: typeMap[tabIndex.value]
			});
			houseList.value = page?.records || [];
		} catch (e) {
			houseList.value = [];
		}
		await loadTurntableData();

		if (!isLoggedIn()) {
			resetAuthData();
			return;
		}

		try {
			await loadTaskList();
		} catch (e) {
			taskList.value = [];
		}
		try {
			const balance = await fetchPlusCoinBalance();
			wallet.value = {
				plusCoins: balance.balance
			};
		} catch (e) {
			wallet.value = {
				plusCoins: 0
			};
		}
		try {
			const referral = await fetchReferralData();
			inviteCount.value = referral.num;
		} catch (e) {
			inviteCount.value = 0;
		}
		try {
			const config = await fetchPlusCoinExchangeConfig();
			exchangeConfig.value = config;
		} catch (e) {
			exchangeConfig.value.coupons = [];
		}
	};

	const loadTaskList = async () => {
		const category = renwu[renwuIndex.value]?.id || 1;
		const tasks = await fetchWelfareTaskList(category);
		taskList.value = (tasks || []).map(mapTaskItem);
	};

	const loadTurntableData = async () => {
		const turntableType = currentTurntableType.value;
		try {
			const prizes = await fetchTurntablePrizes(turntableType);
			if (prizes?.length) {
				prizeList.splice(0, prizeList.length, ...prizes.map(item => ({
					name: item.name,
					prizeImage: resolveMediaUrl(item.prizeImage) || '/static/logo.png'
				})));
			} else {
				prizeList.splice(0, prizeList.length);
			}
		} catch (e) {
			prizeList.splice(0, prizeList.length);
		}
		try {
			turntableChance.value = await fetchTurntableChance(turntableType);
		} catch (e) {
			turntableChance.value = 0;
		}
		prizeIndex.value = -1;
	};
	// 跳转
	const goNav = (url) => {
		if (isLoggedIn()) {
			uni.navigateTo({
				url
			});
			return;
		}
		goLoginPage(url);
	};
	// 顶部模块切换
	const submit = (index) => {
		navIndex.value = index;
		if (index === 2) {
			loadTurntableData();
		}
	};
	// 顶部赏屋切换
	const clickTab = (ite, index) => {
		tabIndex.value = index
		loadWelfareData();
	};
	// 顶部转盘切换
	const clickTurntable = async (ite, index) => {
		turntableIndex.value = index;
		prizeIndex.value = -1;
		await loadTurntableData();
	};
	// 顶部任务切换
	const renwuTab = async (ite, index) => {
		renwuIndex.value = index;
		if (!isLoggedIn()) {
			taskList.value = [];
			return;
		}
		await loadTaskList();
	};

	// 本次抽奖开始
	const handleDrawStart = async () => {
		if (!ensureLoggedIn()) {
			prizeIndex.value = -1;
			return;
		}
		if (turntableChance.value <= 0) {
			onTurntableBlocked();
			prizeIndex.value = -1;
			return;
		}
		try {
			const result = await drawTurntable(currentTurntableType.value);
			if (result?.remainingChance != null) {
				turntableChance.value = result.remainingChance;
			}
			const prizeName = result?.prize?.name;
			const index = prizeList.findIndex(item => item.name === prizeName);
			prizeIndex.value = index >= 0 ? index : (result?.index ?? 0);
		} catch (e) {
			uni.showToast({
				title: e.message || '参与次数不足',
				icon: 'none'
			});
			prizeIndex.value = -1;
		}
	};
	const handleDrawEnd = () => {
		const prize = prizeList[prizeIndex.value];
		if (prize) {
			uni.showModal({
				title: '恭喜中奖',
				content: `获得：${prize.name}`,
				showCancel: false
			});
		}
		loadWelfareData();
	};
	// 抽奖转盘绘制完成
	const handleDrawFinish = (res) => {
		console.log('抽奖转盘绘制完成', res)
		// uni.showToast({
		// 	title: res.msg,
		// 	duration: 2000,
		// 	mask: true,
		// 	icon: 'none'
		// })
	};
	const showRule = () => {
		uni.showModal({
			title: '活动规则',
			content: '完成福利任务可获得转盘参与次数，每次抽奖消耗 1 次机会，奖品以页面展示为准。',
			showCancel: false
		});
	};
	const onTurntableBlocked = () => {
		uni.showToast({
			title: '暂无参与次数，请先完成任务',
			icon: 'none'
		});
	};
	const startTask = async () => {
		const categoryId = turntableTypeToCategoryId(currentTurntableType.value);
		const index = renwu.findIndex(item => item.id === categoryId);
		renwuIndex.value = index >= 0 ? index : 0;
		navIndex.value = 3;
		if (!isLoggedIn()) {
			taskList.value = [];
			return;
		}
		await loadTaskList();
	};
	const taskStatusText = item => {
		if (item.locked) {
			return '未解锁';
		}
		const map = {
			pending: '未完成',
			done: '可领取',
			received: '已领取'
		};
		return map[item.status] || '未完成';
	};
	const displayTaskTitle = item => {
		if (item.locked) {
			return '完成上阶段任务即可解锁';
		}
		return item.title || '';
	};
	const receiveReward = async () => {
		if (!ensureLoggedIn()) {
			return;
		}
		const claimable = claimableTasks.value;
		if (!claimable.length) {
			const hasPending = taskList.value.some(item => !item.locked && item.status === 'pending');
			uni.showToast({
				title: hasPending ? '任务未完成，完成后才可领取' : '暂无可领取任务',
				icon: 'none'
			});
			return;
		}
		try {
			for (const task of claimable) {
				await claimWelfareTask(task.id);
			}
			await loadWelfareData();
			uni.showToast({
				title: '奖励已领取',
				icon: 'none'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '领取失败',
				icon: 'none'
			});
		}
	};
	const redeemCode = async () => {
		if (!ensureLoggedIn()) {
			return;
		}
		if (!code.value) {
			uni.showToast({
				title: '请输入兑换码',
				icon: 'none'
			});
			return;
		}
		try {
			await redeemWelfareCdk(code.value.trim());
			uni.showToast({
				title: '兑换成功',
				icon: 'success'
			});
			code.value = '';
			await loadWelfareData();
		} catch (e) {
			uni.showToast({
				title: e.message || '兑换失败',
				icon: 'none'
			});
		}
	};
	const exchangeTurntableSpin = async () => {
		if (!ensureLoggedIn()) {
			return;
		}
		if (!canExchangeTurntable.value) {
			uni.showToast({
				title: exchangeDisabledReason.value,
				icon: 'none'
			});
			return;
		}
		try {
			const result = await exchangePlusCoinTurntable(1);
			turntableChance.value = result.turntableChance;
			await loadWelfareData();
			uni.showToast({
				title: '兑换成功',
				icon: 'success'
			});
		} catch (e) {
			uni.showToast({
				title: e.message || '兑换失败',
				icon: 'none'
			});
		}
	};
	onPullDownRefresh(async () => {
		await loadWelfareData();
		uni.stopPullDownRefresh();
	});
	onReachBottom(() => {

	});
</script>

<style lang="scss">
	page {
		background-color: #000;
	}
</style>

<style lang="scss" scoped>
	.welfare-header {
		position: relative;
		width: 100%;
		height: 460rpx;
		overflow: hidden;

		&__bg {
			width: 100%;
			height: 100%;
			display: block;
		}
	}

	.lablbox {
		position: absolute;
		left: 30rpx;
		right: 30rpx;
		bottom: 24rpx;
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		z-index: 2;

		.itebox {
			display: flex;
			flex-direction: column;
			align-items: center;
			flex: 1;
			min-width: 0;

			image {
				width: 82rpx;
				height: 82rpx;
				border-radius: 50%;
				margin-bottom: 10rpx;
				transition: all 0.3s ease;
			}

			text {
				font-weight: 500;
				font-size: 24rpx;
				color: #FFFFFF;
				text-align: center;
				line-height: 1.2;
			}
		}

		.iteboxAct text {
			color: #FEEEDA;
		}
	}

	.choujiang,
	.choujiangd {
		margin: 10rpx 20rpx 0 10rpx;
		position: relative;
		min-height: 880rpx;
	}

	.panel-bg {
		width: 100%;
		height: 900rpx;
		display: block;
	}

	.panel-body {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		box-sizing: border-box;
		overflow: hidden;
	}

	.panel-body--scroll {
		overflow-y: auto;
		-webkit-overflow-scrolling: touch;
	}

	.panel-body--house {
		display: flex;
		flex-direction: column;
		overflow: hidden;

		.tabHead {
			flex-shrink: 0;
		}

		.house-list {
			flex: 1;
			min-height: 0;
			max-height: none;
			overflow-y: auto;
			-webkit-overflow-scrolling: touch;
		}

		.footer {
			position: relative;
			flex-shrink: 0;
			bottom: auto;
			left: auto;
			right: auto;
			margin: 20rpx 50rpx 60rpx 60rpx;
		}
	}

	.choujiang {
		.tabHead {
			margin: 0 50rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding-top: 130rpx;

			.tabbox {
				position: relative;
				width: 189rpx;
				height: 75rpx;
				font-weight: 500;
				font-size: 26rpx;
				color: #FFFBF5;
				display: flex;
				align-items: center;
				justify-content: center;

				.tabbox-bg {
					position: absolute;
					top: 0;
					left: 0;
					width: 100%;
					height: 100%;
				}

				text {
					position: relative;
					z-index: 1;
				}
			}

			.tabboxAct {
				color: #685845;
				font-weight: bold;
			}
		}



		.itembox {
			position: relative;
			margin: 0 30rpx 20rpx 50rpx;
			padding: 30rpx;
			overflow: hidden;

			&::before {
				content: '';
				position: absolute;
				top: 0;
				left: 0;
				right: 0;
				bottom: 0;
				background-image: url('/static/image/dianbg.png');
				background-size: 100% 100%;
				background-repeat: no-repeat;
				z-index: 0;
			}

			.itembox_title,
			.itembox_tit,
			.itemboxImage-scroll {
				position: relative;
				z-index: 1;
			}

			.itembox_title {
				font-weight: 400;
				font-size: 32rpx;
				color: #FFF6EB;
			}

			.itembox_tit {

				font-weight: 500;
				font-size: 22rpx;
				color: #FFF6EB;
				margin-top: 5rpx;

				text {
					margin-left: 20rpx;
				}
			}

			.itemboxImage-scroll {
				width: 100%;
				white-space: nowrap;
			}

			.itemboxImage-track {
				display: inline-flex;
				align-items: flex-start;
				gap: 16rpx;
			}

			.itemboxImage_ite {
				position: relative;
				width: calc((100vw - 140rpx - 48rpx) / 4);
				flex: 0 0 calc((100vw - 140rpx - 48rpx) / 4);
				height: 110rpx;
				border-radius: 8rpx;
				overflow: hidden;

				image {
					width: 100%;
					height: 100%;
					border-radius: 8rpx;
				}
			}

			.itemboxImage_count {
				position: absolute;
				right: 0;
				bottom: 0;
				min-width: 40rpx;
				height: 32rpx;
				padding: 0 8rpx;
				background: rgba(0, 0, 0, 0.55);
				border-radius: 8rpx 0 8rpx 0;
				font-size: 18rpx;
				color: #fff6eb;
				line-height: 32rpx;
				text-align: center;
			}
		}

		.house-list {
			padding-bottom: 20rpx;
		}

		.house-empty {
			display: flex;
			justify-content: center;
			padding: 40rpx 0;

			&__icon {
				width: 600rpx;
			}
		}

		.footer {
			display: flex;
			align-items: center;
			justify-content: space-between;
			position: absolute;
			bottom: 60rpx;
			left: 0;
			right: 0;
			margin: 0 50rpx 0 60rpx;

			.footer_btn {
				width: 161rpx;
				height: 67rpx;
				background: radial-gradient(circle at center, #3C3B39,
						/* 外部颜色 */
						#5E5A51
						/* 中心颜色 */
					);
				border-radius: 34rpx;
				font-weight: 500;
				font-size: 26rpx;
				color: #FFF2E2;
				display: flex;
				align-items: center;
				justify-content: center;
			}

			.footer_add {
				position: relative;
				width: 202rpx;
				display: flex;
				align-items: center;
				justify-content: center;

				image {
					width: 100%;
					display: block;
				}

				text {
					position: absolute;
					top: 0;
					left: 0;
					width: 100%;
					height: 100%;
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

	.choujiang .panel-body--house .footer {
		position: relative;
		flex-shrink: 0;
		bottom: auto;
		left: auto;
		right: auto;
		margin: 20rpx 50rpx 60rpx 60rpx;
	}

	// 转盘样式
	.turntable-wheel-wrap {
		display: flex;
		justify-content: center;

		::v-deep .almost-lottery__action {
			top: 44%;
			left: 50%;
			margin-top: 0;
			margin-left: 0;
			transform: translate(-50%, -50%);
		}

		::v-deep .almost-lottery__action-bg {
			display: block;
		}
	}

	.cynum {
		margin-top: 50rpx;
		text-align: center;
		font-weight: 500;
		font-size: 26rpx;
		color: #FFF2E2;

	}

	.footbtn {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 60rpx 60rpx 0 70rpx;

		.footer_btn {
			width: 161rpx;
			height: 67rpx;
			background: radial-gradient(circle at center, #3C3B39,
					/* 外部颜色 */
					#5E5A51
					/* 中心颜色 */
				);
			border-radius: 34rpx;
			font-weight: 500;
			font-size: 26rpx;
			color: #FFF2E2;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		.footer_add {
			position: relative;
			width: 202rpx;
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 100%;
				display: block;
			}

			text {
				position: absolute;
				top: 0;
				left: 0;
				width: 100%;
				height: 100%;
				display: flex;
				align-items: center;
				justify-content: center;
				font-weight: 500;
				font-size: 30rpx;
				color: #312203;
			}
		}
	}

	.buchong {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		margin-top: 60rpx;

		.buchong_title {
			font-weight: 400;
			font-size: 28rpx;
			color: #FFF2E2;
		}

		.buchong_line {
			width: 90rpx;
			height: 2rpx;
			background: linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 46%, #4A4A4A 100%);
			border-radius: 1rpx;
			margin-top: 8rpx;

		}
	}

	.rwtit {
		font-weight: 500;
		font-size: 24rpx;
		color: #FFF2E2;
		text-align: center;
		margin-top: 20rpx;
	}

	// 任务模块
	.renwuboxAct,
	.renwubox {
		position: relative;
		margin: 0 30rpx 20rpx 50rpx;
		height: 227rpx;
		padding: 8rpx 15rpx 0rpx 26rpx;
		box-sizing: border-box;
		overflow: hidden;

		&::before {
			content: '';
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			background-repeat: no-repeat;
			background-size: 100% 100%;
			z-index: 0;
		}

		.renwubox_state,
		.renwuboxInfo {
			position: relative;
			z-index: 1;
		}
	}

	.renwuboxAct::before {
		background-image: url('/static/image/rwhbg.png');
	}

	.renwubox::before {
		background-image: url('/static/image/rwbg.png');
	}

	.renwubox_state {
		font-weight: 700;
		font-size: 24rpx;
		font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
		color: #92826B;
		letter-spacing: 4rpx;
	}

	.renwubox--locked {
		opacity: 0.72;
	}

	.renwuboxInfo_img {
		width: 120rpx;
		height: 120rpx;
		border-radius: 8rpx;
		overflow: hidden;
		background: #FEF0D8;
		flex-shrink: 0;

		image {
			width: 100%;
			height: 100%;
		}
	}

	.renwuboxInfo_img--locked {
		background: #d8cbb8;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.renwuboxInfo_lock {
		width: 100%;
		height: 100%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.renwuboxInfo_lockIcon {
		font-size: 48rpx;
		opacity: 0.65;
	}

	.renwuboxInfo_cotbtn--locked {
		color: #6f675c;
	}

	.renwuboxInfo {
		display: flex;
		margin-top: 25rpx;

		.renwuboxInfo_cot {
			flex: 1;
			margin-left: 20rpx;


			.renwuboxInfo_cotTitle {
				flex: 1;
				font-weight: 500;
				font-size: 24rpx;
				color: #FFF6EB;
				display: -webkit-box;
				-webkit-line-clamp: 2;
				-webkit-box-orient: vertical;
				overflow: hidden;
			}

			.renwuboxInfo_cotbtn {
				width: 140rpx;
				height: 50rpx;
				background: linear-gradient(-56deg, #1E1F1F 0%, #343330 100%);
				border-radius: 29rpx;
				font-weight: 500;
				font-size: 22rpx;
				color: #968D81;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-left: 10rpx;
			}

			.renwuboxInfo_cotnum {
				width: 199rpx;
				height: 40rpx;
				background: linear-gradient(96deg, #FEF2DC 0%, #FEE4BF 100%);
				border-radius: 20rpx;
				font-weight: 500;
				font-size: 22rpx;
				color: #1E1F1F;
				display: inline-flex;
				align-items: center;
				justify-content: center;
				// padding: 0 30rpx;
				margin: 0 0 15rpx;

			}

			.renwuboxInfo_cotLine {
				width: 100%;
				height: 18rpx;
				background: linear-gradient(0deg, #190B03 0%, #55351F 100%);
				border-radius: 9rpx;
				display: flex;
				align-items: center;
				padding: 0 5rpx;

				.renwuboxInfo_cotLineAct {
					height: 12rpx;
					background: linear-gradient(90deg, #FEF2DC 0%, #FEE4BF 100%);
					border-radius: 6rpx;
				}
			}
		}
	}

	.promo-box {
		padding: 130rpx 50rpx 80rpx;
	}

	.promo-title {
		font-size: 36rpx;
		color: #fff6eb;
		text-align: center;
	}

	.promo-desc {
		font-size: 24rpx;
		color: #fff2e2;
		text-align: center;
		margin: 20rpx 0 40rpx;
		line-height: 1.7;
	}

	.promo-card {
		background: rgba(0, 0, 0, 0.25);
		border-radius: 20rpx;
		padding: 30rpx;
		color: #fff6eb;
		line-height: 1.8;
	}

	// 兑换
	.duihuan {
		padding: 120rpx 60rpx 40rpx;

		.duihuanIcon {
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 115rpx;
				display: block;
			}
			.duihuan_title {
				font-weight: 400;
				font-size: 40rpx;
				color: #FFE8C7;
				margin: 0 20rpx;
			}
		}

		

		.duihuan_item {
			display: flex;
			align-items: center;
			justify-content: center;
			margin-top: 60rpx;

			.duihuan_itemTitle {
				font-weight: 500;
				font-size: 26rpx;
				color: #FFE8C7;
			}

			.duihuan_itemInput {
				height: 66rpx;
				background: #000000;
				border-radius: 4rpx;
				display: flex;
				align-items: center;
				margin-left: 15rpx;
				padding: 0 20rpx;
			}
		}
	}

	::v-deep .input-placeholder {

		font-weight: 500;
		font-size: 24rpx;
		color: #6F675C !important;
	}

	.shangbox {
		position: fixed;
		right: 60rpx;
		bottom: 30%;
		text-align: center;

		image {
			width: 74rpx;
			height: 74rpx;
		}

		.shangbox_tit {
			font-weight: 500;
			font-size: 26rpx;
			color: #FFE7C1;
		}
	}

	.infobtn {
		width: 283rpx;
		position: relative;
		margin: 60rpx auto 0;

		image {
			width: 100%;
			display: block;
		}

		text {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			z-index: 9;
			display: flex;
			align-items: center;
			justify-content: center;
			font-weight: 500;
			font-size: 30rpx;
			color: #312203;
		}
	}

	.infobtn--disabled {
		opacity: 0.55;
	}

	.infobtn--task-start {
		margin-top: 10rpx;
	}
</style>

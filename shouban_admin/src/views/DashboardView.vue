<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  getDashboardOverview,
  getDashboardTrend,
  getMallOrderStatusDistribution,
  getDashboardTabs,
} from '@/api/modules/stats'
import LineChart from '@/components/charts/LineChart.vue'
import PieChart from '@/components/charts/PieChart.vue'

const router = useRouter()
const loading = ref(false)
const timeRange = ref('7days')
const dateRange = ref([])
const expanded = ref(false)
const activeTab = ref('pending')

const overview = ref({
  dailyIncome: 0,
  monthlyIncome: 0,
  dailyOrder: 0,
  completedOrder: 0,
  onlineUser: 0,
  dailyNewUser: 0,
  totalUser: 0,
  pendingTotal: 0,
  mallOrderTotal: 0,
  prizeDrawTotal: 0,
})

const trend = ref({
  dates: [],
  orderCounts: [],
  orderAmounts: [],
  newUsers: [],
  income: [],
})

const statusDistribution = ref([])
const pending = ref({ total: 0, list: [] })
const dashboardTabs = ref({
  user: { total: 0, list: [] },
  order: { total: 0, list: [] },
  task: { total: 0, list: [] },
  store: { total: 0, list: [] },
  coupon: { total: 0, list: [] },
  exchange: { total: 0, list: [] },
  pending: { total: 0, list: [] },
})

const timeOptions = [
  { label: '今日', value: 'today' },
  { label: '近7天', value: '7days' },
  { label: '近30天', value: '30days' },
  { label: '本月', value: 'month' },
  { label: '自定义', value: 'custom' },
]

const tabList = [
  { label: '用户分析', name: 'user' },
  { label: '订单分析', name: 'order' },
  { label: '任务分析', name: 'task' },
  { label: '门店统计', name: 'store' },
  { label: '优惠券', name: 'coupon' },
  { label: '兑换统计', name: 'exchange' },
  { label: '待审核', name: 'pending' },
]

const mainCards = computed(() => [
  {
    key: 'dailyIncome',
    label: '当日收入',
    unit: '元',
    sub: `当月 ${Number(overview.value.monthlyIncome).toFixed(2)} 元`,
    color: '#f56c6c',
  },
  {
    key: 'dailyOrder',
    label: '当日订单',
    unit: '单',
    sub: `已完成 ${overview.value.completedOrder} 单`,
    color: '#303133',
  },
  {
    key: 'dailyNewUser',
    label: '当日新增',
    unit: '人',
    sub: `总用户 ${overview.value.totalUser} 人`,
    color: '#303133',
  },
  {
    key: 'pendingTotal',
    label: '待办事项',
    unit: '项',
    sub: '',
    color: '#f56c6c',
  },
])

const extraCards = computed(() => [
  { key: 'dailyNewUser', label: '当日新增', value: overview.value.dailyNewUser, unit: '人' },
  { key: 'onlineUser', label: '当日活跃用户', value: overview.value.onlineUser, unit: '人' },
  { key: 'completedOrder', label: '当日完成', value: overview.value.completedOrder, unit: '单' },
  { key: 'mallOrderTotal', label: '商城订单', value: overview.value.mallOrderTotal, unit: '单' },
])

const orderTrendOption = computed(() => ({
  title: {
    text: '订单与收入趋势',
    left: 'left',
    textStyle: { fontSize: 16, fontWeight: 'bold' },
  },
  tooltip: { trigger: 'axis' },
  legend: { data: ['订单数', '订单金额'], bottom: 0 },
  grid: { left: '3%', right: '4%', bottom: '10%', top: '15%', containLabel: true },
  xAxis: { type: 'category', boundaryGap: false, data: trend.value.dates },
  yAxis: [
    { type: 'value', name: '订单数', position: 'left' },
    { type: 'value', name: '金额(元)', position: 'right' },
  ],
  series: [
    {
      name: '订单数',
      type: 'line',
      yAxisIndex: 0,
      smooth: true,
      areaStyle: { opacity: 0.2 },
      itemStyle: { color: '#f56c6c' },
      data: trend.value.orderCounts,
    },
    {
      name: '订单金额',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      itemStyle: { color: '#e6a23c' },
      data: trend.value.orderAmounts,
    },
  ],
}))

const userTrendOption = computed(() => ({
  title: {
    text: '用户增长',
    left: 'left',
    textStyle: { fontSize: 16, fontWeight: 'bold' },
  },
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
  xAxis: { type: 'category', boundaryGap: false, data: trend.value.dates },
  yAxis: { type: 'value', name: '新增用户' },
  series: [
    {
      name: '新增用户',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.2 },
      itemStyle: { color: '#409eff' },
      data: trend.value.newUsers,
    },
  ],
}))

const incomeTrendOption = computed(() => ({
  title: {
    text: '平台收入',
    left: 'left',
    textStyle: { fontSize: 16, fontWeight: 'bold' },
  },
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
  xAxis: { type: 'category', boundaryGap: false, data: trend.value.dates },
  yAxis: { type: 'value', name: '收入(元)' },
  series: [
    {
      name: '平台收入',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.2 },
      itemStyle: { color: '#67c23a' },
      data: trend.value.income,
    },
  ],
}))

const statusPieOption = computed(() => {
  const data = statusDistribution.value.length
    ? statusDistribution.value
    : [{ name: '暂无数据', value: 0 }]
  return {
    title: {
      text: '订单状态分布',
      left: 'left',
      textStyle: { fontSize: 16, fontWeight: 'bold' },
    },
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data,
      },
    ],
  }
})

function findStat(list, name) {
  return Number(list.find((item) => item.name === name)?.value || 0)
}

function enrichOverview(base, tabs) {
  const userList = tabs.user?.list || []
  const orderList = tabs.order?.list || []
  return {
    ...base,
    dailyNewUser: findStat(userList, '当日新增'),
    totalUser: findStat(userList, '总用户数'),
    pendingTotal: tabs.pending?.total || 0,
    completedOrder: findStat(orderList, '已完成商城单'),
    dailyOrder: findStat(orderList, '当日商城单') + findStat(orderList, '当日抽奖单'),
    mallOrderTotal: findStat(orderList, '商城订单'),
    prizeDrawTotal: findStat(orderList, '抽奖订单'),
  }
}

function getTabData(name) {
  return dashboardTabs.value[name] || { total: 0, list: [] }
}

async function loadDashboard() {
  loading.value = true
  try {
    const days = timeRange.value === '30days' ? 30 : 7
    const [overviewData, trendData, statusData, tabsData] = await Promise.all([
      getDashboardOverview(),
      getDashboardTrend(days),
      getMallOrderStatusDistribution(),
      getDashboardTabs(),
    ])
    dashboardTabs.value = tabsData
    pending.value = tabsData.pending || { total: 0, list: [] }
    overview.value = enrichOverview(overviewData, tabsData)
    trend.value = trendData
    statusDistribution.value = statusData
  } finally {
    loading.value = false
  }
}

function handleTimeChange(val) {
  timeRange.value = val
  if (val !== 'custom') {
    dateRange.value = []
  }
  loadDashboard()
}

function handleDateChange() {
  if (dateRange.value?.length === 2) {
    timeRange.value = 'custom'
  }
  loadDashboard()
}

function exportReport() {
  ElMessage.info('报告导出功能开发中')
}

function goTo(path) {
  if (path) router.push(path)
}

onMounted(loadDashboard)
</script>

<template>
  <div class="dashboard-page">
    <el-card shadow="never" class="page-card dashboard-header">
      <div class="dashboard-header__top">
        <div>
          <div class="dashboard-header__title">经营数据总览</div>
          <div class="dashboard-header__subtitle">实时掌握商城与抽奖业务运营数据</div>
        </div>
        <el-button type="primary" :loading="loading" @click="loadDashboard">实时数据</el-button>
      </div>
      <div class="dashboard-header__filters">
        <el-radio-group v-model="timeRange" size="small" @change="handleTimeChange">
          <el-radio-button v-for="item in timeOptions" :key="item.value" :label="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          @change="handleDateChange"
        />
        <el-button size="small" :loading="loading" @click="loadDashboard">刷新数据</el-button>
        <el-button size="small" @click="exportReport">导出报告</el-button>
      </div>
    </el-card>

    <el-row :gutter="16" class="stats-row">
      <el-col v-for="item in mainCards" :key="item.key" :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card" @click="goTo(item.path)">
          <div class="stat-card__value" :style="{ color: item.color }">{{ overview[item.key] || 0 }}</div>
          <div class="stat-card__label">
            {{ item.label }}
            <span class="stat-card__unit">{{ item.unit }}</span>
          </div>
          <div v-if="item.sub" class="stat-card__sub">{{ item.sub }}</div>
        </el-card>
      </el-col>
    </el-row>

    <div class="extra-cards">
      <el-button text class="extra-cards__toggle" @click="expanded = !expanded">
        {{ expanded ? '收起' : '展开全部' }} {{ extraCards.length }} 项
      </el-button>
      <el-collapse-transition>
        <el-row v-show="expanded" :gutter="16" class="stats-row">
          <el-col v-for="item in extraCards" :key="item.key" :xs="24" :sm="12" :md="6">
            <el-card shadow="hover" class="stat-card stat-card--small">
              <div class="stat-card__value">{{ item.value }}</div>
              <div class="stat-card__label">
                {{ item.label }}
                <span class="stat-card__unit">{{ item.unit }}</span>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-collapse-transition>
    </div>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="chart-card" v-loading="loading">
          <LineChart :option="orderTrendOption" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="chart-card" v-loading="loading">
          <LineChart :option="userTrendOption" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="chart-card" v-loading="loading">
          <LineChart :option="incomeTrendOption" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="6">
        <el-card shadow="never" class="chart-card" v-loading="loading">
          <PieChart :option="statusPieOption" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="6">
        <el-card shadow="never" class="chart-card pending-card" v-loading="loading">
          <template #header>
            <div class="pending-card__header">
              <span>待办事项</span>
              <el-tag type="danger">{{ pending.total }}</el-tag>
            </div>
          </template>
          <div class="pending-list">
            <div v-for="item in pending.list" :key="item.name" class="pending-item">
              <span class="pending-item__name">{{ item.name }}</span>
              <span class="pending-item__value" :class="{ 'is-zero': item.value === 0 }">{{ item.value }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="page-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane v-for="tab in tabList" :key="tab.name" :label="tab.label" :name="tab.name">
          <div class="tab-content">
            <template v-if="getTabData(tab.name).list.length">
              <el-row :gutter="16">
                <el-col
                  v-for="item in getTabData(tab.name).list"
                  :key="item.name"
                  :xs="24"
                  :sm="12"
                  :md="8"
                  :lg="4"
                >
                  <el-card shadow="hover" class="pending-summary-card">
                    <div
                      class="pending-summary-card__value"
                      :class="{ 'pending-summary-card__value--danger': tab.name === 'pending' }"
                    >
                      {{ item.value }}
                    </div>
                    <div class="pending-summary-card__name">{{ item.name }}</div>
                  </el-card>
                </el-col>
              </el-row>
            </template>
            <el-empty v-else description="暂无统计数据" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dashboard-header__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.dashboard-header__title {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.dashboard-header__subtitle {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

.dashboard-header__filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.stats-row {
  margin-top: 0;
}

.stat-card {
  cursor: pointer;
  margin-bottom: 16px;
}

.stat-card__value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-card__label {
  margin-top: 8px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.stat-card__unit {
  font-size: 12px;
  margin-left: 2px;
}

.stat-card__sub {
  margin-top: 8px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

.stat-card--small .stat-card__value {
  font-size: 24px;
}

.extra-cards__toggle {
  margin-bottom: 8px;
  color: var(--el-color-primary);
}

.chart-row {
  margin-top: 0;
}

.chart-card {
  height: 360px;
  margin-bottom: 16px;
}

.chart-card :deep(.el-card__body) {
  height: 100%;
  padding: 16px;
  box-sizing: border-box;
}

.pending-card {
  display: flex;
  flex-direction: column;
}

.pending-card :deep(.el-card__body) {
  flex: 1;
  overflow: auto;
}

.pending-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
}

.pending-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pending-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--el-fill-color-light);
  border-radius: 6px;
}

.pending-item__name {
  font-size: 13px;
  color: var(--el-text-color-regular);
}

.pending-item__value {
  font-size: 16px;
  font-weight: 700;
  color: var(--el-color-danger);
}

.pending-item__value.is-zero {
  color: var(--el-text-color-secondary);
}

.pending-summary-card {
  text-align: center;
  margin-bottom: 16px;
}

.pending-summary-card__value {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-color-primary);
}

.pending-summary-card__value--danger {
  color: var(--el-color-danger);
}

.pending-summary-card__name {
  margin-top: 8px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.tab-content {
  padding: 16px 0;
}
</style>

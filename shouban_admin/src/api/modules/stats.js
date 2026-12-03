import { get, post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getMallOrderPageApi } from './mall-order'
import { getPrizeDrawOrderPageApi } from './prize-draw'
import { getAppUserPage } from './app-user'
import { getFeedbackPageApi } from './feedback'
import { getCabinetBagPageApi } from './cabinet-bag'
import { withdrawRecordApi } from './withdraw-record'

const EMPTY_TAB = { total: 0, list: [] }

const DEFAULT_DASHBOARD_TABS = {
  user: { ...EMPTY_TAB },
  order: { ...EMPTY_TAB },
  task: { ...EMPTY_TAB },
  store: { ...EMPTY_TAB },
  coupon: { ...EMPTY_TAB },
  exchange: { ...EMPTY_TAB },
  pending: { ...EMPTY_TAB },
}

function getRecentDates(days = 7) {
  const dates = []
  for (let i = days - 1; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    dates.push(d.toISOString().split('T')[0])
  }
  return dates
}

function generateTrendData(days = 7) {
  const dates = getRecentDates(days)
  return {
    dates,
    orderCounts: dates.map(() => Math.floor(Math.random() * 120)),
    orderAmounts: dates.map(() => Number((Math.random() * 6000).toFixed(2))),
    newUsers: dates.map(() => Math.floor(Math.random() * 60)),
    income: dates.map(() => Number((Math.random() * 8000).toFixed(2))),
  }
}

async function safePage(request) {
  try {
    const data = await request()
    return data?.total || 0
  } catch {
    return 0
  }
}

/** 核心经营指标（真实数据部分依赖现有分页接口，时间维度数据需要后端补充） */
export async function getDashboardOverview() {
  const [
    mallOrder,
    prizeDraw,
    users,
    feedback,
  ] = await Promise.all([
    safePage(() => getMallOrderPageApi({ page: 1, limit: 1 })),
    safePage(() => getPrizeDrawOrderPageApi({ page: 1, limit: 1 })),
    safePage(() => getAppUserPage({ page: 1, limit: 1 })),
    safePage(() => getFeedbackPageApi({ page: 1, limit: 1, status: 0 })),
  ])

  return {
    dailyIncome: 0,
    monthlyIncome: 0,
    dailyOrder: 0,
    completedOrder: 0,
    onlineUser: 0,
    dailyNewUser: 0,
    totalUser: users,
    pendingTotal: feedback,
    mallOrderTotal: mallOrder,
    prizeDrawTotal: prizeDraw,
  }
}

/** 时间维度趋势数据（当前为 mock，真实数据需后端提供按日期聚合接口） */
export async function getDashboardTrend(days = 7) {
  return generateTrendData(days)
}

/** 商城订单状态分布 */
export async function getMallOrderStatusDistribution() {
  const statuses = [
    { code: 0, name: '待支付' },
    { code: 1, name: '待发货' },
    { code: 2, name: '已发货' },
    { code: 3, name: '已完成' },
    { code: 4, name: '已取消' },
  ]

  const results = await Promise.all(
    statuses.map((item) =>
      safePage(() => getMallOrderPageApi({ page: 1, limit: 1, status: item.code }))
        .then((value) => ({ name: item.name, value }))
    )
  )

  return results.filter((item) => item.value > 0)
}

/** 数据统计各 Tab 指标 */
export async function getDashboardTabs() {
  try {
    const data = await post('admin/workbench/dashboard-tabs', {}).then(resolveBusinessResponse)
    return {
      ...DEFAULT_DASHBOARD_TABS,
      ...data,
    }
  } catch {
    return { ...DEFAULT_DASHBOARD_TABS }
  }
}

/** 待办事项统计 */
export async function getDashboardPending() {
  const tabs = await getDashboardTabs()
  return tabs.pending || { total: 0, list: [] }
}

function pickPageTotal(data) {
  const page = data?.page || data || {}
  return Number(page.totalCount || page.total || 0)
}

async function safeCount(request, pickTotal) {
  try {
    const data = await request()
    return pickTotal(data)
  } catch {
    return 0
  }
}

/** 旧版兼容统计（保留，不影响其他页面） */
export async function getDashboardStats() {
  const [
    adminTotal,
    roleTotal,
    menuTotal,
    dictTotal,
    logTotal,
    appUserTotal,
    mallOrderTotal,
    prizeDrawTotal,
    feedbackPendingTotal,
  ] = await Promise.all([
    safeCount(
      () => get('/sys/user/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/role/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/menu/list').then((result) => {
        if (Array.isArray(result)) return result
        if (Array.isArray(result?.data)) return result.data
        return resolveBusinessResponse(result)
      }),
      (data) => (Array.isArray(data) ? data.length : 0),
    ),
    safeCount(
      () => get('sys/dict/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/log/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => post('admin/base/user/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      (data) => Number(data?.total ?? data?.totalCount ?? 0),
    ),
    safeCount(
      () => post('admin/mall/order/page', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => post('admin/prize/draw/page', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => post('admin/feedback/page', { page: 1, limit: 1, status: 0 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
  ])

  return {
    adminTotal,
    roleTotal,
    menuTotal,
    dictTotal,
    logTotal,
    appUserTotal,
    mallOrderTotal,
    prizeDrawTotal,
    feedbackPendingTotal,
  }
}

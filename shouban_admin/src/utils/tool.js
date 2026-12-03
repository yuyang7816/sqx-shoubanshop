export function getUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const random = (Math.random() * 16) | 0
    const value = c === 'x' ? random : (random & 0x3) | 0x8
    return value.toString(16)
  })
}

import { DEFAULT_API_BASE_URL, SERVER_HOST, SERVER_PORT } from '@/config/api'

export function getApiBaseUrl() {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || DEFAULT_API_BASE_URL
  return baseUrl.endsWith('/') ? baseUrl : `${baseUrl}/`
}

export function getApiOrigin() {
  try {
    return new URL(getApiBaseUrl()).origin
  } catch {
    return `http://${SERVER_HOST}:${SERVER_PORT}`
  }
}

export function resolveMediaUrl(url = '') {
  const text = String(url || '').trim()
  if (!text || text === 'null' || text === 'undefined') {
    return ''
  }
  if (/^(https?:\/\/|data:|blob:)/i.test(text)) {
    return text
  }
  const base = getApiBaseUrl().replace(/\/$/, '')
  if (text.startsWith('/')) {
    return `${base}${text}`
  }
  return `${base}/${text.replace(/^\/+/, '')}`
}

export function resolveUserAvatarUrl(avatar = '') {
  return resolveMediaUrl(avatar)
}

/** 将后端时间（含 ISO 的 T）格式化为 YYYY-MM-DD HH:mm:ss */
export function formatDateTime(value, fallback = '-') {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  const text = String(value).trim()
  if (!text || text === 'null' || text === 'undefined') {
    return fallback
  }

  const normalized = text
    .replace('T', ' ')
    .replace(/\.\d{1,9}(Z|[+-]\d{2}:?\d{2})?$/, '')
    .replace(/Z$/, '')
    .trim()

  if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(normalized)) {
    return normalized
  }
  if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/.test(normalized)) {
    return `${normalized}:00`
  }

  const date = new Date(text.includes('T') || text.includes(' ') ? text : Number(text))
  if (Number.isNaN(date.getTime())) {
    return text.includes('T') ? normalized : text
  }

  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

/** el-table-column formatter */
export function formatDateTimeCell(_row, _column, cellValue) {
  return formatDateTime(cellValue)
}

export function isDateTimeField(key = '') {
  return /(?:Time|Date)$/i.test(String(key))
}

export function getCaptchaUrl(uuid) {
  return `${getApiBaseUrl()}captcha.jpg?uuid=${uuid}`
}

export function isAuth(key) {
  const permissions = JSON.parse(window.sessionStorage.getItem('permissions') || '[]')
  if (permissions.indexOf(key) !== -1) return true
  // 鍏煎鏃ц彍鍗曟潈闄愭爣璇?
  const legacyMap = {
    'sys:config:list': 'allocationList:list',
    'sys:config:update': 'allocationList:update',
    'sys:config:save': 'allocationList:update',
    'sys:config:delete': 'allocationList:update',
    'sys:user:list': 'sys:user:list',
  }
  const legacy = legacyMap[key]
  return legacy ? permissions.indexOf(legacy) !== -1 : false
}

export function setPermissions(permissions = []) {
  window.sessionStorage.setItem('permissions', JSON.stringify(permissions))
}

export function clearPermissions() {
  window.sessionStorage.removeItem('permissions')
}

const UNAUTH_REDIRECT_TS_KEY = 'admin-unauthorized-redirect-ts'

export function getLastUnauthorizedRedirectTs() {
  if (typeof window === 'undefined') return 0
  return Number(window.sessionStorage.getItem(UNAUTH_REDIRECT_TS_KEY) || '0')
}

export function recordUnauthorizedRedirect() {
  if (typeof window === 'undefined') return
  window.sessionStorage.setItem(UNAUTH_REDIRECT_TS_KEY, String(Date.now()))
}

export function clearUnauthorizedRedirect() {
  if (typeof window === 'undefined') return
  window.sessionStorage.removeItem(UNAUTH_REDIRECT_TS_KEY)
}

export function clearAuthCache() {
  window.sessionStorage.removeItem('admin-auth')
  clearPermissions()
  clearUnauthorizedRedirect()
}

const routePathMap = {
  home: '/dashboard',
  dashboard: '/dashboard',
  user: '/system/admins',
  role: '/system/roles',
  menu: '/system/menus',
  dict: '/system/dicts',
  log: '/system/logs',
  permission: '/system/permissions',
  perms: '/system/permissions',
  'sys/user': '/system/admins',
  'sys/role': '/system/roles',
  'sys/menu': '/system/menus',
  'sys/dict': '/system/dicts',
  'sys/config': '/system/configs',
  'sys/log': '/system/logs',
  userList: '/users',
  bannerList: '/business/banners',
  mallGoods: '/business/mall-goods',
  mallOrder: '/business/mall-order',
  mallRefund: '/business/mall-refund',
  'mall/refund': '/business/mall-refund',
  mallBrand: '/business/mall-brand',
  mallDimension: '/business/mall-dimension',
  customerChat: '/business/customer-chat',
  'mall/goods': '/business/mall-goods',
  mallCategory: '/business/mall-category',
  'mall/category': '/business/mall-category',
  'mall/order': '/business/mall-order',
  prizePlus: '/business/prize-plus-pack',
  prizeFan: '/business/prize-fan-pack',
  prizeDraw: '/business/prize-draw-order',
  cabinetBag: '/cabinet-bag',
  'cabinet/bag': '/cabinet-bag',
  'prize/plus': '/business/prize-plus-pack',
  'prize/fan': '/business/prize-fan-pack',
  'prize/draw': '/business/prize-draw-order',
  welfareHouse: '/business/welfare-house',
  welfareTask: '/business/welfare-task',
  welfareTurntable: '/business/welfare-turntable',
  welfareCdk: '/business/welfare-cdk',
  couponTemplate: '/business/coupon-template',
  cabinetDelivery: '/business/cabinet-delivery',
  'welfare/house': '/business/welfare-house',
  'welfare/task': '/business/welfare-task',
  'welfare/turntable': '/business/welfare-turntable',
  'welfare/cdk': '/business/welfare-cdk',
  'coupon/template': '/business/coupon-template',
  'mall/delivery': '/business/cabinet-delivery',
  helpArticle: '/content/help',
  feedback: '/content/feedback',
  cancelAccount: '/cancel-account',
  'cancelAccount/list': '/cancel-account',
  'help/article': '/content/help',
  feedbackList: '/content/feedback',
  message: '/business/messages',
  messageList: '/business/messages',
  userWallet: '/users',
  walletTransaction: '/users',
  referralCommission: '/users',
  withdrawRecord: '/finance/withdraw-records',
  withdrawalAccount: '/finance/withdrawal-accounts',
  settingsBusiness: '/settings/mall-freight',
  'settings/business': '/settings/mall-freight',
  settingsMallFreight: '/settings/mall-freight',
  settingsLogistics: '/settings/logistics',
  settingsInvite: '/settings/invite',
  settingsCustomerService: '/settings/customer-service',
  settingsWechatOauth: '/system/configs',
  settingsWechatH5: '/system/configs',
  settingsFeatureSwitches: '/system/configs',
  settingsFileStorage: '/system/configs',
  systemFileStorage: '/system/configs',
  systemSmsSettings: '/system/configs',
  systemFeatureSwitches: '/system/configs',
  systemWechatOauth: '/system/configs',
  contentHelp: '/content/help',
  contentFeedback: '/content/feedback',
  contentCancelAccount: '/cancel-account',
  contentProtocolUser: '/content/protocol/user',
  contentProtocolPrivacy: '/content/protocol/privacy',
  contentProtocolDelivery: '/content/protocol/delivery',
  contentProtocolPlusDraw: '/content/protocol/plus-draw',
  contentProtocolFanDraw: '/content/protocol/fan-draw',
  contentAbout: '/content/about',
  smsTemplate: '/system/configs',
  systemSmsTemplates: '/system/configs',
  allocationList: '/system/configs',
  common: '/system/configs',
}

export function mapMenuUrlToPath(url) {
  const key = String(url || '').trim()
  return routePathMap[key] || ''
}

export function buildMissingPagePath(menuUrl = '', title = '') {
  const query = new URLSearchParams({
    menuUrl,
    title,
  })
  return `/404?${query.toString()}`
}

function isGarbledMenuName(name = '') {
  const text = String(name).trim()
  return !text || /^[?？]+$/.test(text)
}

export function normalizeMenuTree(menuList = []) {
  return menuList
    .map((item) => ({
      id: item.menuId,
      title: item.name,
      icon: item.icon,
      type: item.type,
      perms: item.perms || '',
      path: item.type === 1 ? mapMenuUrlToPath(item.url) || buildMissingPagePath(item.url, item.name) : '',
      children: normalizeMenuTree(item.list || []),
    }))
    .filter((item) => item.type !== 2 && !isGarbledMenuName(item.title))
}


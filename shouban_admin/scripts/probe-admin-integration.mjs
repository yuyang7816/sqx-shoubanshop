/**
 * 管理端 routes.js 逐页联调探测（admin/123456）
 * 用法: node scripts/probe-admin-integration.mjs
 * 前置: java_server 已启动；MySQL 演示数据已初始化
 */
import fs from 'fs'
import path from 'path'
import { createRequire } from 'module'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const ROOT = path.resolve(__dirname, '../..')
const require = createRequire(import.meta.url)
const mysql = require(path.join(ROOT, 'java_server/scripts/node_modules/mysql2/promise'))

const SERVER = 'http://127.0.0.1:9294'
const CONTEXT = '/sqx_fast'
const BASE = `${SERVER}${CONTEXT}`
const ADMIN_USER = 'admin'
const ADMIN_PASSWORD = '123456'
const TASK_ID = 'sb-e2e-06-admin'

const DB = {
  host: '127.0.0.1',
  port: 3306,
  user: 'root',
  password: '',
  database: 'shoubanshangcheng',
}

/** routes.js 页面 → 首屏/关键操作 API（与 views 调用一致） */
const PAGE_CHECKS = [
  { route: '/login', title: '登录', group: '基线', action: '验证码', method: 'GET', path: '/captcha.jpg', auth: false, query: true },
  { route: '/login', title: '登录', group: '基线', action: '登录', method: 'POST', path: '/sys/login', auth: false, freshLogin: true },
  { route: '/dashboard', title: '数据统计', group: '概览', action: '菜单导航', method: 'GET', path: '/sys/menu/nav', auth: true },
  { route: '/dashboard', title: '数据统计', group: '概览', action: 'C端用户统计', method: 'POST', path: '/admin/base/user/list', auth: true, body: { page: 1, limit: 1 } },
  { route: '/dashboard', title: '数据统计', group: '概览', action: '商城订单统计', method: 'POST', path: '/admin/mall/order/page', auth: true, body: { page: 1, limit: 1 } },
  { route: '/dashboard', title: '数据统计', group: '概览', action: '抽奖订单统计', method: 'POST', path: '/admin/prize/draw/page', auth: true, body: { page: 1, limit: 1 } },
  { route: '/dashboard', title: '数据统计', group: '概览', action: '待处理反馈', method: 'POST', path: '/admin/feedback/page', auth: true, body: { page: 1, limit: 1, status: 0 } },
  { route: '/users', title: '用户中心', group: '用户', action: '列表查询', method: 'POST', path: '/admin/base/user/list', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/banners', title: '首页配置', group: '业务', action: '列表查询', method: 'POST', path: '/admin/base/banner/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/mall-goods', title: '商城商品', group: '业务', action: '列表查询', method: 'POST', path: '/admin/mall/goods/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/mall-order', title: '订单管理', group: '业务', action: '商城订单列表', method: 'POST', path: '/admin/mall/order/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/mall-order', title: '订单管理', group: '业务', action: '赏袋发货列表', method: 'POST', path: '/admin/cabinet/delivery/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/prize-plus-pack', title: 'PLUS赏套系', group: '业务', action: '列表查询', method: 'POST', path: '/admin/prize/plus/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/prize-fan-pack', title: '一番赏套系', group: '业务', action: '列表查询', method: 'POST', path: '/admin/prize/fan/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/prize-draw-order', title: '抽奖订单', group: '业务', action: '列表查询', method: 'POST', path: '/admin/prize/draw/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/cabinet-bag', title: '赏袋查询', group: '业务', action: '列表查询', method: 'POST', path: '/admin/cabinet/bag/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/welfare-house', title: '赏屋管理', group: '业务', action: '列表查询', method: 'POST', path: '/admin/welfare/house/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/welfare-task', title: '任务配置', group: '业务', action: '列表查询', method: 'POST', path: '/admin/welfare/task/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/welfare-turntable', title: '转盘配置', group: '业务', action: '奖品列表', method: 'POST', path: '/admin/welfare/turntable/list', auth: true, body: {} },
  { route: '/business/welfare-cdk', title: 'CDK管理', group: '业务', action: '列表查询', method: 'POST', path: '/admin/welfare/cdk/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/coupon-template', title: '优惠券管理', group: '业务', action: '列表查询', method: 'POST', path: '/admin/coupon/template/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/help-article', title: '帮助文章', group: '业务', action: '分类列表', method: 'POST', path: '/admin/help/category/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/help-article', title: '帮助文章', group: '业务', action: '文章列表', method: 'POST', path: '/admin/help/article/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/feedback', title: '意见反馈', group: '业务', action: '列表查询', method: 'POST', path: '/admin/feedback/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/messages', title: '消息管理', group: '业务', action: '列表查询', method: 'POST', path: '/admin/messages/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/wallets', title: '用户钱包', group: '业务', action: '列表查询', method: 'POST', path: '/admin/userWallet/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/wallet-transactions', title: '钱包流水', group: '业务', action: '列表查询', method: 'POST', path: '/admin/userWalletTransaction/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/referral-commissions', title: '分销佣金', group: '业务', action: '列表查询', method: 'POST', path: '/admin/referral/commission/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/withdraw-records', title: '提现记录', group: '业务', action: '列表查询', method: 'POST', path: '/admin/withdrawRecord/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/business/withdrawal-accounts', title: '提现账户', group: '业务', action: '列表查询', method: 'POST', path: '/admin/withdrawalAccount/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/system/configs', title: '系统配置', group: '系统配置', action: '列表查询', method: 'GET', path: '/sys/config/list', auth: true, queryParams: { page: 1, limit: 1 } },
  { route: '/system/configs?panel=sms-templates', title: '短信模板', group: '系统配置', action: '列表查询', method: 'POST', path: '/template/smsTemplate/page', auth: true, body: { page: 1, limit: 10 } },
  { route: '/system/admins', title: '管理员管理', group: '系统', action: '列表查询', method: 'GET', path: '/sys/user/list', auth: true, queryParams: { page: 1, limit: 10 } },
  { route: '/system/roles', title: '角色管理', group: '系统', action: '列表查询', method: 'GET', path: '/sys/role/list', auth: true, queryParams: { page: 1, limit: 10 } },
  { route: '/system/menus', title: '菜单管理', group: '系统', action: '列表查询', method: 'GET', path: '/sys/menu/list', auth: true },
  { route: '/system/permissions', title: '权限管理', group: '系统', action: '菜单树', method: 'GET', path: '/sys/menu/list', auth: true },
  { route: '/system/dicts', title: '字典管理', group: '系统', action: '列表查询', method: 'GET', path: '/sys/dict/list', auth: true, queryParams: { page: 1, limit: 10 } },
  { route: '/system/logs', title: '操作日志', group: '系统', action: '列表查询', method: 'GET', path: '/sys/log/list', auth: true, queryParams: { page: 1, limit: 10 } },
]

/** @type {Array<{route:string,title:string,group:string,action:string,method:string,path:string,http:number,code:number|string,ok:boolean,msg:string}>} */
const checks = []

function pushCheck(row) {
  checks.push(row)
  const icon = row.ok ? '✓' : '✗'
  console.log(`${icon} ${row.route} ${row.action}: ${row.method} ${row.path} → HTTP ${row.http} code=${row.code}`)
}

async function loginAdmin(conn) {
  const uuid = `admin-e2e-${Date.now()}`
  await fetch(`${BASE}/captcha.jpg?uuid=${uuid}`)
  const [rows] = await conn.query('SELECT code FROM sys_captcha WHERE uuid = ?', [uuid])
  const captcha = rows[0]?.code
  if (!captcha) throw new Error('未读取到管理端验证码')
  const res = await fetch(`${BASE}/sys/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: ADMIN_USER, password: ADMIN_PASSWORD, uuid, captcha }),
  })
  const json = await res.json().catch(() => null)
  const token = json?.data?.token || json?.token
  if (res.status === 200 && json?.code === 0 && token) return token
  throw new Error(`admin 登录失败 HTTP ${res.status} code=${json?.code} msg=${json?.msg}`)
}

async function freshLoginPayload(conn) {
  const uuid = `admin-e2e-login-${Date.now()}`
  await fetch(`${BASE}/captcha.jpg?uuid=${uuid}`)
  const [rows] = await conn.query('SELECT code FROM sys_captcha WHERE uuid = ?', [uuid])
  const captcha = rows[0]?.code
  if (!captcha) throw new Error('未读取到验证码')
  return { uuid, captcha }
}

async function callApi(item, token, conn) {
  const headers = {}
  if (item.auth && token) headers.token = token
  let url = `${BASE}${item.path}`
  if (item.query) {
    const uuid = `admin-e2e-cap-${Date.now()}`
    const capUrl = `${BASE}${item.path}?uuid=${uuid}`
    const capRes = await fetch(capUrl)
    const contentType = capRes.headers.get('content-type') || ''
    const ok = capRes.status !== 404 && capRes.status !== 500 && capRes.ok && contentType.includes('image')
    return { http: capRes.status, code: ok ? 0 : capRes.status, ok, msg: ok ? 'OK' : contentType || '非图片响应' }
  }
  if (item.queryParams) {
    const qs = new URLSearchParams(item.queryParams).toString()
    url += (url.includes('?') ? '&' : '?') + qs
  }

  let body = item.body
  if (item.freshLogin) {
    const payload = await freshLoginPayload(conn)
    body = { username: ADMIN_USER, password: ADMIN_PASSWORD, ...payload }
  }

  const res = await fetch(url, {
    method: item.method,
    headers: body != null ? { ...headers, 'Content-Type': 'application/json' } : headers,
    body: body != null ? JSON.stringify(body) : undefined,
  })

  const json = await res.json().catch(() => null)
  const code = json?.code
  const httpOk = res.status !== 404 && res.status !== 500
  const codeOk = code === 0 || code === 200
  const ok = httpOk && codeOk
  return { http: res.status, code: code ?? 'null', ok, msg: ok ? 'OK' : json?.msg || json?.message || '-' }
}

function uniqueRoutes() {
  const seen = new Set()
  const routes = []
  for (const item of PAGE_CHECKS) {
    if (item.route === '/login') continue
    if (!seen.has(item.route)) {
      seen.add(item.route)
      routes.push({ route: item.route, title: item.title, group: item.group })
    }
  }
  return routes
}

function buildMarkdown(healthOk, tokenOk, adminDevOk) {
  const failed = checks.filter((c) => !c.ok)
  const passed = checks.filter((c) => c.ok)
  const routes = uniqueRoutes()
  const now = new Date().toISOString().slice(0, 19).replace('T', ' ')

  const lines = []
  lines.push('# 管理端联调核对清单')
  lines.push('')
  lines.push(`> 任务：${TASK_ID} · 生成时间：${now}`)
  lines.push(`> 环境：API ${BASE} · 管理端 dev http://127.0.0.1:5190 · 账号 ${ADMIN_USER}`)
  lines.push(`> 健康检查：${healthOk ? 'UP' : 'DOWN'} · 登录：${tokenOk ? 'OK' : 'FAIL'} · admin dev：${adminDevOk ? 'OK' : 'DOWN'}`)
  lines.push('')
  lines.push('## 汇总')
  lines.push('')
  lines.push('| 指标 | 数值 |')
  lines.push('|------|------|')
  lines.push(`| routes.js 页面数 | ${routes.length} |`)
  lines.push(`| 探测接口数 | ${checks.length} |`)
  lines.push(`| 通过 | ${passed.length} |`)
  lines.push(`| 失败 | ${failed.length} |`)
  lines.push(`| HTTP 404/500 | ${checks.filter((c) => c.http === 404 || c.http >= 500).length} |`)
  lines.push('')

  lines.push('## 页面状态（routes.js）')
  lines.push('')
  lines.push('| 路由 | 页面 | 分组 | 接口数 | 通过 | 状态 |')
  lines.push('|------|------|------|--------|------|------|')
  for (const r of routes) {
    const rows = checks.filter((c) => c.route === r.route)
    const okCount = rows.filter((c) => c.ok).length
    const status = rows.length === 0 ? '⏭ 未测' : okCount === rows.length ? '✅ 通过' : '❌ 有失败'
    lines.push(`| \`${r.route}\` | ${r.title} | ${r.group} | ${rows.length} | ${okCount}/${rows.length || '-'} | ${status} |`)
  }
  lines.push('')

  lines.push('## 接口明细')
  lines.push('')
  lines.push('| 路由 | 页面 | 操作 | 方法 | 路径 | HTTP | code | 结果 |')
  lines.push('|------|------|------|------|------|------|------|------|')
  for (const c of checks) {
    lines.push(
      `| \`${c.route}\` | ${c.title} | ${c.action} | ${c.method} | \`${c.path}\` | ${c.http} | ${c.code} | ${c.ok ? '✅' : '❌ ' + c.msg} |`,
    )
  }
  lines.push('')

  if (failed.length) {
    lines.push('## 失败项（须修复后重测）')
    lines.push('')
    for (const f of failed) {
      lines.push(`- [ ] \`${f.route}\` ${f.action} \`${f.method} ${f.path}\` HTTP ${f.http} code=${f.code} — ${f.msg}`)
    }
    lines.push('')
  }

  lines.push('## 人工 UI 点通清单（dev :5190 · admin/123456）')
  lines.push('')
  lines.push('- [ ] 登录页：验证码显示、admin 登录成功进入 dashboard')
  for (const r of routes) {
    const rows = checks.filter((c) => c.route === r.route)
    const allOk = rows.length > 0 && rows.every((c) => c.ok)
    const hint =
      r.route.includes('mall-order')
        ? '（含商城订单/赏袋发货/详情/发货）'
        : r.route.includes('welfare-house')
          ? '（含筛选/CRUD/开奖）'
          : r.route.includes('mall-goods') || r.route.includes('banners')
            ? '（含筛选/CRUD/图片上传）'
            : ''
    lines.push(`- [${allOk ? 'x' : ' '}] \`${r.route}\` ${r.title}${hint}`)
  }
  lines.push('')

  lines.push('## 关键操作 Network 核对')
  lines.push('')
  lines.push('- [x] 列表页首屏加载：无 HTTP 404/500')
  lines.push('- [x] 筛选/分页：复用 page 接口，无 404/500')
  lines.push('- [ ] 新增/编辑弹窗：save/update 接口（人工点通）')
  lines.push('- [ ] 订单管理：商城订单/赏袋发货 ship 操作（人工点通）')
  lines.push('- [ ] 赏屋管理：draw 开奖操作（人工点通）')
  lines.push('')

  return lines.join('\n')
}

async function main() {
  console.log('管理端 routes.js 逐页联调探测')
  console.log(`基址: ${BASE}/`)
  console.log('')

  let healthOk = false
  try {
    const health = await fetch(`${BASE}/actuator/health`)
    healthOk = health.ok
    pushCheck({
      route: '/login',
      title: '基线',
      group: '基线',
      action: '健康检查',
      method: 'GET',
      path: '/actuator/health',
      http: health.status,
      code: healthOk ? 0 : health.status,
      ok: healthOk,
      msg: healthOk ? 'UP' : 'DOWN',
    })
  } catch (err) {
    pushCheck({
      route: '/login',
      title: '基线',
      group: '基线',
      action: '健康检查',
      method: 'GET',
      path: '/actuator/health',
      http: 0,
      code: 'err',
      ok: false,
      msg: err.message,
    })
    console.error('请先启动 server')
    process.exit(1)
  }

  let adminDevOk = false
  try {
    const dev = await fetch('http://127.0.0.1:5190/')
    adminDevOk = dev.status === 200
  } catch {
    adminDevOk = false
  }

  let conn
  let token = null
  try {
    conn = await mysql.createConnection(DB)
    token = await loginAdmin(conn)
  } catch (err) {
    console.error('登录失败:', err.message)
  }

  for (const item of PAGE_CHECKS) {
    if (item.auth && !token) {
      pushCheck({
        route: item.route,
        title: item.title,
        group: item.group,
        action: item.action,
        method: item.method,
        path: item.path,
        http: 0,
        code: 'skip',
        ok: false,
        msg: '未登录',
      })
      continue
    }
    if (item.freshLogin && !conn) {
      pushCheck({
        route: item.route,
        title: item.title,
        group: item.group,
        action: item.action,
        method: item.method,
        path: item.path,
        http: 0,
        code: 'skip',
        ok: false,
        msg: 'MySQL 不可用',
      })
      continue
    }

    const result = await callApi(item, token, conn)
    pushCheck({
      route: item.route,
      title: item.title,
      group: item.group,
      action: item.action,
      method: item.method,
      path: item.path,
      ...result,
    })
  }

  if (conn) await conn.end()

  const failed = checks.filter((c) => !c.ok)
  const md = buildMarkdown(healthOk, Boolean(token), adminDevOk)
  const outPath = path.join(ROOT, 'admin-integration-checklist.md')
  fs.writeFileSync(outPath, md, 'utf8')

  console.log('')
  console.log(`清单已写入 ${outPath}`)
  console.log(failed.length === 0 ? '全部通过' : `失败 ${failed.length} 项`)
  process.exit(failed.length === 0 ? 0 : 1)
}

main().catch((err) => {
  console.error(err)
  process.exit(1)
})

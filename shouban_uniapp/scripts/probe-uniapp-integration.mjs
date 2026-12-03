/**
 * uniapp 用户端 17 模块联调探测（MOCK_MODE=false，按《模块对照与操作流程手册》）
 * 用法: node scripts/probe-uniapp-integration.mjs
 * 前置: java_server 已启动；演示账号 19999999001/123456 status=1
 */
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const ROOT = path.resolve(__dirname, '../..')

const SERVER = 'http://127.0.0.1:9294'
const CONTEXT = '/sqx_fast'
const BASE = `${SERVER}${CONTEXT}`

const UNIAPP_PHONE = '19999999001'
const UNIAPP_PASSWORD = '123456'

/** @type {Array<{module:number,name:string,page:string,action:string,method:string,path:string,http:number,code:number|number[],ok:boolean,msg:string}>} */
const checks = []

function pushCheck(row) {
  checks.push(row)
  const icon = row.ok ? '✓' : '✗'
  console.log(`${icon} [M${String(row.module).padStart(2, '0')}] ${row.action}: ${row.method} ${row.path} → HTTP ${row.http} code=${row.code} ${row.msg}`)
}

async function postJson(apiPath, body, token) {
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.token = token
  const res = await fetch(`${BASE}${apiPath}`, {
    method: 'POST',
    headers,
    body: JSON.stringify(body ?? {}),
  })
  const json = await res.json().catch(() => null)
  return { status: res.status, json }
}

async function getJson(apiPath, token) {
  const headers = {}
  if (token) headers.token = token
  const res = await fetch(`${BASE}${apiPath}`, { method: 'GET', headers })
  const json = await res.json().catch(() => null)
  return { status: res.status, json }
}

async function postForm(apiPath) {
  const res = await fetch(`${BASE}${apiPath}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: '',
  })
  const json = await res.json().catch(() => null)
  return { status: res.status, json }
}

function record(module, name, page, action, method, apiPath, res, expectCodes = [0], needAuth = false) {
  const code = res.json?.code
  const httpOk = res.status !== 404 && res.status !== 500
  const codeOk = expectCodes.includes(code)
  const ok = httpOk && codeOk
  pushCheck({
    module,
    name,
    page,
    action,
    method,
    path: apiPath,
    http: res.status,
    code: code ?? 'null',
    ok,
    msg: ok ? 'OK' : res.json?.msg || res.json?.message || '-',
    needAuth,
  })
  return ok ? res.json?.data : null
}

async function login() {
  const res = await postJson('/app/base/auth/phonePasswordLogin', {
    phoneNo: UNIAPP_PHONE,
    password: UNIAPP_PASSWORD,
  })
  record(2, '账号认证', 'pages/public/loginphone', '密码登录', 'POST', '/app/base/auth/phonePasswordLogin', res)
  return res.json?.data?.token || null
}

async function simulatePay(orderNo) {
  return record(
    3,
    '商城商品与直购',
    'pages/index/orderDet',
    '模拟支付成功',
    'POST',
    '/app/test/pay/simulateSuccess',
    await postForm(`/app/test/pay/simulateSuccess?orderNo=${encodeURIComponent(orderNo)}`),
  )
}

async function probeModule1(token) {
  record(1, '首页运营', 'pages/index/index', '首页聚合加载', 'GET', '/app/home/index', await getJson('/app/home/index', token))
  record(
    1,
    '首页运营',
    'pages/index/index',
    '发货须知配置',
    'POST',
    '/app/config/info',
    await postJson('/app/config/info', { key: 'prot_delivery' }, token),
  )
}

async function probeModule2(token) {
  record(
    2,
    '账号认证',
    'pages/public/register',
    '发送注册验证码',
    'POST',
    '/app/base/verifyCode/sendPhoneCode',
    await postJson('/app/base/verifyCode/sendPhoneCode', { phone: '13800000099', bizCode: 'register' }, token),
  )
  record(2, '账号认证', 'pages/my/userinfo', '获取用户信息', 'GET', '/app/base/user/info', await getJson('/app/base/user/info', token))
}

async function probeModule3(token) {
  const page = record(
    3,
    '商城商品与直购',
    'pages/Mall/index',
    '商品列表',
    'POST',
    '/app/mall/goods/page',
    await postJson('/app/mall/goods/page', { page: 1, limit: 10 }, token),
  )
  const goods = page?.records?.[0]
  if (goods?.id) {
    record(
      3,
      '商城商品与直购',
      'pages/index/detail',
      '商品详情',
      'POST',
      '/app/mall/goods/info',
      await postJson('/app/mall/goods/info', { id: goods.id }, token),
    )
  }
  const orders = record(
    13,
    '订单/账单/售后',
    'my/order/index',
    '商城订单列表',
    'POST',
    '/app/mall/order/page',
    await postJson('/app/mall/order/page', { page: 1, limit: 10 }, token),
  )
  if (orders?.records?.[0]?.id) {
    record(
      13,
      '订单/账单/售后',
      'my/order/detail',
      '订单详情',
      'POST',
      '/app/mall/order/info',
      await postJson('/app/mall/order/info', { id: orders.records[0].id }, token),
    )
  }
}

async function probeModule4(token) {
  record(
    4,
    '优惠券',
    'my/youhuijuan/index',
    '优惠券列表(可使用)',
    'POST',
    '/app/coupon/list',
    await postJson('/app/coupon/list', { status: 0 }, token),
  )
  record(
    4,
    '优惠券',
    'pages/index/orderDet',
    '可用券查询',
    'POST',
    '/app/coupon/usable',
    await postJson('/app/coupon/usable', { goodsAmount: 100 }, token),
  )
  record(4, '优惠券', 'pages/my/index', '优惠券数量', 'POST', '/app/coupon/count', await postJson('/app/coupon/count', {}, token))
}

async function probeModule5(token) {
  record(5, '收货地址', 'my/address/index', '地址列表', 'GET', '/app/address/list', await getJson('/app/address/list', token))
}

async function probeModule6(token) {
  const page = record(
    6,
    'PLUS赏抽奖',
    'pages/index/plus',
    'PLUS套系列表',
    'POST',
    '/app/prize/plus/page',
    await postJson('/app/prize/plus/page', { page: 1, limit: 10 }, token),
  )
  const pack = page?.records?.[0]
  if (pack?.id) {
    record(
      6,
      'PLUS赏抽奖',
      'my/gift/plusDetail',
      'PLUS套系详情',
      'POST',
      '/app/prize/plus/info',
      await postJson('/app/prize/plus/info', { id: pack.id }, token),
    )
  }
  record(
    6,
    'PLUS赏抽奖',
    'my/gift/plusDetail',
    '中奖滚动条',
    'POST',
    '/app/prize/plus/recentWins',
    await postJson('/app/prize/plus/recentWins', {}, token),
  )
}

async function probeModule7(token) {
  const page = record(
    7,
    '一番赏抽奖',
    'my/gift/FanPrize',
    '一番赏套系列表',
    'POST',
    '/app/prize/fan/page',
    await postJson('/app/prize/fan/page', { page: 1, limit: 10 }, token),
  )
  const pack = page?.records?.[0]
  if (pack?.id) {
    record(
      7,
      '一番赏抽奖',
      'my/gift/FanPrize',
      '套系详情',
      'POST',
      '/app/prize/fan/info',
      await postJson('/app/prize/fan/info', { id: pack.id }, token),
    )
    const boxes = record(
      7,
      '一番赏抽奖',
      'my/gift/FanPrize',
      '箱列表',
      'POST',
      '/app/prize/fan/box/list',
      await postJson('/app/prize/fan/box/list', { packId: pack.id }, token),
    )
    const box = boxes?.[0]
    if (box?.id) {
      record(
        7,
        '一番赏抽奖',
        'my/gift/FanPrize',
        '箱详情',
        'POST',
        '/app/prize/fan/box/info',
        await postJson('/app/prize/fan/box/info', { boxId: box.id }, token),
      )
    }
  }
}

async function probeModule8(token) {
  record(8, '赏袋与魔王柜', 'my/gift/Cabinet', '赏袋列表', 'POST', '/app/cabinet/list', await postJson('/app/cabinet/list', {}, token))
  record(8, '赏袋与魔王柜', 'my/gift/Cabinet', '赏袋数量', 'POST', '/app/cabinet/count', await postJson('/app/cabinet/count', {}, token))
  record(
    8,
    '赏袋与魔王柜',
    'my/gift/mowangCabinet',
    '魔王柜列表',
    'POST',
    '/app/cabinet/demon/list',
    await postJson('/app/cabinet/demon/list', {}, token),
  )
  record(
    8,
    '赏袋与魔王柜',
    'my/gift/mowangCabinet',
    '魔王柜数量',
    'POST',
    '/app/cabinet/demon/count',
    await postJson('/app/cabinet/demon/count', {}, token),
  )
}

async function probeModule9(token) {
  record(
    9,
    '赏袋发货',
    'my/order/delivery',
    '发货记录',
    'POST',
    '/app/cabinet/delivery/page',
    await postJson('/app/cabinet/delivery/page', { page: 1, limit: 20 }, token),
  )
}

async function probeModule10(token) {
  record(
    10,
    '赏屋',
    'pages/index/welfare',
    '官方赏屋列表',
    'POST',
    '/app/welfare/house/page',
    await postJson('/app/welfare/house/page', { page: 1, limit: 10, type: 'official' }, token),
  )
  record(
    10,
    '赏屋',
    'pages/index/welfare',
    '玩家赏屋列表',
    'POST',
    '/app/welfare/house/page',
    await postJson('/app/welfare/house/page', { page: 1, limit: 10, type: 'player' }, token),
  )
  record(
    10,
    '赏屋',
    'my/gift/addRecord',
    '我创建的赏屋',
    'POST',
    '/app/welfare/house/myCreated',
    await postJson('/app/welfare/house/myCreated', { page: 1, limit: 10 }, token),
  )
}

async function probeModule11(token) {
  record(
    11,
    '福利中心',
    'pages/index/welfare',
    '任务列表',
    'POST',
    '/app/welfare/task/list',
    await postJson('/app/welfare/task/list', {}, token),
  )
  record(
    11,
    '福利中心',
    'pages/index/welfare',
    '转盘奖品',
    'POST',
    '/app/welfare/turntable/prizes',
    await postJson('/app/welfare/turntable/prizes', {}, token),
  )
  record(
    11,
    '福利中心',
    'pages/index/welfare',
    '转盘次数',
    'POST',
    '/app/welfare/turntable/chance',
    await postJson('/app/welfare/turntable/chance', {}, token),
  )
}

async function probeModule12(token) {
  record(
    12,
    'PLUS币与邀请',
    'pages/plusCoin/index',
    'PLUS币余额',
    'GET',
    '/app/plusCoin/balance',
    await getJson('/app/plusCoin/balance', token),
  )
  record(
    12,
    'PLUS币与邀请',
    'pages/plusCoin/index',
    'PLUS币流水',
    'POST',
    '/app/plusCoin/ledger/page',
    await postJson('/app/plusCoin/ledger/page', { page: 1, limit: 10 }, token),
  )
  record(
    12,
    'PLUS币与邀请',
    'pages/my/invitationUser',
    '邀请数据',
    'GET',
    '/app/referral/userCommission/referralData',
    await getJson('/app/referral/userCommission/referralData', token),
  )
  record(
    12,
    'PLUS币与邀请',
    'my/invitePlusHistory',
    '邀请奖励流水',
    'POST',
    '/app/plusCoin/invite/page',
    await postJson('/app/plusCoin/invite/page', { page: 1, limit: 10 }, token),
  )
  record(
    12,
    'PLUS币与邀请',
    'pages/my/invitationUser',
    '邀请用户列表',
    'GET',
    '/app/referral/userCommission/referralUserList',
    await getJson('/app/referral/userCommission/referralUserList', token),
  )
}

async function probeModule13(token) {
  record(
    13,
    '订单/账单/售后',
    'my/order/bill',
    '账单(已支付订单)',
    'POST',
    '/app/mall/order/page',
    await postJson('/app/mall/order/page', { page: 1, limit: 50, status: 3 }, token),
  )
  record(
    13,
    '订单/账单/售后',
    'my/gift/zhongjiang',
    '中奖记录',
    'POST',
    '/app/prize/record/page',
    await postJson('/app/prize/record/page', { page: 1, limit: 20 }, token),
  )
}

async function probeModule14(token, goodsId) {
  if (goodsId) {
    record(
      14,
      '收藏',
      'pages/index/detail',
      '收藏状态检查',
      'POST',
      '/app/collection/check',
      await postJson('/app/collection/check', { targetType: 1, targetId: goodsId }, token),
    )
  }
  record(
    14,
    '收藏',
    'my/grid/shoucang',
    '收藏列表',
    'POST',
    '/app/collection/list',
    await postJson('/app/collection/list', { page: 1, limit: 50 }, token),
  )
}

async function probeModule15(token) {
  const cats = record(
    15,
    '帮助/反馈/客服',
    'my/setting/feedbackIndex',
    '帮助分类',
    'GET',
    '/app/help/category/list',
    await getJson('/app/help/category/list', token),
  )
  const articleId = (cats || []).flatMap((c) => c.articleList || []).find((a) => a?.id)?.id
  if (articleId) {
    record(
      15,
      '帮助/反馈/客服',
      'my/setting/helpDetail',
      '帮助文章详情',
      'POST',
      '/app/help/article/info',
      await postJson('/app/help/article/info', { id: articleId }, token),
    )
  } else {
    pushCheck({
      module: 15,
      name: '帮助/反馈/客服',
      page: 'my/setting/helpDetail',
      action: '帮助文章详情',
      method: 'POST',
      path: '/app/help/article/info',
      http: 0,
      code: 'skip',
      ok: true,
      msg: '分类列表无文章，跳过',
    })
  }
  for (const key of ['sys_customer_qrcode', 'sys_customer_wx_number', 'prot_user', 'prot_privacy', 'sys_about_me']) {
    record(
      15,
      '帮助/反馈/客服',
      'my/setting/*',
      `系统配置 ${key}`,
      'POST',
      '/app/config/info',
      await postJson('/app/config/info', { key }, token),
    )
  }
}

async function probeModule16(token) {
  const user = record(
    16,
    '用户管理',
    'pages/my/userinfo',
    '读取用户信息',
    'GET',
    '/app/base/user/info',
    await getJson('/app/base/user/info', token),
  )
  record(
    16,
    '用户管理',
    'pages/my/userinfo',
    '保存用户信息',
    'POST',
    '/app/base/user/update',
    await postJson(
      '/app/base/user/update',
      {
        userId: user?.userId,
        userName: user?.userName || '联调演示用户',
        phone: user?.phone,
        age: user?.age || 25,
        sex: user?.sex || 1,
        avatar: user?.avatar || '',
      },
      token,
    ),
  )
  record(
    16,
    '用户管理',
    'my/setting/index',
    '消息推送开关',
    'POST',
    '/app/base/user/updateSendMsg',
    await postJson('/app/base/user/updateSendMsg', { isSendMsg: 1 }, token),
  )
}

async function probeModule17(token) {
  record(
    17,
    '钱包/分销',
    'pages/my/invitationUser',
    '分销佣金列表',
    'GET',
    '/app/referral/userCommission/referralList',
    await getJson('/app/referral/userCommission/referralList', token),
  )
}

function buildMarkdown(tokenOk, healthOk) {
  const modules = [
    { id: 1, name: '首页运营' },
    { id: 2, name: '账号认证与注册' },
    { id: 3, name: '商城商品与直购' },
    { id: 4, name: '优惠券' },
    { id: 5, name: '收货地址' },
    { id: 6, name: 'PLUS赏抽奖' },
    { id: 7, name: '一番赏抽奖' },
    { id: 8, name: '赏袋与魔王柜' },
    { id: 9, name: '赏袋发货' },
    { id: 10, name: '赏屋（福利房）' },
    { id: 11, name: '福利中心（转盘/任务/CDK/推广）' },
    { id: 12, name: 'PLUS币与邀请裂变' },
    { id: 13, name: '订单/账单/售后' },
    { id: 14, name: '收藏' },
    { id: 15, name: '帮助/反馈/客服/协议/注销' },
    { id: 16, name: '用户管理与系统配置' },
    { id: 17, name: '钱包/分销（基座能力）' },
  ]

  const failed = checks.filter((c) => !c.ok)
  const passed = checks.filter((c) => c.ok)
  const lines = []
  lines.push('# uniapp 用户端联调核对清单')
  lines.push('')
  lines.push(`> 任务：sb-e2e-05-uniapp · 生成时间：${new Date().toISOString().slice(0, 19).replace('T', ' ')}`)
  lines.push(`> 环境：MOCK_MODE=false · API ${BASE} · 演示账号 ${UNIAPP_PHONE}`)
  lines.push(`> 健康检查：${healthOk ? 'UP' : 'DOWN'} · 登录：${tokenOk ? 'OK' : 'FAIL'}`)
  lines.push('')
  lines.push('## 汇总')
  lines.push('')
  lines.push(`| 指标 | 数值 |`)
  lines.push(`|------|------|`)
  lines.push(`| 探测接口数 | ${checks.length} |`)
  lines.push(`| 通过 | ${passed.length} |`)
  lines.push(`| 失败 | ${failed.length} |`)
  lines.push(`| 模块数 | 17 |`)
  lines.push('')

  lines.push('## 模块状态')
  lines.push('')
  lines.push('| 模块 | 名称 | 接口数 | 通过 | 状态 |')
  lines.push('|------|------|--------|------|------|')
  for (const m of modules) {
    const rows = checks.filter((c) => c.module === m.id)
    const okCount = rows.filter((c) => c.ok).length
    const status = rows.length === 0 ? '⏭ 未测' : okCount === rows.length ? '✅ 通过' : '❌ 有失败'
    lines.push(`| ${m.id} | ${m.name} | ${rows.length} | ${okCount}/${rows.length || '-'} | ${status} |`)
  }
  lines.push('')

  lines.push('## 接口明细')
  lines.push('')
  lines.push('| 模块 | 页面 | 操作 | 方法 | 路径 | HTTP | code | 结果 |')
  lines.push('|------|------|------|------|------|------|------|------|')
  for (const c of checks) {
    lines.push(
      `| M${String(c.module).padStart(2, '0')} | ${c.page} | ${c.action} | ${c.method} | \`${c.path}\` | ${c.http} | ${c.code} | ${c.ok ? '✅' : '❌ ' + c.msg} |`,
    )
  }
  lines.push('')

  if (failed.length) {
    lines.push('## 失败项（须修复后重测）')
    lines.push('')
    for (const f of failed) {
      lines.push(`- [ ] M${String(f.module).padStart(2, '0')} ${f.action} \`${f.method} ${f.path}\` HTTP ${f.http} code=${f.code} — ${f.msg}`)
    }
    lines.push('')
  }

  lines.push('## 人工 H5 点通清单（dev:h5 :5173）')
  lines.push('')
  for (const m of modules) {
    const rows = checks.filter((c) => c.module === m.id)
    const allOk = rows.length > 0 && rows.every((c) => c.ok)
    lines.push(`- [${allOk ? 'x' : ' '}] 模块${m.id}：${m.name}`)
  }
  lines.push('')

  return lines.join('\n')
}

async function main() {
  console.log('uniapp 17 模块联调探测')
  console.log(`基址: ${BASE}/`)
  console.log('')

  let healthOk = false
  try {
    const health = await fetch(`${BASE}/actuator/health`)
    healthOk = health.ok
    pushCheck({
      module: 0,
      name: '基线',
      page: '-',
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
      module: 0,
      name: '基线',
      page: '-',
      action: '健康检查',
      method: 'GET',
      path: '/actuator/health',
      http: 0,
      code: 'err',
      ok: false,
      msg: err.message,
    })
    console.log('\n请先启动 server')
    process.exit(1)
  }

  const token = await login()
  if (!token) {
    const md = buildMarkdown(false, healthOk)
    const outPath = path.join(ROOT, 'uniapp-integration-checklist.md')
    fs.writeFileSync(outPath, md, 'utf8')
    console.log(`\n清单已写入 ${outPath}`)
    process.exit(1)
  }

  await probeModule1(token)
  await probeModule2(token)
  await probeModule3(token)
  await probeModule4(token)
  await probeModule5(token)
  await probeModule6(token)
  await probeModule7(token)
  await probeModule8(token)
  await probeModule9(token)
  await probeModule10(token)
  await probeModule11(token)
  await probeModule12(token)
  await probeModule13(token)

  const goodsPage = await postJson('/app/mall/goods/page', { page: 1, limit: 1 }, token)
  const goodsId = goodsPage.json?.data?.records?.[0]?.id
  await probeModule14(token, goodsId)
  await probeModule15(token)
  await probeModule16(token)
  await probeModule17(token)

  const failed = checks.filter((c) => !c.ok && c.module > 0)
  const md = buildMarkdown(true, healthOk)
  const outPath = path.join(ROOT, 'uniapp-integration-checklist.md')
  fs.writeFileSync(outPath, md, 'utf8')
  console.log('')
  console.log(`清单已写入 ${outPath}`)
  console.log(failed.length === 0 ? '全部通过' : `失败 ${failed.length} 项`)
  if (failed.length) {
    failed.forEach((f) => console.log(`  - M${f.module} ${f.action}: ${f.msg}`))
  }
  process.exit(failed.length === 0 ? 0 : 1)
}

main().catch((err) => {
  console.error(err)
  process.exit(1)
})

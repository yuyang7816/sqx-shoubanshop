import { chromium } from 'playwright'

const base = process.argv[2] || 'http://127.0.0.1:5190'

const browser = await chromium.launch({ headless: true })
const page = await browser.newPage({ viewport: { width: 1600, height: 900 } })

await page.goto(`${base}/login`, { waitUntil: 'networkidle' })

await page.fill('input[placeholder="请输入管理员账号"]', 'zww')
await page.fill('input[placeholder="请输入登录密码"]', '123456')

const captchaInput = page.locator('input[placeholder*="验证码"]').first()
if (await captchaInput.count()) {
  await captchaInput.fill('0000')
}

await page.click('button:has-text("进入系统")')
await page.waitForTimeout(2500)

if (page.url().includes('/login')) {
  console.log(JSON.stringify({ error: 'login failed', url: page.url() }, null, 2))
  await browser.close()
  process.exit(0)
}

await page.goto(`${base}/users`, { waitUntil: 'networkidle' })
await page.waitForTimeout(1000)

const info = await page.evaluate(() => {
  const selectors = [
    'html',
    'body',
    '#app',
    '.admin-shell',
    '.admin-frame',
    '.admin-frame > .el-container',
    '.admin-workspace',
    '.admin-header',
    'main.admin-main',
    '.admin-content-view',
    '.page-card--plain',
    '.el-table',
    '.admin-aside',
  ]

  return selectors.map((selector) => {
    const el = document.querySelector(selector)
    if (!el) return { selector, found: false }
    const cs = getComputedStyle(el)
    return {
      selector,
      found: true,
      backgroundColor: cs.backgroundColor,
      backgroundImage: cs.backgroundImage !== 'none' ? cs.backgroundImage.slice(0, 80) : 'none',
    }
  })
})

console.log(JSON.stringify({ url: page.url(), info }, null, 2))
await browser.close()

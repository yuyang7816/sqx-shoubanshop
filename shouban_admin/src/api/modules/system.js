import { getApiBaseUrl, getCaptchaUrl, getUUID } from '@/utils/tool'

/**
 * 探测后端连通性（匿名 captcha.jpg，与登录页验证码同源）
 */
export async function probeBackendConnectivity() {
  const baseUrl = getApiBaseUrl()
  const url = getCaptchaUrl(getUUID())
  const startedAt = Date.now()

  try {
    const response = await fetch(url, { method: 'GET', cache: 'no-store' })
    const latencyMs = Date.now() - startedAt
    const contentType = response.headers.get('content-type') || ''
    const ok = response.ok && contentType.includes('image')

    return {
      ok,
      baseUrl,
      latencyMs,
      status: response.status,
      message: ok ? '后端连通正常' : `HTTP ${response.status}`,
    }
  } catch (error) {
    return {
      ok: false,
      baseUrl,
      latencyMs: Date.now() - startedAt,
      status: 0,
      message: error?.message || '无法连接后端',
    }
  }
}

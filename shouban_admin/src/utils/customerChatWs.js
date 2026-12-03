import { TOKEN_HEADER } from '@/config/api'
import { getApiOrigin } from '@/utils/tool'

export function buildCustomerChatWsUrl(client = 'admin') {
  const auth = JSON.parse(window.sessionStorage.getItem('admin-auth') || '{}')
  const token = auth.token || ''
  const origin = getApiOrigin()
  const wsOrigin = origin.replace(/^http/i, (match) => (match.toLowerCase() === 'https' ? 'wss' : 'ws'))
  const query = new URLSearchParams({
    client,
    [TOKEN_HEADER]: token,
  })
  return `${wsOrigin}/ws/customer-chat?${query.toString()}`
}

export function createCustomerChatSocket(options = {}) {
  const { client = 'admin', onMessage, onOpen, onClose, onError } = options
  let ws = null
  let pingTimer = null
  let closedByUser = false

  function connect() {
    ws = new WebSocket(buildCustomerChatWsUrl(client))
    ws.onopen = () => {
      pingTimer = window.setInterval(() => {
        if (ws?.readyState === WebSocket.OPEN) {
          ws.send('ping')
        }
      }, 25000)
      onOpen?.()
    }
    ws.onmessage = (event) => {
      try {
        const payload = JSON.parse(event.data)
        onMessage?.(payload)
      } catch {
        onMessage?.({ type: 'raw', data: event.data })
      }
    }
    ws.onerror = (error) => onError?.(error)
    ws.onclose = () => {
      if (pingTimer) {
        window.clearInterval(pingTimer)
        pingTimer = null
      }
      onClose?.()
      if (!closedByUser) {
        window.setTimeout(connect, 3000)
      }
    }
  }

  connect()

  return {
    send(payload) {
      if (ws?.readyState === WebSocket.OPEN) {
        ws.send(typeof payload === 'string' ? payload : JSON.stringify(payload))
      }
    },
    close() {
      closedByUser = true
      ws?.close()
    },
  }
}

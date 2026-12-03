import { ref } from 'vue'
import { defineStore } from 'pinia'
import { getMenuBadgesApi } from '@/api/modules/menu-badge'

const POLL_INTERVAL_MS = 60_000

const BADGE_PATH_ALIASES = {
  '/business/messages': ['/business/customer-chat', '/message'],
}

export const useMenuBadgeStore = defineStore('menuBadge', () => {
  const counts = ref({})
  const loading = ref(false)
  let pollTimer = 0

  async function refresh() {
    loading.value = true
    try {
      counts.value = await getMenuBadgesApi()
    } catch {
      // 静默失败，保留上次角标
    } finally {
      loading.value = false
    }
  }

  function startPolling() {
    stopPolling()
    void refresh()
    pollTimer = window.setInterval(() => {
      void refresh()
    }, POLL_INTERVAL_MS)
  }

  function stopPolling() {
    if (pollTimer) {
      window.clearInterval(pollTimer)
      pollTimer = 0
    }
  }

  function getBadge(path) {
    if (!path) {
      return 0
    }
    const key = String(path).split('?')[0]
    const exact = counts.value[path]
    if (exact != null) {
      return Number(exact) || 0
    }
    const direct = Number(counts.value[key]) || 0
    if (direct > 0) {
      return direct
    }
    const aliases = BADGE_PATH_ALIASES[key]
    if (aliases?.length) {
      return aliases.reduce((max, alias) => Math.max(max, Number(counts.value[alias]) || 0), 0)
    }
    return 0
  }

  function getChildrenBadge(children = [], parentPath = '') {
    const parentKey = String(parentPath || '').split('?')[0]
    if (parentKey === '/business/messages' || parentKey === '/message') {
      return getBadge('/business/customer-chat')
    }
    return children.reduce((sum, item) => sum + getBadge(item.path), 0)
  }

  return {
    counts,
    loading,
    refresh,
    startPolling,
    stopPolling,
    getBadge,
    getChildrenBadge,
  }
})

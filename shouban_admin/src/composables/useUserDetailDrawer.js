import { ref } from 'vue'

const visible = ref(false)
const currentUserId = ref(null)
const initialTab = ref('overview')

export function useUserDetailDrawer() {
  function openUserDetail(userId, tab = 'overview') {
    if (!userId) return
    currentUserId.value = Number(userId)
    initialTab.value = tab || 'overview'
    visible.value = true
  }

  function closeUserDetail() {
    visible.value = false
  }

  return {
    visible,
    currentUserId,
    initialTab,
    openUserDetail,
    closeUserDetail,
  }
}

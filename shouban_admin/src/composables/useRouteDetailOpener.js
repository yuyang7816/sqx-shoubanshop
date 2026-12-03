import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const DETAIL_QUERY_KEYS = ['detail', 'id', 'orderNo', 'refundNo', 'applyNo']

export async function resolveRowFromQuery(payload, { getInfoById, searchPage }) {
  if (payload.id) {
    try {
      const data = await getInfoById(payload.id)
      return { id: payload.id, ...(data || {}) }
    } catch {
      return { id: payload.id }
    }
  }

  const queryMap = [
    { field: 'refundNo', value: payload.refundNo },
    { field: 'applyNo', value: payload.applyNo },
    { field: 'orderNo', value: payload.orderNo },
  ].find((item) => item.value)

  if (!queryMap || !searchPage) return null

  const page = await searchPage({ page: 1, limit: 1, [queryMap.field]: queryMap.value })
  return page.list?.[0] || null
}

export function useRouteDetailOpener(openByQuery) {
  const route = useRoute()
  const router = useRouter()

  async function consumeRouteDetail() {
    if (route.query.detail !== '1') return false

    const payload = {
      id: route.query.id ? Number(route.query.id) : null,
      orderNo: route.query.orderNo ? String(route.query.orderNo) : null,
      refundNo: route.query.refundNo ? String(route.query.refundNo) : null,
      applyNo: route.query.applyNo ? String(route.query.applyNo) : null,
    }

    const nextQuery = { ...route.query }
    DETAIL_QUERY_KEYS.forEach((key) => {
      delete nextQuery[key]
    })
    router.replace({ path: route.path, query: nextQuery })

    await openByQuery(payload)
    return true
  }

  onMounted(() => {
    consumeRouteDetail()
  })

  return { consumeRouteDetail }
}

export function useOrderRouteDetailOpener({ openDetail, getInfoById, searchPage }) {
  return useRouteDetailOpener(async (payload) => {
    const row = await resolveRowFromQuery(payload, { getInfoById, searchPage })
    if (row) await openDetail(row)
  })
}

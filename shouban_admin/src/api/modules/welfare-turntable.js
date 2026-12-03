import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 转盘奖品配置 */
export const welfareTurntableApi = createPageApi('admin/welfare/turntable')

export function fetchWelfareTurntableTypeList() {
  return post('admin/welfare/turntable/type/list', {}).then(resolveBusinessResponse)
}

export function updateWelfareTurntableTypeNames(items) {
  return post('admin/welfare/turntable/type/updateNames', { items }).then(resolveBusinessResponse)
}

/** 转盘奖品列表（无分页时使用） */
export function listWelfareTurntablePrizesApi(data = {}) {
  return post('admin/welfare/turntable/list', data).then(resolveBusinessResponse)
}

/** 批量保存转盘概率 */
export function saveWelfareTurntableProbabilityApi(data) {
  return post('admin/welfare/turntable/saveProbability', data).then(resolveBusinessResponse)
}

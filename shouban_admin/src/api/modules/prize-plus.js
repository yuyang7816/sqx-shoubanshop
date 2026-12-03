import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** PLUS赏套系管理端 CRUD */
export const prizePlusApi = createPageApi('admin/prize/plus')

/** 套系上下架：status 0下架 1上架 */
export function updatePrizePlusShelfApi(data) {
  return post('admin/prize/plus/shelf', data).then(resolveBusinessResponse)
}

/** 奖品池列表 */
export function listPrizePlusItemsApi(packId) {
  return post('admin/prize/plus/item/list', { packId }).then(resolveBusinessResponse)
}

/** 新增奖品 */
export function savePrizePlusItemApi(data) {
  return post('admin/prize/plus/item/save', data).then(resolveBusinessResponse)
}

/** 更新奖品 */
export function updatePrizePlusItemApi(data) {
  return post('admin/prize/plus/item/update', data).then(resolveBusinessResponse)
}

/** 删除奖品 */
export function deletePrizePlusItemApi(data) {
  return post('admin/prize/plus/item/delete', data).then(resolveBusinessResponse)
}

/** 批量保存概率配置 */
export function savePrizePlusProbabilityApi(data) {
  return post('admin/prize/plus/item/probability', data).then(resolveBusinessResponse)
}

/** 抽数档位列表 */
export function listPrizePlusDrawTiersApi(packId) {
  return post('admin/prize/plus/drawTier/list', { packId }).then(resolveBusinessResponse)
}

/** 新增抽数档位 */
export function savePrizePlusDrawTierApi(data) {
  return post('admin/prize/plus/drawTier/save', data).then(resolveBusinessResponse)
}

/** 更新抽数档位 */
export function updatePrizePlusDrawTierApi(data) {
  return post('admin/prize/plus/drawTier/update', data).then(resolveBusinessResponse)
}

/** 删除抽数档位 */
export function deletePrizePlusDrawTierApi(data) {
  return post('admin/prize/plus/drawTier/delete', data).then(resolveBusinessResponse)
}

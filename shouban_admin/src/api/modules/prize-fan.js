import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 一番赏套系管理端 CRUD */
export const prizeFanApi = createPageApi('admin/prize/fan')

/** 套系上下架：status 0下架 1上架 */
export function updatePrizeFanShelfApi(data) {
  return post('admin/prize/fan/shelf', data).then(resolveBusinessResponse)
}

/** 套系下箱列表 */
export function listPrizeFanBoxesApi(packId) {
  return post('admin/prize/fan/box/list', { packId }).then(resolveBusinessResponse)
}

/** 箱详情（含奖品库存） */
export function getPrizeFanBoxInfoApi(boxId) {
  return post('admin/prize/fan/box/info', { boxId }).then(resolveBusinessResponse)
}

/** 箱内奖品列表 */
export function listPrizeFanItemsApi(data) {
  return post('admin/prize/fan/item/list', data).then(resolveBusinessResponse)
}

/** 新增箱内奖品 */
export function savePrizeFanItemApi(data) {
  return post('admin/prize/fan/item/save', data).then(resolveBusinessResponse)
}

/** 更新箱内奖品（含库存） */
export function updatePrizeFanItemApi(data) {
  return post('admin/prize/fan/item/update', data).then(resolveBusinessResponse)
}

/** 删除箱内奖品 */
export function deletePrizeFanItemApi(data) {
  return post('admin/prize/fan/item/delete', data).then(resolveBusinessResponse)
}

/** 新增箱 */
export function savePrizeFanBoxApi(data) {
  return post('admin/prize/fan/box/save', data).then(resolveBusinessResponse)
}

/** 更新箱封面 */
export function updatePrizeFanBoxApi(data) {
  return post('admin/prize/fan/box/update', data).then(resolveBusinessResponse)
}

/** 删除箱 */
export function deletePrizeFanBoxApi(data) {
  return post('admin/prize/fan/box/delete', data).then(resolveBusinessResponse)
}

/** 箱启用开关 */
export function updatePrizeFanBoxEnabledApi(data) {
  return post('admin/prize/fan/box/enabled', data).then(resolveBusinessResponse)
}

/** 抽数档位列表 */
export function listPrizeFanDrawTiersApi(packId) {
  return post('admin/prize/fan/drawTier/list', { packId }).then(resolveBusinessResponse)
}

/** 新增抽数档位 */
export function savePrizeFanDrawTierApi(data) {
  return post('admin/prize/fan/drawTier/save', data).then(resolveBusinessResponse)
}

/** 更新抽数档位 */
export function updatePrizeFanDrawTierApi(data) {
  return post('admin/prize/fan/drawTier/update', data).then(resolveBusinessResponse)
}

/** 删除抽数档位 */
export function deletePrizeFanDrawTierApi(data) {
  return post('admin/prize/fan/drawTier/delete', data).then(resolveBusinessResponse)
}

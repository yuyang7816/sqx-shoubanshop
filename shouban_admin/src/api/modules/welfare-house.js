import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 赏屋管理端 CRUD */
export const welfareHouseApi = createPageApi('admin/welfare/house')

/** 赏屋开奖 */
export function drawWelfareHouseApi(data) {
  return post('admin/welfare/house/draw', data).then(resolveBusinessResponse)
}

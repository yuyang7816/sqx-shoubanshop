import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 商品尺寸管理端 CRUD */
export const mallDimensionApi = createPageApi('admin/mall/dimension')

/** 启用尺寸列表（下拉） */
export function getMallDimensionListApi() {
  return post('admin/mall/dimension/list', {}).then(resolveBusinessResponse)
}

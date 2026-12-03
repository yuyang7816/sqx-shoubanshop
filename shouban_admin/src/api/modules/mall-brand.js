import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 商品品牌管理端 CRUD */
export const mallBrandApi = createPageApi('admin/mall/brand')

/** 启用品牌列表（下拉） */
export function getMallBrandListApi() {
  return post('admin/mall/brand/list', {}).then(resolveBusinessResponse)
}

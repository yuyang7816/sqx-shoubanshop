import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 商品分类管理端 CRUD */
export const mallCategoryApi = createPageApi('admin/mall/category')

/** 启用分类列表（下拉） */
export function getMallCategoryListApi() {
  return post('admin/mall/category/list', {}).then(resolveBusinessResponse)
}

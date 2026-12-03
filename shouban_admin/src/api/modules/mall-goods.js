import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 商城商品管理端 CRUD */
export const mallGoodsApi = createPageApi('admin/mall/goods')

/** 商品上下架：status 0下架 1上架 */
export function updateMallGoodsShelfApi(data) {
  return post('admin/mall/goods/shelf', data).then(resolveBusinessResponse)
}

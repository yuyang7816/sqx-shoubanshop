import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 商城订单分页 */
export function getMallOrderPageApi(data = {}) {
  return post('admin/mall/order/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 商城订单详情 */
export function getMallOrderInfoApi(id) {
  return post('admin/mall/order/info', { id }).then(resolveBusinessResponse)
}

/** 商城订单发货（填写物流公司与单号） */
export function shipMallOrderApi(data) {
  return post('admin/mall/order/ship', data).then(resolveBusinessResponse)
}

/** 商城订单物流查询 */
export function getMallOrderLogisticsApi(id) {
  return post('admin/mall/order/logistics', { id }).then(resolveBusinessResponse)
}

/** 兼容列表页统一调用结构（订单无增删改） */
export const mallOrderApi = {
  page: getMallOrderPageApi,
  info: getMallOrderInfoApi,
}

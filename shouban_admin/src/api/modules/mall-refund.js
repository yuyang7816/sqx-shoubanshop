import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getMallRefundPageApi(data = {}) {
  return post('admin/mall/order/refund/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

export function getMallRefundInfoApi(id) {
  return post('admin/mall/order/refund/info', { id }).then(resolveBusinessResponse)
}

export function auditMallRefundApi(data) {
  return post('admin/mall/order/refund/audit', data).then(resolveBusinessResponse)
}

export const mallRefundApi = {
  page: getMallRefundPageApi,
  info: getMallRefundInfoApi,
  audit: auditMallRefundApi,
}

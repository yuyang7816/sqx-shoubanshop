import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 优惠券模板管理端 CRUD */
export const couponTemplateApi = createPageApi('admin/coupon/template')

/** 启用/停用券模板 */
export function updateCouponTemplateStatusApi(data) {
  return post('admin/coupon/template/status', data).then(resolveBusinessResponse)
}

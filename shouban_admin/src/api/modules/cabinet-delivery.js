import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 赏袋发货申请分页 */
export function getCabinetDeliveryPageApi(data = {}) {
  return post('admin/cabinet/delivery/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 赏袋发货申请详情 */
export function getCabinetDeliveryInfoApi(id) {
  return post('admin/cabinet/delivery/info', { id }).then(resolveBusinessResponse)
}

/** 赏袋发货（填写物流） */
export function shipCabinetDeliveryApi(data) {
  return post('admin/cabinet/delivery/ship', data).then(resolveBusinessResponse)
}

/** 赏袋发货物流查询 */
export function getCabinetDeliveryLogisticsApi(id) {
  return post('admin/cabinet/delivery/logistics', { id }).then(resolveBusinessResponse)
}

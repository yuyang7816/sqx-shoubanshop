import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 注销申请分页 */
export function getCancelAccountPageApi(data = {}) {
  return post('admin/cancelAccount/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 注销申请详情 */
export function getCancelAccountInfoApi(id) {
  return post('admin/cancelAccount/info', { id }).then(resolveBusinessResponse)
}

/** 审核注销申请 */
export function processCancelAccountApi(data) {
  return post('admin/cancelAccount/process', data).then(resolveBusinessResponse)
}

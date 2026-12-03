import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 意见反馈分页 */
export function getFeedbackPageApi(data = {}) {
  return post('admin/feedback/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 意见反馈详情 */
export function getFeedbackInfoApi(id) {
  return post('admin/feedback/info', { id }).then(resolveBusinessResponse)
}

/** 更新处理状态 */
export function updateFeedbackStatusApi(data) {
  return post('admin/feedback/status', data).then(resolveBusinessResponse)
}

/** 删除意见反馈 */
export function deleteFeedbackApi(data) {
  return post('admin/feedback/delete', data).then(resolveBusinessResponse)
}

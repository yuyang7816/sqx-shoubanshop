import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

/** 福利任务配置 */
export const welfareTaskApi = createPageApi('admin/welfare/task')

export function fetchWelfareTaskCategoryList() {
  return post('admin/welfare/task/category/list', {}).then(resolveBusinessResponse)
}

export function updateWelfareTaskCategoryNames(items) {
  return post('admin/welfare/task/category/updateNames', { items }).then(resolveBusinessResponse)
}

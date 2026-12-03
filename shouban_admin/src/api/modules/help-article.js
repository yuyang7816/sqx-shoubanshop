import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi, resolvePageData } from '@/api/admin'

/** 帮助文章 CRUD */
export const helpArticleApi = createPageApi('admin/help/article')

/** 帮助分类分页 */
export function getHelpCategoryPageApi(data = {}) {
  return post('admin/help/category/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 新增帮助分类 */
export function saveHelpCategoryApi(data) {
  return post('admin/help/category/save', data).then(resolveBusinessResponse)
}

/** 更新帮助分类 */
export function updateHelpCategoryApi(data) {
  return post('admin/help/category/update', data).then(resolveBusinessResponse)
}

/** 删除帮助分类 */
export function deleteHelpCategoryApi(data) {
  return post('admin/help/category/delete', data).then(resolveBusinessResponse)
}

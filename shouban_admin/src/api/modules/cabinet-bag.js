import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 用户赏袋分页查询（管理端，按手机号等业务字段筛选） */
export function getCabinetBagPageApi(data = {}) {
  return post('admin/cabinet/bag/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

export const cabinetBagApi = {
  page: getCabinetBagPageApi,
}

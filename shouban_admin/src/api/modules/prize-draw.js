import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 抽奖订单分页（管理端） */
export function getPrizeDrawOrderPageApi(data = {}) {
  return post('admin/prize/draw/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 抽奖订单详情（管理端） */
export function getPrizeDrawOrderInfoApi(id) {
  return post('admin/prize/draw/info', { id }).then(resolveBusinessResponse)
}

export const prizeDrawApi = {
  page: getPrizeDrawOrderPageApi,
  info: getPrizeDrawOrderInfoApi,
}

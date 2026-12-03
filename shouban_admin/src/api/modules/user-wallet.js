import { post, resolveBusinessResponse } from '@/api/http'
import { createPageApi } from '@/api/admin'

export const userWalletApi = createPageApi('admin/userWallet')

/** @param {{ userId:number|string, amount:number, direction?:number, operator?:'incr'|'decr' }} payload */
export function buildUserWalletUpdateAmountPayload(payload) {
  return {
    userId: payload.userId,
    amount: payload.amount,
    operator: payload.operator || (payload.direction === 2 ? 'decr' : 'incr'),
  }
}

export function updateUserWalletAmountApi(data) {
  return post('admin/userWallet/updateAmount', data).then(resolveBusinessResponse)
}

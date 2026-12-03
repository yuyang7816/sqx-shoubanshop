import { get, post, resolveBusinessResponse } from '@/api/http'

export function getUserTurntableChanceApi(userId) {
  return get('admin/base/user/welfare/turntable/chance', { userId }).then(resolveBusinessResponse)
}

export function adjustUserTurntableChanceApi(data) {
  return post('admin/base/user/welfare/turntable/adjust', data).then(resolveBusinessResponse)
}

export function getUserPlusCoinBalanceApi(userId) {
  return get('admin/base/user/welfare/plusCoin/balance', { userId }).then(resolveBusinessResponse)
}

export function adjustUserPlusCoinApi(data) {
  return post('admin/base/user/welfare/plusCoin/adjust', data).then(resolveBusinessResponse)
}

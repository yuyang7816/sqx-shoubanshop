import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export const invitePlusCoinApi = {
  page(data = {}) {
    return post('admin/base/user/welfare/plusCoin/invite/page', data)
      .then(resolveBusinessResponse)
      .then(resolvePageData)
  },
}

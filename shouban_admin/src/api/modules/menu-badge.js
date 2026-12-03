import { post, resolveBusinessResponse } from '@/api/http'

export async function getMenuBadgesApi() {
  const data = await post('admin/workbench/menu-badges').then(resolveBusinessResponse)
  return data || {}
}

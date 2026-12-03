import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getCustomerChatConversationsApi(data = {}) {
  return post('admin/customer-chat/conversations', data).then(resolveBusinessResponse).then(resolvePageData)
}

export function getCustomerChatHistoryApi(data = {}) {
  return post('admin/customer-chat/history', data).then(resolveBusinessResponse)
}

export function sendCustomerChatMessageApi(data = {}) {
  return post('admin/customer-chat/send', data).then(resolveBusinessResponse)
}

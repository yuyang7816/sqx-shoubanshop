<script setup>
import { computed, nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import {
  getCustomerChatConversationsApi,
  getCustomerChatHistoryApi,
  sendCustomerChatMessageApi,
} from '@/api/modules/customer-chat'
import { createCustomerChatSocket } from '@/utils/customerChatWs'
import { showError } from '@/utils/modal'
import { resolveMediaUrl, resolveUserAvatarUrl, formatDateTime } from '@/utils/tool'
import { useMenuBadgeStore } from '@/stores/menuBadge'

const route = useRoute()
const router = useRouter()
const menuBadgeStore = useMenuBadgeStore()

const loading = ref(false)
const sending = ref(false)
const conversations = ref([])
const activeUserId = ref(null)
const messages = ref([])
const draft = ref('')
const messageListRef = ref(null)
const filters = reactive({ userPhone: '' })

const activeConversation = computed(() =>
  conversations.value.find((item) => item.userId === activeUserId.value),
)

function formatTime(value) {
  return formatDateTime(value, '')
}

function parseOrderCard(message) {
  const type = Number(message?.msgType || message?.msg_type || 1)
  if (type === 1) return null
  const raw = message?.extraData || message?.extra_data
  if (!raw) return null
  try {
    return typeof raw === 'string' ? JSON.parse(raw) : raw
  } catch {
    return null
  }
}

function getOrderCardLabel(message) {
  const type = Number(message?.msgType || 1)
  if (type === 2) return '商城订单'
  if (type === 3) return '发货订单'
  if (type === 4) return '售后订单'
  return '订单'
}

function getOrderLinkType(card) {
  if (card?.cardType === 'delivery') return 'cabinetDelivery'
  if (card?.cardType === 'refund') return 'refund'
  return 'mall'
}

function openOrderCard(card) {
  if (!card?.adminPath) return
  router.push({
    path: card.adminPath,
    query: card.adminQuery || {},
  })
}

function appendMessage(message) {
  if (!message?.id) return
  if (messages.value.some((item) => item.id === message.id)) return
  messages.value.push(message)
  scrollToBottom()
}

function scrollToBottom() {
  nextTick(() => {
    const el = messageListRef.value
    if (el) {
      el.scrollTop = el.scrollHeight
    }
  })
}

async function loadConversations() {
  loading.value = true
  try {
    const data = await getCustomerChatConversationsApi({
      page: 1,
      limit: 100,
      userPhone: filters.userPhone || undefined,
    })
    conversations.value = data.list || []
    if (!activeUserId.value && conversations.value.length) {
      await selectConversation(conversations.value[0].userId)
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载会话失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  loadConversations()
}

function handleReset() {
  filters.userPhone = ''
  loadConversations()
}

async function selectConversation(userId) {
  if (!userId) return
  activeUserId.value = userId
  loading.value = true
  try {
    const list = await getCustomerChatHistoryApi({ userId, messageLimit: 200 })
    messages.value = Array.isArray(list) ? list : []
    const target = conversations.value.find((item) => item.userId === userId)
    if (target) {
      target.unreadCount = 0
    }
    void menuBadgeStore.refresh()
    scrollToBottom()
  } catch (error) {
    showError(error?.msg || error?.message || '加载聊天记录失败')
  } finally {
    loading.value = false
  }
}

async function handleSend() {
  const content = String(draft.value || '').trim()
  if (!content || !activeUserId.value || sending.value) return
  sending.value = true
  try {
    const message = await sendCustomerChatMessageApi({
      userId: activeUserId.value,
      content,
    })
    appendMessage(message)
    draft.value = ''
    await loadConversations()
  } catch (error) {
    showError(error?.msg || error?.message || '发送失败')
  } finally {
    sending.value = false
  }
}

let socket = null

function handleSocketPayload(payload) {
  if (payload?.type !== 'chat' || !payload.data) return
  const message = payload.data
  const exists = conversations.value.find((item) => item.userId === message.userId)
  if (!exists) {
    loadConversations()
  } else {
    exists.lastContent = message.content
    exists.lastTime = message.createTime
    if (message.senderType === 1 && message.userId !== activeUserId.value) {
      exists.unreadCount = Number(exists.unreadCount || 0) + 1
    }
  }
  if (message.userId === activeUserId.value) {
    appendMessage(message)
  }
}

async function ensureConversation(userId) {
  if (!userId) return
  const exists = conversations.value.find((item) => item.userId === userId)
  if (!exists) {
    conversations.value.unshift({
      userId,
      userName: `用户${userId}`,
      lastContent: '',
      lastTime: '',
      unreadCount: 0,
    })
  }
}

onMounted(async () => {
  await loadConversations()
  const queryUserId = Number(route.query.userId)
  if (queryUserId) {
    await ensureConversation(queryUserId)
    await selectConversation(queryUserId)
  }
  socket = createCustomerChatSocket({
    onMessage: handleSocketPayload,
  })
})

onUnmounted(() => {
  socket?.close()
})
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card chat-card">
    <template #header>
      <div class="card-header">
        <div>
          <strong>在线客服工作台</strong>
          <div class="card-header__desc">内置 WebSocket 实时聊天，无需配置外部 IM 地址</div>
        </div>
        <el-button @click="loadConversations">刷新会话</el-button>
      </div>
    </template>

    <div class="chat-layout">
      <aside class="chat-sidebar">
        <el-form :inline="true" class="chat-sidebar__search" @submit.prevent>
          <el-form-item label="手机号">
            <el-input
              v-model="filters.userPhone"
              clearable
              placeholder="精确匹配"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>
        <div class="chat-sidebar__title">会话列表</div>
        <el-empty v-if="!conversations.length" description="暂无用户咨询" />
        <button
          v-for="item in conversations"
          :key="item.userId"
          type="button"
          class="conversation-item"
          :class="{ 'conversation-item--active': item.userId === activeUserId }"
          @click="selectConversation(item.userId)"
        >
          <div class="conversation-item__top">
            <UserNicknameLink :user-id="item.userId" :name="item.userName" fallback="用户" />
            <span>{{ formatTime(item.lastTime) }}</span>
          </div>
          <div class="conversation-item__bottom">
            <span class="conversation-item__preview">{{ item.lastContent || '暂无消息' }}</span>
            <el-badge v-if="item.unreadCount" :value="item.unreadCount" />
          </div>
        </button>
      </aside>

      <section class="chat-main">
        <template v-if="activeUserId">
          <div class="chat-main__header">
            <div class="chat-main__header-user">
              <el-avatar :size="40" :src="resolveUserAvatarUrl(activeConversation?.userAvatar)">
                {{ activeConversation?.userName?.slice(0, 1) || 'U' }}
              </el-avatar>
              <div>
                <UserNicknameLink :user-id="activeUserId" :name="activeConversation?.userName" fallback="用户" />
                <div v-if="activeConversation?.userPhone" class="chat-main__sub">{{ activeConversation.userPhone }}</div>
              </div>
            </div>
          </div>

          <div ref="messageListRef" class="chat-main__messages">
            <div
              v-for="item in messages"
              :key="item.id"
              class="chat-message"
              :class="item.senderType === 2 ? 'chat-message--mine' : 'chat-message--user'"
            >
              <div
                v-if="parseOrderCard(item)"
                class="chat-message__order-card"
                role="button"
                tabindex="0"
                @click="openOrderCard(parseOrderCard(item))"
                @keyup.enter="openOrderCard(parseOrderCard(item))"
              >
                <img
                  v-if="parseOrderCard(item).image"
                  class="chat-message__order-image"
                  :src="resolveMediaUrl(parseOrderCard(item).image)"
                  alt=""
                />
                <div class="chat-message__order-tag">{{ getOrderCardLabel(item) }}</div>
                <div class="chat-message__order-title">{{ parseOrderCard(item).title || '订单信息' }}</div>
                <div class="chat-message__order-meta">
                  <OrderNoLink
                    :type="getOrderLinkType(parseOrderCard(item))"
                    :id="parseOrderCard(item).refId"
                    :order-no="parseOrderCard(item).orderNo"
                    :label="parseOrderCard(item).orderNo"
                    @click.stop
                  />
                  <span>{{ parseOrderCard(item).statusText }}</span>
                </div>
                <div v-if="parseOrderCard(item).amount" class="chat-message__order-amount">
                  ¥{{ parseOrderCard(item).amount }}
                </div>
              </div>
              <div v-else class="chat-message__bubble">{{ item.content }}</div>
              <div class="chat-message__time">{{ formatTime(item.createTime) }}</div>
            </div>
          </div>

          <div class="chat-main__composer">
            <el-input
              v-model="draft"
              type="textarea"
              :rows="3"
              placeholder="输入回复内容，Enter+Ctrl 发送"
              @keydown.ctrl.enter="handleSend"
            />
            <div class="chat-main__actions">
              <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
            </div>
          </div>
        </template>
        <el-empty v-else description="请选择左侧会话开始回复" />
      </section>
    </div>
  </el-card>
</template>

<style scoped>
.chat-card :deep(.el-card__body) {
  padding: 0;
  height: calc(100vh - 180px);
  min-height: 520px;
}

.card-header__desc {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.chat-layout {
  display: flex;
  height: 100%;
}

.chat-sidebar {
  width: 280px;
  border-right: 1px solid var(--el-border-color-light);
  overflow-y: auto;
  background: #fafafa;
}

.chat-sidebar__title {
  padding: 14px 16px;
  font-weight: 600;
  border-bottom: 1px solid var(--el-border-color-light);
}

.chat-sidebar__search {
  padding: 12px 16px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.chat-sidebar__search :deep(.el-form-item) {
  margin-bottom: 12px;
}

.conversation-item {
  width: 100%;
  padding: 12px 16px;
  border: none;
  border-bottom: 1px solid var(--el-border-color-lighter);
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.conversation-item--active,
.conversation-item:hover {
  background: #eef5ff;
}

.conversation-item__top,
.conversation-item__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.conversation-item__top {
  margin-bottom: 6px;
  font-size: 13px;
}

.conversation-item__preview {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-main__header {
  padding: 14px 20px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.chat-main__header-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-main__sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.chat-main__messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

.chat-message {
  display: flex;
  flex-direction: column;
  margin-bottom: 14px;
  max-width: 72%;
}

.chat-message--mine {
  margin-left: auto;
  align-items: flex-end;
}

.chat-message--user {
  align-items: flex-start;
}

.chat-message__bubble {
  padding: 10px 14px;
  border-radius: 12px;
  line-height: 1.5;
  word-break: break-word;
}

.chat-message--mine .chat-message__bubble {
  background: var(--el-color-primary);
  color: #fff;
}

.chat-message--user .chat-message__bubble {
  background: #fff;
  color: var(--el-text-color-primary);
}

.chat-message__time {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.chat-message__order-card {
  min-width: 260px;
  max-width: 100%;
  padding: 12px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid var(--el-border-color-light);
  cursor: pointer;
  transition: box-shadow 0.2s ease;
}

.chat-message__order-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.chat-message--mine .chat-message__order-card {
  background: #ecf5ff;
  border-color: #c6e2ff;
}

.chat-message__order-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 10px;
  background: var(--el-fill-color-light);
}

.chat-message__order-tag {
  display: inline-block;
  padding: 2px 8px;
  margin-bottom: 8px;
  border-radius: 999px;
  font-size: 12px;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.chat-message__order-title {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.5;
  margin-bottom: 8px;
  word-break: break-word;
}

.chat-message__order-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.chat-message__order-amount {
  margin-top: 8px;
  font-size: 16px;
  font-weight: 700;
  color: var(--el-color-danger);
}

.chat-main__composer {
  padding: 16px 20px;
  border-top: 1px solid var(--el-border-color-light);
  background: #fff;
}

.chat-main__actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>

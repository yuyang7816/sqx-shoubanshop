<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getAppUserProfileApi } from '@/api/modules/app-user'
import { userWalletApi } from '@/api/modules/user-wallet'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import { invitePlusCoinApi } from '@/api/modules/invite-plus-coin'
import { showError } from '@/utils/modal'
import { resolveUserAvatarUrl, formatDateTime, formatDateTimeCell } from '@/utils/tool'
import {
  labelOf,
  mallOrderStatusMap,
  mallRefundStatusMap,
  invitePlusCoinBizTypeMap,
  inviteLevelMap,
  walletDirectionMap,
  walletTransactionStatusMap,
  walletTransactionTypeMap,
} from '@/constants/enumLabels'
import { useUserDetailDrawer } from '@/composables/useUserDetailDrawer'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import UserWelfareAdjustPanel from '@/components/common/UserWelfareAdjustPanel.vue'

const router = useRouter()
const { visible, currentUserId, initialTab, closeUserDetail } = useUserDetailDrawer()

const loading = ref(false)
const financeLoading = ref(false)
const activeTab = ref('overview')
const profile = ref(null)
const wallet = ref(null)
const welfareAdjustRef = ref(null)

const transactionQuery = reactive({ page: 1, limit: 10 })
const transactionData = ref([])
const transactionTotal = ref(0)

const commissionQuery = reactive({ page: 1, limit: 10 })
const commissionData = ref([])
const commissionTotal = ref(0)

const statusText = computed(() => {
  if (!profile.value) return '-'
  return profile.value.status === 1 ? '正常' : '禁用'
})

async function loadProfile(userId) {
  if (!userId) return
  loading.value = true
  try {
    profile.value = await getAppUserProfileApi(userId)
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户信息失败')
    closeUserDetail()
  } finally {
    loading.value = false
  }
}

async function loadWallet(userId) {
  if (!userId) return
  financeLoading.value = true
  try {
    const data = await userWalletApi.page({ page: 1, limit: 1, userId })
    wallet.value = data.list?.[0] || null
  } catch (error) {
    showError(error?.msg || error?.message || '加载钱包信息失败')
  } finally {
    financeLoading.value = false
  }
}

async function loadTransactions(userId) {
  if (!userId) return
  financeLoading.value = true
  try {
    const data = await userWalletTransactionApi.page({
      ...transactionQuery,
      userId,
    })
    transactionData.value = data.list || []
    transactionTotal.value = data.total || 0
  } catch (error) {
    showError(error?.msg || error?.message || '加载钱包流水失败')
  } finally {
    financeLoading.value = false
  }
}

async function loadCommissions(userId) {
  if (!userId) return
  financeLoading.value = true
  try {
    const data = await invitePlusCoinApi.page({
      ...commissionQuery,
      userId,
    })
    commissionData.value = data.list || []
    commissionTotal.value = data.total || 0
  } catch (error) {
    showError(error?.msg || error?.message || '加载邀请PLUS币失败')
  } finally {
    financeLoading.value = false
  }
}

async function loadFinanceTab(userId, tab) {
  if (tab === 'wallet') {
    await loadWallet(userId)
    return
  }
  if (tab === 'transactions') {
    await loadTransactions(userId)
    return
  }
  if (tab === 'commission') {
    await loadCommissions(userId)
  }
}

function resetFinanceState() {
  activeTab.value = 'overview'
  wallet.value = null
  transactionData.value = []
  transactionTotal.value = 0
  commissionData.value = []
  commissionTotal.value = 0
  transactionQuery.page = 1
  commissionQuery.page = 1
}

watch([visible, currentUserId, initialTab], ([open, userId, tab]) => {
  if (open && userId) {
    resetFinanceState()
    activeTab.value = tab || 'overview'
    loadProfile(userId)
  } else if (!open) {
    profile.value = null
    resetFinanceState()
  }
})

watch([activeTab, currentUserId], ([tab, userId]) => {
  if (!visible.value || !userId || tab === 'overview') return
  loadFinanceTab(userId, tab)
})

watch(
  () => transactionQuery.page,
  () => {
    if (visible.value && currentUserId.value && activeTab.value === 'transactions') {
      loadTransactions(currentUserId.value)
    }
  },
)

watch(
  () => commissionQuery.page,
  () => {
    if (visible.value && currentUserId.value && activeTab.value === 'commission') {
      loadCommissions(currentUserId.value)
    }
  },
)

async function handleWelfareUpdated() {
  if (currentUserId.value) {
    await loadWallet(currentUserId.value)
    await loadProfile(currentUserId.value)
  }
}

function goUsers() {
  if (!profile.value?.userId) return
  closeUserDetail()
  router.push({ path: '/users', query: { userId: profile.value.userId } })
}
</script>

<template>
  <el-drawer
    :model-value="visible"
    title="用户详情"
    size="640px"
    destroy-on-close
    append-to-body
    :modal="false"
    modal-class="admin-user-detail-drawer__overlay"
    class="admin-user-detail-drawer"
    @close="closeUserDetail"
  >
    <div v-loading="loading">
      <template v-if="profile">
        <div class="profile-header">
          <el-avatar :size="64" :src="resolveUserAvatarUrl(profile.avatar)">{{ profile.userName?.slice(0, 1) || 'U' }}</el-avatar>
          <div>
            <div class="profile-header__name">{{ profile.userName || '-' }}</div>
            <div class="profile-header__phone">{{ profile.phone || '-' }}</div>
          </div>
        </div>

        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="概览" name="overview">
            <el-descriptions :column="2" border class="profile-block">
              <el-descriptions-item label="用户ID">{{ profile.userId }}</el-descriptions-item>
              <el-descriptions-item label="状态">{{ statusText }}</el-descriptions-item>
              <el-descriptions-item label="注册时间" :span="2">{{ formatDateTime(profile.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="邀请码">{{ profile.invitationCode || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="profile-stats">
              <div class="profile-stats__item">
                <strong>{{ profile.mallOrderCount ?? 0 }}</strong>
                <span>商城订单</span>
              </div>
              <div class="profile-stats__item">
                <strong>{{ profile.prizeDrawCount ?? 0 }}</strong>
                <span>抽奖订单</span>
              </div>
              <div class="profile-stats__item">
                <strong>{{ profile.cabinetBagCount ?? 0 }}</strong>
                <span>赏袋物品</span>
              </div>
              <div class="profile-stats__item">
                <strong>{{ profile.pendingRefundCount ?? 0 }}</strong>
                <span>待审售后</span>
              </div>
            </div>

            <section v-if="profile.recentMallOrders?.length" class="profile-section">
              <div class="profile-section__title">最近商城订单</div>
              <el-table :data="profile.recentMallOrders" size="small" border>
                <el-table-column prop="orderNo" label="订单号" min-width="140">
                  <template #default="{ row }">
                    <OrderNoLink type="mall" :id="row.id" :order-no="row.orderNo" />
                  </template>
                </el-table-column>
                <el-table-column prop="goodsName" label="商品" min-width="100" />
                <el-table-column prop="status" label="状态" width="70">
                  <template #default="{ row }">{{ labelOf(mallOrderStatusMap, row.status) }}</template>
                </el-table-column>
                <el-table-column prop="createTime" label="时间" min-width="150" :formatter="formatDateTimeCell" />
              </el-table>
            </section>

            <section v-if="profile.recentRefunds?.length" class="profile-section">
              <div class="profile-section__title">最近售后</div>
              <el-table :data="profile.recentRefunds" size="small" border>
                <el-table-column prop="refundNo" label="售后单号" min-width="140">
                  <template #default="{ row }">
                    <OrderNoLink type="refund" :id="row.id" :order-no="row.refundNo" />
                  </template>
                </el-table-column>
                <el-table-column prop="goodsName" label="商品" min-width="100" />
                <el-table-column prop="status" label="状态" width="70">
                  <template #default="{ row }">{{ labelOf(mallRefundStatusMap, row.status) }}</template>
                </el-table-column>
                <el-table-column prop="createTime" label="时间" min-width="150" :formatter="formatDateTimeCell" />
              </el-table>
            </section>
          </el-tab-pane>

          <el-tab-pane label="钱包余额" name="wallet">
            <div v-loading="financeLoading">
              <el-descriptions v-if="wallet" :column="1" border>
                <el-descriptions-item label="钱包ID">{{ wallet.id }}</el-descriptions-item>
                <el-descriptions-item label="余额">{{ wallet.amount ?? 0 }}</el-descriptions-item>
                <el-descriptions-item label="创建时间">{{ formatDateTime(wallet.createTime) }}</el-descriptions-item>
              </el-descriptions>
              <el-empty v-else description="该用户暂无钱包记录" />
            </div>
          </el-tab-pane>

          <el-tab-pane label="钱包流水" name="transactions">
            <div v-loading="financeLoading">
              <el-table :data="transactionData" size="small" border>
                <el-table-column prop="title" label="标题" min-width="120" />
                <el-table-column prop="amount" label="金额" width="90" />
                <el-table-column prop="direction" label="方向" width="70">
                  <template #default="{ row }">{{ labelOf(walletDirectionMap, row.direction) }}</template>
                </el-table-column>
                <el-table-column prop="transactionType" label="类型" width="80">
                  <template #default="{ row }">{{ labelOf(walletTransactionTypeMap, row.transactionType) }}</template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="70">
                  <template #default="{ row }">{{ labelOf(walletTransactionStatusMap, row.status) }}</template>
                </el-table-column>
                <el-table-column prop="createTime" label="时间" min-width="150" :formatter="formatDateTimeCell" />
              </el-table>
              <div v-if="transactionTotal > transactionQuery.limit" class="profile-pagination">
                <el-pagination
                  v-model:current-page="transactionQuery.page"
                  :page-size="transactionQuery.limit"
                  layout="prev, pager, next"
                  :total="transactionTotal"
                  small
                />
              </div>
              <el-empty v-if="!transactionData.length" description="暂无钱包流水" />
            </div>
          </el-tab-pane>

          <el-tab-pane label="邀请PLUS币" name="commission">
            <div v-loading="financeLoading">
              <el-table :data="commissionData" size="small" border>
                <el-table-column prop="orderId" label="订单ID" width="90">
                  <template #default="{ row }">
                    <OrderNoLink v-if="row.orderId" type="mall" :id="row.orderId" :label="String(row.orderId)" />
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="amount" label="PLUS币" width="90" />
                <el-table-column prop="level" label="级别" width="70">
                  <template #default="{ row }">{{ labelOf(inviteLevelMap, row.level) }}</template>
                </el-table-column>
                <el-table-column prop="bizType" label="类型" width="110">
                  <template #default="{ row }">{{ labelOf(invitePlusCoinBizTypeMap, row.bizType) }}</template>
                </el-table-column>
                <el-table-column prop="remark" label="说明" min-width="120" show-overflow-tooltip />
                <el-table-column prop="createTime" label="时间" min-width="150" :formatter="formatDateTimeCell" />
              </el-table>
              <div v-if="commissionTotal > commissionQuery.limit" class="profile-pagination">
                <el-pagination
                  v-model:current-page="commissionQuery.page"
                  :page-size="commissionQuery.limit"
                  layout="prev, pager, next"
                  :total="commissionTotal"
                  small
                />
              </div>
              <el-empty v-if="!commissionData.length" description="暂无邀请PLUS币记录" />
            </div>
          </el-tab-pane>

          <el-tab-pane label="福利资产" name="welfare">
            <UserWelfareAdjustPanel
              v-if="currentUserId"
              ref="welfareAdjustRef"
              :user-id="currentUserId"
              @updated="handleWelfareUpdated"
            />
          </el-tab-pane>
        </el-tabs>

        <div class="profile-actions">
          <el-button type="primary" @click="goUsers">打开用户中心</el-button>
        </div>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.profile-header__name {
  font-size: 18px;
  font-weight: 700;
}

.profile-header__phone {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
}

.profile-block {
  margin-bottom: 16px;
}

.profile-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.profile-stats__item {
  padding: 12px;
  border-radius: 10px;
  background: var(--el-fill-color-light);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.profile-stats__item strong {
  font-size: 20px;
}

.profile-stats__item span {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.profile-section {
  margin-bottom: 16px;
}

.profile-section__title {
  margin-bottom: 8px;
  font-weight: 600;
}

.profile-tabs {
  margin-bottom: 16px;
}

.profile-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.profile-actions {
  display: flex;
  justify-content: flex-end;
}
</style>

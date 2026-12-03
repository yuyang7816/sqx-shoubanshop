<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { auditMallRefundApi, getMallRefundInfoApi, getMallRefundPageApi } from '@/api/modules/mall-refund'
import { useOrderRouteDetailOpener } from '@/composables/useRouteDetailOpener'
import { exportCsv } from '@/utils/export'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, resolveMediaUrl, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const exporting = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const auditVisible = ref(false)
const auditLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const auditForm = reactive({
  id: null,
  pass: true,
  auditRemark: '',
})

const statusOptions = [
  { label: '待审核', value: 0 },
  { label: '已同意', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已退款', value: 3 },
]

const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const orderStatusLabelMap = {
  0: '待支付',
  1: '待发货',
  2: '已发货',
  3: '已完成',
  4: '已取消',
  5: '售后中',
  6: '已退款',
}

const filters = reactive({
  refundNo: '',
  orderNo: '',
  goodsName: '',
  userPhone: '',
  status: '',
})

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatOrderStatusBefore(row) {
  return row.orderStatusBeforeText || orderStatusLabelMap[row.orderStatusBefore] || '-'
}

function formatDeliveryType(type) {
  if (type === 1) return '快递配送'
  if (type === 2) return '放入赏袋'
  return type ?? '-'
}

function formatPayType(payType) {
  const map = {
    balance: '钱包余额',
    alipay: '支付宝支付',
    ali: '支付宝支付',
    wx: '微信支付',
    wechat: '微信支付',
    weixin: '微信支付',
    mock: '模拟支付',
    online: '在线支付',
  }
  const key = String(payType || '').trim().toLowerCase()
  return map[key] || payType || '-'
}

function canViewLogistics(row) {
  return !!row?.canViewLogistics && row?.orderId
}

function openLogistics(row) {
  if (!row?.orderId) return
  router.push({
    path: '/business/logistics-detail',
    query: { type: 'order', id: row.orderId },
  })
}

function refundTypeTag(row) {
  if (row.autoProcessed) {
    return { type: 'success', text: '未发货·自动退款' }
  }
  if (row.needAdminAudit) {
    return { type: 'warning', text: '已发货·待确认' }
  }
  if (row.status === 0) {
    return { type: 'info', text: '待审核' }
  }
  return null
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    refundNo: filters.refundNo || undefined,
    orderNo: filters.orderNo || undefined,
    goodsName: filters.goodsName || undefined,
    userPhone: filters.userPhone || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getMallRefundPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载售后列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { refundNo: '', orderNo: '', goodsName: '', userPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  try {
    detailData.value = await getMallRefundInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载售后详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openAudit(row, pass) {
  auditForm.id = row.id
  auditForm.pass = pass
  auditForm.auditRemark = ''
  auditVisible.value = true
}

function openContactUser(row) {
  if (!row?.userId) return
  router.push({
    path: '/business/customer-chat',
    query: { userId: row.userId },
  })
}

async function submitAudit() {
  auditLoading.value = true
  try {
    await auditMallRefundApi({
      id: auditForm.id,
      pass: auditForm.pass,
      auditRemark: auditForm.auditRemark || undefined,
    })
    showSuccess(auditForm.pass ? '已同意退款' : '已拒绝申请')
    auditVisible.value = false
    detailVisible.value = false
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核失败')
  } finally {
    auditLoading.value = false
  }
}

async function quickAudit(row, pass) {
  const label = pass ? '同意退款' : '拒绝申请'
  const tip = pass && row.needAdminAudit
    ? '该订单已发货。同意后将自动退款给用户，请确认您已联系快递公司拦截包裹。是否继续？'
    : pass
      ? '确认同意退款吗？'
      : '确认拒绝该售后申请吗？拒绝后订单将继续正常流程（用户可确认收货等）。'
  await confirmAction(tip)
  await auditMallRefundApi({ id: row.id, pass })
  showSuccess(pass ? '已同意退款' : '已拒绝申请')
  loadData()
}

const exportColumns = [
  { prop: 'refundNo', label: '售后单号' },
  { prop: 'orderNo', label: '订单号' },
  { prop: 'userName', label: '用户昵称' },
  { prop: 'userPhone', label: '手机号' },
  { prop: 'goodsName', label: '商品' },
  { prop: 'refundAmount', label: '退款金额' },
  { prop: 'orderStatusBeforeText', label: '申请时订单状态' },
  { prop: 'status', label: '状态', formatter: (row) => row.statusText || formatStatus(row.status) },
  { prop: 'createTime', label: '申请时间' },
]

async function handleExport() {
  exporting.value = true
  try {
    const data = await getMallRefundPageApi({
      ...buildQuery(),
      page: 1,
      limit: Math.min(Math.max(total.value, 1), 5000),
    })
    exportCsv('商城售后', exportColumns, data.list || [])
    showSuccess('导出成功')
  } catch (error) {
    showError(error?.msg || error?.message || '导出失败')
  } finally {
    exporting.value = false
  }
}

onMounted(() => {
  if (route.query.status !== undefined && route.query.status !== '') {
    filters.status = Number(route.query.status)
  }
  loadData()
})

useOrderRouteDetailOpener({
  openDetail,
  getInfoById: getMallRefundInfoApi,
  searchPage: getMallRefundPageApi,
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>商城售后</strong>
        <el-button :loading="exporting" @click="handleExport">导出 Excel</el-button>
      </div>
    </template>

    <el-alert
      class="refund-tip"
      type="info"
      :closable="false"
      show-icon
      title="未发货订单请用户取消订单并自动退款；已发货售后需审核：同意后请自行联系快递拦截并退款，拒绝则订单继续正常流程。"
    />

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="售后单号">
        <el-input v-model="filters.refundNo" clearable placeholder="精确匹配" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="精确匹配" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="商品名称">
        <el-input v-model="filters.goodsName" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="refundNo" label="售后单号" min-width="160">
        <template #default="{ row }">
          <OrderNoLink type="refund" :id="row.id" :order-no="row.refundNo" />
        </template>
      </el-table-column>
      <el-table-column prop="orderNo" label="订单号" min-width="160">
        <template #default="{ row }">
          <OrderNoLink type="mall" :id="row.orderId" :order-no="row.orderNo" />
        </template>
      </el-table-column>
      <el-table-column prop="goodsName" label="商品" min-width="140" />
      <el-table-column prop="quantity" label="数量" width="70" />
      <el-table-column prop="price" label="单价" width="90" />
      <el-table-column prop="payAmount" label="实付" width="90" />
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="手机号" width="120" />
      <el-table-column label="申请时状态" width="110">
        <template #default="{ row }">{{ formatOrderStatusBefore(row) }}</template>
      </el-table-column>
      <el-table-column prop="refundAmount" label="退款金额" width="100" />
      <el-table-column prop="expressCompany" label="物流公司" min-width="120" />
      <el-table-column prop="expressNo" label="物流单号" min-width="150" />
      <el-table-column label="处理类型" width="130">
        <template #default="{ row }">
          <el-tag v-if="refundTypeTag(row)" :type="refundTypeTag(row).type">{{ refundTypeTag(row).text }}</el-tag>
          <span v-else>{{ row.statusText || formatStatus(row.status) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ row.statusText || formatStatus(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" width="340" fixed="right" class-name="table-actions-column">
        <template #default="{ row }">
          <el-space wrap>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="canViewLogistics(row)" link type="primary" @click="openLogistics(row)">查看物流</el-button>
            <el-button link type="primary" @click="openContactUser(row)">联系用户</el-button>
            <template v-if="row.status === 0 && isAuth('mall:refund:audit')">
              <el-button link type="success" @click="quickAudit(row, true)">同意退款</el-button>
              <el-button link type="danger" @click="openAudit(row, false)">拒绝</el-button>
            </template>
          </el-space>
        </template>
      </el-table-column>
    </el-table>

    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>

  <AppDialog v-model="detailVisible" title="售后详情" width="860px" @confirm="detailVisible = false">
    <div v-loading="detailLoading">
      <el-descriptions v-if="detailData" border :column="2" title="售后信息">
        <el-descriptions-item label="售后单号">
          <OrderNoLink type="refund" :id="detailData.id" :order-no="detailData.refundNo" />
        </el-descriptions-item>
        <el-descriptions-item label="订单号">
          <OrderNoLink type="mall" :id="detailData.orderId" :order-no="detailData.orderNo" />
        </el-descriptions-item>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请时订单状态">{{ formatOrderStatusBefore(detailData) }}</el-descriptions-item>
        <el-descriptions-item label="当前订单状态">{{ detailData.orderStatusText || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理类型">
          <el-tag v-if="refundTypeTag(detailData)" :type="refundTypeTag(detailData).type">
            {{ refundTypeTag(detailData).text }}
          </el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ detailData.statusText || formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">{{ detailData.refundAmount }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ formatDateTime(detailData.auditTime) }}</el-descriptions-item>
        <el-descriptions-item label="退款时间">{{ formatDateTime(detailData.refundTime) }}</el-descriptions-item>
        <el-descriptions-item label="原因" :span="2">{{ detailData.reason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ detailData.auditRemark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-descriptions v-if="detailData" border :column="2" title="订单信息" style="margin-top: 16px">
        <el-descriptions-item label="商品名称" :span="2">{{ detailData.goodsName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品图片">
          <el-image
            v-if="detailData.goodsImage"
            :src="resolveMediaUrl(detailData.goodsImage)"
            fit="cover"
            style="width: 48px; height: 48px"
            :preview-src-list="[resolveMediaUrl(detailData.goodsImage)]"
          />
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="购买数量">{{ detailData.quantity ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品单价">{{ detailData.price ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品金额">{{ detailData.goodsAmount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="运费">{{ detailData.freightAmount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="优惠券抵扣">{{ detailData.couponAmount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">{{ detailData.payAmount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="配送方式">{{ formatDeliveryType(detailData.deliveryType) }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ formatPayType(detailData.payType) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.shipTime) }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.addressSnapshot || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流公司">{{ detailData.expressCompany || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ detailData.expressNo || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="detailData" class="detail-actions">
        <el-button v-if="canViewLogistics(detailData)" type="primary" plain @click="openLogistics(detailData)">查看物流</el-button>
        <el-button type="primary" plain @click="openContactUser(detailData)">在线 IM 联系用户</el-button>
        <template v-if="detailData.status === 0 && isAuth('mall:refund:audit')">
          <el-button type="success" @click="quickAudit(detailData, true); detailVisible = false">同意退款</el-button>
          <el-button type="danger" @click="openAudit(detailData, false)">拒绝申请</el-button>
        </template>
      </div>
    </div>
  </AppDialog>

  <AppDialog
    v-model="auditVisible"
    title="拒绝售后"
    width="480px"
    :loading="auditLoading"
    @confirm="submitAudit"
  >
    <el-form label-width="88px">
      <el-form-item label="审核备注">
        <el-input v-model="auditForm.auditRemark" type="textarea" rows="3" placeholder="建议填写拒绝原因，便于用户理解" />
      </el-form-item>
    </el-form>
  </AppDialog>
</template>

<style scoped>
.refund-tip {
  margin-bottom: 16px;
}

.detail-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>

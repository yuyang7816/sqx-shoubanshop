<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { getMallOrderInfoApi, getMallOrderPageApi, shipMallOrderApi } from '@/api/modules/mall-order'
import { useOrderRouteDetailOpener } from '@/composables/useRouteDetailOpener'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'
import { isAuth, resolveMediaUrl, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const router = useRouter()
const detailVisible = ref(false)
const detailLoading = ref(false)
const shipVisible = ref(false)
const shipLoading = ref(false)
const shipFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const filters = reactive({
  orderNo: '',
  goodsName: '',
  userPhone: '',
  status: '',
  deliveryType: '',
})

const shipForm = reactive({
  id: null,
  orderNo: '',
  expressCompany: '',
  expressNo: '',
})

const shipRules = {
  expressCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  expressNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }],
}

const statusOptions = [
  { label: '待支付', value: 0 },
  { label: '待发货', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 },
]

const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

function formatStatus(status) {
  return statusLabelMap[status] || status
}

function formatDeliveryType(type) {
  if (type === 1) return '快递配送'
  if (type === 2) return '放入赏袋'
  return type ?? '-'
}

function formatPlusCoinDeduct(used, deduct) {
  const coin = Number(used || 0)
  const amount = Number(deduct || 0)
  if (coin <= 0 && amount <= 0) {
    return '-'
  }
  if (amount > 0) {
    return `${coin}币 / -¥${amount}`
  }
  return `${coin}币`
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderNo: filters.orderNo || undefined,
    goodsName: filters.goodsName || undefined,
    userPhone: filters.userPhone || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
    deliveryType: filters.deliveryType === '' ? undefined : Number(filters.deliveryType),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getMallOrderPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载订单列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { orderNo: '', goodsName: '', userPhone: '', status: '', deliveryType: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getMallOrderInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载订单详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openShip(row) {
  Object.assign(shipForm, {
    id: row.id,
    orderNo: row.orderNo,
    expressCompany: row.expressCompany || '',
    expressNo: row.expressNo || '',
  })
  shipVisible.value = true
}

async function handleShip() {
  const valid = await validateForm(shipFormRef)
  if (!valid) return
  shipLoading.value = true
  try {
    await shipMallOrderApi({
      id: shipForm.id,
      expressCompany: shipForm.expressCompany,
      expressNo: shipForm.expressNo,
    })
    showSuccess('发货成功')
    shipVisible.value = false
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '发货失败')
  } finally {
    shipLoading.value = false
  }
}

function canShip(row) {
  return row.status === 1 && row.deliveryType === 1
}

function canViewLogistics(row) {
  return (row.status === 2 || row.status === 3) && row.expressNo
}

function openLogistics(row) {
  if (!row?.id) return
  router.push({
    path: '/business/logistics-detail',
    query: { type: 'order', id: row.id },
  })
}

onMounted(loadData)

useOrderRouteDetailOpener({
  openDetail,
  getInfoById: getMallOrderInfoApi,
  searchPage: getMallOrderPageApi,
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>商城订单</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="精确匹配订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="商品名称">
        <el-input v-model="filters.goodsName" clearable placeholder="商品名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.status" clearable placeholder="全部状态">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="配送方式">
        <el-select v-model="filters.deliveryType" clearable placeholder="全部方式">
          <el-option label="快递配送" :value="1" />
          <el-option label="放入赏袋" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无订单">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单号" min-width="180">
        <template #default="{ row }">
          <OrderNoLink type="mall" :id="row.id" :order-no="row.orderNo" />
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机" min-width="130" />
      <el-table-column prop="goodsName" label="商品名称" min-width="160" />
      <el-table-column prop="quantity" label="数量" width="70" />
      <el-table-column prop="goodsAmount" label="商品金额" width="100" />
      <el-table-column prop="freightAmount" label="运费" width="80" />
      <el-table-column prop="couponAmount" label="优惠" width="80" />
      <el-table-column label="PLUS抵扣" width="110">
        <template #default="{ row }">
          {{ formatPlusCoinDeduct(row.plusCoinUsed, row.plusCoinDeduct) }}
        </template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付" width="90" />
      <el-table-column prop="deliveryType" label="配送方式" width="110">
        <template #default="{ row }">{{ formatDeliveryType(row.deliveryType) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag>{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="expressCompany" label="物流公司" min-width="120" />
      <el-table-column prop="expressNo" label="物流单号" min-width="150" />
      <el-table-column prop="createTime" label="下单时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('mall:order:info')" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="canViewLogistics(row)" link type="primary" @click="openLogistics(row)">查看物流</el-button>
            <el-button
              v-if="isAuth('mall:order:ship') && canShip(row)"
              link
              type="success"
              @click="openShip(row)"
            >
              发货
            </el-button>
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

    <AppDialog v-model="detailVisible" title="订单详情" width="760px" :loading="detailLoading" @confirm="detailVisible = false">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="订单号">
          <OrderNoLink type="mall" :id="detailData.id" :order-no="detailData.orderNo" />
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="用户手机">{{ detailData.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detailData.goodsName }}</el-descriptions-item>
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
        <el-descriptions-item label="购买数量">{{ detailData.quantity }}</el-descriptions-item>
        <el-descriptions-item label="商品单价">{{ detailData.price }}</el-descriptions-item>
        <el-descriptions-item label="商品金额">{{ detailData.goodsAmount }}</el-descriptions-item>
        <el-descriptions-item label="运费">{{ detailData.freightAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠券抵扣">{{ detailData.couponAmount }}</el-descriptions-item>
        <el-descriptions-item label="PLUS币抵扣">
          {{ formatPlusCoinDeduct(detailData.plusCoinUsed, detailData.plusCoinDeduct) }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">{{ detailData.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="配送方式">{{ formatDeliveryType(detailData.deliveryType) }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detailData.payType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.addressSnapshot || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买家备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流公司">{{ detailData.expressCompany || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ detailData.expressNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.shipTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatDateTime(detailData.finishTime) }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detailData && canViewLogistics(detailData)" class="detail-actions">
        <el-button type="primary" plain @click="openLogistics(detailData)">查看物流</el-button>
      </div>
    </AppDialog>

    <AppDialog v-model="shipVisible" title="订单发货" width="520px" :loading="shipLoading" @confirm="handleShip">
      <el-form ref="shipFormRef" :model="shipForm" :rules="shipRules" label-width="100px">
        <el-form-item label="订单号">
          <el-input v-model="shipForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="物流公司" prop="expressCompany">
          <el-input v-model="shipForm.expressCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号" prop="expressNo">
          <el-input v-model="shipForm.expressNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.detail-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

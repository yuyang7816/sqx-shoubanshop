<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import {
  getCabinetDeliveryInfoApi,
  getCabinetDeliveryPageApi,
  shipCabinetDeliveryApi,
} from '@/api/modules/cabinet-delivery'
import { useOrderRouteDetailOpener } from '@/composables/useRouteDetailOpener'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'
import { isAuth, resolveMediaUrl, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const router = useRouter()
const detailVisible = ref(false)
const shipVisible = ref(false)
const detailLoading = ref(false)
const shipLoading = ref(false)
const shipFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const statusOptions = [
  { label: '待处理', value: 0 },
  { label: '已发货', value: 1 },
  { label: '已完成', value: 2 },
]

const goodsTypeLabelMap = { 1: '现货', 2: '预售' }
const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  applyNo: '',
  userPhone: '',
  status: '',
})

const shipForm = reactive({
  id: null,
  applyNo: '',
  expressCompany: '',
  expressNo: '',
})

const shipRules = {
  expressCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  expressNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }],
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatGoodsType(type) {
  return goodsTypeLabelMap[type] ?? type ?? '-'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    applyNo: filters.applyNo || undefined,
    userPhone: filters.userPhone || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getCabinetDeliveryPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载发货申请失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { applyNo: '', userPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getCabinetDeliveryInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载发货详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openShip(row) {
  Object.assign(shipForm, {
    id: row.id,
    applyNo: row.applyNo,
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
    await shipCabinetDeliveryApi({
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
  return row.readyToShip && row.status === 0
}

function canViewLogistics(row) {
  return !!row?.canViewLogistics || ((row?.status === 1 || row?.status === 2) && row?.expressNo)
}

function openLogistics(row) {
  if (!row?.id) return
  router.push({
    path: '/business/logistics-detail',
    query: { type: 'delivery', id: row.id },
  })
}

onMounted(loadData)

useOrderRouteDetailOpener({
  openDetail,
  getInfoById: getCabinetDeliveryInfoApi,
  searchPage: getCabinetDeliveryPageApi,
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>赏袋发货管理</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="申请单号">
        <el-input v-model="filters.applyNo" clearable placeholder="精确匹配申请单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="申请状态">
        <el-select v-model="filters.status" clearable placeholder="全部状态">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无发货申请">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="applyNo" label="申请单号" min-width="180">
        <template #default="{ row }">
          <OrderNoLink type="cabinetDelivery" :id="row.id" :order-no="row.applyNo" />
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="itemCount" label="赏品件数" width="90" />
      <el-table-column prop="itemNamesText" label="赏品清单" min-width="160" />
      <el-table-column prop="addressText" label="收货地址" min-width="180" />
      <el-table-column prop="freightAmount" label="运费" width="80" />
      <el-table-column prop="cashPayAmount" label="现金应付" width="90" />
      <el-table-column prop="plusCoinUsed" label="PLUS币" width="80" />
      <el-table-column prop="needPayFreight" label="需付运费" width="90">
        <template #default="{ row }">{{ row.needPayFreight ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="readyToShip" label="可发货" width="80">
        <template #default="{ row }">
          <el-tag :type="row.readyToShip ? 'success' : 'info'">{{ row.readyToShip ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag>{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="expressCompany" label="物流公司" min-width="120" />
      <el-table-column prop="expressNo" label="物流单号" min-width="150" />
      <el-table-column prop="createTime" label="申请时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="shipTime" label="发货时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('mall:delivery:info')" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="canViewLogistics(row)" link type="primary" @click="openLogistics(row)">查看物流</el-button>
            <el-button
              v-if="isAuth('mall:delivery:ship') && canShip(row)"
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

    <AppDialog v-model="detailVisible" title="发货申请详情" width="800px" :loading="detailLoading" @confirm="detailVisible = false">
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="申请单号">
            <OrderNoLink type="cabinetDelivery" :id="detailData.id" :order-no="detailData.applyNo" />
          </el-descriptions-item>
          <el-descriptions-item label="状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
          <el-descriptions-item label="用户">
            <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
          </el-descriptions-item>
          <el-descriptions-item label="用户手机">{{ detailData.userPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="赏品件数">{{ detailData.itemCount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="运费">{{ detailData.freightAmount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="需付运费">{{ detailData.needPayFreight ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="现金应付">{{ detailData.cashPayAmount ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="已用PLUS币">{{ detailData.plusCoinUsed ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="PLUS币抵扣">{{ detailData.plusCoinDeduct ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="可发货">{{ detailData.readyToShip ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ detailData.addressText || detailData.addressSnapshot || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ detailData.expressCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ detailData.expressNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.shipTime) }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">赏品明细</el-divider>
        <el-table :data="detailData.items || []" border empty-text="暂无赏品明细">
          <el-table-column prop="name" label="赏品名称" min-width="140" />
          <el-table-column prop="imageUrl" label="图片" width="90">
            <template #default="{ row }">
              <el-image
                v-if="row.imageUrl"
                :src="resolveMediaUrl(row.imageUrl)"
                fit="cover"
                style="width: 48px; height: 48px"
                :preview-src-list="[resolveMediaUrl(row.imageUrl)]"
              />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="goodsType" label="类型" width="80">
            <template #default="{ row }">{{ formatGoodsType(row.goodsType) }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="110">
            <template #default="{ row }">{{ formatStatus(row.status) }}</template>
          </el-table-column>
        </el-table>
        <div v-if="detailData && canViewLogistics(detailData)" class="detail-actions">
          <el-button type="primary" plain @click="openLogistics(detailData)">查看物流</el-button>
        </div>
      </template>
    </AppDialog>

    <AppDialog v-model="shipVisible" title="赏袋发货" width="520px" :loading="shipLoading" @confirm="handleShip">
      <el-form ref="shipFormRef" :model="shipForm" :rules="shipRules" label-width="100px">
        <el-form-item label="申请单号">
          <el-input v-model="shipForm.applyNo" disabled />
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

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { getPrizeDrawOrderInfoApi, getPrizeDrawOrderPageApi } from '@/api/modules/prize-draw'
import { useOrderRouteDetailOpener } from '@/composables/useRouteDetailOpener'
import { showError } from '@/utils/modal'
import { isAuth, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const filters = reactive({
  orderNo: '',
  drawType: '',
  status: '',
  packName: '',
  userPhone: '',
})

const drawTypeOptions = [
  { label: 'PLUS赏', value: 1 },
  { label: '一番赏', value: 2 },
]

const statusOptions = [
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已开奖', value: 2 },
  { label: '已取消', value: 3 },
]

const drawTypeLabelMap = Object.fromEntries(drawTypeOptions.map((item) => [item.value, item.label]))
const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

function formatDrawType(value) {
  return drawTypeLabelMap[value] ?? value ?? '-'
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatDuplicate(value) {
  return value === 1 ? '是' : '否'
}

function formatChoice(value) {
  if (value === 1) return '购买入袋'
  if (value === 2) return '入魔王柜'
  return '-'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderNo: filters.orderNo || undefined,
    drawType: filters.drawType === '' ? undefined : Number(filters.drawType),
    status: filters.status === '' ? undefined : Number(filters.status),
    packName: filters.packName || undefined,
    userPhone: filters.userPhone || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getPrizeDrawOrderPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载抽奖订单失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { orderNo: '', drawType: '', status: '', packName: '', userPhone: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getPrizeDrawOrderInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载订单详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadData)

useOrderRouteDetailOpener({
  openDetail,
  getInfoById: getPrizeDrawOrderInfoApi,
  searchPage: getPrizeDrawOrderPageApi,
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>抽奖订单</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="精确匹配订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="抽奖类型">
        <el-select v-model="filters.drawType" clearable placeholder="全部">
          <el-option v-for="item in drawTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="套系名称">
        <el-input v-model="filters.packName" clearable placeholder="套系名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无抽奖订单">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单号" min-width="180">
        <template #default="{ row }">
          <OrderNoLink type="prizeDraw" :id="row.id" :order-no="row.orderNo" />
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="手机号" width="130" />
      <el-table-column prop="drawType" label="抽奖类型" width="100">
        <template #default="{ row }">{{ formatDrawType(row.drawType) }}</template>
      </el-table-column>
      <el-table-column prop="packName" label="套系名称" min-width="140" />
      <el-table-column prop="boxNo" label="箱号" width="80">
        <template #default="{ row }">{{ row.boxNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column prop="drawCount" label="抽数" width="70" />
      <el-table-column prop="payAmount" label="支付金额" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">{{ formatStatus(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="payTime" label="支付时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button v-if="isAuth('prize:draw:list')" link type="primary" @click="openDetail(row)">详情</el-button>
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

    <AppDialog v-model="detailVisible" title="抽奖订单详情" width="760px" :loading="detailLoading" @confirm="detailVisible = false">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="订单号">
          <OrderNoLink type="prizeDraw" :id="detailData.id" :order-no="detailData.orderNo" />
        </el-descriptions-item>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
          <span v-if="detailData.userPhone"> / {{ detailData.userPhone }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="抽奖类型">{{ formatDrawType(detailData.drawType) }}</el-descriptions-item>
        <el-descriptions-item label="套系">{{ detailData.packName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="箱号">{{ detailData.boxNo ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="抽数">{{ detailData.drawCount }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">{{ detailData.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="detailData?.results?.length" class="result-block">
        <div class="result-title">开奖结果</div>
        <el-table :data="detailData.results" border size="small">
          <el-table-column prop="grade" label="赏等" width="80" />
          <el-table-column prop="prizeName" label="奖品名称" min-width="140" />
          <el-table-column prop="prizeImage" label="图片" width="90">
            <template #default="{ row }">
              <el-image v-if="row.prizeImage" :src="row.prizeImage" fit="cover" style="width: 48px; height: 48px" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="isDuplicate" label="重复赏" width="80">
            <template #default="{ row }">{{ formatDuplicate(row.isDuplicate) }}</template>
          </el-table-column>
          <el-table-column prop="userChoice" label="用户选择" width="100">
            <template #default="{ row }">{{ formatChoice(row.userChoice) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.result-block {
  margin-top: 16px;
}

.result-title {
  margin-bottom: 8px;
  font-weight: 600;
}
</style>

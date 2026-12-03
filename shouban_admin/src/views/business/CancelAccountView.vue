<script setup>
import { formatDateTime, formatDateTimeCell } from '@/utils/tool'
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import {
  getCancelAccountInfoApi,
  getCancelAccountPageApi,
  processCancelAccountApi,
} from '@/api/modules/cancel-account'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const route = useRoute()
const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const statusOptions = [
  { label: '冷静期中', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已驳回', value: 2 },
]

const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))
const statusTagMap = {
  0: 'warning',
  1: 'success',
  2: 'info',
}

const filters = reactive({
  userPhone: '',
  status: '',
})

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatCoolingEndTime(value) {
  return formatDateTime(value) || '-'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    userPhone: filters.userPhone || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getCancelAccountPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载注销申请失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { userPhone: '', status: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getCancelAccountInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleProcess(row, status) {
  const label = formatStatus(status)
  await confirmAction(`确认将该注销申请标记为「${label}」吗？`)
  await processCancelAccountApi({ id: row.id, status })
  showSuccess(`已标记为${label}`)
  loadData()
  if (detailData.value?.id === row.id) {
    detailData.value.status = status
  }
}

onMounted(() => {
  if (route.query.status !== undefined && route.query.status !== '') {
    filters.status = Number(route.query.status)
  }
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>账号注销管理</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="处理状态">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无注销申请">
      <el-table-column prop="id" label="申请ID" width="90" />
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机号" min-width="130" />
      <el-table-column prop="reason" label="注销说明" min-width="220" />
      <el-table-column prop="status" label="处理状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status] || 'info'">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="coolingEndTime" label="冷静期结束" min-width="170">
        <template #default="{ row }">
          {{ formatCoolingEndTime(row.coolingEndTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="processTime" label="处理时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right" class-name="table-actions-column">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              link
              type="success"
              @click="handleProcess(row, 1)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 0"
              link
              type="danger"
              @click="handleProcess(row, 2)"
            >
              驳回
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

    <AppDialog
      v-model="detailVisible"
      title="注销申请详情"
      width="680px"
      :loading="detailLoading"
      @confirm="detailVisible = false"
    >
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="申请ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="用户手机号">{{ detailData.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(detailData.applyTime) }}</el-descriptions-item>
        <el-descriptions-item label="冷静期结束">{{ formatCoolingEndTime(detailData.coolingEndTime) }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ formatDateTime(detailData.processTime) }}</el-descriptions-item>
        <el-descriptions-item label="注销说明" :span="2">
          <div class="reason-content">{{ detailData.reason || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.reason-content {
  max-height: 240px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import {
  deleteFeedbackApi,
  getFeedbackInfoApi,
  getFeedbackPageApi,
  updateFeedbackStatusApi,
} from '@/api/modules/feedback'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailData = ref(null)

const statusOptions = [
  { label: '待处理', value: 0 },
  { label: '已处理', value: 1 },
]

const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  userPhone: '',
  contact: '',
  status: '',
})

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    userPhone: filters.userPhone || undefined,
    contact: filters.contact || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getFeedbackPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载意见反馈失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { userPhone: '', contact: '', status: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getFeedbackInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载反馈详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleStatus(row, status) {
  const label = formatStatus(status)
  await confirmAction(`确认将反馈标记为「${label}」吗？`)
  await updateFeedbackStatusApi({ id: row.id, status })
  showSuccess(`已标记为${label}`)
  row.status = status
  if (detailData.value?.id === row.id) {
    detailData.value.status = status
  }
}

async function handleDelete(row) {
  await confirmAction('确认删除该条意见反馈吗？')
  await deleteFeedbackApi({ id: row.id })
  showSuccess('反馈已删除')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>意见反馈</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="联系方式">
        <el-input v-model="filters.contact" clearable placeholder="联系方式模糊搜索" @keyup.enter="handleSearch" />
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无意见反馈">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机号" min-width="130" />
      <el-table-column prop="contact" label="联系方式" min-width="130" />
      <el-table-column prop="content" label="反馈内容" min-width="220" />
      <el-table-column prop="status" label="处理状态" width="130">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('feedback:status')"
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="已处理"
            inactive-text="待处理"
            @change="(value) => handleStatus(row, value)"
          />
          <el-tag v-else :type="row.status === 1 ? 'success' : 'warning'">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('feedback:info')" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="isAuth('feedback:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      title="意见反馈详情"
      width="680px"
      :loading="detailLoading"
      @confirm="detailVisible = false"
    >
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="用户手机号">{{ detailData.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ detailData.contact || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容" :span="2">
          <div class="feedback-content">{{ detailData.content || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="detailData.deviceInfo" label="客户端信息" :span="2">
          <div class="feedback-content">{{ detailData.deviceInfo }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.feedback-content {
  max-height: 240px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>

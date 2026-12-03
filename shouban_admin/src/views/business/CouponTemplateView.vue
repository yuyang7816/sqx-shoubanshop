<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import { couponTemplateApi, updateCouponTemplateStatusApi } from '@/api/modules/coupon-template'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogLoading = ref(false)
const detailLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const detailData = ref(null)

const statusOptions = [
  { label: '停用', value: 0 },
  { label: '启用', value: 1 },
]

const receiveTypeOptions = [
  { label: '免费领取', value: 0 },
  { label: 'PLUS币兑换', value: 1 },
]

const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  name: '',
  status: '',
})

const form = reactive({
  name: '',
  amount: 0,
  threshold: 0,
  startTime: '',
  endTime: '',
  totalCount: 0,
  status: 1,
  receiveType: 0,
  coinCost: 0,
  dailyExchangeLimit: 0,
})

const rules = {
  name: [{ required: true, message: '请输入券名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入抵扣金额', trigger: 'blur' }],
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatReceiveType(type) {
  return receiveTypeOptions.find((item) => item.value === type)?.label ?? '免费领取'
}

function formatTotalCount(count) {
  return count === 0 ? '不限' : count
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    name: filters.name || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await couponTemplateApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载优惠券模板失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { name: '', status: '' })
  pageNum.value = 1
  loadData()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    name: '',
    amount: 0,
    threshold: 0,
    startTime: '',
    endTime: '',
    totalCount: 0,
    status: 1,
    receiveType: 0,
    coinCost: 0,
    dailyExchangeLimit: 0,
    ...initial,
  })
}

function openCreate() {
  editingId.value = null
  resetForm({ threshold: 0, totalCount: 0, status: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await couponTemplateApi.info(row.id)
    resetForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载券模板详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await couponTemplateApi.info(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载券模板详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await couponTemplateApi.update({ ...payload, id: editingId.value })
      showSuccess('券模板已更新')
    } else {
      await couponTemplateApi.save(payload)
      showSuccess('券模板已创建')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除券模板「${row.name}」吗？`)
  await couponTemplateApi.delete({ id: row.id })
  showSuccess('券模板已删除')
  loadData()
}

async function toggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updateCouponTemplateStatusApi({ id: row.id, status: nextStatus })
  showSuccess(nextStatus === 1 ? '已启用' : '已停用')
  row.status = nextStatus
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>优惠券模板</strong>
        <el-button v-if="isAuth('coupon:template:save')" type="primary" @click="openCreate">新增券模板</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="券名称">
        <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无券模板">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="券名称" min-width="140" />
      <el-table-column prop="amount" label="抵扣金额" width="100" />
      <el-table-column prop="threshold" label="使用门槛" width="100" />
      <el-table-column prop="receiveType" label="领取方式" width="110">
        <template #default="{ row }">{{ formatReceiveType(row.receiveType) }}</template>
      </el-table-column>
      <el-table-column prop="coinCost" label="PLUS币" width="90">
        <template #default="{ row }">{{ row.receiveType === 1 ? (row.coinCost || 0) : '-' }}</template>
      </el-table-column>
      <el-table-column prop="totalCount" label="发放总量" width="90">
        <template #default="{ row }">{{ formatTotalCount(row.totalCount) }}</template>
      </el-table-column>
      <el-table-column prop="receivedCount" label="已领取" width="80" />
      <el-table-column prop="startTime" label="开始时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="endTime" label="截止时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('coupon:template:update')"
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
            @change="() => toggleStatus(row)"
          />
          <el-tag v-else :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('coupon:template:info')" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="isAuth('coupon:template:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('coupon:template:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      v-model="dialogVisible"
      :title="editingId ? '编辑券模板' : '新增券模板'"
      width="640px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="抵扣金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="使用门槛">
          <el-input-number v-model="form.threshold" :min="0" :precision="2" />
          <span class="form-tip">满多少可用，0 表示无门槛</span>
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.totalCount" :min="0" />
          <span class="form-tip">0 表示不限量</span>
        </el-form-item>
        <el-form-item label="领取方式">
          <el-select v-model="form.receiveType">
            <el-option v-for="item in receiveTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.receiveType === 1" label="兑换PLUS币">
          <el-input-number v-model="form.coinCost" :min="1" />
        </el-form-item>
        <el-form-item v-if="form.receiveType === 1" label="每日上限">
          <el-input-number v-model="form.dailyExchangeLimit" :min="0" />
          <span class="form-tip">0 表示不限</span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="可领取开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="可领取/使用截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="editingId" label="状态">
          <StatusSwitch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
          />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="detailVisible" title="券模板详情" width="680px" :loading="detailLoading" @confirm="detailVisible = false">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="券名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="抵扣金额">{{ detailData.amount }}</el-descriptions-item>
        <el-descriptions-item label="使用门槛">{{ detailData.threshold ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="发放总量">{{ formatTotalCount(detailData.totalCount) }}</el-descriptions-item>
        <el-descriptions-item label="已领取">{{ detailData.receivedCount ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(detailData.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(detailData.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(detailData.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.form-tip {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>

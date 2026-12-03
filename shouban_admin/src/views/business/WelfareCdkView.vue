<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import { welfareCdkApi } from '@/api/modules/welfare-cdk'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)

const rewardTypeOptions = [
  { label: 'PLUS币', value: 1 },
  { label: '转盘次数', value: 2 },
  { label: '优惠券', value: 3 },
]

const statusOptions = [
  { label: '停用', value: 0 },
  { label: '启用', value: 1 },
]

const rewardTypeLabelMap = Object.fromEntries(rewardTypeOptions.map((item) => [item.value, item.label]))
const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  code: '',
  status: '',
})

const form = reactive({
  code: '',
  rewardType: 1,
  rewardValue: '',
  totalCount: 100,
  usedCount: 0,
  startTime: '',
  endTime: '',
  status: 1,
})

const rules = {
  code: [{ required: true, message: '请输入 CDK 兑换码', trigger: 'blur' }],
  rewardType: [{ required: true, message: '请选择奖励类型', trigger: 'change' }],
  rewardValue: [{ required: true, message: '请输入奖励数值', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }],
}

function formatRewardType(value) {
  return rewardTypeLabelMap[value] ?? value ?? '-'
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function rewardValueHint(type) {
  if (type === 1) return 'PLUS币数量，如 100'
  if (type === 2) return '转盘次数，如 1'
  if (type === 3) return '优惠券模板 ID'
  return '奖励数值'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    code: filters.code || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await welfareCdkApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载 CDK 列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { code: '', status: '' })
  pageNum.value = 1
  loadData()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    code: '',
    rewardType: 1,
    rewardValue: '',
    totalCount: 100,
    usedCount: 0,
    startTime: '',
    endTime: '',
    status: 1,
    ...initial,
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await welfareCdkApi.info(row.id)
    resetForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载 CDK 详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await welfareCdkApi.update({ ...payload, id: editingId.value })
      showSuccess('CDK 已更新')
    } else {
      await welfareCdkApi.save(payload)
      showSuccess('CDK 已创建')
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
  await confirmAction(`确认删除 CDK「${row.code}」吗？`)
  await welfareCdkApi.delete({ id: row.id })
  showSuccess('CDK 已删除')
  loadData()
}

async function toggleStatus(row, status) {
  await welfareCdkApi.update({
    ...row,
    id: row.id,
    status,
  })
  showSuccess(status === 1 ? 'CDK 已启用' : 'CDK 已停用')
  row.status = status
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>CDK 管理</strong>
        <el-button v-if="isAuth('welfare:cdk:save')" type="primary" @click="openCreate">新增 CDK</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="兑换码">
        <el-input v-model="filters.code" clearable placeholder="精确匹配兑换码" @keyup.enter="handleSearch" />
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无 CDK">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="code" label="兑换码" min-width="140" />
      <el-table-column prop="rewardType" label="奖励类型" width="100">
        <template #default="{ row }">{{ formatRewardType(row.rewardType) }}</template>
      </el-table-column>
      <el-table-column prop="rewardValue" label="奖励数值" width="100" />
      <el-table-column prop="totalCount" label="发放总量" width="90" />
      <el-table-column prop="usedCount" label="已兑换" width="90" />
      <el-table-column prop="startTime" label="生效时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="endTime" label="失效时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('welfare:cdk:update')"
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
            @change="(value) => toggleStatus(row, value)"
          />
          <el-tag v-else :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('welfare:cdk:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('welfare:cdk:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑 CDK' : '新增 CDK'"
      width="640px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="兑换码" prop="code">
          <el-input v-model="form.code" maxlength="50" :disabled="!!editingId" placeholder="如 DEMO2026" />
        </el-form-item>
        <el-form-item label="奖励类型" prop="rewardType">
          <el-select v-model="form.rewardType">
            <el-option v-for="item in rewardTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖励数值" prop="rewardValue">
          <el-input v-model="form.rewardValue" :placeholder="rewardValueHint(form.rewardType)" />
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择生效时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="失效时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择失效时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

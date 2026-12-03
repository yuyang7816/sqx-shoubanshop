<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import { mallCategoryApi } from '@/api/modules/mall-category'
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

const statusOptions = [
  { label: '隐藏', value: 0 },
  { label: '展示', value: 1 },
]

const filters = reactive({
  name: '',
  status: '',
})

const form = reactive({
  name: '',
  code: '',
  sort: 0,
  status: 1,
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入分类编码', trigger: 'blur' }],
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
    const data = await mallCategoryApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载分类列表失败')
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
    code: '',
    sort: 0,
    status: 1,
    ...initial,
  })
}

function openCreate() {
  editingId.value = null
  resetForm({ sort: 0, status: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await mallCategoryApi.info(row.id)
    resetForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载分类信息失败')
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
    const payload = {
      name: form.name.trim(),
      code: form.code.trim(),
      sort: form.sort,
      status: form.status,
    }
    if (editingId.value) {
      await mallCategoryApi.update({ ...payload, id: editingId.value })
      showSuccess('分类已更新')
    } else {
      await mallCategoryApi.save(payload)
      showSuccess('分类已创建')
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
  await confirmAction(`确认删除分类「${row.name}」吗？`)
  await mallCategoryApi.delete({ id: row.id })
  showSuccess('分类已删除')
  loadData()
}

async function handleStatusChange(row, nextStatus) {
  const prev = row.status
  row.status = nextStatus
  try {
    await mallCategoryApi.update({
      id: row.id,
      name: row.name,
      code: row.code,
      sort: row.sort,
      status: nextStatus,
    })
    showSuccess(nextStatus === 1 ? '已设为展示' : '已设为隐藏')
  } catch (error) {
    row.status = prev
    showError(error?.msg || error?.message || '状态更新失败')
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>商品分类</strong>
        <el-button v-if="isAuth('mall:category:save')" type="primary" @click="openCreate">新增分类</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="分类名称">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无分类">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" min-width="200" />
      <el-table-column prop="code" label="分类编码" min-width="140" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="status" label="是否展示" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('mall:category:update')"
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="展示"
            inactive-text="隐藏"
            @change="(value) => handleStatusChange(row, value)"
          />
          <span v-else>{{ row.status === 1 ? '展示' : '隐藏' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="120" fixed="right" class-name="table-actions-column">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('mall:category:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('mall:category:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑分类' : '新增分类'"
      width="520px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit placeholder="如：手办雕像" />
        </el-form-item>
        <el-form-item label="分类编码" prop="code">
          <el-input
            v-model="form.code"
            maxlength="50"
            show-word-limit
            :disabled="!!editingId"
            placeholder="如：figure，创建后不可修改"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="是否展示">
          <StatusSwitch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="展示"
            inactive-text="隐藏"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

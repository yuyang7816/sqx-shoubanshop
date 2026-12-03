<script setup>
import { formatDateTimeCell } from '@/utils/tool'
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import PageCard from '@/components/common/PageCard.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { useUserDetailDrawer } from '@/composables/useUserDetailDrawer'
import { deleteAppUserApi, getAppUserInfo, getAppUserPage, updateAppUserApi } from '@/api/modules/app-user'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const { openUserDetail } = useUserDetailDrawer()

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)

function formatPlusCoin(value) {
  const amount = Number(value)
  if (!Number.isFinite(amount) || amount <= 0) {
    return '0'
  }
  return Number.isInteger(amount) ? String(amount) : amount.toFixed(2)
}

const filters = reactive({
  username: '',
  phone: '',
  status: '',
})

const form = reactive({
  userId: null,
  userName: '',
  phone: '',
  status: 1,
})

const rules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await getAppUserPage({
      page: pageNum.value,
      limit: pageSize.value,
      username: filters.username || undefined,
      phone: filters.phone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { username: '', phone: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openDetail(row, tab = 'overview') {
  openUserDetail(row.userId, tab)
}

async function openEdit(row) {
  editingId.value = row.userId
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await getAppUserInfo(row.userId)
    Object.assign(form, {
      userId: data.userId,
      userName: data.userName,
      phone: data.phone,
      status: data.status,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户失败')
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
    await updateAppUserApi({
      userId: form.userId,
      userName: form.userName,
      phone: form.phone,
      status: form.status,
    })
    showSuccess('用户已更新')
    dialogVisible.value = false
    loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function toggleStatus(row, status) {
  await updateAppUserApi({
    userId: row.userId,
    userName: row.userName,
    phone: row.phone,
    status,
  })
  showSuccess(status === 1 ? '用户已恢复正常' : '用户已禁用')
  row.status = status
}

async function handleDelete(row) {
  await confirmAction(`确认删除用户“${row.userName || row.phone}”吗？`)
  await deleteAppUserApi({ userId: row.userId })
  showSuccess('用户已删除')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageCard>
    <template #header>
      <div class="card-header">
        <strong>C端用户</strong>
        <span class="card-header__hint">点击用户名在右侧查看详情；操作列可直达福利资产调整</span>
      </div>
    </template>
    <el-form :inline="true" class="search-grid">
      <el-form-item label="用户名">
        <el-input v-model="filters.username" clearable placeholder="用户名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userId" label="ID" min-width="80" />
      <el-table-column prop="userName" label="用户名" min-width="140">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column label="一级PLUS币" width="100">
        <template #default="{ row }">{{ formatPlusCoin(row.level1PlusCoin) }}</template>
      </el-table-column>
      <el-table-column label="二级PLUS币" width="100">
        <template #default="{ row }">{{ formatPlusCoin(row.level2PlusCoin) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="120">
        <template #default="{ row }">
          <StatusSwitch
            :model-value="row.status"
            :active-value="1"
            :inactive-value="2"
            active-text="正常"
            inactive-text="禁用"
            @change="(value) => toggleStatus(row, value)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="180" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="warning" @click="openDetail(row, 'welfare')">福利调整</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
    <AppDialog v-model="dialogVisible" title="编辑用户" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="用户名" prop="userName">
          <el-input v-model="form.userName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
    </AppDialog>
  </PageCard>
</template>

<style scoped>
.card-header__hint {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
</style>

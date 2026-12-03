<script setup>
import { reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import AppDialog from '@/components/common/AppDialog.vue'
import { updateUserWalletAmountApi, buildUserWalletUpdateAmountPayload, userWalletApi } from '@/api/modules/user-wallet'
import { showError, showSuccess } from '@/utils/modal'

const crudRef = ref()
const amountDialogVisible = ref(false)
const amountLoading = ref(false)
const amountForm = reactive({ userId: null, amount: 0, direction: 1, title: '', description: '' })

function buildUpdateAmountPayload(form) {
  return buildUserWalletUpdateAmountPayload(form)
}

const filterDefaults = {
  userPhone: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  { prop: 'amount', label: '余额', minWidth: 120 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

function openAmount(row) {
  Object.assign(amountForm, { userId: row.userId, amount: 0, direction: 1, title: '系统调整', description: '' })
  amountDialogVisible.value = true
}

async function submitAmount() {
  if (!amountForm.userId) {
    showError('未找到用户 ID')
    return
  }
  if (!amountForm.amount || amountForm.amount <= 0) {
    showError('请输入有效金额')
    return
  }
  amountLoading.value = true
  try {
    await updateUserWalletAmountApi(buildUpdateAmountPayload(amountForm))
    showSuccess('余额已调整')
    amountDialogVisible.value = false
    crudRef.value?.loadData()
  } finally {
    amountLoading.value = false
  }
}
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="用户钱包"
    :api="userWalletApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    :create-defaults="{ amount: 0 }"
    show-detail
    :show-edit="false"
  >
    <template #filters="{ filters }">
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" />
      </el-form-item>
    </template>
    <template #actions="{ row }">
      <el-button link type="warning" @click="openAmount(row)">调额</el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="余额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
    </template>
  </CrudPage>
  <AppDialog v-model="amountDialogVisible" title="调整余额" :loading="amountLoading" @confirm="submitAmount">
    <el-form :model="amountForm" label-width="110px">
      <el-form-item label="金额"><el-input-number v-model="amountForm.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="方向">
        <el-select v-model="amountForm.direction">
          <el-option label="收入" :value="1" />
          <el-option label="支出" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="amountForm.title" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="amountForm.description" type="textarea" :rows="3" /></el-form-item>
    </el-form>
  </AppDialog>
</template>

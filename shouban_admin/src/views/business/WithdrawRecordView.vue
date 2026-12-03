<script setup>
import { ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { confirmWithdrawRecordApi, withdrawRecordApi } from '@/api/modules/withdraw-record'
import { labelOf, withdrawAccountTypeMap, withdrawStatusMap } from '@/constants/enumLabels'
import { isWechatWithdrawAccount, withdrawAccountTypeOptions } from '@/utils/detailField'
import { showSuccess } from '@/utils/modal'
import { resolveMediaUrl, formatDateTime } from '@/utils/tool'

const crudRef = ref()

const statusOptions = [
  { label: '发起提现', value: 1 },
  { label: '提现成功', value: 2 },
  { label: '拒绝提现', value: 3 },
]

const filterDefaults = {
  userPhone: '',
  status: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  { prop: 'amount', label: '提现金额', width: 100 },
  { prop: 'actualAmount', label: '到账金额', width: 100 },
  { type: 'enum', prop: 'accountType', label: '账户类型', width: 100, options: withdrawAccountTypeOptions },
  { type: 'enum', prop: 'status', label: '状态', width: 100, options: statusOptions },
  { prop: 'createTime', label: '申请时间', minWidth: 180 },
]

function getWithdrawAccount(data) {
  return data?.withdrawalAccount || null
}

function getAccountName(data) {
  return getWithdrawAccount(data)?.accountName || '-'
}

function getAccountNumber(data) {
  return getWithdrawAccount(data)?.accountNumber || '-'
}

function getQrImage(data) {
  const url = getAccountNumber(data)
  return isWechatWithdrawAccount(data?.accountType) ? resolveMediaUrl(url) : ''
}

async function confirmRow(row) {
  await confirmWithdrawRecordApi({ id: row.id })
  showSuccess('提现已确认')
  crudRef.value?.loadData()
}
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="提现记录"
    :api="withdrawRecordApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    :create-defaults="{ amount: 0, status: 1, accountType: 1 }"
    show-detail
    detail-width="820px"
    :show-create="false"
  >
    <template #filters="{ filters }">
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" @keyup.enter="crudRef?.loadData()" />
      </el-form-item>
      <el-form-item label="提现状态">
        <el-select v-model="filters.status" clearable placeholder="全部状态">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="row.status === 1" link type="success" @click="confirmRow(row)">确认</el-button>
    </template>
    <template #detail="{ data }">
      <el-descriptions v-if="data" :column="2" border>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="data.userId" :name="data.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="用户手机">{{ data.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="ID">{{ data.id }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ labelOf(withdrawStatusMap, data.status) }}</el-descriptions-item>
        <el-descriptions-item label="提现金额">{{ data.amount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="到账金额">{{ data.actualAmount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="手续费">{{ data.serviceFee ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="账户类型">{{ labelOf(withdrawAccountTypeMap, data.accountType) }}</el-descriptions-item>
        <el-descriptions-item label="账户名称">{{ getAccountName(data) }}</el-descriptions-item>
        <el-descriptions-item v-if="isWechatWithdrawAccount(data.accountType)" label="微信收款码" :span="2">
          <el-image
            v-if="getQrImage(data)"
            :src="getQrImage(data)"
            fit="contain"
            :preview-src-list="[getQrImage(data)]"
            class="withdraw-qr-image"
          />
          <span v-else class="text-muted">用户未绑定微信收款码</span>
        </el-descriptions-item>
        <el-descriptions-item v-else label="支付宝账号" :span="2">{{ getAccountNumber(data) }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(data.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="转账时间">{{ formatDateTime(data.withdrawTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="data.reason" label="拒绝理由" :span="2">{{ data.reason }}</el-descriptions-item>
      </el-descriptions>
    </template>
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="账户类型">
        <el-select v-model="form.accountType">
          <el-option v-for="item in withdrawAccountTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="拒绝理由"><el-input v-model="form.reason" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>

<style scoped>
.withdraw-qr-image {
  width: 180px;
  height: 180px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  background: #fff;
}

.text-muted {
  color: var(--el-text-color-secondary);
}
</style>

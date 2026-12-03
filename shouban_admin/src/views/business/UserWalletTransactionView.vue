<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'

const statusOptions = [
  { label: '待处理', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 },
  { label: '失败', value: 4 },
]

const directionOptions = [
  { label: '收入', value: 1 },
  { label: '支出', value: 2 },
]

const filterDefaults = {
  userPhone: '',
  status: '',
  transactionType: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  { prop: 'title', label: '标题', minWidth: 140 },
  { prop: 'amount', label: '金额', width: 100 },
  { prop: 'transactionType', label: '交易类型', width: 100 },
  { type: 'enum', prop: 'direction', label: '方向', width: 80, options: directionOptions },
  { type: 'enum', prop: 'status', label: '状态', width: 80, options: statusOptions },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="钱包流水"
    :api="userWalletTransactionApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    :create-defaults="{ transactionType: 1, direction: 1, bizType: 1, status: 2, amount: 0 }"
    show-detail
    :detail-extra-fields="[
      { key: 'description', label: '描述', span: 2, type: 'textarea' },
      { key: 'bizType', label: '业务类型' },
      { key: 'bizId', label: '业务ID' },
    ]"
  >
    <template #filters="{ filters }">
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" />
      </el-form-item>
      <el-form-item label="交易类型">
        <el-input-number v-model="filters.transactionType" :min="1" controls-position="right" placeholder="全部" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部状态">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="交易类型"><el-input-number v-model="form.transactionType" :min="1" /></el-form-item>
      <el-form-item label="方向">
        <el-select v-model="form.direction">
          <el-option v-for="item in directionOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="业务类型"><el-input-number v-model="form.bizType" :min="1" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>

<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { withdrawalAccountApi } from '@/api/modules/withdrawal-account'
import { labelOf, withdrawalAccountTypeMap } from '@/constants/enumLabels'
import { isWechatWithdrawAccount, withdrawAccountTypeOptions } from '@/utils/detailField'
import { resolveMediaUrl, formatDateTime } from '@/utils/tool'

const typeOptions = withdrawAccountTypeOptions

const filterDefaults = {
  userPhone: '',
  accountName: '',
  accountNumber: '',
  type: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  { prop: 'accountName', label: '账户名称', minWidth: 140 },
  { prop: 'accountNumber', label: '账号/收款码', minWidth: 160 },
  { type: 'enum', prop: 'type', label: '类型', width: 100, options: typeOptions },
]

function getQrImage(data) {
  if (!isWechatWithdrawAccount(data?.type)) return ''
  return resolveMediaUrl(data?.accountNumber)
}
</script>

<template>
  <CrudPage
    title="提现账户"
    :api="withdrawalAccountApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    :create-defaults="{ type: 1 }"
    show-detail
    detail-width="760px"
  >
    <template #filters="{ filters }">
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" />
      </el-form-item>
      <el-form-item label="账户名称">
        <el-input v-model="filters.accountName" clearable placeholder="模糊搜索" />
      </el-form-item>
      <el-form-item label="账号">
        <el-input v-model="filters.accountNumber" clearable placeholder="精确匹配" />
      </el-form-item>
      <el-form-item label="账户类型">
        <el-select v-model="filters.type" clearable placeholder="全部类型">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>

    <template #column-accountNumber="{ row }">
      <template v-if="isWechatWithdrawAccount(row.type)">
        <el-image
          v-if="getQrImage(row)"
          :src="getQrImage(row)"
          fit="contain"
          :preview-src-list="[getQrImage(row)]"
          class="withdraw-qr-thumb"
        />
        <span v-else class="text-muted">未上传收款码</span>
      </template>
      <span v-else>{{ row.accountNumber || '-' }}</span>
    </template>

    <template #detail="{ data }">
      <el-descriptions v-if="data" :column="2" border>
        <el-descriptions-item label="用户">
          <UserNicknameLink :user-id="data.userId" :name="data.userName" />
        </el-descriptions-item>
        <el-descriptions-item label="用户手机">{{ data.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="ID">{{ data.id }}</el-descriptions-item>
        <el-descriptions-item label="账户类型">{{ labelOf(withdrawalAccountTypeMap, data.type) }}</el-descriptions-item>
        <el-descriptions-item label="账户名称">{{ data.accountName || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="isWechatWithdrawAccount(data.type)" label="微信收款码" :span="2">
          <el-image
            v-if="getQrImage(data)"
            :src="getQrImage(data)"
            fit="contain"
            :preview-src-list="[getQrImage(data)]"
            class="withdraw-qr-image"
          />
          <span v-else class="text-muted">用户未上传微信收款码</span>
        </el-descriptions-item>
        <el-descriptions-item v-else label="支付宝账号" :span="2">{{ data.accountNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(data.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(data.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </template>

    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="账户名称"><el-input v-model="form.accountName" /></el-form-item>
      <el-form-item label="账号"><el-input v-model="form.accountNumber" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

<style scoped>
.withdraw-qr-image {
  width: 200px;
  height: 200px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  background: #fff;
}

.withdraw-qr-thumb {
  width: 56px;
  height: 56px;
  border-radius: 6px;
  border: 1px solid var(--el-border-color-lighter);
  background: #fff;
}

.text-muted {
  color: var(--el-text-color-secondary);
}
</style>

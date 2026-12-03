<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { invitePlusCoinApi } from '@/api/modules/invite-plus-coin'

const levelOptions = [
  { label: '一级', value: 1 },
  { label: '二级', value: 2 },
]

const filterDefaults = {
  userPhone: '',
  level: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  {
    type: 'order',
    prop: 'orderId',
    label: '订单ID',
    width: 100,
    orderType: 'mall',
    idProp: 'orderId',
    useIdAsLabel: true,
  },
  { prop: 'amount', label: 'PLUS币', width: 100 },
  { type: 'enum', prop: 'level', label: '级别', width: 80, options: levelOptions },
  { type: 'enum', prop: 'bizType', label: '类型', width: 110, options: [
    { label: '邀请奖励', value: 5 },
    { label: '一级订单分佣', value: 11 },
    { label: '二级订单分佣', value: 12 },
  ] },
  { prop: 'remark', label: '说明', minWidth: 140 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="邀请PLUS币"
    :api="invitePlusCoinApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    show-detail
    :show-create="false"
    :show-edit="false"
    :show-delete="false"
    :detail-extra-fields="[
      { key: 'remark', label: '说明', span: 2, type: 'textarea' },
    ]"
  >
    <template #filters="{ filters }">
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="精确匹配手机号" />
      </el-form-item>
      <el-form-item label="邀请级别">
        <el-select v-model="filters.level" clearable placeholder="全部级别">
          <el-option v-for="item in levelOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>

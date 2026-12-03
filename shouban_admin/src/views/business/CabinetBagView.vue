<script setup>
import { formatDateTimeCell } from '@/utils/tool'
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { getCabinetBagPageApi } from '@/api/modules/cabinet-bag'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  userPhone: '',
  name: '',
  goodsType: '',
  source: '',
  status: '',
})

const goodsTypeOptions = [
  { label: '现货', value: 1 },
  { label: '预售', value: 2 },
]

const sourceOptions = [
  { label: '商城入袋', value: 1 },
  { label: 'PLUS赏', value: 2 },
  { label: '一番赏', value: 3 },
]

const statusOptions = [
  { label: '在袋', value: 0 },
  { label: '已申请发货', value: 1 },
  { label: '已入魔王柜', value: 2 },
  { label: '已发货', value: 3 },
]

const goodsTypeLabelMap = Object.fromEntries(goodsTypeOptions.map((item) => [item.value, item.label]))
const sourceLabelMap = Object.fromEntries(sourceOptions.map((item) => [item.value, item.label]))
const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

function formatGoodsType(value) {
  return goodsTypeLabelMap[value] ?? value ?? '-'
}

function formatSource(row) {
  return row.sourceName || (sourceLabelMap[row.source] ?? row.source ?? '-')
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    userPhone: filters.userPhone || undefined,
    name: filters.name || undefined,
    goodsType: filters.goodsType === '' ? undefined : Number(filters.goodsType),
    source: filters.source === '' ? undefined : Number(filters.source),
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getCabinetBagPageApi(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载赏袋数据失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { userPhone: '', name: '', goodsType: '', source: '', status: '' })
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>赏袋查询</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.userPhone" clearable placeholder="按手机号查询" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="赏品名称">
        <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="赏品类型">
        <el-select v-model="filters.goodsType" clearable placeholder="全部">
          <el-option v-for="item in goodsTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="来源">
        <el-select v-model="filters.source" clearable placeholder="全部">
          <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无赏袋记录">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userName" label="用户" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink :user-id="row.userId" :name="row.userName" />
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="手机号" width="130" />
      <el-table-column prop="name" label="赏品名称" min-width="160" />
      <el-table-column prop="imageUrl" label="图片" width="90">
        <template #default="{ row }">
          <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" style="width: 48px; height: 48px" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="goodsType" label="类型" width="80">
        <template #default="{ row }">{{ formatGoodsType(row.goodsType) }}</template>
      </el-table-column>
      <el-table-column prop="source" label="来源" width="100">
        <template #default="{ row }">{{ formatSource(row) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">{{ formatStatus(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="入袋时间" min-width="170" :formatter="formatDateTimeCell" />
    </el-table>

    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { mallGoodsApi } from '@/api/modules/mall-goods'
import BasePagination from '@/components/common/BasePagination.vue'
import { showError } from '@/utils/modal'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '从商品列表选择',
  },
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const selectedRows = ref([])
const tableRef = ref()

const filters = reactive({
  name: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await mallGoodsApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
      status: 1,
    })
    tableData.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    showError(error?.msg || error?.message || '加载商品列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.name = ''
  pageNum.value = 1
  loadData()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows || []
}

function closeDialog() {
  emit('update:modelValue', false)
}

function handleConfirm() {
  if (!selectedRows.value.length) {
    showError('请至少选择一个商品')
    return
  }
  emit('confirm', selectedRows.value.slice())
  closeDialog()
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) {
      selectedRows.value = []
      tableRef.value?.clearSelection?.()
      return
    }
    pageNum.value = 1
    filters.name = ''
    loadData()
  },
)
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    :title="title"
    width="min(960px, 96vw)"
    top="6vh"
    destroy-on-close
    append-to-body
    @close="closeDialog"
  >
    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="商品名称">
        <el-input
          v-model="filters.name"
          clearable
          placeholder="名称模糊搜索"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="tableData"
      border
      empty-text="暂无上架商品"
      row-key="id"
      max-height="420"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商品名称" min-width="180" />
      <el-table-column prop="imageUrl" label="主图" width="90">
        <template #default="{ row }">
          <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" style="width: 48px; height: 48px" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="售价" width="100" />
      <el-table-column prop="goodsType" label="类型" width="80">
        <template #default="{ row }">{{ row.goodsType === 2 ? '预售' : '现货' }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="90" />
    </el-table>

    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确认添加（{{ selectedRows.length }}）</el-button>
    </template>
  </el-dialog>
</template>

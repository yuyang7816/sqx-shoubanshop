<script setup>
import { computed, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import OrderNoLink from '@/components/common/OrderNoLink.vue'
import PageCard from '@/components/common/PageCard.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { useCrudPage } from '@/composables/useCrudPage'
import { showError } from '@/utils/modal'
import { validateForm } from '@/utils/form'
import {
  DETAIL_HIDDEN_KEYS,
  isImageUrl,
  parseImageList,
  resolveDetailLabel,
} from '@/utils/detailField'
import { formatDateTime, isDateTimeField, resolveMediaUrl } from '@/utils/tool'

const props = defineProps({
  title: { type: String, required: true },
  api: { type: Object, required: true },
  columns: { type: Array, required: true },
  idKey: { type: String, default: 'id' },
  createDefaults: { type: Object, default: () => ({}) },
  defaultQuery: { type: Object, default: () => ({}) },
  filterDefaults: { type: Object, default: null },
  showCreate: { type: Boolean, default: true },
  showDetail: { type: Boolean, default: false },
  showEdit: { type: Boolean, default: true },
  showDelete: { type: Boolean, default: true },
  detailWidth: { type: String, default: '760px' },
  detailExtraFields: { type: Array, default: () => [] },
  detailHiddenFields: { type: Array, default: () => [] },
})

const formRef = ref()
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref(null)

const {
  loading,
  dialogVisible,
  dialogLoading,
  tableData,
  total,
  pageNum,
  pageSize,
  editingId,
  form,
  filters,
  loadData,
  handleSearch,
  handleReset,
  openCreate,
  openEdit,
  submitForm,
  removeRow,
} = useCrudPage(props.api, {
  idKey: props.idKey,
  defaultQuery: props.defaultQuery,
  filterDefaults: props.filterDefaults,
})

const detailFields = computed(() => {
  const columnFields = props.columns
    .filter((column) => column.prop && column.type !== 'user')
    .map((column) => ({
      key: column.prop,
      label: column.label || resolveDetailLabel(column.prop),
      type: column.type,
      options: column.options,
      orderType: column.orderType,
      idProp: column.idProp,
      span: column.detailSpan,
    }))

  const knownKeys = new Set(columnFields.map((field) => field.key))
  const hiddenKeys = new Set([...DETAIL_HIDDEN_KEYS, ...props.detailHiddenFields])

  const extraFields = props.detailExtraFields
    .filter((field) => !knownKeys.has(field.key))
    .map((field) => ({
      ...field,
      label: field.label || resolveDetailLabel(field.key),
    }))

  return [...columnFields, ...extraFields].filter((field) => !hiddenKeys.has(field.key))
})

function handleCreate() {
  openCreate({ ...props.createDefaults })
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  await submitForm()
}

function getColumnBind(column) {
  const { type, userIdProp, options, ...bind } = column
  if (type === 'user') {
    return { ...bind, prop: column.prop || 'userName' }
  }
  if ((type === 'datetime' || isDateTimeField(column.prop)) && !column.formatter) {
    return { ...bind, formatter: (_row, _col, value) => formatDateTime(value) }
  }
  return bind
}

function formatEnum(value, options = []) {
  const hit = options.find((item) => item.value === value)
  return hit?.label ?? value ?? '-'
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  try {
    detailData.value = await props.api.info(row[props.idKey])
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function formatDetailValue(field, row) {
  const value = row?.[field.key]
  if (field.type === 'enum') return formatEnum(value, field.options)
  if (field.type === 'datetime' || isDateTimeField(field.key)) return formatDateTime(value)
  if (value === null || value === undefined || value === '') return '-'
  if (field.type === 'image' || field.type === 'images') return value
  if (typeof value === 'object') return '-'
  return value
}

function getDetailImages(field, row) {
  const value = row?.[field.key]
  if (field.type === 'image') {
    const url = resolveMediaUrl(value)
    return url ? [url] : []
  }
  if (field.type === 'images') {
    return parseImageList(value).map((item) => resolveMediaUrl(item)).filter(Boolean)
  }
  if (isImageUrl(value)) {
    const url = resolveMediaUrl(value)
    return url ? [url] : []
  }
  return []
}

function shouldRenderAsImage(field, row) {
  if (field.type === 'image' || field.type === 'images') return true
  return isImageUrl(row?.[field.key])
}

function getOrderDetailId(field, row) {
  const idProp = field.idProp || 'id'
  return row?.[idProp] ?? row?.id ?? null
}

defineExpose({ loadData, openDetail })
</script>

<template>
  <PageCard>
    <template #header>
      <div class="card-header">
        <strong>{{ title }}</strong>
        <el-button v-if="showCreate" type="primary" @click="handleCreate">新增</el-button>
      </div>
    </template>
    <el-form v-if="filterDefaults" :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <slot name="filters" :filters="filters" />
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>
    <slot name="toolbar" :load-data="loadData" />
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column
        v-for="column in columns"
        :key="column.prop || column.label"
        v-bind="getColumnBind(column)"
      >
        <template v-if="$slots[`column-${column.prop}`]" #default="scope">
          <slot :name="`column-${column.prop}`" v-bind="scope" />
        </template>
        <template v-else-if="column.type === 'user'" #default="{ row }">
          <UserNicknameLink
            :user-id="row[column.userIdProp || 'userId']"
            :name="row[column.prop || 'userName']"
          />
        </template>
        <template v-else-if="column.type === 'order'" #default="{ row }">
          <OrderNoLink
            :type="column.orderType"
            :id="row[column.idProp || 'id']"
            :order-no="row[column.prop]"
            :label="column.useIdAsLabel ? String(row[column.prop] ?? '') : ''"
          />
        </template>
        <template v-else-if="column.type === 'enum'" #default="{ row }">
          {{ formatEnum(row[column.prop], column.options) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <el-space>
            <slot
              name="actions"
              :row="row"
              :open-detail="() => openDetail(row)"
              :open-edit="() => openEdit(row)"
              :remove-row="() => removeRow(row)"
            />
            <el-button v-if="showDetail" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="showEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="showDelete" link type="danger" @click="removeRow(row)">删除</el-button>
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
    <AppDialog v-model="dialogVisible" :title="editingId ? `编辑${title}` : `新增${title}`" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" label-width="110px">
        <slot name="form" :form="form" :editing-id="editingId" />
      </el-form>
    </AppDialog>
    <AppDialog
      v-if="showDetail"
      v-model="detailVisible"
      :title="`${title}详情`"
      :width="detailWidth"
      :loading="detailLoading"
      @confirm="detailVisible = false"
    >
      <slot name="detail" :data="detailData">
        <el-descriptions v-if="detailData" :column="2" border>
          <el-descriptions-item v-if="detailData.userId" label="用户">
            <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
          </el-descriptions-item>
          <el-descriptions-item v-if="detailData.userPhone" label="用户手机">{{ detailData.userPhone }}</el-descriptions-item>
          <el-descriptions-item
            v-for="field in detailFields"
            :key="field.key"
            :label="field.label"
            :span="field.span || 1"
          >
            <OrderNoLink
              v-if="field.type === 'order'"
              :type="field.orderType"
              :id="getOrderDetailId(field, detailData)"
              :order-no="detailData[field.key]"
              :label="String(detailData[field.key] ?? getOrderDetailId(field, detailData) ?? '-')"
            />
            <div v-else-if="field.type === 'textarea'" class="detail-text-block">
              {{ formatDetailValue(field, detailData) }}
            </div>
            <div v-else-if="shouldRenderAsImage(field, detailData)" class="detail-image-list">
              <el-image
                v-for="(img, index) in getDetailImages(field, detailData)"
                :key="`${field.key}-${index}`"
                :src="img"
                fit="cover"
                :preview-src-list="getDetailImages(field, detailData)"
                :initial-index="index"
                class="detail-image"
              />
              <span v-if="!getDetailImages(field, detailData).length">-</span>
            </div>
            <span v-else>{{ formatDetailValue(field, detailData) }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </slot>
    </AppDialog>
  </PageCard>
</template>

<style scoped>
.detail-text-block {
  max-height: 240px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}
</style>

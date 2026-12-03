<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import ImageUploadMultiple from '@/components/common/ImageUploadMultiple.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import { mallGoodsApi, updateMallGoodsShelfApi } from '@/api/modules/mall-goods'
import { getMallCategoryListApi } from '@/api/modules/mall-category'
import { getSystemConfigListApi } from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTimeCell, resolveMediaUrl } from '@/utils/tool'
import { parseImageList } from '@/utils/detailField'

const IMAGE_URL_PATTERN = /https?:\/\/[^\s<>"']+\.(?:jpg|jpeg|png|gif|webp|bmp|svg)(?:\?[^\s<>"']*)?/gi

function toPlainText(value = '') {
  let text = String(value || '')
  text = text.replace(/<img[\s\S]*?>/gi, '')
  text = text.replace(/!\[[^\]]*\]\([^)]+\)/g, '')
  text = text.replace(IMAGE_URL_PATTERN, '')
  text = text.replace(/<br\s*\/?>/gi, '\n')
  text = text.replace(/<\/p>/gi, '\n')
  text = text.replace(/<[^>]+>/g, '')
  text = text
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
  return text.replace(/\n{3,}/g, '\n\n').trim()
}

function containsImageContent(value = '') {
  const text = String(value || '')
  return /<img[\s>]/i.test(text)
    || /!\[[^\]]*\]\([^)]+\)/.test(text)
    || IMAGE_URL_PATTERN.test(text)
}

function parseDetailImages(value = '') {
  return parseImageList(value).join(',')
}

function getDetailImageList(value = '') {
  return parseImageList(value).map((item) => resolveMediaUrl(item)).filter(Boolean)
}

function serializeDetailImages(value = '') {
  const list = String(value || '')
    .split(/[,，]/)
    .map((item) => item.trim())
    .filter(Boolean)
  return list.length ? JSON.stringify(list) : ''
}

function sanitizeNoticeDetail(value = '') {
  if (containsImageContent(value)) {
    throw new Error('购物须知仅支持文字描述，不支持图片')
  }
  return toPlainText(value)
}

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)

const categoryOptions = ref([])

const globalFreight = reactive({
  base: 5,
  freeAmount: 100,
})

function formatMoney(value) {
  const num = Number(value)
  return Number.isFinite(num) ? num.toFixed(2) : '0.00'
}

function resolveFreightBase(row) {
  return row?.freightBase != null ? row.freightBase : globalFreight.base
}

const globalFreightSummary = computed(
  () => `当前全局：基础运费 ${formatMoney(globalFreight.base)} 元，满 ${formatMoney(globalFreight.freeAmount)} 元包邮`,
)

const freightBaseHint = computed(
  () => `留空则使用全局商城基础运费（当前 ${formatMoney(globalFreight.base)} 元）`,
)

const freightFreeAmountHint = computed(
  () => `留空则使用全局商城包邮门槛（当前 ${formatMoney(globalFreight.freeAmount)} 元）；填 0 表示不设包邮；商品金额达到门槛免运费`,
)

async function loadGlobalFreightConfig() {
  try {
    const data = await getSystemConfigListApi()
    const flat = (data || []).flatMap((group) => group.sysConfigEntityList || [])
    const configMap = Object.fromEntries(flat.map((item) => [item.paramKey, item.paramValue]))
    if (configMap.mall_freight_base != null && configMap.mall_freight_base !== '') {
      globalFreight.base = Number(configMap.mall_freight_base)
    }
    if (configMap.mall_freight_free_amount != null && configMap.mall_freight_free_amount !== '') {
      globalFreight.freeAmount = Number(configMap.mall_freight_free_amount)
    }
  } catch (error) {
    // 保留默认值
  }
}

const categoryLabelMap = computed(() => Object.fromEntries(
  categoryOptions.value.map((item) => [item.value, item.label]),
))

const filters = reactive({
  name: '',
  category: '',
  status: '',
})

const form = reactive({
  id: null,
  name: '',
  category: '',
  imageUrl: '',
  images: '',
  price: 0,
  originPrice: 0,
  stock: 0,
  goodsType: 1,
  detail: '',
  detailImages: '',
  sort: 0,
  status: 0,
  freightBase: null,
  freightFreeAmount: null,
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传商品主图', trigger: 'change' }],
}

function formatCategory(value) {
  return categoryLabelMap.value[value] || value || '-'
}

async function loadCategoryOptions() {
  try {
    const list = await getMallCategoryListApi()
    categoryOptions.value = (list || []).map((item) => ({
      label: item.name,
      value: item.code,
    }))
  } catch (error) {
    showError(error?.msg || error?.message || '加载商品分类失败')
  }
}

function formatStatus(status) {
  return status === 1 ? '上架' : '下架'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    name: filters.name || undefined,
    category: filters.category || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await mallGoodsApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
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
  Object.assign(filters, { name: '', category: '', status: '' })
  pageNum.value = 1
  loadData()
}

function normalizeOptionalAmount(value) {
  if (value === '' || value === undefined) {
    return null
  }
  const num = Number(value)
  return Number.isFinite(num) ? num : null
}

function resetForm(initial = {}) {
  Object.assign(form, {
    id: null,
    name: '',
    category: categoryOptions.value[0]?.value || '',
    imageUrl: '',
    images: '',
    price: 0,
    originPrice: 0,
    stock: 0,
    goodsType: 1,
    detail: '',
    detailImages: '',
    sort: 0,
    status: 0,
    freightBase: null,
    freightFreeAmount: null,
    ...initial,
    freightBase: normalizeOptionalAmount(initial.freightBase),
    freightFreeAmount: normalizeOptionalAmount(initial.freightFreeAmount),
  })
}

function openCreate() {
  editingId.value = null
  const defaultCategory = categoryOptions.value[0]?.value || ''
  resetForm({ status: 0, stock: 0, sort: 0, category: defaultCategory })
  loadGlobalFreightConfig()
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  loadGlobalFreightConfig()
  try {
    const data = await mallGoodsApi.info(row.id)
    resetForm({
      ...(data || row),
      detail: toPlainText((data || row)?.detail || ''),
      detailImages: parseDetailImages((data || row)?.detailImages || ''),
      freightBase: normalizeOptionalAmount((data || row)?.freightBase),
      freightFreeAmount: normalizeOptionalAmount((data || row)?.freightFreeAmount),
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载商品详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  let noticeDetail = ''
  try {
    noticeDetail = sanitizeNoticeDetail(form.detail)
  } catch (error) {
    showError(error?.message || '购物须知格式不正确')
    return
  }
  dialogLoading.value = true
  try {
    const payload = {
      ...form,
      detail: noticeDetail,
      detailImages: serializeDetailImages(form.detailImages),
      images: form.images || (form.imageUrl ? JSON.stringify([form.imageUrl]) : ''),
      freightBase: normalizeOptionalAmount(form.freightBase),
      freightFreeAmount: normalizeOptionalAmount(form.freightFreeAmount),
    }
    if (editingId.value) {
      await mallGoodsApi.update({ ...payload, id: editingId.value })
      showSuccess('商品已更新')
    } else {
      await mallGoodsApi.save(payload)
      showSuccess('商品已创建')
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
  await confirmAction(`确认删除商品「${row.name}」吗？`)
  await mallGoodsApi.delete({ id: row.id })
  showSuccess('商品已删除')
  loadData()
}

async function toggleShelf(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updateMallGoodsShelfApi({ id: row.id, status: nextStatus })
  showSuccess(nextStatus === 1 ? '已上架' : '已下架')
  row.status = nextStatus
}

onMounted(async () => {
  await Promise.all([loadCategoryOptions(), loadGlobalFreightConfig()])
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>商城商品</strong>
        <el-button v-if="isAuth('mall:goods:save')" type="primary" @click="openCreate">新增商品</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="商品名称">
        <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="商品分类">
        <el-select v-model="filters.category" clearable placeholder="全部分类">
          <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="上下架">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无商品">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商品名称" min-width="200" />
      <el-table-column prop="category" label="分类" width="120">
        <template #default="{ row }">{{ formatCategory(row.category) }}</template>
      </el-table-column>
      <el-table-column prop="imageUrl" label="主图" width="100">
        <template #default="{ row }">
          <el-image v-if="row.imageUrl" :src="resolveMediaUrl(row.imageUrl)" fit="cover" style="width: 48px; height: 48px" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="详情图" width="110">
        <template #default="{ row }">
          <div v-if="getDetailImageList(row.detailImages).length" class="detail-images-cell">
            <el-image
              :src="getDetailImageList(row.detailImages)[0]"
              fit="cover"
              :preview-src-list="getDetailImageList(row.detailImages)"
              style="width: 48px; height: 48px"
            />
            <span class="detail-images-cell__count">{{ getDetailImageList(row.detailImages).length }}张</span>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="售价" width="90" />
      <el-table-column label="运费" width="90">
        <template #default="{ row }">
          {{ formatMoney(resolveFreightBase(row)) }}
        </template>
      </el-table-column>
      <el-table-column prop="originPrice" label="原价" width="90" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column prop="status" label="上下架" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('mall:goods:update')"
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="上架"
            inactive-text="下架"
            @change="() => toggleShelf(row)"
          />
          <el-tag v-else :type="row.status === 1 ? 'success' : 'info'">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('mall:goods:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('mall:goods:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑商品' : '新增商品'"
      width="720px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="商品分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品主图" prop="imageUrl">
          <ImageUpload v-model="form.imageUrl" />
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="form.originPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="运费规则">
          <el-alert
            type="info"
            :closable="false"
            show-icon
            class="freight-global-tip"
            :title="globalFreightSummary"
            description="下方留空时将自动使用以上全局运费规则"
          />
        </el-form-item>
        <el-form-item label="基础运费">
          <el-input-number v-model="form.freightBase" :min="0" :precision="2" :step="1" />
          <div class="form-hint">{{ freightBaseHint }}</div>
        </el-form-item>
        <el-form-item label="包邮门槛">
          <el-input-number v-model="form.freightFreeAmount" :min="0" :precision="2" :step="1" />
          <div class="form-hint">{{ freightFreeAmountHint }}</div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="上下架">
          <StatusSwitch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>
        <el-form-item label="详情展示图">
          <ImageUploadMultiple v-model="form.detailImages" tip="添加详情图" :limit="20" />
        </el-form-item>
        <el-form-item label="购物须知">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="5"
            maxlength="2000"
            show-word-limit
            placeholder="仅支持纯文字描述，不支持图片、HTML 或图片链接"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.form-hint {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.freight-global-tip {
  width: 100%;
}

.detail-images-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.detail-images-cell__count {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>

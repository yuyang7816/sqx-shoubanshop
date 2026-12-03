<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import MallGoodsPickerDialog from '@/components/common/MallGoodsPickerDialog.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import {
  deletePrizePlusDrawTierApi,
  deletePrizePlusItemApi,
  listPrizePlusDrawTiersApi,
  listPrizePlusItemsApi,
  prizePlusApi,
  savePrizePlusDrawTierApi,
  savePrizePlusItemApi,
  savePrizePlusProbabilityApi,
  updatePrizePlusDrawTierApi,
  updatePrizePlusItemApi,
  updatePrizePlusShelfApi,
} from '@/api/modules/prize-plus'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const poolVisible = ref(false)
const poolLoading = ref(false)
const tierVisible = ref(false)
const tierLoading = ref(false)
const tierDialogVisible = ref(false)
const tierDialogLoading = ref(false)
const itemDialogVisible = ref(false)
const itemDialogLoading = ref(false)
const goodsPickerVisible = ref(false)
const formRef = ref()
const itemFormRef = ref()
const tierFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const currentPack = ref(null)
const poolItems = ref([])
const drawTiers = ref([])
const editingItemId = ref(null)
const editingTierId = ref(null)

const PLUS_GRADE_OPTIONS = [
  { label: '欧皇款', value: '欧皇款' },
  { label: '隐藏款', value: '隐藏款' },
  { label: '基础款', value: '基础款' },
]

const filters = reactive({
  name: '',
  status: '',
})

const form = reactive({
  id: null,
  name: '',
  imageUrl: '',
  priceSingle: 0,
  priceFive: 0,
  priceTen: 0,
  sort: 0,
  status: 0,
})

const itemForm = reactive({
  id: null,
  packId: null,
  grade: '',
  name: '',
  imageUrl: '',
  probability: 0,
  goodsType: 1,
  stock: null,
})

const tierForm = reactive({
  id: null,
  packId: null,
  drawCount: 1,
  price: 0,
  visible: 1,
  sort: 0,
})

const rules = {
  name: [{ required: true, message: '请输入套系名称', trigger: 'blur' }],
  priceSingle: [{ required: true, message: '请输入单抽价格', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传套系封面', trigger: 'change' }],
}

const itemRules = {
  grade: [{ required: true, message: '请选择赏品分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入奖品名称', trigger: 'blur' }],
}

const tierRules = {
  drawCount: [{ required: true, message: '请输入抽数', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

function getProbabilityTotal() {
  return poolItems.value.reduce((sum, row) => sum + Number(row.probability || 0), 0)
}

function formatStatus(status) {
  return status === 1 ? '上架' : '下架'
}

function formatGoodsType(type) {
  return type === 2 ? '预售' : '现货'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    name: filters.name || undefined,
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await prizePlusApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载 PLUS 套系列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { name: '', status: '' })
  pageNum.value = 1
  loadData()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    id: null,
    name: '',
    imageUrl: '',
    priceSingle: 0,
    priceFive: 0,
    priceTen: 0,
    sort: 0,
    status: 0,
    ...initial,
  })
}

function resetTierForm(initial = {}) {
  Object.assign(tierForm, {
    id: null,
    packId: currentPack.value?.id || null,
    drawCount: 1,
    price: 0,
    visible: 1,
    sort: 0,
    ...initial,
  })
}

function resetItemForm(initial = {}) {
  Object.assign(itemForm, {
    id: null,
    packId: currentPack.value?.id || null,
    grade: '',
    name: '',
    imageUrl: '',
    probability: 0,
    goodsType: 1,
    stock: null,
    ...initial,
  })
}

function openCreate() {
  editingId.value = null
  resetForm({ status: 0, sort: 0 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await prizePlusApi.info(row.id)
    resetForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载套系详情失败')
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
    if (editingId.value) {
      await prizePlusApi.update({ ...form, id: editingId.value })
      showSuccess('套系已更新')
    } else {
      await prizePlusApi.save(form)
      showSuccess('套系已创建')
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
  await confirmAction(`确认删除套系「${row.name}」吗？`)
  await prizePlusApi.delete({ id: row.id })
  showSuccess('套系已删除')
  loadData()
}

async function toggleShelf(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updatePrizePlusShelfApi({ id: row.id, status: nextStatus })
  showSuccess(nextStatus === 1 ? '已上架' : '已下架')
  row.status = nextStatus
}

async function openPool(row) {
  currentPack.value = row
  poolVisible.value = true
  await loadPoolItems()
}

async function openDrawTiers(row) {
  currentPack.value = row
  tierVisible.value = true
  await loadDrawTiers()
}

async function loadDrawTiers() {
  if (!currentPack.value?.id) return
  tierLoading.value = true
  try {
    drawTiers.value = await listPrizePlusDrawTiersApi(currentPack.value.id) || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载抽数档位失败')
  } finally {
    tierLoading.value = false
  }
}

function openCreateTier() {
  editingTierId.value = null
  resetTierForm({ packId: currentPack.value?.id, sort: (drawTiers.value.length + 1) * 10 })
  tierDialogVisible.value = true
}

function openEditTier(row) {
  editingTierId.value = row.id
  resetTierForm({ ...row, packId: currentPack.value?.id })
  tierDialogVisible.value = true
}

async function handleTierSubmit() {
  const valid = await validateForm(tierFormRef)
  if (!valid) return
  tierDialogLoading.value = true
  try {
    const payload = { ...tierForm, packId: currentPack.value.id }
    if (editingTierId.value) {
      await updatePrizePlusDrawTierApi({ ...payload, id: editingTierId.value })
      showSuccess('档位已更新')
    } else {
      await savePrizePlusDrawTierApi(payload)
      showSuccess('档位已添加')
    }
    tierDialogVisible.value = false
    await loadDrawTiers()
  } catch (error) {
    showError(error?.msg || error?.message || '保存档位失败')
  } finally {
    tierDialogLoading.value = false
  }
}

async function handleDeleteTier(row) {
  await confirmAction(`确认删除 ${row.drawCount} 抽档位吗？`)
  await deletePrizePlusDrawTierApi({ id: row.id })
  showSuccess('档位已删除')
  await loadDrawTiers()
}

async function loadPoolItems() {
  if (!currentPack.value?.id) return
  poolLoading.value = true
  try {
    const list = await listPrizePlusItemsApi(currentPack.value.id)
    poolItems.value = (list || []).map((item) => ({
      ...item,
      probability: Number(item.probability || 0),
    }))
  } catch (error) {
    showError(error?.msg || error?.message || '加载奖品池失败')
  } finally {
    poolLoading.value = false
  }
}

function openCreateItem() {
  editingItemId.value = null
  resetItemForm({ packId: currentPack.value?.id, grade: '基础款' })
  itemDialogVisible.value = true
}

function openEditItem(row) {
  editingItemId.value = row.id
  resetItemForm({ ...row, packId: currentPack.value?.id })
  itemDialogVisible.value = true
}

async function handleItemSubmit() {
  const valid = await validateForm(itemFormRef)
  if (!valid) return
  itemDialogLoading.value = true
  try {
    const payload = { ...itemForm, packId: currentPack.value.id }
    if (editingItemId.value) {
      await updatePrizePlusItemApi({ ...payload, id: editingItemId.value })
      showSuccess('奖品已更新')
    } else {
      await savePrizePlusItemApi(payload)
      showSuccess('奖品已添加')
    }
    itemDialogVisible.value = false
    await loadPoolItems()
  } catch (error) {
    showError(error?.msg || error?.message || '保存奖品失败')
  } finally {
    itemDialogLoading.value = false
  }
}

async function handleDeleteItem(row) {
  await confirmAction(`确认删除奖品「${row.name}」吗？`)
  await deletePrizePlusItemApi({ id: row.id })
  showSuccess('奖品已删除')
  await loadPoolItems()
}

async function handlePickGoodsFromMall(goodsList) {
  if (!currentPack.value?.id || !goodsList?.length) {
    return
  }
  poolLoading.value = true
  try {
    for (const goods of goodsList) {
      await savePrizePlusItemApi({
        packId: currentPack.value.id,
        grade: '基础款',
        name: goods.name,
        imageUrl: goods.imageUrl || '',
        probability: 0,
        goodsType: goods.goodsType === 2 ? 2 : 1,
        stock: goods.stock ?? null,
      })
    }
    showSuccess(`已添加 ${goodsList.length} 个赏品`)
    await loadPoolItems()
  } catch (error) {
    showError(error?.msg || error?.message || '从商品列表添加失败')
  } finally {
    poolLoading.value = false
  }
}

async function handleSaveProbability() {
  const total = getProbabilityTotal()
  if (total > 100) {
    showError(`概率总和 ${total.toFixed(2)}% 超过 100%，请调整后再保存`)
    return
  }
  poolLoading.value = true
  try {
    await savePrizePlusProbabilityApi({
      packId: currentPack.value.id,
      items: poolItems.value.map((row) => ({
        id: row.id,
        probability: row.probability,
      })),
    })
    showSuccess('概率配置已保存')
    await loadPoolItems()
  } catch (error) {
    showError(error?.msg || error?.message || '保存概率失败')
  } finally {
    poolLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>PLUS赏套系</strong>
        <el-button v-if="isAuth('prize:plus:save')" type="primary" @click="openCreate">新增套系</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="套系名称">
        <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无套系">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="套系名称" min-width="160" />
      <el-table-column prop="imageUrl" label="封面" width="100">
        <template #default="{ row }">
          <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" style="width: 48px; height: 48px" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="priceSingle" label="单抽价" width="90" />
      <el-table-column prop="priceFive" label="五连价" width="90" />
      <el-table-column prop="priceTen" label="十连价" width="90" />
      <el-table-column prop="status" label="上下架" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('prize:plus:update')"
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
      <el-table-column prop="updateTime" label="更新时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="320" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('prize:plus:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('prize:plus:update')" link type="primary" @click="openDrawTiers(row)">抽数档位</el-button>
            <el-button v-if="isAuth('prize:plus:update')" link type="primary" @click="openPool(row)">奖品池</el-button>
            <el-button v-if="isAuth('prize:plus:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑 PLUS 套系' : '新增 PLUS 套系'"
      width="680px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="套系名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="套系封面" prop="imageUrl">
          <ImageUpload v-model="form.imageUrl" tip="点击上传封面（禁止手填外链）" />
        </el-form-item>
        <el-form-item label="单抽价格" prop="priceSingle">
          <el-input-number v-model="form.priceSingle" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="五连价格">
          <el-input-number v-model="form.priceFive" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="十连价格">
          <el-input-number v-model="form.priceTen" :min="0" :precision="2" />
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
      </el-form>
    </AppDialog>

    <el-dialog
      v-model="poolVisible"
      :title="`奖品池 - ${currentPack?.name || ''}`"
      width="min(1200px, 96vw)"
      top="4vh"
      class="pool-manage-dialog"
      destroy-on-close
      append-to-body
    >
      <div v-loading="poolLoading">
        <div class="pool-toolbar">
          <el-button v-if="isAuth('prize:plus:save')" type="primary" @click="openCreateItem">新增奖品</el-button>
          <el-button v-if="isAuth('prize:plus:save')" type="success" @click="goodsPickerVisible = true">从商品列表添加</el-button>
          <el-button v-if="isAuth('prize:plus:update')" type="success" @click="handleSaveProbability">
            保存概率（合计 {{ getProbabilityTotal().toFixed(2) }}%）
          </el-button>
        </div>

        <el-table :data="poolItems" border empty-text="暂无奖品，请先添加">
          <el-table-column prop="grade" label="赏品分类" width="100" />
          <el-table-column prop="name" label="奖品名称" min-width="140" />
          <el-table-column prop="imageUrl" label="图片" width="90">
            <template #default="{ row }">
              <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" style="width: 48px; height: 48px" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="goodsType" label="类型" width="80">
            <template #default="{ row }">{{ formatGoodsType(row.goodsType) }}</template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="90">
            <template #default="{ row }">{{ row.stock ?? '不限' }}</template>
          </el-table-column>
          <el-table-column label="概率(%)" width="140">
            <template #default="{ row }">
              <el-input-number
                v-if="isAuth('prize:plus:update')"
                v-model="row.probability"
                :min="0"
                :max="100"
                :precision="2"
                size="small"
              />
              <span v-else>{{ row.probability ?? 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('prize:plus:update')" link type="primary" @click="openEditItem(row)">编辑</el-button>
                <el-button v-if="isAuth('prize:plus:delete')" link type="danger" @click="handleDeleteItem(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog
      v-model="tierVisible"
      :title="`抽数档位 - ${currentPack?.name || ''}`"
      width="min(900px, 96vw)"
      top="8vh"
      destroy-on-close
      append-to-body
    >
      <div v-loading="tierLoading">
        <div class="pool-toolbar">
          <el-button v-if="isAuth('prize:plus:save')" type="primary" @click="openCreateTier">新增档位</el-button>
          <span class="tier-tip">小程序底部按此处配置展示抽数与价格，可控制显示/隐藏</span>
        </div>
        <el-table :data="drawTiers" border empty-text="暂无档位，请先添加">
          <el-table-column prop="drawCount" label="抽数" width="90">
            <template #default="{ row }">{{ row.drawCount }}抽</template>
          </el-table-column>
          <el-table-column prop="price" label="价格(元)" width="120" />
          <el-table-column prop="sort" label="排序" width="90" />
          <el-table-column prop="visible" label="显示" width="100">
            <template #default="{ row }">
              <el-tag :type="row.visible === 1 ? 'success' : 'info'">{{ row.visible === 1 ? '显示' : '隐藏' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" min-width="170" :formatter="formatDateTimeCell" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('prize:plus:update')" link type="primary" @click="openEditTier(row)">编辑</el-button>
                <el-button v-if="isAuth('prize:plus:delete')" link type="danger" @click="handleDeleteTier(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <AppDialog
      v-model="tierDialogVisible"
      :title="editingTierId ? '编辑抽数档位' : '新增抽数档位'"
      width="520px"
      :loading="tierDialogLoading"
      @confirm="handleTierSubmit"
    >
      <el-form ref="tierFormRef" :model="tierForm" :rules="tierRules" label-width="100px">
        <el-form-item label="抽数" prop="drawCount">
          <el-input-number v-model="tierForm.drawCount" :min="1" :max="999" />
        </el-form-item>
        <el-form-item label="价格(元)" prop="price">
          <el-input-number v-model="tierForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="tierForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="小程序显示">
          <el-switch v-model="tierForm.visible" :active-value="1" :inactive-value="0" active-text="显示" inactive-text="隐藏" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="itemDialogVisible"
      :title="editingItemId ? '编辑奖品' : '新增奖品'"
      width="620px"
      :loading="itemDialogLoading"
      @confirm="handleItemSubmit"
    >
      <el-form ref="itemFormRef" :model="itemForm" :rules="itemRules" label-width="100px">
        <el-form-item label="赏品分类" prop="grade">
          <el-select v-model="itemForm.grade" placeholder="请选择分类">
            <el-option
              v-for="option in PLUS_GRADE_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <div class="grade-tip">与小程序展示一致：欧皇款 / 隐藏款 / 基础款</div>
        </el-form-item>
        <el-form-item label="奖品名称" prop="name">
          <el-input v-model="itemForm.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="奖品图片">
          <ImageUpload v-model="itemForm.imageUrl" tip="点击上传奖品图" />
        </el-form-item>
        <el-form-item label="概率(%)">
          <el-input-number v-model="itemForm.probability" :min="0" :max="100" :precision="2" />
        </el-form-item>
        <el-form-item label="赏品类型">
          <el-select v-model="itemForm.goodsType">
            <el-option label="现货" :value="1" />
            <el-option label="预售" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="itemForm.stock" :min="0" placeholder="留空表示不限" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <MallGoodsPickerDialog
      v-model="goodsPickerVisible"
      title="从商品列表添加 PLUS 赏品"
      @confirm="handlePickGoodsFromMall"
    />
  </el-card>
</template>

<style scoped>
.pool-toolbar {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
}

.tier-tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.grade-tip {
  margin-top: 6px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.4;
}
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import MallGoodsPickerDialog from '@/components/common/MallGoodsPickerDialog.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import {
  deletePrizeFanDrawTierApi,
  deletePrizeFanItemApi,
  getPrizeFanBoxInfoApi,
  listPrizeFanBoxesApi,
  listPrizeFanDrawTiersApi,
  listPrizeFanItemsApi,
  prizeFanApi,
  savePrizeFanBoxApi,
  savePrizeFanDrawTierApi,
  savePrizeFanItemApi,
  updatePrizeFanBoxApi,
  updatePrizeFanBoxEnabledApi,
  deletePrizeFanBoxApi,
  updatePrizeFanDrawTierApi,
  updatePrizeFanItemApi,
  updatePrizeFanShelfApi,
} from '@/api/modules/prize-fan'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const boxDialogVisible = ref(false)
const boxLoading = ref(false)
const addBoxDialogVisible = ref(false)
const addBoxDialogLoading = ref(false)
const boxCoverSaving = ref(false)
const addBoxFormRef = ref()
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
const boxList = ref([])
const currentBox = ref(null)
const boxItems = ref([])
const drawTiers = ref([])
const editingItemId = ref(null)
const editingTierId = ref(null)

const filters = reactive({
  name: '',
  status: '',
})

const form = reactive({
  id: null,
  name: '',
  imageUrl: '',
  boxCount: 1,
  priceSingle: 0,
  allUnlockDraws: 10,
  status: 0,
})

const tierForm = reactive({
  id: null,
  packId: null,
  drawCount: 1,
  price: 0,
  visible: 1,
  sort: 0,
})

const itemForm = reactive({
  id: null,
  boxId: null,
  grade: '',
  name: '',
  imageUrl: '',
  totalQty: 0,
  remainQty: 0,
  isGift: 0,
})

const addBoxForm = reactive({
  coverImageUrl: '',
})

const boxCoverForm = reactive({
  coverImageUrl: '',
})

const rules = {
  name: [{ required: true, message: '请输入套系名称', trigger: 'blur' }],
  priceSingle: [{ required: true, message: '请输入单抽价格', trigger: 'blur' }],
  boxCount: [{ required: true, message: '请输入箱数', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传套系封面', trigger: 'change' }],
}

const itemRules = {
  name: [{ required: true, message: '请输入奖品名称', trigger: 'blur' }],
  totalQty: [{ required: true, message: '请输入总数量', trigger: 'blur' }],
}

const addBoxRules = {
  coverImageUrl: [{ required: true, message: '请上传箱封面图', trigger: 'change' }],
}

const tierRules = {
  drawCount: [{ required: true, message: '请输入抽数', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

function formatStatus(status) {
  return status === 1 ? '上架' : '下架'
}

function formatBoxStatus(status) {
  return status === 1 ? '已抽完' : '进行中'
}

function formatDrawCount(count) {
  return count === 0 ? 'ALL' : `${count}抽`
}

function formatGift(value) {
  return value === 1 ? '是' : '否'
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
    const data = await prizeFanApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载一番赏套系列表失败')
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
    boxCount: 1,
    priceSingle: 0,
    allUnlockDraws: 10,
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
    boxId: currentBox.value?.id || null,
    grade: '',
    name: '',
    imageUrl: '',
    totalQty: 0,
    remainQty: 0,
    isGift: 0,
    ...initial,
  })
}

function openCreate() {
  editingId.value = null
  resetForm({ status: 0, boxCount: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await prizeFanApi.info(row.id)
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
      await prizeFanApi.update({ ...form, id: editingId.value })
      showSuccess('套系已更新')
    } else {
      await prizeFanApi.save(form)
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
  await prizeFanApi.delete({ id: row.id })
  showSuccess('套系已删除')
  loadData()
}

async function toggleShelf(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updatePrizeFanShelfApi({ id: row.id, status: nextStatus })
  showSuccess(nextStatus === 1 ? '已上架' : '已下架')
  row.status = nextStatus
}

async function openBoxDialog(row) {
  currentPack.value = row
  currentBox.value = null
  boxItems.value = []
  boxDialogVisible.value = true
  await loadBoxes()
}

async function loadBoxes() {
  if (!currentPack.value?.id) return
  boxLoading.value = true
  try {
    boxList.value = await listPrizeFanBoxesApi(currentPack.value.id) || []
    if (!boxList.value.length) {
      currentBox.value = null
      boxItems.value = []
      return
    }
    const activeId = currentBox.value?.id
    const target = activeId ? boxList.value.find((item) => item.id === activeId) : boxList.value[0]
    if (target) {
      await selectBox(target)
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载箱列表失败')
  } finally {
    boxLoading.value = false
  }
}

async function handleAddBox() {
  if (!currentPack.value?.id) return
  addBoxForm.coverImageUrl = ''
  addBoxDialogVisible.value = true
}

async function handleAddBoxSubmit() {
  const valid = await validateForm(addBoxFormRef)
  if (!valid) return
  addBoxDialogLoading.value = true
  try {
    await savePrizeFanBoxApi({
      packId: currentPack.value.id,
      coverImageUrl: addBoxForm.coverImageUrl,
    })
    showSuccess('箱已新增')
    addBoxDialogVisible.value = false
    currentBox.value = null
    await loadBoxes()
  } catch (error) {
    showError(error?.msg || error?.message || '新增箱失败')
  } finally {
    addBoxDialogLoading.value = false
  }
}

async function handleSaveBoxCover() {
  if (!currentBox.value?.id) return
  if (!boxCoverForm.coverImageUrl) {
    showError('请上传箱封面图')
    return
  }
  boxCoverSaving.value = true
  try {
    await updatePrizeFanBoxApi({
      boxId: currentBox.value.id,
      coverImageUrl: boxCoverForm.coverImageUrl,
    })
    showSuccess('箱封面已更新')
    await selectBox({ ...currentBox.value, coverImageUrl: boxCoverForm.coverImageUrl })
    await loadBoxes()
  } catch (error) {
    showError(error?.msg || error?.message || '更新箱封面失败')
  } finally {
    boxCoverSaving.value = false
  }
}

async function handleDeleteBox(row) {
  await confirmAction(`确认删除第 ${row.boxNo} 箱吗？箱内奖品将一并删除`)
  await deletePrizeFanBoxApi({ boxId: row.id })
  showSuccess('箱已删除')
  if (currentBox.value?.id === row.id) {
    currentBox.value = null
    boxItems.value = []
  }
  await loadBoxes()
}

async function toggleBoxEnabled(row) {
  const nextEnabled = row.enabled === 1 ? 0 : 1
  await updatePrizeFanBoxEnabledApi({ boxId: row.id, enabled: nextEnabled })
  row.enabled = nextEnabled
  showSuccess(nextEnabled === 1 ? '箱已启用' : '箱已禁用')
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
    drawTiers.value = await listPrizeFanDrawTiersApi(currentPack.value.id) || []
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
      await updatePrizeFanDrawTierApi({ ...payload, id: editingTierId.value })
      showSuccess('档位已更新')
    } else {
      await savePrizeFanDrawTierApi(payload)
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
  await confirmAction(`确认删除 ${formatDrawCount(row.drawCount)} 档位吗？`)
  await deletePrizeFanDrawTierApi({ id: row.id })
  showSuccess('档位已删除')
  await loadDrawTiers()
}

async function selectBox(box) {
  currentBox.value = box
  boxCoverForm.coverImageUrl = box.coverImageUrl || ''
  boxLoading.value = true
  try {
    const detail = await getPrizeFanBoxInfoApi(box.id)
    currentBox.value = detail || box
    boxCoverForm.coverImageUrl = currentBox.value.coverImageUrl || ''
    boxItems.value = detail?.items || await listPrizeFanItemsApi({ boxId: box.id }) || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载箱详情失败')
  } finally {
    boxLoading.value = false
  }
}

function openCreateItem() {
  if (!currentBox.value?.id) {
    showError('请先选择一箱')
    return
  }
  editingItemId.value = null
  resetItemForm({ boxId: currentBox.value.id, remainQty: 0, isGift: 0 })
  itemDialogVisible.value = true
}

function openEditItem(row) {
  editingItemId.value = row.id
  resetItemForm({ ...row, boxId: currentBox.value?.id })
  itemDialogVisible.value = true
}

async function handleItemSubmit() {
  const valid = await validateForm(itemFormRef)
  if (!valid) return
  if (itemForm.remainQty == null) {
    itemForm.remainQty = itemForm.totalQty
  }
  if (itemForm.remainQty > itemForm.totalQty) {
    showError('剩余数量不能大于总数量')
    return
  }
  itemDialogLoading.value = true
  try {
    const payload = { ...itemForm, boxId: currentBox.value.id }
    if (editingItemId.value) {
      await updatePrizeFanItemApi({ ...payload, id: editingItemId.value })
      showSuccess('奖品已更新')
    } else {
      await savePrizeFanItemApi(payload)
      showSuccess('奖品已添加')
    }
    itemDialogVisible.value = false
    await selectBox(currentBox.value)
    await loadBoxes()
  } catch (error) {
    showError(error?.msg || error?.message || '保存奖品失败')
  } finally {
    itemDialogLoading.value = false
  }
}

async function handleDeleteItem(row) {
  await confirmAction(`确认删除奖品「${row.name}」吗？`)
  await deletePrizeFanItemApi({ id: row.id })
  showSuccess('奖品已删除')
  await selectBox(currentBox.value)
  await loadBoxes()
}

async function handlePickGoodsFromMall(goodsList) {
  if (!currentBox.value?.id || !goodsList?.length) {
    return
  }
  boxLoading.value = true
  try {
    for (const goods of goodsList) {
      await savePrizeFanItemApi({
        boxId: currentBox.value.id,
        grade: 'C',
        name: goods.name,
        imageUrl: goods.imageUrl || '',
        totalQty: 1,
        remainQty: 1,
        isGift: 0,
      })
    }
    showSuccess(`已添加 ${goodsList.length} 个赏品`)
    await selectBox(currentBox.value)
    await loadBoxes()
  } catch (error) {
    showError(error?.msg || error?.message || '从商品列表添加失败')
  } finally {
    boxLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>一番赏套系</strong>
        <el-button v-if="isAuth('prize:fan:save')" type="primary" @click="openCreate">新增套系</el-button>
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
      <el-table-column prop="boxCount" label="箱数" width="80" />
      <el-table-column prop="priceSingle" label="单抽价" width="90" />
      <el-table-column prop="status" label="上下架" width="120">
        <template #default="{ row }">
          <StatusSwitch
            v-if="isAuth('prize:fan:update')"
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
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column prop="updateTime" label="更新时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="260" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('prize:fan:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="isAuth('prize:fan:update')" link type="primary" @click="openDrawTiers(row)">抽数档位</el-button>
            <el-button v-if="isAuth('prize:fan:update')" link type="primary" @click="openBoxDialog(row)">箱管理</el-button>
            <el-button v-if="isAuth('prize:fan:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑一番赏套系' : '新增一番赏套系'"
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
        <el-form-item label="箱数" prop="boxCount">
          <el-input-number v-model="form.boxCount" :min="1" />
        </el-form-item>
        <el-form-item label="单抽价格" prop="priceSingle">
          <el-input-number v-model="form.priceSingle" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="ALL解锁抽数">
          <el-input-number v-model="form.allUnlockDraws" :min="1" :max="999" />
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
      v-model="boxDialogVisible"
      :title="`箱管理 - ${currentPack?.name || ''}`"
      width="min(1200px, 96vw)"
      top="4vh"
      class="box-manage-dialog"
      destroy-on-close
      append-to-body
    >
      <div v-loading="boxLoading" class="box-manage">
        <div class="box-manage__section">
          <div class="box-manage__section-title">选择箱号</div>
          <div class="box-chip-list">
            <button
              v-for="box in boxList"
              :key="box.id"
              type="button"
              class="box-chip"
              :class="{ 'box-chip--active': currentBox?.id === box.id }"
              @click="selectBox(box)"
            >
              <span class="box-chip__no">第 {{ box.boxNo }} 箱</span>
              <span class="box-chip__meta">剩余 {{ box.remainTotal ?? 0 }}</span>
              <el-tag size="small" :type="box.status === 1 ? 'info' : 'success'">
                {{ formatBoxStatus(box.status) }}
              </el-tag>
            </button>
            <el-button
              v-if="isAuth('prize:fan:save')"
              class="box-chip-add"
              type="primary"
              plain
              @click="handleAddBox"
            >
              + 新增箱
            </el-button>
          </div>
          <el-empty v-if="!boxList.length" description="暂无箱，请先新增" />
        </div>

        <template v-if="currentBox">
          <div class="box-manage__bar">
            <div class="box-manage__bar-info">
              <strong>第 {{ currentBox.boxNo }} 箱</strong>
              <span>剩余总数 {{ currentBox.remainTotal ?? 0 }}</span>
              <el-tag size="small" :type="currentBox.status === 1 ? 'info' : 'success'">
                {{ formatBoxStatus(currentBox.status) }}
              </el-tag>
            </div>
            <el-space>
              <span class="box-manage__bar-label">启用</span>
              <StatusSwitch
                v-if="isAuth('prize:fan:update')"
                :model-value="currentBox.enabled ?? 1"
                :active-value="1"
                :inactive-value="0"
                active-text="启用"
                inactive-text="禁用"
                @change="() => toggleBoxEnabled(currentBox)"
              />
              <el-button
                v-if="isAuth('prize:fan:delete')"
                type="danger"
                link
                @click="handleDeleteBox(currentBox)"
              >
                删除该箱
              </el-button>
            </el-space>
          </div>

          <div v-if="isAuth('prize:fan:update')" class="box-manage__cover">
            <div class="box-manage__section-title">箱封面</div>
            <div class="box-manage__cover-row">
              <ImageUpload v-model="boxCoverForm.coverImageUrl" tip="上传箱封面（与套系封面独立）" />
              <el-button type="primary" :loading="boxCoverSaving" @click="handleSaveBoxCover">保存封面</el-button>
            </div>
          </div>

          <div class="box-manage__section">
            <div class="box-manage__section-head">
              <div class="box-manage__section-title">箱内奖品</div>
              <el-space v-if="isAuth('prize:fan:save')">
                <el-button type="primary" size="small" @click="openCreateItem">新增奖品</el-button>
                <el-button type="success" size="small" @click="goodsPickerVisible = true">从商品列表添加</el-button>
              </el-space>
            </div>
            <el-table :data="boxItems" border empty-text="该箱暂无奖品，请添加赏品">
              <el-table-column prop="grade" label="赏等" width="90" />
              <el-table-column prop="name" label="奖品名称" min-width="180" show-overflow-tooltip />
              <el-table-column prop="imageUrl" label="图片" width="90">
                <template #default="{ row }">
                  <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" style="width: 48px; height: 48px" />
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column prop="totalQty" label="总数量" width="90" align="center" />
              <el-table-column prop="remainQty" label="剩余" width="90" align="center" />
              <el-table-column prop="isGift" label="赠品" width="80" align="center">
                <template #default="{ row }">{{ formatGift(row.isGift) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="140" fixed="right">
                <template #default="{ row }">
                  <el-space>
                    <el-button v-if="isAuth('prize:fan:update')" link type="primary" @click="openEditItem(row)">编辑</el-button>
                    <el-button v-if="isAuth('prize:fan:delete')" link type="danger" @click="handleDeleteItem(row)">删除</el-button>
                  </el-space>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </template>

        <el-empty v-else-if="boxList.length" description="请选择上方箱号查看奖品" />
      </div>
    </el-dialog>

    <AppDialog
      v-model="addBoxDialogVisible"
      title="新增箱"
      width="520px"
      :loading="addBoxDialogLoading"
      @confirm="handleAddBoxSubmit"
    >
      <el-form ref="addBoxFormRef" :model="addBoxForm" :rules="addBoxRules" label-width="100px">
        <el-form-item label="箱封面" prop="coverImageUrl">
          <ImageUpload v-model="addBoxForm.coverImageUrl" tip="上传箱封面（与套系封面独立）" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="itemDialogVisible"
      :title="editingItemId ? '编辑箱内奖品' : '新增箱内奖品'"
      width="620px"
      :loading="itemDialogLoading"
      @confirm="handleItemSubmit"
    >
      <el-form ref="itemFormRef" :model="itemForm" :rules="itemRules" label-width="100px">
        <el-form-item label="赏等">
          <el-input v-model="itemForm.grade" placeholder="如 A/B/C/Last" />
        </el-form-item>
        <el-form-item label="奖品名称" prop="name">
          <el-input v-model="itemForm.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="奖品图片">
          <ImageUpload v-model="itemForm.imageUrl" tip="点击上传奖品图" />
        </el-form-item>
        <el-form-item label="总数量" prop="totalQty">
          <el-input-number v-model="itemForm.totalQty" :min="0" />
        </el-form-item>
        <el-form-item label="剩余数量">
          <el-input-number v-model="itemForm.remainQty" :min="0" />
        </el-form-item>
        <el-form-item label="是否赠品">
          <el-select v-model="itemForm.isGift">
            <el-option label="否" :value="0" />
            <el-option label="是" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
    </AppDialog>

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
          <el-button v-if="isAuth('prize:fan:save')" type="primary" @click="openCreateTier">新增档位</el-button>
          <span class="tier-tip">小程序底部按此处配置展示；抽数填 0 表示 ALL 档（价格按剩余抽数×单抽价计算）</span>
        </div>
        <el-table :data="drawTiers" border empty-text="暂无档位，请先添加">
          <el-table-column prop="drawCount" label="抽数" width="90">
            <template #default="{ row }">{{ formatDrawCount(row.drawCount) }}</template>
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
                <el-button v-if="isAuth('prize:fan:update')" link type="primary" @click="openEditTier(row)">编辑</el-button>
                <el-button v-if="isAuth('prize:fan:delete')" link type="danger" @click="handleDeleteTier(row)">删除</el-button>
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
          <el-input-number v-model="tierForm.drawCount" :min="0" :max="999" />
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

    <MallGoodsPickerDialog
      v-model="goodsPickerVisible"
      title="从商品列表添加一番赏赏品"
      @confirm="handlePickGoodsFromMall"
    />
  </el-card>
</template>

<style scoped>
.pool-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.tier-tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.box-manage {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 360px;
  max-height: calc(92vh - 120px);
  overflow: auto;
}

.box-manage__section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.box-manage__section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.box-manage__section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.box-chip-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.box-chip {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
  min-width: 120px;
  padding: 12px 14px;
  border: 1px solid var(--el-border-color);
  border-radius: 10px;
  background: var(--el-fill-color-blank);
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.box-chip:hover {
  border-color: var(--el-color-primary-light-5);
}

.box-chip--active {
  border-color: var(--el-color-primary);
  box-shadow: 0 0 0 1px var(--el-color-primary-light-7);
  background: var(--el-color-primary-light-9);
}

.box-chip__no {
  font-size: 14px;
  font-weight: 600;
}

.box-chip__meta {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.box-chip-add {
  align-self: stretch;
  min-height: 88px;
}

.box-manage__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-radius: 10px;
  background: var(--el-fill-color-light);
}

.box-manage__bar-info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 13px;
  color: var(--el-text-color-regular);
}

.box-manage__bar-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.box-manage__cover {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.box-manage__cover-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}
</style>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import {
  fetchWelfareTurntableTypeList,
  listWelfareTurntablePrizesApi,
  saveWelfareTurntableProbabilityApi,
  updateWelfareTurntableTypeNames,
  welfareTurntableApi,
} from '@/api/modules/welfare-turntable'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const SETTINGS_TAB = 'settings'

const loading = ref(false)
const categoryLoading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const categoryFormRef = ref()
const tableData = ref([])
const filteredData = ref([])
const editingId = ref(null)
const turntableTypes = ref([])
const activeTab = ref('')
const categorySaving = ref(false)

const prizeTypeOptions = [
  { label: 'PLUS币', value: 1 },
  { label: '优惠券', value: 2 },
]

const prizeTypeLabelMap = Object.fromEntries(prizeTypeOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  name: '',
  prizeType: '',
})

const form = reactive({
  name: '',
  prizeType: 1,
  prizeValue: '',
  probability: 0,
  sort: 0,
  turntableType: null,
})

const categoryForm = reactive({
  items: [],
})

const rules = {
  name: [{ required: true, message: '请输入奖品名称', trigger: 'blur' }],
  prizeType: [{ required: true, message: '请选择奖品类型', trigger: 'change' }],
  prizeValue: [{ required: true, message: '请输入奖品数值', trigger: 'blur' }],
  turntableType: [{ required: true, message: '请选择转盘类型', trigger: 'change' }],
}

const isSettingsTab = computed(() => activeTab.value === SETTINGS_TAB)
const currentType = computed(() => turntableTypes.value.find((item) => String(item.id) === activeTab.value) || null)
const typeLabelMap = computed(() => Object.fromEntries(turntableTypes.value.map((item) => [item.id, item.name])))

function formatPrizeType(value) {
  return prizeTypeLabelMap[value] ?? value ?? '-'
}

function formatTurntableType(value) {
  return typeLabelMap.value[value] ?? value ?? '-'
}

function prizeValueHint(type) {
  if (type === 1) return 'PLUS币数量，如 88'
  if (type === 2) return '优惠券模板 ID'
  return '奖品数值'
}

function getProbabilityTotal() {
  return filteredData.value.reduce((sum, row) => sum + Number(row.probability || 0), 0)
}

function buildQuery() {
  return {
    name: filters.name || undefined,
    prizeType: filters.prizeType === '' ? undefined : Number(filters.prizeType),
    turntableType: isSettingsTab.value || !activeTab.value ? undefined : Number(activeTab.value),
  }
}

async function loadTypes() {
  categoryLoading.value = true
  try {
    const list = await fetchWelfareTurntableTypeList()
    turntableTypes.value = Array.isArray(list) ? list : []
    syncCategoryForm()
    if (!activeTab.value || (activeTab.value !== SETTINGS_TAB && !turntableTypes.value.some((item) => String(item.id) === activeTab.value))) {
      activeTab.value = turntableTypes.value[0] ? String(turntableTypes.value[0].id) : SETTINGS_TAB
    }
  } catch (error) {
    turntableTypes.value = []
    showError(error?.msg || error?.message || '加载转盘类型失败')
  } finally {
    categoryLoading.value = false
  }
}

function syncCategoryForm() {
  categoryForm.items = turntableTypes.value.map((item) => ({
    id: item.id,
    name: item.name,
  }))
}

async function loadData() {
  if (isSettingsTab.value) {
    return
  }
  loading.value = true
  try {
    let list = []
    try {
      list = await listWelfareTurntablePrizesApi(buildQuery())
    } catch {
      const data = await welfareTurntableApi.page({ page: 1, limit: 100, ...buildQuery() })
      list = data.list
    }
    tableData.value = (list || []).map((item) => ({
      ...item,
      probability: Number(item.probability || 0),
    }))
    applyFilters()
  } catch (error) {
    showError(error?.msg || error?.message || '加载转盘奖品失败')
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  filteredData.value = tableData.value.filter((row) => {
    if (filters.name && !String(row.name || '').includes(filters.name.trim())) return false
    if (filters.prizeType !== '' && row.prizeType !== Number(filters.prizeType)) return false
    return true
  })
}

function handleTabChange() {
  Object.assign(filters, { name: '', prizeType: '' })
  if (isSettingsTab.value) {
    syncCategoryForm()
    return
  }
  loadData()
}

function handleSearch() {
  applyFilters()
}

function handleReset() {
  Object.assign(filters, { name: '', prizeType: '' })
  applyFilters()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    name: '',
    prizeType: 1,
    prizeValue: '',
    probability: 0,
    sort: 0,
    turntableType: currentType.value?.id ?? null,
    ...initial,
  })
}

function openCreate() {
  if (!currentType.value) {
    showError('请先选择转盘类型')
    return
  }
  editingId.value = null
  resetForm({
    turntableType: currentType.value.id,
    sort: filteredData.value.length + 1,
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  resetForm({
    ...row,
    probability: Number(row.probability || 0),
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    const payload = { ...form, probability: Number(form.probability || 0) }
    if (editingId.value) {
      await welfareTurntableApi.update({ ...payload, id: editingId.value })
      showSuccess('奖品已更新')
    } else {
      await welfareTurntableApi.save(payload)
      showSuccess('奖品已添加')
    }
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除奖品「${row.name}」吗？`)
  await welfareTurntableApi.delete({ id: row.id })
  showSuccess('奖品已删除')
  await loadData()
}

async function handleSaveProbability() {
  const total = getProbabilityTotal()
  if (total > 100) {
    showError(`概率总和 ${total.toFixed(2)}% 超过 100%，请调整后再保存`)
    return
  }
  loading.value = true
  try {
    await saveWelfareTurntableProbabilityApi({
      items: filteredData.value.map((row) => ({
        id: row.id,
        probability: row.probability,
      })),
    })
    showSuccess('概率配置已保存')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存概率失败')
  } finally {
    loading.value = false
  }
}

async function handleCategorySave() {
  const valid = await validateForm(categoryFormRef)
  if (!valid) return
  if (categoryForm.items.length !== 3) {
    showError('转盘类型固定为 3 种')
    return
  }
  categorySaving.value = true
  try {
    await updateWelfareTurntableTypeNames(categoryForm.items)
    showSuccess('转盘类型名称已保存')
    await loadTypes()
    if (!isSettingsTab.value) {
      await loadData()
    }
  } catch (error) {
    showError(error?.msg || error?.message || '保存转盘类型失败')
  } finally {
    categorySaving.value = false
  }
}

onMounted(async () => {
  await loadTypes()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>转盘配置</strong>
      </div>
    </template>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane
        v-for="item in turntableTypes"
        :key="item.id"
        :label="item.name"
        :name="String(item.id)"
      >
        <div class="tab-toolbar">
          <el-space>
            <el-button
              v-if="isAuth('welfare:turntable:update')"
              type="primary"
              @click="handleSaveProbability"
            >
              保存概率（合计 {{ getProbabilityTotal().toFixed(2) }}%）
            </el-button>
            <el-button v-if="isAuth('welfare:turntable:save')" type="primary" @click="openCreate">新增奖品</el-button>
          </el-space>
        </div>

        <el-form :inline="true" class="search-grid" @submit.prevent>
          <el-form-item label="奖品名称">
            <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="奖品类型">
            <el-select v-model="filters.prizeType" clearable placeholder="全部类型">
              <el-option v-for="option in prizeTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="filteredData" border empty-text="暂无转盘奖品">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="奖品名称" min-width="140" />
          <el-table-column prop="turntableType" label="转盘类型" width="110">
            <template #default="{ row }">{{ formatTurntableType(row.turntableType) }}</template>
          </el-table-column>
          <el-table-column prop="prizeType" label="奖品类型" width="100">
            <template #default="{ row }">{{ formatPrizeType(row.prizeType) }}</template>
          </el-table-column>
          <el-table-column prop="prizeValue" label="奖品数值" width="100" />
          <el-table-column label="概率(%)" width="150">
            <template #default="{ row }">
              <el-input-number
                v-if="isAuth('welfare:turntable:update')"
                v-model="row.probability"
                :min="0"
                :max="100"
                :precision="2"
                size="small"
              />
              <span v-else>{{ row.probability ?? 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="操作" min-width="140" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('welfare:turntable:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('welfare:turntable:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="类型设置" :name="SETTINGS_TAB">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="转盘类型固定为 3 种，仅可修改展示名称，不可新增或删除。"
          class="category-tip"
        />

        <el-form
          ref="categoryFormRef"
          v-loading="categoryLoading"
          :model="categoryForm"
          label-width="100px"
          class="category-form"
        >
          <el-form-item
            v-for="(item, index) in categoryForm.items"
            :key="item.id"
            :label="`类型 ${item.id}`"
            :prop="`items.${index}.name`"
            :rules="[{ required: true, message: '请输入类型名称', trigger: 'blur' }]"
          >
            <el-input v-model="item.name" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button
              v-if="isAuth('welfare:turntable:update')"
              type="primary"
              :loading="categorySaving"
              @click="handleCategorySave"
            >
              保存类型名称
            </el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>

    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑转盘奖品' : '新增转盘奖品'"
      width="560px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="转盘类型" prop="turntableType">
          <el-select v-model="form.turntableType" disabled placeholder="请选择转盘类型">
            <el-option
              v-for="item in turntableTypes"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="奖品名称" prop="name">
          <el-input v-model="form.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="奖品类型" prop="prizeType">
          <el-select v-model="form.prizeType">
            <el-option v-for="item in prizeTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖品数值" prop="prizeValue">
          <el-input v-model="form.prizeValue" :placeholder="prizeValueHint(form.prizeType)" />
        </el-form-item>
        <el-form-item label="概率(%)">
          <el-input-number v-model="form.probability" :min="0" :max="100" :precision="2" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.tab-toolbar {
  margin-bottom: 16px;
}

.category-tip {
  margin-bottom: 20px;
}

.category-form {
  max-width: 560px;
}
</style>

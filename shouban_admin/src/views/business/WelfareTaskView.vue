<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import {
  fetchWelfareTaskCategoryList,
  updateWelfareTaskCategoryNames,
  welfareTaskApi,
} from '@/api/modules/welfare-task'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTimeCell } from '@/utils/tool'

const SETTINGS_TAB = 'settings'

const loading = ref(false)
const categoryLoading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const categoryFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const categories = ref([])
const activeTab = ref('')
const categorySaving = ref(false)

const rewardTypeOptions = [
  { label: 'PLUS币', value: 1 },
  { label: '转盘次数', value: 2 },
  { label: '优惠券', value: 3 },
]

const taskCodeOptions = [
  { label: '首次商城下单', value: 'FIRST_MALL_ORDER' },
  { label: '首次PLUS抽奖', value: 'FIRST_PLUS_DRAW' },
  { label: '每日签到', value: 'DAILY_SIGN' },
  { label: '邀请好友', value: 'INVITE_FRIEND' },
]

const rewardTypeLabelMap = Object.fromEntries(rewardTypeOptions.map((item) => [item.value, item.label]))
const taskCodeLabelMap = Object.fromEntries(taskCodeOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  title: '',
  taskCode: '',
  rewardType: '',
})

const form = reactive({
  title: '',
  description: '',
  taskCode: '',
  rewardType: 1,
  rewardValue: '',
  dailyLimit: 1,
  category: null,
  sortOrder: 0,
})

const categoryForm = reactive({
  items: [],
})

const rules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  taskCode: [{ required: true, message: '请选择或输入任务编码', trigger: 'blur' }],
  rewardType: [{ required: true, message: '请选择奖励类型', trigger: 'change' }],
  rewardValue: [{ required: true, message: '请输入奖励数值', trigger: 'blur' }],
  category: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
}

const categoryRules = {
  items: [{ required: true, type: 'array', message: '任务类型不能为空', trigger: 'change' }],
}

const isSettingsTab = computed(() => activeTab.value === SETTINGS_TAB)
const currentCategory = computed(() => categories.value.find((item) => String(item.id) === activeTab.value) || null)
const categoryLabelMap = computed(() => Object.fromEntries(categories.value.map((item) => [item.id, item.name])))

function formatRewardType(value) {
  return rewardTypeLabelMap[value] ?? value ?? '-'
}

function formatTaskCode(value) {
  return taskCodeLabelMap[value] || value || '-'
}

function formatCategory(value) {
  return categoryLabelMap.value[value] ?? value ?? '-'
}

function rewardValueHint(type) {
  if (type === 1) return 'PLUS币数量，如 50'
  if (type === 2) return '转盘次数，如 1'
  if (type === 3) return '优惠券模板 ID'
  return '奖励数值'
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    title: filters.title || undefined,
    taskCode: filters.taskCode || undefined,
    rewardType: filters.rewardType === '' ? undefined : Number(filters.rewardType),
    category: isSettingsTab.value || !activeTab.value ? undefined : Number(activeTab.value),
  }
}

async function loadCategories() {
  categoryLoading.value = true
  try {
    const list = await fetchWelfareTaskCategoryList()
    categories.value = Array.isArray(list) ? list : []
    syncCategoryForm()
    if (!activeTab.value || (activeTab.value !== SETTINGS_TAB && !categories.value.some((item) => String(item.id) === activeTab.value))) {
      activeTab.value = categories.value[0] ? String(categories.value[0].id) : SETTINGS_TAB
    }
  } catch (error) {
    categories.value = []
    showError(error?.msg || error?.message || '加载任务类型失败')
  } finally {
    categoryLoading.value = false
  }
}

function syncCategoryForm() {
  categoryForm.items = categories.value.map((item) => ({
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
    const data = await welfareTaskApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载任务列表失败')
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  pageNum.value = 1
  if (isSettingsTab.value) {
    syncCategoryForm()
    return
  }
  loadData()
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { title: '', taskCode: '', rewardType: '' })
  pageNum.value = 1
  loadData()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    title: '',
    description: '',
    taskCode: '',
    rewardType: 1,
    rewardValue: '',
    dailyLimit: 1,
    category: currentCategory.value?.id ?? null,
    sortOrder: 0,
    ...initial,
  })
}

function openCreate() {
  if (!currentCategory.value) {
    showError('请先选择任务类型')
    return
  }
  editingId.value = null
  resetForm({ category: currentCategory.value.id })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await welfareTaskApi.info(row.id)
    resetForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载任务详情失败')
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
    const payload = { ...form }
    if (editingId.value) {
      await welfareTaskApi.update({ ...payload, id: editingId.value })
      showSuccess('任务已更新')
    } else {
      await welfareTaskApi.save(payload)
      showSuccess('任务已创建')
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
  await confirmAction(`确认删除任务「${row.title}」吗？`)
  await welfareTaskApi.delete({ id: row.id })
  showSuccess('任务已删除')
  loadData()
}

async function handleCategorySave() {
  const valid = await validateForm(categoryFormRef)
  if (!valid) return
  if (categoryForm.items.length !== 3) {
    showError('任务类型固定为 3 种')
    return
  }
  categorySaving.value = true
  try {
    await updateWelfareTaskCategoryNames(categoryForm.items)
    showSuccess('任务类型名称已保存')
    await loadCategories()
    if (!isSettingsTab.value) {
      loadData()
    }
  } catch (error) {
    showError(error?.msg || error?.message || '保存任务类型失败')
  } finally {
    categorySaving.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>任务配置</strong>
      </div>
    </template>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane
        v-for="item in categories"
        :key="item.id"
        :label="item.name"
        :name="String(item.id)"
      >
        <div class="tab-toolbar">
          <el-button v-if="isAuth('welfare:task:save')" type="primary" @click="openCreate">新增任务</el-button>
        </div>

        <el-form :inline="true" class="search-grid" @submit.prevent>
          <el-form-item label="任务标题">
            <el-input v-model="filters.title" clearable placeholder="标题模糊搜索" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="任务编码">
            <el-select v-model="filters.taskCode" clearable filterable allow-create placeholder="全部编码">
              <el-option v-for="option in taskCodeOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="奖励类型">
            <el-select v-model="filters.rewardType" clearable placeholder="全部类型">
              <el-option v-for="option in rewardTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="tableData" border empty-text="暂无任务">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="任务标题" min-width="140" />
          <el-table-column prop="description" label="任务描述" min-width="180" />
          <el-table-column prop="taskCode" label="任务编码" min-width="150">
            <template #default="{ row }">{{ formatTaskCode(row.taskCode) }}</template>
          </el-table-column>
          <el-table-column prop="category" label="任务类型" width="110">
            <template #default="{ row }">{{ formatCategory(row.category) }}</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column prop="rewardType" label="奖励类型" width="100">
            <template #default="{ row }">{{ formatRewardType(row.rewardType) }}</template>
          </el-table-column>
          <el-table-column prop="rewardValue" label="奖励数值" width="100" />
          <el-table-column prop="dailyLimit" label="每日上限" width="90" />
          <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
          <el-table-column label="操作" min-width="160" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('welfare:task:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('welfare:task:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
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
      </el-tab-pane>

      <el-tab-pane label="类型设置" :name="SETTINGS_TAB">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="任务类型固定为 3 种，仅可修改展示名称，不可新增或删除。"
          class="category-tip"
        />

        <el-form
          ref="categoryFormRef"
          v-loading="categoryLoading"
          :model="categoryForm"
          :rules="categoryRules"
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
              v-if="isAuth('welfare:task:update')"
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
      :title="editingId ? '编辑任务' : '新增任务'"
      width="640px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务类型" prop="category">
          <el-select v-model="form.category" disabled placeholder="请选择任务类型">
            <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="任务编码" prop="taskCode">
          <el-select v-model="form.taskCode" filterable allow-create placeholder="选择或输入编码">
            <el-option v-for="item in taskCodeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="奖励类型" prop="rewardType">
          <el-select v-model="form.rewardType">
            <el-option v-for="item in rewardTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖励数值" prop="rewardValue">
          <el-input v-model="form.rewardValue" :placeholder="rewardValueHint(form.rewardType)" />
        </el-form-item>
        <el-form-item label="每日上限">
          <el-input-number v-model="form.dailyLimit" :min="1" />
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

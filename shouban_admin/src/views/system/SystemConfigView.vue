<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import ConfigSectionView from '@/views/settings/ConfigSectionView.vue'
import FeatureSwitchesView from '@/views/settings/FeatureSwitchesView.vue'
import SmsTemplateView from '@/views/business/SmsTemplateView.vue'
import { getSystemConfigTabKeys } from '@/config/config-sections'
import {
  deleteSystemConfigApi,
  getSystemConfigListApi,
  refreshSystemConfigApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const route = useRoute()
const router = useRouter()

const MAIN_TABS = ['feature-switches', 'params', 'file-storage', 'sms-settings', 'sms-templates']
const MANAGED_CONFIG_KEYS = getSystemConfigTabKeys()

function resolveMainTab(panel = route.query.panel) {
  const value = String(panel || '').trim()
  if (!value) {
    return 'feature-switches'
  }
  return MAIN_TABS.includes(value) ? value : 'feature-switches'
}

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const groups = ref([])
const activeTab = ref('')
const tableData = ref([])
const editingId = ref(null)
const mainTab = ref(resolveMainTab())

const filters = reactive({
  paramKey: '',
})

const form = reactive({
  id: null,
  paramKey: '',
  paramValue: '',
  status: '1',
  remark: '',
  paramType: '',
  paramTypeDesc: '',
})

const rules = {
  paramKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
}

function syncMainTabToRoute(tab) {
  const nextQuery = { ...route.query }
  if (tab === 'feature-switches') {
    delete nextQuery.panel
  } else if (tab === 'params') {
    nextQuery.panel = 'params'
  } else {
    nextQuery.panel = tab
  }
  router.replace({ query: nextQuery })
}

function syncTableData() {
  const list = groups.value.find((item) => item.paramType === activeTab.value)?.list || []
  const keyword = filters.paramKey.trim().toLowerCase()
  if (!keyword) {
    tableData.value = list
    return
  }
  tableData.value = list.filter((row) => {
    const key = String(row.paramKey || '').toLowerCase()
    const remark = String(row.remark || '').toLowerCase()
    return key.includes(keyword) || remark.includes(keyword)
  })
}

function handleSearch() {
  syncTableData()
}

function handleReset() {
  filters.paramKey = ''
  syncTableData()
}

async function loadData() {
  loading.value = true
  try {
    const data = await getSystemConfigListApi()
    groups.value = (data || [])
      .map((item) => ({
        paramType: item.paramType,
        paramTypeDesc: item.paramTypeDesc || item.paramType,
        list: (item.sysConfigEntityList || []).filter((row) => !MANAGED_CONFIG_KEYS.has(row.paramKey)),
      }))
      .filter((item) => item.list.length > 0)
    if (!activeTab.value || !groups.value.some((item) => item.paramType === activeTab.value)) {
      activeTab.value = groups.value[0]?.paramType || ''
    }
    syncTableData()
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  syncTableData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    id: null,
    paramKey: '',
    paramValue: '',
    status: '1',
    remark: '',
    paramType: activeTab.value,
    paramTypeDesc: groups.value.find((item) => item.paramType === activeTab.value)?.paramTypeDesc || '',
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    id: row.id,
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status: row.status || '1',
    remark: row.remark || '',
    paramType: row.paramType || activeTab.value,
    paramTypeDesc: row.paramTypeDesc,
  })
  dialogVisible.value = true
}

async function toggleStatus(row, status) {
  await updateSystemConfigApi({
    id: row.id,
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status,
    remark: row.remark || '',
    paramType: row.paramType || activeTab.value,
    paramTypeDesc: row.paramTypeDesc || '',
  })
  showSuccess(status === '1' ? '配置已启用' : '配置已禁用')
  row.status = status
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (editingId.value) await updateSystemConfigApi({ ...form })
    else await saveSystemConfigApi({ ...form })
    showSuccess(editingId.value ? '配置已更新' : '配置已新增')
    dialogVisible.value = false
    await loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除配置“${row.paramKey}”吗？`)
  await deleteSystemConfigApi([row.id])
  showSuccess('配置已删除')
  await loadData()
}

async function handleRefresh() {
  await refreshSystemConfigApi()
  showSuccess('配置缓存已刷新')
}

watch(mainTab, (tab) => {
  if (resolveMainTab(route.query.panel) !== tab) {
    syncMainTabToRoute(tab)
  }
})

watch(
  () => route.query.panel,
  (panel) => {
    const nextTab = resolveMainTab(panel)
    if (nextTab !== mainTab.value) {
      mainTab.value = nextTab
    }
  },
)

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>系统配置</strong>
        <el-space v-if="mainTab === 'params' || mainTab === 'feature-switches'">
          <el-button v-if="mainTab === 'params' && isAuth('sys:config:save')" type="primary" @click="openCreate">新增配置</el-button>
          <el-button v-if="isAuth('sys:config:update')" @click="handleRefresh">刷新缓存</el-button>
        </el-space>
      </div>
    </template>

    <el-tabs v-model="mainTab" class="system-config-tabs">
      <el-tab-pane label="开关配置" name="feature-switches" lazy>
        <FeatureSwitchesView />
      </el-tab-pane>

      <el-tab-pane label="系统参数" name="params">
        <el-form v-if="groups.length" :inline="true" class="search-grid" @submit.prevent="handleSearch">
          <el-form-item label="配置键">
            <el-input v-model="filters.paramKey" clearable placeholder="配置键或备注模糊搜索" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>
        <el-tabs v-if="groups.length" v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane v-for="item in groups" :key="item.paramType" :label="item.paramTypeDesc" :name="item.paramType">
            <el-table v-loading="loading" :data="tableData" border>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="paramKey" label="配置键" min-width="200" />
              <el-table-column prop="paramValue" label="配置值" min-width="320" />
              <el-table-column prop="remark" label="备注" min-width="180" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="{ row }">
                  <StatusSwitch
                    v-if="isAuth('sys:config:update')"
                    :model-value="row.status"
                    active-value="1"
                    inactive-value="0"
                    active-text="启用"
                    inactive-text="禁用"
                    @change="(value) => toggleStatus(row, value)"
                  />
                  <el-tag v-else :type="row.status === '1' ? 'success' : 'info'">{{ row.status === '1' ? '启用' : '禁用' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-space>
                    <el-button v-if="isAuth('sys:config:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
                    <el-button v-if="isAuth('sys:config:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
                  </el-space>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
        <el-empty v-else description="暂无配置数据" />
      </el-tab-pane>

      <el-tab-pane label="文件存储" name="file-storage" lazy>
        <ConfigSectionView section-id="file-storage" embedded />
      </el-tab-pane>

      <el-tab-pane label="短信平台" name="sms-settings" lazy>
        <ConfigSectionView section-id="sms-settings" embedded />
      </el-tab-pane>

      <el-tab-pane label="短信模板" name="sms-templates" lazy>
        <SmsTemplateView />
      </el-tab-pane>
    </el-tabs>

    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑配置' : '新增配置'"
      :loading="dialogLoading"
      width="640px"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="配置键" prop="paramKey">
          <el-input v-model="form.paramKey" :readonly="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="配置值" prop="paramValue">
          <el-input v-model="form.paramValue" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.system-config-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}
</style>

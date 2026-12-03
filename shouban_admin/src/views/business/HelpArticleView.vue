<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import {
  deleteHelpCategoryApi,
  getHelpCategoryPageApi,
  helpArticleApi,
  saveHelpCategoryApi,
  updateHelpCategoryApi,
} from '@/api/modules/help-article'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const activeTab = ref('article')

// ---------- 帮助文章 ----------
const articleLoading = ref(false)
const articleDialogVisible = ref(false)
const articleDetailVisible = ref(false)
const articleDialogLoading = ref(false)
const articleDetailLoading = ref(false)
const articleFormRef = ref()
const articleTableData = ref([])
const articleTotal = ref(0)
const articlePageNum = ref(1)
const articlePageSize = ref(10)
const articleEditingId = ref(null)
const articleDetailData = ref(null)
const categoryOptions = ref([])

const articleFilters = reactive({
  title: '',
  categoryId: '',
})

const articleForm = reactive({
  categoryId: null,
  title: '',
  content: '',
  sort: 0,
})

const articleRules = {
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }],
}

function buildArticleQuery() {
  return {
    page: articlePageNum.value,
    limit: articlePageSize.value,
    title: articleFilters.title || undefined,
    categoryId: articleFilters.categoryId === '' ? undefined : Number(articleFilters.categoryId),
  }
}

async function loadCategoryOptions() {
  try {
    const data = await getHelpCategoryPageApi({ page: 1, limit: 200 })
    categoryOptions.value = data.list || []
  } catch {
    categoryOptions.value = []
  }
}

async function loadArticles() {
  articleLoading.value = true
  try {
    const data = await helpArticleApi.page(buildArticleQuery())
    articleTableData.value = data.list
    articleTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载帮助文章失败')
  } finally {
    articleLoading.value = false
  }
}

function handleArticleSearch() {
  articlePageNum.value = 1
  loadArticles()
}

function handleArticleReset() {
  Object.assign(articleFilters, { title: '', categoryId: '' })
  articlePageNum.value = 1
  loadArticles()
}

function resetArticleForm(initial = {}) {
  Object.assign(articleForm, {
    categoryId: null,
    title: '',
    content: '',
    sort: 0,
    ...initial,
  })
}

function openArticleCreate() {
  articleEditingId.value = null
  resetArticleForm()
  articleDialogVisible.value = true
}

async function openArticleEdit(row) {
  articleEditingId.value = row.id
  articleDialogVisible.value = true
  articleDialogLoading.value = true
  try {
    const data = await helpArticleApi.info(row.id)
    resetArticleForm(data || row)
  } catch (error) {
    showError(error?.msg || error?.message || '加载文章详情失败')
    articleDialogVisible.value = false
  } finally {
    articleDialogLoading.value = false
  }
}

async function openArticleDetail(row) {
  articleDetailVisible.value = true
  articleDetailLoading.value = true
  try {
    articleDetailData.value = await helpArticleApi.info(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载文章详情失败')
    articleDetailVisible.value = false
  } finally {
    articleDetailLoading.value = false
  }
}

async function handleArticleSubmit() {
  const valid = await validateForm(articleFormRef)
  if (!valid) return
  articleDialogLoading.value = true
  try {
    const payload = { ...articleForm }
    if (articleEditingId.value) {
      await helpArticleApi.update({ ...payload, id: articleEditingId.value })
      showSuccess('文章已更新')
    } else {
      await helpArticleApi.save(payload)
      showSuccess('文章已创建')
    }
    articleDialogVisible.value = false
    loadArticles()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    articleDialogLoading.value = false
  }
}

async function handleArticleDelete(row) {
  await confirmAction(`确认删除文章「${row.title}」吗？`)
  await helpArticleApi.delete({ id: row.id })
  showSuccess('文章已删除')
  loadArticles()
}

// ---------- 帮助分类 ----------
const categoryLoading = ref(false)
const categoryDialogVisible = ref(false)
const categoryDialogLoading = ref(false)
const categoryFormRef = ref()
const categoryTableData = ref([])
const categoryTotal = ref(0)
const categoryPageNum = ref(1)
const categoryPageSize = ref(10)
const categoryEditingId = ref(null)

const categoryFilters = reactive({
  name: '',
})

const categoryForm = reactive({
  name: '',
  sort: 0,
})

const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

function buildCategoryQuery() {
  return {
    page: categoryPageNum.value,
    limit: categoryPageSize.value,
    name: categoryFilters.name || undefined,
  }
}

async function loadCategories() {
  categoryLoading.value = true
  try {
    const data = await getHelpCategoryPageApi(buildCategoryQuery())
    categoryTableData.value = data.list
    categoryTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载帮助分类失败')
  } finally {
    categoryLoading.value = false
  }
}

function handleCategorySearch() {
  categoryPageNum.value = 1
  loadCategories()
}

function handleCategoryReset() {
  Object.assign(categoryFilters, { name: '' })
  categoryPageNum.value = 1
  loadCategories()
}

function resetCategoryForm(initial = {}) {
  Object.assign(categoryForm, { name: '', sort: 0, ...initial })
}

function openCategoryCreate() {
  categoryEditingId.value = null
  resetCategoryForm()
  categoryDialogVisible.value = true
}

function openCategoryEdit(row) {
  categoryEditingId.value = row.id
  resetCategoryForm(row)
  categoryDialogVisible.value = true
}

async function handleCategorySubmit() {
  const valid = await validateForm(categoryFormRef)
  if (!valid) return
  categoryDialogLoading.value = true
  try {
    const payload = { ...categoryForm }
    if (categoryEditingId.value) {
      await updateHelpCategoryApi({ ...payload, id: categoryEditingId.value })
      showSuccess('分类已更新')
    } else {
      await saveHelpCategoryApi(payload)
      showSuccess('分类已创建')
    }
    categoryDialogVisible.value = false
    await Promise.all([loadCategories(), loadCategoryOptions()])
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    categoryDialogLoading.value = false
  }
}

async function handleCategoryDelete(row) {
  await confirmAction(`确认删除分类「${row.name}」吗？`)
  await deleteHelpCategoryApi({ id: row.id })
  showSuccess('分类已删除')
  await Promise.all([loadCategories(), loadCategoryOptions()])
}

function handleTabChange(name) {
  if (name === 'article') {
    loadArticles()
  } else {
    loadCategories()
  }
}

onMounted(async () => {
  await loadCategoryOptions()
  loadArticles()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>帮助文章</strong>
      </div>
    </template>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="文章列表" name="article">
        <div class="tab-toolbar">
          <el-button v-if="isAuth('help:article:save')" type="primary" @click="openArticleCreate">新增文章</el-button>
        </div>

        <el-form :inline="true" class="search-grid" @submit.prevent>
          <el-form-item label="文章标题">
            <el-input v-model="articleFilters.title" clearable placeholder="标题模糊搜索" @keyup.enter="handleArticleSearch" />
          </el-form-item>
          <el-form-item label="所属分类">
            <el-select v-model="articleFilters.categoryId" clearable placeholder="全部分类">
              <el-option
                v-for="item in categoryOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleArticleSearch">搜索</el-button>
              <el-button @click="handleArticleReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>

        <el-table v-loading="articleLoading" :data="articleTableData" border empty-text="暂无帮助文章">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="文章标题" min-width="180" />
          <el-table-column prop="categoryName" label="所属分类" min-width="120" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
          <el-table-column prop="updateTime" label="更新时间" min-width="170" :formatter="formatDateTimeCell" />
          <el-table-column label="操作" min-width="200" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('help:article:info')" link type="primary" @click="openArticleDetail(row)">详情</el-button>
                <el-button v-if="isAuth('help:article:update')" link type="primary" @click="openArticleEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('help:article:delete')" link type="danger" @click="handleArticleDelete(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>

        <BasePagination
          :current-page="articlePageNum"
          :page-size="articlePageSize"
          :total="articleTotal"
          @update:current-page="articlePageNum = $event; loadArticles()"
          @update:page-size="articlePageSize = $event; articlePageNum = 1; loadArticles()"
        />
      </el-tab-pane>

      <el-tab-pane label="分类管理" name="category">
        <div class="tab-toolbar">
          <el-button v-if="isAuth('help:category:save')" type="primary" @click="openCategoryCreate">新增分类</el-button>
        </div>

        <el-form :inline="true" class="search-grid" @submit.prevent>
          <el-form-item label="分类名称">
            <el-input v-model="categoryFilters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleCategorySearch" />
          </el-form-item>
          <el-form-item>
            <el-space>
              <el-button type="primary" @click="handleCategorySearch">搜索</el-button>
              <el-button @click="handleCategoryReset">重置</el-button>
            </el-space>
          </el-form-item>
        </el-form>

        <el-table v-loading="categoryLoading" :data="categoryTableData" border empty-text="暂无帮助分类">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="分类名称" min-width="160" />
          <el-table-column prop="articleCount" label="文章数量" width="100" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
          <el-table-column label="操作" min-width="160" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('help:category:update')" link type="primary" @click="openCategoryEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('help:category:delete')" link type="danger" @click="handleCategoryDelete(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>

        <BasePagination
          :current-page="categoryPageNum"
          :page-size="categoryPageSize"
          :total="categoryTotal"
          @update:current-page="categoryPageNum = $event; loadCategories()"
          @update:page-size="categoryPageSize = $event; categoryPageNum = 1; loadCategories()"
        />
      </el-tab-pane>
    </el-tabs>

    <AppDialog
      v-model="articleDialogVisible"
      :title="articleEditingId ? '编辑帮助文章' : '新增帮助文章'"
      width="720px"
      :loading="articleDialogLoading"
      @confirm="handleArticleSubmit"
    >
      <el-form ref="articleFormRef" :model="articleForm" :rules="articleRules" label-width="100px">
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="articleForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="文章标题" prop="title">
          <el-input v-model="articleForm.title" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="articleForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="文章内容" prop="content">
          <el-input v-model="articleForm.content" type="textarea" :rows="10" placeholder="支持富文本 HTML" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="articleDetailVisible"
      title="帮助文章详情"
      width="720px"
      :loading="articleDetailLoading"
      @confirm="articleDetailVisible = false"
    >
      <el-descriptions v-if="articleDetailData" :column="2" border>
        <el-descriptions-item label="文章标题" :span="2">{{ articleDetailData.title }}</el-descriptions-item>
        <el-descriptions-item label="所属分类">{{ articleDetailData.categoryName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="排序">{{ articleDetailData.sort ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(articleDetailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(articleDetailData.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="文章内容" :span="2">
          <div class="article-content-preview">{{ articleDetailData.content || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </AppDialog>

    <AppDialog
      v-model="categoryDialogVisible"
      :title="categoryEditingId ? '编辑帮助分类' : '新增帮助分类'"
      width="480px"
      :loading="categoryDialogLoading"
      @confirm="handleCategorySubmit"
    >
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.tab-toolbar {
  margin-bottom: 12px;
}

.article-content-preview {
  max-height: 320px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>

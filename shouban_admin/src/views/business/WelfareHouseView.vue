<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { drawWelfareHouseApi, welfareHouseApi } from '@/api/modules/welfare-house'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth, formatDateTime, formatDateTimeCell } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogLoading = ref(false)
const detailLoading = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const editingId = ref(null)
const detailData = ref(null)

const houseTypeOptions = [
  { label: '官方赏屋', value: 1 },
  { label: '玩家赏屋', value: 2 },
]

const statusOptions = [
  { label: '草稿', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已结束', value: 2 },
]

const houseTypeLabelMap = Object.fromEntries(houseTypeOptions.map((item) => [item.value, item.label]))
const statusLabelMap = Object.fromEntries(statusOptions.map((item) => [item.value, item.label]))

const filters = reactive({
  name: '',
  houseType: '',
  status: '',
})

const form = reactive({
  name: '',
  intro: '',
  status: 1,
  prizes: [{ prizeName: '', prizeImage: '' }],
})

const rules = {
  name: [{ required: true, message: '请输入赏屋名称', trigger: 'blur' }],
}

function formatHouseType(value) {
  return houseTypeLabelMap[value] ?? value ?? '-'
}

function formatStatus(status) {
  return statusLabelMap[status] ?? status ?? '-'
}

function formatRoomType(roomType, hasPassword) {
  if (roomType === 2 || hasPassword) {
    return '需密码'
  }
  return '无密码'
}

function formatOpenType(openType) {
  return openType === 2 ? '手动开奖' : '定时开奖'
}

function formatDrawTime(value) {
  if (!value) {
    return '-'
  }
  return String(value).replace('T', ' ').slice(0, 16)
}

function buildQuery() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    name: filters.name || undefined,
    houseType: filters.houseType === '' ? undefined : Number(filters.houseType),
    status: filters.status === '' ? undefined : Number(filters.status),
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await welfareHouseApi.page(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载赏屋列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { name: '', houseType: '', status: '' })
  pageNum.value = 1
  loadData()
}

function resetForm(initial = {}) {
  Object.assign(form, {
    name: '',
    intro: '',
    status: 1,
    prizes: [{ prizeName: '', prizeImage: '' }],
    ...initial,
  })
}

function addPrizeRow() {
  form.prizes.push({ prizeName: '', prizeImage: '' })
}

function removePrizeRow(index) {
  if (form.prizes.length <= 1) {
    showError('至少保留一个奖品')
    return
  }
  form.prizes.splice(index, 1)
}

function openCreate() {
  editingId.value = null
  resetForm({ status: 1 })
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await welfareHouseApi.info(row.id)
    resetForm({
      name: data.name,
      intro: data.intro || '',
      status: data.status,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载赏屋详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await welfareHouseApi.info(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载赏屋详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return

  if (editingId.value) {
    dialogLoading.value = true
    try {
      await welfareHouseApi.update({
        id: editingId.value,
        name: form.name,
        intro: form.intro,
        status: form.status,
      })
      showSuccess('赏屋已更新')
      dialogVisible.value = false
      loadData()
    } catch (error) {
      showError(error?.msg || error?.message || '更新失败')
    } finally {
      dialogLoading.value = false
    }
    return
  }

  const prizes = form.prizes.filter((item) => item.prizeName?.trim())
  if (!prizes.length) {
    showError('请至少配置一个奖品')
    return
  }

  dialogLoading.value = true
  try {
    await welfareHouseApi.save({
      name: form.name,
      intro: form.intro,
      status: form.status,
      prizes,
    })
    showSuccess('官方赏屋已创建')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '创建失败')
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除草稿赏屋「${row.name}」吗？`)
  await welfareHouseApi.delete({ id: row.id })
  showSuccess('赏屋已删除')
  loadData()
}

async function handleDraw(row) {
  await confirmAction(`确认对赏屋「${row.name}」执行开奖吗？`)
  try {
    await drawWelfareHouseApi({ id: row.id })
    showSuccess('开奖成功')
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '开奖失败')
  }
}

function canDraw(row) {
  return row.status === 1
}

function canDelete(row) {
  return row.status === 0
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>赏屋管理</strong>
        <el-button v-if="isAuth('welfare:house:save')" type="primary" @click="openCreate">新增官方赏屋</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent>
      <el-form-item label="赏屋名称">
        <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="赏屋类型">
        <el-select v-model="filters.houseType" clearable placeholder="全部类型">
          <el-option v-for="item in houseTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="赏屋状态">
        <el-select v-model="filters.status" clearable placeholder="全部状态">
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无赏屋">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="赏屋名称" min-width="160" />
      <el-table-column prop="houseType" label="类型" width="100">
        <template #default="{ row }">{{ formatHouseType(row.houseType) }}</template>
      </el-table-column>
      <el-table-column prop="creatorName" label="创建者" min-width="120">
        <template #default="{ row }">
          <UserNicknameLink v-if="row.creatorId" :user-id="row.creatorId" :name="row.creatorName" />
          <span v-else>{{ row.creatorName || '官方' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="creatorPhone" label="创建者手机" width="130" />
      <el-table-column prop="joinCount" label="参与人数" width="90" />
      <el-table-column prop="prizeCount" label="奖品数" width="80" />
      <el-table-column prop="roomType" label="房间类型" width="100">
        <template #default="{ row }">{{ formatRoomType(row.roomType, row.hasPassword) }}</template>
      </el-table-column>
      <el-table-column prop="openType" label="开奖方式" width="100">
        <template #default="{ row }">{{ formatOpenType(row.openType) }}</template>
      </el-table-column>
      <el-table-column prop="drawTime" label="开奖时间" min-width="160">
        <template #default="{ row }">{{ formatDrawTime(row.drawTime) }}</template>
      </el-table-column>
      <el-table-column prop="totalValue" label="总价值" width="90" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'info' : 'warning'">
            {{ formatStatus(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" :formatter="formatDateTimeCell" />
      <el-table-column label="操作" min-width="240" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('welfare:house:info')" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="isAuth('welfare:house:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button
              v-if="isAuth('welfare:house:draw') && canDraw(row)"
              link
              type="success"
              @click="handleDraw(row)"
            >
              开奖
            </el-button>
            <el-button
              v-if="isAuth('welfare:house:delete') && canDelete(row)"
              link
              type="danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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
      :title="editingId ? '编辑赏屋' : '新增官方赏屋'"
      width="760px"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="赏屋名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="赏屋简介">
          <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="赏屋状态">
          <el-select v-model="form.status">
            <el-option label="草稿" :value="0" />
            <el-option label="进行中" :value="1" />
          </el-select>
        </el-form-item>
        <template v-if="!editingId">
          <el-divider content-position="left">奖品配置</el-divider>
          <div v-for="(prize, index) in form.prizes" :key="index" class="prize-row">
            <el-form-item :label="`奖品${index + 1}`" required>
              <div class="prize-fields">
                <el-input v-model="prize.prizeName" placeholder="奖品名称" maxlength="100" />
                <ImageUpload v-model="prize.prizeImage" tip="上传奖品图" />
                <el-button v-if="form.prizes.length > 1" link type="danger" @click="removePrizeRow(index)">移除</el-button>
              </div>
            </el-form-item>
          </div>
          <el-button link type="primary" @click="addPrizeRow">+ 添加奖品</el-button>
        </template>
      </el-form>
    </AppDialog>

    <AppDialog v-model="detailVisible" title="赏屋详情" width="800px" :loading="detailLoading" @confirm="detailVisible = false">
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="赏屋名称">{{ detailData.name }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ formatHouseType(detailData.houseType) }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ formatStatus(detailData.status) }}</el-descriptions-item>
          <el-descriptions-item label="参与人数">{{ detailData.joinCount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="房间类型">{{ formatRoomType(detailData.roomType, detailData.hasPassword) }}</el-descriptions-item>
          <el-descriptions-item label="开奖方式">{{ formatOpenType(detailData.openType) }}</el-descriptions-item>
          <el-descriptions-item label="开奖时间">{{ formatDrawTime(detailData.drawTime) }}</el-descriptions-item>
          <el-descriptions-item label="奖品数">{{ detailData.prizeCount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="创建者">
            <UserNicknameLink v-if="detailData.creatorId" :user-id="detailData.creatorId" :name="detailData.creatorName" />
            <span v-else>{{ detailData.creatorName || '官方' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="创建者手机">{{ detailData.creatorPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="总价值">{{ detailData.totalValue ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="简介" :span="2">{{ detailData.intro || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">奖品列表</el-divider>
        <el-table :data="detailData.prizes || []" border empty-text="暂无奖品">
          <el-table-column prop="prizeName" label="奖品名称" min-width="140" />
          <el-table-column prop="prizeImage" label="奖品图片" width="100">
            <template #default="{ row }">
              <el-image v-if="row.prizeImage" :src="row.prizeImage" fit="cover" style="width: 48px; height: 48px" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="winnerUserName" label="中奖用户" min-width="120">
            <template #default="{ row }">
              <UserNicknameLink :user-id="row.winnerUserId" :name="row.winnerUserName" />
            </template>
          </el-table-column>
        </el-table>
      </template>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.prize-row {
  margin-bottom: 8px;
}

.prize-fields {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}
</style>

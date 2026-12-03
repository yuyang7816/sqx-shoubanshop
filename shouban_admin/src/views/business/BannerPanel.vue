<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import BannerUrlField from '@/components/common/BannerUrlField.vue'
import StatusSwitch from '@/components/common/StatusSwitch.vue'
import { bannerApi, updateBannerStateApi } from '@/api/modules/banner'
import { showSuccess } from '@/utils/modal'

const props = defineProps({
  classify: {
    type: Number,
    required: true,
  },
  title: {
    type: String,
    required: true,
  },
  description: {
    type: String,
    default: '',
  },
  showUrlField: {
    type: Boolean,
    default: true,
  },
  urlPlaceholder: {
    type: String,
    default: '选择或输入跳转页面',
  },
})

const filterDefaults = {
  name: '',
  state: '',
}

const stateOptions = [
  { label: '显示', value: 1 },
  { label: '隐藏', value: 2 },
]

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: '名称', minWidth: 140 },
  { prop: 'imageUrl', label: '图片', minWidth: 120 },
  { prop: 'sort', label: '排序', width: 80 },
  { prop: 'state', label: '状态', width: 100 },
]

async function toggleState(row) {
  const state = row.state === 1 ? 2 : 1
  await updateBannerStateApi({ id: row.id, state })
  showSuccess('状态已更新')
  row.state = state
}
</script>

<template>
  <div class="banner-panel">
    <el-alert
      v-if="description"
      type="info"
      show-icon
      :closable="false"
      class="banner-panel__tip"
      :title="description"
    />
    <CrudPage
      :title="title"
      :api="bannerApi"
      :columns="columns"
      :default-query="{ classify }"
      :filter-defaults="filterDefaults"
      :create-defaults="{ classify, sort: 100, state: 1 }"
    >
      <template #filters="{ filters }">
        <el-form-item label="名称">
          <el-input v-model="filters.name" clearable placeholder="名称模糊搜索" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.state" clearable placeholder="全部状态">
            <el-option v-for="item in stateOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </template>
      <template #column-state="{ row }">
        <StatusSwitch
          :model-value="row.state"
          :active-value="1"
          :inactive-value="2"
          active-text="显示"
          inactive-text="隐藏"
          @change="() => toggleState(row)"
        />
      </template>
      <template #column-imageUrl="{ row }">
        <el-image
          v-if="row.imageUrl"
          :src="row.imageUrl"
          fit="cover"
          :preview-src-list="[row.imageUrl]"
          style="width: 72px; height: 48px; border-radius: 6px; overflow: hidden;"
        />
        <span v-else>-</span>
      </template>
      <template #form="{ form }">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图片">
          <ImageUpload v-model="form.imageUrl" tip="点击上传图片" />
        </el-form-item>
        <el-form-item v-if="showUrlField" label="跳转地址">
          <BannerUrlField v-model="form.url" :placeholder="urlPlaceholder" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <StatusSwitch
            v-model="form.state"
            :active-value="1"
            :inactive-value="2"
            active-text="显示"
            inactive-text="隐藏"
          />
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </template>
    </CrudPage>
  </div>
</template>

<style scoped>
.banner-panel__tip {
  margin-bottom: 16px;
}
</style>

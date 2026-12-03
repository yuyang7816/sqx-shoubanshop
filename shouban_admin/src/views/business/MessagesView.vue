<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUploadMultiple from '@/components/common/ImageUploadMultiple.vue'
import { messagesApi } from '@/api/modules/messages'

const typeOptions = [
  { label: '系统公告', value: 1 },
  { label: '用户消息', value: 2 },
]

const readOptions = [
  { label: '未读', value: 0 },
  { label: '已读', value: 1 },
]

const filterDefaults = {
  title: '',
  type: '',
  phone: '',
  isRead: '',
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'title', label: '标题', minWidth: 160 },
  { type: 'enum', prop: 'type', label: '类型', width: 100, options: typeOptions },
  { type: 'user', prop: 'userName', label: '用户', minWidth: 120 },
  { type: 'enum', prop: 'isRead', label: '已读', width: 80, options: readOptions },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="消息管理"
    :api="messagesApi"
    :columns="columns"
    :filter-defaults="filterDefaults"
    :create-defaults="{ type: 1, isRead: 0 }"
    show-detail
    :detail-extra-fields="[
      { key: 'content', label: '内容', span: 2, type: 'textarea' },
      { key: 'url', label: '跳转链接', span: 2 },
      { key: 'dataId', label: '关联数据ID' },
      { key: 'imageUrls', label: '图片', span: 2, type: 'images' },
    ]"
    :detail-hidden-fields="['updateTime']"
  >
    <template #filters="{ filters }">
      <el-form-item label="标题">
        <el-input v-model="filters.title" clearable placeholder="标题模糊搜索" />
      </el-form-item>
      <el-form-item label="消息类型">
        <el-select v-model="filters.type" clearable placeholder="全部类型">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="filters.phone" clearable placeholder="精确匹配手机号" />
      </el-form-item>
      <el-form-item label="已读状态">
        <el-select v-model="filters.isRead" clearable placeholder="全部">
          <el-option v-for="item in readOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </template>
    <template #form="{ form }">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
      <el-form-item label="图片">
        <ImageUploadMultiple v-model="form.imageUrls" tip="上传消息图片" :limit="9" />
      </el-form-item>
      <el-form-item label="跳转链接"><el-input v-model="form.url" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="系统公告" :value="1" />
          <el-option label="用户消息" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="0" /></el-form-item>
      <el-form-item label="关联数据ID"><el-input-number v-model="form.dataId" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>

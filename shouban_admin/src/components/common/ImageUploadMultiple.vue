<script setup>
import { computed, ref, watch } from 'vue'
import { uploadFileApi } from '@/api/modules/system-config'
import { parseImageList } from '@/utils/detailField'
import { showError } from '@/utils/modal'
import { resolveMediaUrl } from '@/utils/tool'

const props = defineProps({
  modelValue: { type: String, default: '' },
  tip: { type: String, default: '上传图片' },
  /** 最多上传张数，0 表示不限制 */
  limit: { type: Number, default: 0 },
})

const emit = defineEmits(['update:modelValue'])

const listRef = ref([])
const uploadingCount = ref(0)

watch(
  () => props.modelValue,
  (value) => {
    listRef.value = parseImageList(value)
  },
  { immediate: true },
)

const imageList = computed(() => listRef.value)

const uploading = computed(() => uploadingCount.value > 0)

const canAddMore = computed(() => {
  if (!props.limit || props.limit <= 0) {
    return true
  }
  return imageList.value.length < props.limit
})

const addTip = computed(() => {
  if (uploading.value) {
    return '上传中...'
  }
  if (!canAddMore.value) {
    return `最多 ${props.limit} 张`
  }
  return props.tip
})

function commitList() {
  emit('update:modelValue', listRef.value.join(','))
}

function appendUrl(url) {
  if (!url || listRef.value.includes(url)) {
    return false
  }
  if (props.limit > 0 && listRef.value.length >= props.limit) {
    return false
  }
  listRef.value = [...listRef.value, url]
  commitList()
  return true
}

async function resolveUploadUrl(file) {
  const result = await uploadFileApi(file)
  const url = result?.path || result?.relativePath || ''
  if (!url) {
    showError('上传失败，未返回图片地址')
    return ''
  }
  return url
}

let uploadQueue = Promise.resolve()

function enqueueUpload(task) {
  uploadingCount.value += 1
  uploadQueue = uploadQueue
    .then(task)
    .catch(() => {})
    .finally(() => {
      uploadingCount.value = Math.max(0, uploadingCount.value - 1)
    })
  return uploadQueue
}

async function handleAdd(options) {
  enqueueUpload(async () => {
    if (props.limit > 0 && listRef.value.length >= props.limit) {
      showError(`最多上传 ${props.limit} 张图片`)
      return
    }
    try {
      const url = await resolveUploadUrl(options.file)
      if (!url) return
      appendUrl(url)
    } catch (error) {
      showError(error?.msg || error?.message || '图片上传失败')
    }
  })
}

async function handleReplace(index, options) {
  enqueueUpload(async () => {
    try {
      const url = await resolveUploadUrl(options.file)
      if (!url) return
      const list = listRef.value.slice()
      list[index] = url
      listRef.value = list
      commitList()
    } catch (error) {
      showError(error?.msg || error?.message || '图片上传失败')
    }
  })
}

function handleRemove(index) {
  listRef.value = listRef.value.filter((_, i) => i !== index)
  commitList()
}

function previewUrl(url) {
  return resolveMediaUrl(url)
}
</script>

<template>
  <div class="image-upload-multiple">
    <div class="image-upload-multiple__list">
      <div v-for="(url, index) in imageList" :key="`${url}-${index}`" class="image-upload-multiple__item">
        <el-upload
          class="image-upload-multiple__preview"
          :show-file-list="false"
          accept="image/*"
          :disabled="uploading"
          :http-request="(options) => handleReplace(index, options)"
        >
          <img :src="previewUrl(url)" class="image-upload-multiple__img" alt="详情图">
        </el-upload>
        <el-button link type="danger" class="image-upload-multiple__remove" :disabled="uploading" @click="handleRemove(index)">
          移除
        </el-button>
      </div>
      <el-upload
        v-if="canAddMore"
        class="image-upload-multiple__adder"
        :show-file-list="false"
        accept="image/*"
        multiple
        :disabled="uploading"
        :http-request="handleAdd"
      >
        <div class="image-upload-multiple__placeholder">
          <span>{{ addTip }}</span>
        </div>
      </el-upload>
    </div>
    <div class="image-upload-multiple__hint">支持一次选择多张图片上传</div>
  </div>
</template>

<style scoped>
.image-upload-multiple__list {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.image-upload-multiple__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.image-upload-multiple__preview :deep(.el-upload),
.image-upload-multiple__adder :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.image-upload-multiple__preview :deep(.el-upload:hover),
.image-upload-multiple__adder :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
  background: rgba(245, 216, 138, 0.06);
}

.image-upload-multiple__preview :deep(.el-upload.is-disabled),
.image-upload-multiple__adder :deep(.el-upload.is-disabled) {
  cursor: not-allowed;
  opacity: 0.72;
}

.image-upload-multiple__img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  display: block;
}

.image-upload-multiple__placeholder {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.4;
  text-align: center;
  padding: 0 8px;
}

.image-upload-multiple__remove {
  padding: 0;
  font-size: 12px;
}

.image-upload-multiple__hint {
  margin-top: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>

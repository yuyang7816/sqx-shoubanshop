<script setup>
import { computed, ref } from 'vue'
import { uploadFileApi } from '@/api/modules/system-config'
import { showError } from '@/utils/modal'

const props = defineProps({
  modelValue: { type: String, default: '' },
  tip: { type: String, default: '上传图片' },
  showRemove: { type: Boolean, default: true },
})

const emit = defineEmits(['update:modelValue'])

const uploading = ref(false)
const previewUrl = computed(() => props.modelValue || '')

async function handleUpload(options) {
  uploading.value = true
  try {
    const result = await uploadFileApi(options.file)
    const url = result?.path || result?.relativePath || ''
    if (!url) {
      showError('上传失败，未返回图片地址')
      return
    }
    emit('update:modelValue', url)
  } catch (error) {
    showError(error?.msg || error?.message || '图片上传失败')
  } finally {
    uploading.value = false
  }
}

function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<template>
  <div class="image-upload">
    <el-upload
      class="image-upload__uploader"
      :show-file-list="false"
      accept="image/*"
      :http-request="handleUpload"
      :disabled="uploading"
    >
      <img v-if="previewUrl" :src="previewUrl" class="image-upload__preview" alt="商品图片">
      <div v-else class="image-upload__placeholder">
        <span>{{ tip }}</span>
      </div>
    </el-upload>
    <el-button
      v-if="showRemove && previewUrl"
      class="image-upload__remove"
      link
      type="danger"
      @click="handleRemove"
    >
      移除
    </el-button>
  </div>
</template>

<style scoped>
.image-upload__uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.image-upload__uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
  background: rgba(245, 216, 138, 0.06);
}

.image-upload__preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  display: block;
}

.image-upload__placeholder {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.4;
  text-align: center;
  padding: 0 8px;
}

.image-upload__remove {
  margin-top: 6px;
  padding: 0;
  font-size: 12px;
}
</style>

<script setup>
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

defineProps({
  placeholder: {
    type: String,
    default: '请输入内容',
  },
  minHeight: {
    type: String,
    default: '280px',
  },
})

const model = defineModel({ type: String, default: '' })

const toolbar = [
  [{ header: [1, 2, 3, false] }],
  ['bold', 'italic', 'underline', 'strike'],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ align: [] }],
  ['link'],
  ['clean'],
]
</script>

<template>
  <div class="rich-text-editor" :style="{ '--editor-min-height': minHeight }">
    <QuillEditor
      v-model:content="model"
      content-type="html"
      theme="snow"
      :placeholder="placeholder"
      :toolbar="toolbar"
    />
  </div>
</template>

<style scoped>
.rich-text-editor :deep(.ql-container) {
  min-height: var(--editor-min-height);
  font-size: 14px;
}

.rich-text-editor :deep(.ql-editor) {
  min-height: var(--editor-min-height);
}
</style>

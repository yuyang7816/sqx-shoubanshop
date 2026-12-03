<script setup>
import { ref, watch } from 'vue'
import { BANNER_PAGE_OPTIONS, resolveBannerUrlSelectValue } from '@/constants/banner-pages'

const model = defineModel({ type: String, default: '' })

const selectValue = ref(resolveBannerUrlSelectValue(model.value))
const customUrl = ref(selectValue.value === '__custom__' ? model.value : '')

watch(
  () => model.value,
  (value) => {
    const next = resolveBannerUrlSelectValue(value)
    if (next !== selectValue.value) {
      selectValue.value = next
      customUrl.value = next === '__custom__' ? value : ''
    }
  },
)

watch(selectValue, (value) => {
  if (value === '__custom__') {
    model.value = customUrl.value
    return
  }
  model.value = value
})

watch(customUrl, (value) => {
  if (selectValue.value === '__custom__') {
    model.value = value
  }
})
</script>

<template>
  <div class="banner-url-field">
    <el-select v-model="selectValue" placeholder="选择跳转页面" style="width: 100%">
      <el-option
        v-for="item in BANNER_PAGE_OPTIONS"
        :key="item.value || item.label"
        :label="item.label"
        :value="item.value"
      />
    </el-select>
    <el-input
      v-if="selectValue === '__custom__'"
      v-model="customUrl"
      placeholder="输入 uniapp 页面路径，如 /pages/mall/detail?id=1"
      class="banner-url-field__custom"
    />
    <div v-else-if="model" class="banner-url-field__preview">当前路径：{{ model }}</div>
  </div>
</template>

<style scoped>
.banner-url-field {
  width: 100%;
}

.banner-url-field__custom {
  margin-top: 8px;
}

.banner-url-field__preview {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>

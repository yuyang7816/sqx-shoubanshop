<script setup>
const props = defineProps({
  modelValue: { type: [Number, String, Boolean], default: 0 },
  activeValue: { type: [Number, String, Boolean], default: 1 },
  inactiveValue: { type: [Number, String, Boolean], default: 0 },
  activeText: { type: String, default: '启用' },
  inactiveText: { type: String, default: '停用' },
  disabled: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
})

const emit = defineEmits(['update:modelValue', 'change'])

function isActive(value) {
  return String(value) === String(props.activeValue)
}

function handleChange(checked) {
  const next = checked ? props.activeValue : props.inactiveValue
  emit('update:modelValue', next)
  emit('change', next)
}
</script>

<template>
  <el-switch
    class="status-switch"
    :model-value="isActive(modelValue)"
    :disabled="disabled"
    :loading="loading"
    inline-prompt
    :active-text="activeText"
    :inactive-text="inactiveText"
    @change="handleChange"
  />
</template>

<style scoped>
.status-switch {
  --el-switch-on-color: #f5cb63;
  --el-switch-off-color: #e6edfb;
  --el-switch-border-color: rgba(136, 154, 190, 0.18);
}

.status-switch :deep(.el-switch__core) {
  box-shadow: inset 0 0 0 1px var(--el-switch-border-color);
}

.status-switch :deep(.el-switch__label) {
  font-weight: 600;
}

.status-switch :deep(.el-switch__label.is-active) {
  color: #5a4010;
}

.status-switch :deep(.el-switch__label.is-inactive) {
  color: #7382a0;
}
</style>

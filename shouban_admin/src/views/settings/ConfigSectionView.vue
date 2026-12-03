<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getConfigSection, CUSTOMER_MODE_OPTIONS } from '@/config/config-sections'
import { getSystemConfigListApi, refreshSystemConfigApi, updateSystemConfigApi } from '@/api/modules/system-config'
import { showError, showSuccess } from '@/utils/modal'
import ImageUpload from '@/components/common/ImageUpload.vue'
import ImageUploadMultiple from '@/components/common/ImageUploadMultiple.vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'

const props = defineProps({
  sectionId: {
    type: String,
    default: '',
  },
  embedded: {
    type: Boolean,
    default: false,
  },
})

const route = useRoute()
const loading = ref(false)
const saving = ref(false)
const form = reactive({})
const metaMap = ref({})

const effectiveSectionId = computed(() => props.sectionId || route.meta.configSection || '')
const section = computed(() => getConfigSection(effectiveSectionId.value))
const settings = computed(() => section.value?.settings || [])

function isSettingVisible(item) {
  if (!item.showWhenModes?.length) {
    return true
  }
  if (effectiveSectionId.value !== 'customer-service') {
    return true
  }
  const mode = String(form.sys_customer_mode ?? '')
  return item.showWhenModes.includes(mode)
}

const currentCustomerModeLabel = computed(() => {
  if (effectiveSectionId.value !== 'customer-service') return ''
  const mode = String(form.sys_customer_mode ?? '')
  const option = CUSTOMER_MODE_OPTIONS.find((item) => item.value === mode)
  return option?.label || ''
})

const visibleSettings = computed(() => settings.value.filter(isSettingVisible))

async function loadData() {
  if (!section.value) return
  loading.value = true
  try {
    const data = await getSystemConfigListApi()
    const flat = (data || []).flatMap((group) => group.sysConfigEntityList || [])
    metaMap.value = Object.fromEntries(flat.map((item) => [item.paramKey, item]))
    for (const item of settings.value) {
      const raw = metaMap.value[item.key]?.paramValue ?? ''
      form[item.key] = item.type === 'number'
        ? Number(raw || 0)
        : item.type === 'switch'
          ? String(raw || '0')
          : raw
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载配置失败')
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  if (!section.value) return
  saving.value = true
  try {
    for (const item of settings.value) {
      const meta = metaMap.value[item.key]
      if (!meta?.id) continue
      await updateSystemConfigApi({
        id: meta.id,
        paramKey: item.key,
        paramValue: String(form[item.key] ?? ''),
        status: meta.status || '1',
        remark: meta.remark || '',
        paramType: meta.paramType,
        paramTypeDesc: meta.paramTypeDesc,
      })
    }
    await refreshSystemConfigApi()
    showSuccess('保存成功')
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadData)

watch(
  () => effectiveSectionId.value,
  () => {
    loadData()
  },
)
</script>

<template>
  <el-card v-if="section && !embedded" v-loading="loading" shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <div>
          <strong>{{ section.title }}</strong>
          <div v-if="section.description" class="card-header__desc">{{ section.description }}</div>
        </div>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </div>
    </template>

    <el-form label-width="160px">
      <el-alert
        v-if="effectiveSectionId === 'customer-service' && currentCustomerModeLabel"
        type="info"
        show-icon
        :closable="false"
        class="mode-tip"
        :title="`当前模式：${currentCustomerModeLabel}`"
        description="下方仅展示该模式需要填写的配置项；在线 IM 使用项目内置 WebSocket，无需外部链接。"
      />
      <el-form-item v-for="item in visibleSettings" :key="item.key" :label="item.label">
        <div class="settings-item">
          <el-input-number v-if="item.type === 'number'" v-model="form[item.key]" :min="0" :step="0.01" />
          <el-switch
            v-else-if="item.type === 'switch'"
            v-model="form[item.key]"
            active-value="1"
            inactive-value="0"
            active-text="开启"
            inactive-text="关闭"
          />
          <ImageUpload
            v-else-if="item.type === 'image'"
            v-model="form[item.key]"
            :tip="item.key.includes('invite') ? '上传邀请页图片' : '上传图片'"
          />
          <ImageUploadMultiple
            v-else-if="item.type === 'images'"
            v-model="form[item.key]"
            :tip="item.placeholder || '添加图片'"
            :limit="item.limit || 20"
          />
          <el-select v-else-if="item.type === 'select'" v-model="form[item.key]" style="width: 100%">
            <el-option
              v-for="option in item.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-input
            v-else-if="item.type === 'password'"
            v-model="form[item.key]"
            type="password"
            show-password
            :placeholder="item.placeholder"
          />
          <RichTextEditor
            v-else-if="item.type === 'richtext'"
            v-model="form[item.key]"
            :placeholder="item.placeholder || '请输入内容'"
          />
          <el-input
            v-else-if="item.type === 'textarea'"
            v-model="form[item.key]"
            type="textarea"
            :rows="3"
            :placeholder="item.placeholder"
          />
          <el-input v-else v-model="form[item.key]" :placeholder="item.placeholder" />
          <div v-if="item.note" class="settings-item__note">{{ item.note }}</div>
        </div>
      </el-form-item>
    </el-form>
  </el-card>

  <div v-else-if="section && embedded" v-loading="loading" class="config-section-embedded">
    <div class="embedded-header" :class="{ 'embedded-header--compact': section.embeddedCompact }">
      <div v-if="!section.embeddedCompact">
        <strong>{{ section.title }}</strong>
        <div v-if="section.description" class="card-header__desc">{{ section.description }}</div>
      </div>
      <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
    </div>

    <el-form label-width="160px">
      <el-alert
        v-if="effectiveSectionId === 'customer-service' && currentCustomerModeLabel"
        type="info"
        show-icon
        :closable="false"
        class="mode-tip"
        :title="`当前模式：${currentCustomerModeLabel}`"
        description="下方仅展示该模式需要填写的配置项；在线 IM 使用项目内置 WebSocket，无需外部链接。"
      />
      <el-form-item v-for="item in visibleSettings" :key="item.key" :label="item.label">
        <div class="settings-item">
          <el-input-number v-if="item.type === 'number'" v-model="form[item.key]" :min="0" :step="0.01" />
          <el-switch
            v-else-if="item.type === 'switch'"
            v-model="form[item.key]"
            active-value="1"
            inactive-value="0"
            active-text="开启"
            inactive-text="关闭"
          />
          <ImageUpload
            v-else-if="item.type === 'image'"
            v-model="form[item.key]"
            :tip="item.key.includes('invite') ? '上传邀请页图片' : '上传图片'"
          />
          <ImageUploadMultiple
            v-else-if="item.type === 'images'"
            v-model="form[item.key]"
            :tip="item.placeholder || '添加图片'"
            :limit="item.limit || 20"
          />
          <el-select v-else-if="item.type === 'select'" v-model="form[item.key]" style="width: 100%">
            <el-option
              v-for="option in item.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-input
            v-else-if="item.type === 'password'"
            v-model="form[item.key]"
            type="password"
            show-password
            :placeholder="item.placeholder"
          />
          <RichTextEditor
            v-else-if="item.type === 'richtext'"
            v-model="form[item.key]"
            :placeholder="item.placeholder || '请输入内容'"
          />
          <el-input
            v-else-if="item.type === 'textarea'"
            v-model="form[item.key]"
            type="textarea"
            :rows="3"
            :placeholder="item.placeholder"
          />
          <el-input v-else v-model="form[item.key]" :placeholder="item.placeholder" />
          <div v-if="item.note" class="settings-item__note">{{ item.note }}</div>
        </div>
      </el-form-item>
    </el-form>
  </div>

  <el-empty v-else description="未找到对应配置页面" />
</template>

<style scoped>
.embedded-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.embedded-header--compact {
  justify-content: flex-end;
  margin-bottom: 12px;
}

.config-section-embedded {
  padding-top: 4px;
}
.card-header__desc {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.settings-item {
  width: 100%;
}

.settings-item__note {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.mode-tip {
  margin-bottom: 16px;
}
</style>

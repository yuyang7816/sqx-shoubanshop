<script setup>
import { reactive, ref, watch } from 'vue'
import {
  adjustUserPlusCoinApi,
  adjustUserTurntableChanceApi,
  getUserPlusCoinBalanceApi,
  getUserTurntableChanceApi,
} from '@/api/modules/user-welfare'
import { updateUserWalletAmountApi, buildUserWalletUpdateAmountPayload, userWalletApi } from '@/api/modules/user-wallet'
import { showError, showSuccess } from '@/utils/modal'

const props = defineProps({
  userId: { type: [Number, String], required: true },
})

const emit = defineEmits(['updated'])

const loading = ref(false)
const wallet = ref(null)
const plusCoinBalance = ref(0)
const turntableChance = reactive({ autumn: 0, super: 0, weekly: 0 })

const walletForm = reactive({ amount: 0, direction: 1, title: '管理员调整', description: '' })
const plusCoinForm = reactive({ delta: 0, remark: '管理员调整' })
const turntableForm = reactive({ turntableType: 1, delta: 0, remark: '管理员调整' })

const turntableTypeOptions = [
  { label: '秋之转盘', value: 1 },
  { label: '超神转盘', value: 2 },
  { label: '每周转盘', value: 3 },
]

async function loadData() {
  if (!props.userId) return
  loading.value = true
  try {
    const [walletPage, plusCoin, chance] = await Promise.all([
      userWalletApi.page({ page: 1, limit: 1, userId: props.userId }),
      getUserPlusCoinBalanceApi(props.userId),
      getUserTurntableChanceApi(props.userId),
    ])
    wallet.value = walletPage.list?.[0] || null
    plusCoinBalance.value = Number(plusCoin?.balance ?? plusCoin ?? 0)
    turntableChance.autumn = Number(chance?.autumn ?? chance?.chance ?? 0)
    turntableChance.super = Number(chance?.super ?? 0)
    turntableChance.weekly = Number(chance?.weekly ?? 0)
  } catch (error) {
    showError(error?.msg || error?.message || '加载福利资产失败')
  } finally {
    loading.value = false
  }
}

async function submitWalletAdjust() {
  if (!wallet.value?.id) {
    showError('该用户暂无钱包，无法调额')
    return
  }
  if (!walletForm.amount || walletForm.amount <= 0) {
    showError('请输入有效金额')
    return
  }
  loading.value = true
  try {
    await updateUserWalletAmountApi(buildUserWalletUpdateAmountPayload({
      userId: props.userId,
      amount: walletForm.amount,
      direction: walletForm.direction,
    }))
    showSuccess('钱包余额已调整')
    walletForm.amount = 0
    await loadData()
    emit('updated')
  } catch (error) {
    showError(error?.msg || error?.message || '钱包调额失败')
  } finally {
    loading.value = false
  }
}

async function submitPlusCoinAdjust() {
  if (!plusCoinForm.delta) {
    showError('请输入调整数量（正数增加、负数减少）')
    return
  }
  loading.value = true
  try {
    await adjustUserPlusCoinApi({
      userId: props.userId,
      delta: plusCoinForm.delta,
      remark: plusCoinForm.remark,
    })
    showSuccess('PLUS 币已调整')
    plusCoinForm.delta = 0
    await loadData()
    emit('updated')
  } catch (error) {
    showError(error?.msg || error?.message || 'PLUS 币调整失败')
  } finally {
    loading.value = false
  }
}

async function submitTurntableAdjust() {
  if (!turntableForm.delta) {
    showError('请输入调整次数（正数增加、负数减少）')
    return
  }
  const turntableType = Number(turntableForm.turntableType)
  if (![1, 2, 3].includes(turntableType)) {
    showError('请选择转盘类型')
    return
  }
  const typeLabel = turntableTypeOptions.find((item) => item.value === turntableType)?.label || '转盘'
  loading.value = true
  try {
    await adjustUserTurntableChanceApi({
      userId: Number(props.userId),
      turntableType,
      delta: Number(turntableForm.delta),
      remark: turntableForm.remark,
    })
    showSuccess(`${typeLabel}次数已调整`)
    turntableForm.delta = 0
    await loadData()
    emit('updated')
  } catch (error) {
    showError(error?.msg || error?.message || '转盘次数调整失败')
  } finally {
    loading.value = false
  }
}

watch(
  () => props.userId,
  (userId) => {
    if (userId) loadData()
  },
  { immediate: true },
)

defineExpose({ reload: loadData })
</script>

<template>
  <div v-loading="loading" class="welfare-adjust">
    <el-descriptions :column="2" border class="welfare-adjust__summary">
      <el-descriptions-item label="钱包余额">
        {{ wallet ? `¥${wallet.amount ?? 0}` : '暂无钱包' }}
      </el-descriptions-item>
      <el-descriptions-item label="PLUS 币">{{ plusCoinBalance }}</el-descriptions-item>
      <el-descriptions-item label="秋之转盘">{{ turntableChance.autumn }} 次</el-descriptions-item>
      <el-descriptions-item label="超神转盘">{{ turntableChance.super }} 次</el-descriptions-item>
      <el-descriptions-item label="每周转盘" :span="2">{{ turntableChance.weekly }} 次</el-descriptions-item>
    </el-descriptions>

    <el-collapse class="welfare-adjust__forms">
      <el-collapse-item title="调整钱包余额" name="wallet">
        <el-form label-width="88px" @submit.prevent>
          <el-form-item label="金额">
            <el-input-number v-model="walletForm.amount" :min="0" :precision="2" :step="1" />
          </el-form-item>
          <el-form-item label="方向">
            <el-radio-group v-model="walletForm.direction">
              <el-radio :value="1">增加</el-radio>
              <el-radio :value="2">减少</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="标题">
            <el-input v-model="walletForm.title" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="walletForm.description" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :disabled="!wallet" @click="submitWalletAdjust">确认调整</el-button>
          </el-form-item>
        </el-form>
      </el-collapse-item>

      <el-collapse-item title="调整 PLUS 币" name="plusCoin">
        <el-form label-width="88px" @submit.prevent>
          <el-form-item label="变动数量">
            <el-input-number v-model="plusCoinForm.delta" :step="1" />
            <span class="form-hint">正数增加，负数减少</span>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="plusCoinForm.remark" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitPlusCoinAdjust">确认调整</el-button>
          </el-form-item>
        </el-form>
      </el-collapse-item>

      <el-collapse-item title="调整转盘次数" name="turntable">
        <el-form label-width="88px" @submit.prevent>
          <el-form-item label="转盘类型">
            <el-select v-model="turntableForm.turntableType">
              <el-option
                v-for="item in turntableTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="变动次数">
            <el-input-number v-model="turntableForm.delta" :step="1" />
            <span class="form-hint">正数增加，负数减少</span>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="turntableForm.remark" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitTurntableAdjust">确认调整</el-button>
          </el-form-item>
        </el-form>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<style scoped>
.welfare-adjust__summary {
  margin-bottom: 12px;
}

.welfare-adjust__forms {
  border: none;
}

.form-hint {
  margin-left: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>

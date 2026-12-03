<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  type: {
    type: String,
    required: true,
    validator: (value) => ['mall', 'prizeDraw', 'refund', 'cabinetDelivery'].includes(value),
  },
  orderNo: { type: String, default: '' },
  id: { type: [Number, String], default: null },
  label: { type: String, default: '' },
  fallback: { type: String, default: '-' },
})

const router = useRouter()

const routeMap = {
  mall: '/business/mall-order',
  prizeDraw: '/business/prize-draw-order',
  refund: '/business/mall-refund',
  cabinetDelivery: '/business/cabinet-delivery',
}

function handleClick() {
  const path = routeMap[props.type]
  if (!path) return
  const query = { detail: '1' }
  if (props.id) query.id = String(props.id)
  if (props.orderNo) {
    if (props.type === 'refund') query.refundNo = props.orderNo
    else if (props.type === 'cabinetDelivery') query.applyNo = props.orderNo
    else query.orderNo = props.orderNo
  }
  router.push({ path, query })
}
</script>

<template>
  <span
    v-if="orderNo || id"
    class="admin-text-link"
    role="link"
    tabindex="0"
    @click.stop="handleClick"
    @keyup.enter="handleClick"
  >
    {{ label || orderNo || `查看详情#${id}` }}
  </span>
  <span v-else>{{ fallback }}</span>
</template>

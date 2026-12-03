<script setup>
import { useUserDetailDrawer } from '@/composables/useUserDetailDrawer'

const props = defineProps({
  userId: { type: [Number, String], default: null },
  name: { type: String, default: '' },
  fallback: { type: String, default: '-' },
})

const { openUserDetail } = useUserDetailDrawer()

function handleClick() {
  openUserDetail(props.userId)
}
</script>

<template>
  <span
    v-if="userId"
    class="admin-text-link"
    role="link"
    tabindex="0"
    @click.stop="handleClick"
    @keyup.enter="handleClick"
  >
    {{ name || '查看用户' }}
  </span>
  <span v-else>{{ fallback }}</span>
</template>

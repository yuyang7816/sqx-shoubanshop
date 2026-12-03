<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

onMounted(() => {
  router.replace({ path: '/dashboard', query: { tab: 'workbench' } })
})
</script>

<template>
  <div />
</template>

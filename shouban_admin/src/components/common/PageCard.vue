<script setup>
defineOptions({ name: 'PageCard' })
</script>

<template>
  <div class="page-card page-card--plain">
    <div v-if="$slots.header" class="page-card__header">
      <slot name="header" />
    </div>
    <div class="page-card__body">
      <slot />
    </div>
  </div>
</template>

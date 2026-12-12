<template>
  <div class="empty-state">
    <div class="empty-icon">{{ icon }}</div>
    <p>{{ text }}</p>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    icon?: string
    text?: string
  }>(),
  {
    icon: '🍃',
    text: '暂无数据',
  },
)
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 56px 24px;
  color: var(--app-text-muted);
}

.empty-icon {
  font-size: 44px;
  opacity: 0.85;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}
</style>
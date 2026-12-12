<template>
  <div class="message-row user-row">
    <div class="bubble">{{ text }}</div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ text: string }>()
</script>

<style scoped>
.message-row {
  display: flex;
}

.user-row {
  justify-content: flex-end;
}

.bubble {
  max-width: 78%;
  padding: 10px 14px;
  border-radius: 16px 16px 4px 16px;
  background: var(--app-primary);
  color: #fff;
  font-size: 15px;
  line-height: 1.5;
  word-break: break-word;
}
</style>
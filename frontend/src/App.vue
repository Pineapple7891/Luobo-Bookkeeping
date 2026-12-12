<template>
  <div class="app-shell">
    <router-view />

    <van-tabbar
      v-if="showTabbar"
      route
      fixed
      :border="false"
      active-color="#C67E48"
      inactive-color="#969799"
      safe-area-inset-bottom
    >
      <van-tabbar-item replace to="/" icon="chat-o">记账</van-tabbar-item>
      <van-tabbar-item replace to="/transactions" icon="orders-o">明细</van-tabbar-item>
      <van-tabbar-item replace to="/stats" icon="bar-chart-o">统计</van-tabbar-item>
      <van-tabbar-item replace to="/settings" icon="setting-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const showTabbar = computed(() => !route.meta.public)
</script>

<style scoped>
.app-shell {
  min-height: 100dvh;
  background: var(--app-bg);
}

:deep(.van-tabbar) {
  border-top: 1px solid var(--app-border);
}
</style>
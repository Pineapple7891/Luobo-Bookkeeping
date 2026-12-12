import { createRouter, createWebHashHistory } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/login',
      component: () => import('@/views/LoginView.vue'),
      meta: { title: '登录', public: true },
    },
    {
      path: '/register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { title: '注册', public: true },
    },
    {
      path: '/',
      component: () => import('@/views/ChatView.vue'),
      meta: { title: '记账', requiresAuth: true },
    },
    {
      path: '/transactions',
      component: () => import('@/views/TransactionListView.vue'),
      meta: { title: '明细', requiresAuth: true },
    },
    {
      path: '/stats',
      component: () => import('@/views/StatsView.vue'),
      meta: { title: '统计', requiresAuth: true },
    },
    {
      path: '/settings',
      component: () => import('@/views/SettingsView.vue'),
      meta: { title: '我的', requiresAuth: true },
    },
  ],
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  await authStore.ensureLoaded()

  if (to.meta.public) {
    // 登录/注册页始终可访问，便于在已登录状态下切换账号。
    return true
  }
  if (!authStore.user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  const title = (to.meta.title as string) || '记账'
  document.title = `${title} · 萝卜记账`
})

export default router
import { defineStore } from 'pinia'

import {
  changePassword as changePasswordApi,
  fetchMe,
  login as loginApi,
  logout as logoutApi,
  register as registerApi,
} from '@/api/auth'
import { useAccountStore } from '@/stores/account'
import { useCategoryStore } from '@/stores/category'
import { useStatsStore } from '@/stores/stats'
import { useTransactionStore } from '@/stores/transaction'
import type { AuthUser, ChangePasswordPayload, LoginPayload, RegisterPayload } from '@/types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as AuthUser | null,
    checked: false,
    loading: false,
  }),

  actions: {
    /** 首次进入路由时确认登录态，只请求一次。 */
    async ensureLoaded() {
      if (this.checked) {
        return
      }
      this.loading = true
      try {
        this.user = await fetchMe()
      } catch {
        this.user = null
      } finally {
        this.checked = true
        this.loading = false
      }
    },

    async login(payload: LoginPayload) {
      const user = await loginApi(payload)
      this.resetUserData()
      this.user = user
      this.checked = true
    },

    async register(payload: RegisterPayload) {
      const user = await registerApi(payload)
      this.resetUserData()
      this.user = user
      this.checked = true
    },

    async logout() {
      try {
        await logoutApi()
      } finally {
        this.reset()
      }
    },

    async changePassword(payload: ChangePasswordPayload) {
      await changePasswordApi(payload)
    },

    resetUserData() {
      useAccountStore().$reset()
      useCategoryStore().$reset()
      useStatsStore().$reset()
      useTransactionStore().$reset()
    },

    /** 清空登录态与所有缓存的用户数据，避免切换账号时闪现上一个用户的内容。 */
    reset() {
      this.user = null
      this.checked = true
      this.resetUserData()
    },
  },
})
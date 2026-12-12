import { defineStore } from 'pinia'

import {
  createAccount as createAccountApi,
  deleteAccount as deleteAccountApi,
  listAccounts,
  updateAccount as updateAccountApi,
} from '@/api/account'
import type { AccountPayload, AccountVO } from '@/types'

export const useAccountStore = defineStore('account', {
  state: () => ({
    accounts: [] as AccountVO[],
    loading: false,
  }),

  getters: {
    defaultAccount: (state): AccountVO | undefined => {
      return state.accounts.find((item) => item.isDefault) ?? state.accounts[0]
    },
    accountById: (state) => {
      return (id: number): AccountVO | undefined => state.accounts.find((item) => item.id === id)
    },
  },

  actions: {
    async loadAccounts() {
      this.loading = true
      try {
        this.accounts = await listAccounts()
      } finally {
        this.loading = false
      }
    },

    async createAccount(payload: AccountPayload) {
      const account = await createAccountApi(payload)
      await this.loadAccounts()
      return account
    },

    async updateAccount(id: number, payload: AccountPayload) {
      const account = await updateAccountApi(id, payload)
      await this.loadAccounts()
      return account
    },

    async removeAccount(id: number) {
      await deleteAccountApi(id)
      await this.loadAccounts()
    },
  },
})
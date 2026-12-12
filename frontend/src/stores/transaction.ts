import { defineStore } from 'pinia'

import {
  createTransaction as createTransactionApi,
  deleteTransaction,
  listTransactions,
  updateTransaction as updateTransactionApi,
} from '@/api/transaction'
import type { TransactionPayload, TransactionVO, TxType } from '@/types'

export const useTransactionStore = defineStore('transaction', {
  state: () => ({
    list: [] as TransactionVO[],
    loading: false,
  }),

  actions: {
    async load(month: string, type: TxType | 'all' = 'all') {
      this.loading = true
      try {
        this.list = await listTransactions(month, type)
      } finally {
        this.loading = false
      }
    },

    async create(payload: TransactionPayload) {
      const transaction = await createTransactionApi(payload)
      return transaction
    },

    async update(id: number, payload: TransactionPayload) {
      await updateTransactionApi(id, payload)
    },

    async remove(id: number) {
      await deleteTransaction(id)
      this.list = this.list.filter((item) => item.id !== id)
    },
  },
})
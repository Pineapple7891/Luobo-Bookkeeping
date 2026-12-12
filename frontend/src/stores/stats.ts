import { defineStore } from 'pinia'

import { getMonthlyStats } from '@/api/stats'
import type { MonthlyStatsVO } from '@/types'

export const useStatsStore = defineStore('stats', {
  state: () => ({
    stats: null as MonthlyStatsVO | null,
    loading: false,
  }),

  actions: {
    async load(month: string) {
      this.loading = true
      try {
        this.stats = await getMonthlyStats(month)
      } finally {
        this.loading = false
      }
    },
  },
})
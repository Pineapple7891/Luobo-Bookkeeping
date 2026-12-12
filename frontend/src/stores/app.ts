import { defineStore } from 'pinia'

function currentMonth(): string {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

export const useAppStore = defineStore('app', {
  state: () => ({
    month: currentMonth(),
  }),

  actions: {
    setMonth(month: string) {
      this.month = month
    },
  },
})
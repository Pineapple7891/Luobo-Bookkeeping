import { defineStore } from 'pinia'

import {
  createCategory as createCategoryApi,
  deleteCategory as deleteCategoryApi,
  listCategories,
  updateCategory as updateCategoryApi,
} from '@/api/category'
import type { CategoryPayload, CategoryVO, TxType } from '@/types'

export const useCategoryStore = defineStore('category', {
  state: () => ({
    categories: [] as CategoryVO[],
    loading: false,
  }),

  getters: {
    categoriesByType: (state) => {
      return (type: TxType): CategoryVO[] => state.categories.filter((item) => item.type === type)
    },
    categoryByName: (state) => {
      return (name: string | undefined, type?: TxType): CategoryVO | undefined => {
        if (!name) {
          return undefined
        }
        return state.categories.find(
          (item) => item.name === name && (type === undefined || item.type === type),
        )
      }
    },
  },

  actions: {
    async loadCategories() {
      this.loading = true
      try {
        this.categories = await listCategories()
      } finally {
        this.loading = false
      }
    },

    async createCategory(payload: CategoryPayload) {
      const category = await createCategoryApi(payload)
      await this.loadCategories()
      return category
    },

    async updateCategory(id: number, payload: CategoryPayload) {
      const category = await updateCategoryApi(id, payload)
      await this.loadCategories()
      return category
    },

    async removeCategory(id: number) {
      await deleteCategoryApi(id)
      await this.loadCategories()
    },
  },
})
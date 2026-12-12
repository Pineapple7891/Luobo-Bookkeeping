import type { CategoryPayload, CategoryVO } from '@/types'

import { del, get, post, put } from './request'

export function listCategories(): Promise<CategoryVO[]> {
  return get<CategoryVO[]>('/categories')
}

export function createCategory(payload: CategoryPayload): Promise<CategoryVO> {
  return post<CategoryVO>('/categories', payload)
}

export function updateCategory(id: number, payload: CategoryPayload): Promise<CategoryVO> {
  return put<CategoryVO>(`/categories/${id}`, payload)
}

export function deleteCategory(id: number): Promise<void> {
  return del<void>(`/categories/${id}`)
}
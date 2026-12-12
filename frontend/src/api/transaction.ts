import type { TransactionPayload, TransactionVO, TxType } from '@/types'

import { del, get, post, put } from './request'

export function listTransactions(month: string, type?: TxType | 'all'): Promise<TransactionVO[]> {
  const params: Record<string, unknown> = { month }
  if (type && type !== 'all') {
    params.type = type
  }
  return get<TransactionVO[]>('/transactions', params)
}

export function createTransaction(payload: TransactionPayload): Promise<TransactionVO> {
  return post<TransactionVO>('/transactions', payload)
}

export function updateTransaction(id: number, payload: TransactionPayload): Promise<void> {
  return put<void>(`/transactions/${id}`, {
    type: payload.type,
    amount: payload.amount,
    accountId: payload.accountId,
    categoryId: payload.categoryId,
    occurredAt: payload.occurredAt,
    note: payload.note,
  })
}

export function deleteTransaction(id: number): Promise<void> {
  return del<void>(`/transactions/${id}`)
}
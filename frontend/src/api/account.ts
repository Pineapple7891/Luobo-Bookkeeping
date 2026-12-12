import type { AccountPayload, AccountVO } from '@/types'

import { del, get, post, put } from './request'

export function listAccounts(): Promise<AccountVO[]> {
  return get<AccountVO[]>('/accounts')
}

export function createAccount(payload: AccountPayload): Promise<AccountVO> {
  return post<AccountVO>('/accounts', payload)
}

export function updateAccount(id: number, payload: AccountPayload): Promise<AccountVO> {
  return put<AccountVO>(`/accounts/${id}`, payload)
}

export function deleteAccount(id: number): Promise<void> {
  return del<void>(`/accounts/${id}`)
}
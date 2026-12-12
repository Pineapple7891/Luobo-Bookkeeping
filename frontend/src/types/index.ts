export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface AuthUser {
  id: number
  username: string
}

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload {
  username: string
  password: string
}

export interface ChangePasswordPayload {
  oldPassword: string
  newPassword: string
}

export type TxType = 'expense' | 'income'

export interface AiDraft {
  type: TxType
  amount: number
  category?: string
  account?: string
  occurredAt?: string
  note?: string
  confidence: number
  rawText: string
}

export interface TransactionVO {
  id: number
  type: TxType
  amount: number
  accountName: string
  categoryName?: string
  occurredAt: string
  note?: string
  source: 'manual' | 'ai'
}

export interface AccountVO {
  id: number
  name: string
  type: string
  balance: number
  isDefault: boolean
}

export interface CategoryVO {
  id: number
  name: string
  type: TxType
  icon?: string
  color?: string
  sortOrder?: number
}

export interface MonthlyStatsVO {
  month: string
  income: number
  expense: number
  balance: number
  expenseByCategory: Array<{ categoryName: string; amount: number; percent: number }>
}

export type AccountType = 'cash' | 'bank' | 'credit' | 'alipay' | 'wechat' | 'other'

export interface AccountPayload {
  name: string
  type: AccountType
  balance?: number
  icon?: string
  color?: string
  isDefault?: boolean
}

export interface CategoryPayload {
  name: string
  type: TxType
  parentId?: number
  icon?: string
  color?: string
  sortOrder?: number
}

export interface TransactionPayload {
  type: TxType
  amount: number
  accountId: number
  categoryId?: number | null
  occurredAt: string
  note?: string
  source?: 'manual' | 'ai'
  confidence?: number
  rawText?: string
}

export interface TransactionFormData {
  type: TxType
  amount: number | string
  accountId: number | null
  categoryId: number | null
  occurredAt: string
  note: string
}

export interface AiSettings {
  baseUrl: string
  apiKey: string
  model: string
}
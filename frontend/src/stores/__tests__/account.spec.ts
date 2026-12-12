import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { useAccountStore } from '@/stores/account'

vi.mock('@/api/account', () => ({
  listAccounts: vi.fn().mockResolvedValue([
    { id: 1, name: '现金', type: 'cash', balance: 0, isDefault: false },
    { id: 2, name: '微信', type: 'wechat', balance: 10, isDefault: true },
  ]),
  createAccount: vi.fn(),
  updateAccount: vi.fn(),
  deleteAccount: vi.fn(),
}))

describe('useAccountStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('loads accounts and exposes default/lookup getters', async () => {
    const store = useAccountStore()

    await store.loadAccounts()

    expect(store.accounts).toHaveLength(2)
    expect(store.defaultAccount?.name).toBe('微信')
    expect(store.accountById(1)?.name).toBe('现金')
    expect(store.loading).toBe(false)
  })
})
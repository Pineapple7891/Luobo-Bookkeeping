import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { useAuthStore } from '@/stores/auth'

const authApi = vi.hoisted(() => ({
  fetchMe: vi.fn(),
  login: vi.fn(),
  register: vi.fn(),
  logout: vi.fn(),
}))

vi.mock('@/api/auth', () => ({
  fetchMe: authApi.fetchMe,
  login: authApi.login,
  register: authApi.register,
  logout: authApi.logout,
}))

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('loads the current user only once', async () => {
    authApi.fetchMe.mockResolvedValue({ id: 1, username: 'admin' })
    const store = useAuthStore()

    await store.ensureLoaded()
    await store.ensureLoaded()

    expect(store.user?.username).toBe('admin')
    expect(authApi.fetchMe).toHaveBeenCalledTimes(1)
  })

  it('treats a failed check as logged out', async () => {
    authApi.fetchMe.mockRejectedValue(new Error('network'))
    const store = useAuthStore()

    await store.ensureLoaded()

    expect(store.user).toBeNull()
    expect(store.checked).toBe(true)
  })

  it('logs out and clears auth state', async () => {
    authApi.fetchMe.mockResolvedValue({ id: 1, username: 'admin' })
    authApi.logout.mockResolvedValue(undefined)
    const store = useAuthStore()
    await store.ensureLoaded()

    await store.logout()

    expect(authApi.logout).toHaveBeenCalledTimes(1)
    expect(store.user).toBeNull()
  })

  it('sets the user after login', async () => {
    authApi.login.mockResolvedValue({ id: 2, username: 'alice' })
    const store = useAuthStore()

    await store.login({ username: 'alice', password: 'secret123' })

    expect(store.user).toEqual({ id: 2, username: 'alice' })
    expect(store.checked).toBe(true)
  })
})
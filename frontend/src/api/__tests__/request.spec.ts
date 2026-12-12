import { describe, expect, it, vi } from 'vitest'

vi.mock('vant', () => ({ showToast: vi.fn() }))

import { checkResult } from '@/api/request'

describe('request response guard', () => {
  it('passes through responses with code 0', () => {
    const response = { data: { code: 0, message: 'ok', data: 42 } } as never
    expect(checkResult(response)).toBe(response)
  })

  it('throws for non-zero business codes', () => {
    const response = { data: { code: 40001, message: '参数错误', data: null } } as never
    expect(() => checkResult(response)).toThrow('参数错误')
  })
})
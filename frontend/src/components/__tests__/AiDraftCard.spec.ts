import { mount } from '@vue/test-utils'
import Vant from 'vant'
import { describe, expect, it } from 'vitest'

import AiDraftCard from '@/components/AiDraftCard.vue'
import type { AccountVO, AiDraft, CategoryVO } from '@/types'

const accounts: AccountVO[] = [
  { id: 1, name: '现金', type: 'cash', balance: 0, isDefault: true },
  { id: 2, name: '微信', type: 'wechat', balance: 0, isDefault: false },
]

const categories: CategoryVO[] = [
  { id: 1, name: '餐饮', type: 'expense' },
  { id: 9, name: '其他支出', type: 'expense' },
  { id: 10, name: '工资', type: 'income' },
]

const baseDraft: AiDraft = {
  type: 'expense',
  amount: 35.5,
  category: '餐饮',
  account: '现金',
  occurredAt: '2026-12-09 12:00',
  note: '午餐',
  confidence: 0.95,
  rawText: '昨天午餐 35.5 元',
}

function mountCard(overrides: Partial<AiDraft> = {}) {
  return mount(AiDraftCard, {
    props: {
      draft: { ...baseDraft, ...overrides },
      accounts,
      categories,
    },
    global: {
      plugins: [Vant],
    },
  })
}

describe('AiDraftCard', () => {
  it('shows a warning when confidence is below 0.6', () => {
    expect(mountCard({ confidence: 0.5 }).find('.low-confidence').exists()).toBe(true)
  })

  it('hides the warning when confidence is high', () => {
    expect(mountCard({ confidence: 0.95 }).find('.low-confidence').exists()).toBe(false)
  })

  it('emits cancel', async () => {
    const wrapper = mountCard()

    await wrapper.find('.cancel-btn').trigger('click')

    expect(wrapper.emitted('cancel')).toHaveLength(1)
  })

  it('emits confirm with edited amount and mapped ids', async () => {
    const wrapper = mountCard({ confidence: 0.9 })

    const amountInput = wrapper.find('input.van-field__control')
    await amountInput.setValue('25')
    await wrapper.find('.confirm-btn').trigger('click')

    const events = wrapper.emitted('confirm')
    expect(events).toHaveLength(1)
    expect(events?.[0][0]).toMatchObject({
      type: 'expense',
      amount: 25,
      accountId: 1,
      categoryId: 1,
      occurredAt: '2026-12-09 12:00',
      source: 'ai',
      confidence: 0.9,
      rawText: '昨天午餐 35.5 元',
    })
  })

  it('hides actions once saved', () => {
    const wrapper = mount(AiDraftCard, {
      props: {
        draft: baseDraft,
        accounts,
        categories,
        saved: true,
      },
      global: {
        plugins: [Vant],
      },
    })

    expect(wrapper.find('.confirm-btn').exists()).toBe(false)
    expect(wrapper.text()).toContain('已记入账本')
  })
})
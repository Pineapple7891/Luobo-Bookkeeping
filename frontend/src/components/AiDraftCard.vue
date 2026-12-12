<template>
  <div class="ai-draft-card">
    <div class="draft-header">
      <span class="badge">AI 草稿</span>
      <span v-if="saved" class="saved-tag">已记账</span>
    </div>

    <div v-if="lowConfidence && !saved" class="low-confidence">
      AI 不太确定，请核对后再记账
    </div>

    <TransactionForm v-model="form" :accounts="accounts" :categories="categories" />

    <div class="draft-actions">
      <template v-if="!saved">
        <van-button plain class="cancel-btn" @click="emit('cancel')">取消</van-button>
        <van-button
          type="primary"
          class="confirm-btn"
          :loading="saving"
          loading-text="保存中…"
          @click="confirm"
        >
          确认记账
        </van-button>
      </template>
      <span v-else class="saved-hint">已记入账本，可在明细中查看</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { showToast } from 'vant'

import TransactionForm from '@/components/TransactionForm.vue'
import type {
  AccountVO,
  AiDraft,
  CategoryVO,
  TransactionFormData,
  TransactionPayload,
  TxType,
} from '@/types'
import { nowDateTime } from '@/utils/date'

const props = withDefaults(
  defineProps<{
    draft: AiDraft
    accounts: AccountVO[]
    categories: CategoryVO[]
    saved?: boolean
    saving?: boolean
  }>(),
  {
    saved: false,
    saving: false,
  },
)

const emit = defineEmits<{
  confirm: [payload: TransactionPayload]
  cancel: []
}>()

function resolveAccountId(name: string | undefined): number | null {
  const byName = props.accounts.find((item) => item.name === name)
  if (byName) {
    return byName.id
  }
  return (
    props.accounts.find((item) => item.isDefault)?.id ?? props.accounts[0]?.id ?? null
  )
}

function resolveCategoryId(name: string | undefined, type: TxType): number | null {
  const list = props.categories.filter((item) => item.type === type)
  const byName = list.find((item) => item.name === name)
  if (byName) {
    return byName.id
  }
  const fallbackName = type === 'expense' ? '其他支出' : '其他收入'
  return list.find((item) => item.name === fallbackName)?.id ?? list[0]?.id ?? null
}

const form = ref<TransactionFormData>({
  type: props.draft.type,
  amount: props.draft.amount,
  accountId: resolveAccountId(props.draft.account),
  categoryId: resolveCategoryId(props.draft.category, props.draft.type),
  occurredAt: props.draft.occurredAt || nowDateTime(),
  note: props.draft.note || '',
})

const lowConfidence = computed(() => props.draft.confidence < 0.6)

watch(
  () => props.accounts,
  (accounts) => {
    if (!form.value.accountId && accounts.length > 0) {
      form.value.accountId = resolveAccountId(props.draft.account)
    }
  },
  { deep: true },
)

watch(
  () => props.categories,
  (categories) => {
    if (!form.value.categoryId && categories.length > 0) {
      form.value.categoryId = resolveCategoryId(props.draft.category, form.value.type)
    }
  },
  { deep: true },
)

function confirm() {
  const amount = Number(form.value.amount)
  if (!Number.isFinite(amount) || amount <= 0) {
    showToast('请输入有效金额')
    return
  }
  if (!form.value.accountId) {
    showToast('请选择账户')
    return
  }

  emit('confirm', {
    type: form.value.type,
    amount,
    accountId: form.value.accountId,
    categoryId: form.value.categoryId,
    occurredAt: form.value.occurredAt,
    note: form.value.note || undefined,
    source: 'ai',
    confidence: props.draft.confidence,
    rawText: props.draft.rawText,
  })
}
</script>

<style scoped>
.ai-draft-card {
  width: 100%;
  padding: 12px;
  border-radius: 18px;
  background: var(--app-surface);
  box-shadow: 0 6px 18px rgba(50, 50, 51, 0.06);
}

.draft-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 4px 8px;
}

.badge {
  font-size: 12px;
  font-weight: 600;
  color: var(--app-primary);
  background: rgba(198, 126, 72, 0.12);
  border-radius: 999px;
  padding: 3px 10px;
}

.saved-tag {
  font-size: 12px;
  color: var(--app-income);
}

.low-confidence {
  margin: 0 0 8px;
  padding: 8px 10px;
  border-radius: 10px;
  font-size: 12px;
  color: #8a5b00;
  background: #fff7e0;
}

.draft-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding: 12px 4px 2px;
}

.cancel-btn {
  min-width: 88px;
}

.confirm-btn {
  min-width: 128px;
}

.saved-hint {
  font-size: 13px;
  color: var(--app-text-muted);
}
</style>
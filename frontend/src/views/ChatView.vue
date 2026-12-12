<template>
  <div class="chat-view">
    <header class="chat-header">
      <div class="header-top">
        <div>
          <p class="eyebrow">萝卜记账</p>
          <h1>{{ monthLabel }}小结</h1>
        </div>
        <span class="logo">🥕</span>
      </div>
      <div class="summary-row">
        <div class="summary-item">
          <span>收入</span>
          <strong class="income">¥{{ formatMoney(statsStore.stats?.income) }}</strong>
        </div>
        <div class="summary-item">
          <span>支出</span>
          <strong class="expense">¥{{ formatMoney(statsStore.stats?.expense) }}</strong>
        </div>
        <div class="summary-item">
          <span>结余</span>
          <strong>¥{{ formatMoney(statsStore.stats?.balance) }}</strong>
        </div>
      </div>
    </header>

    <main ref="listRef" class="messages">
      <EmptyState
        v-if="messages.length === 0"
        icon="🥕"
        text="说一句话，即可记账"
      />

      <template v-for="message in messages" :key="message.id">
        <MessageBubble v-if="message.kind === 'user'" :text="message.text || ''" />

        <div v-else-if="message.kind === 'parsing'" class="parsing-row">
          <van-loading size="16" />
          <span>解析中…</span>
        </div>

        <AiDraftCard
          v-else-if="message.kind === 'draft' && message.draft"
          :draft="message.draft"
          :accounts="accountStore.accounts"
          :categories="categoryStore.categories"
          :saved="message.saved"
          :saving="message.saving"
          @confirm="onConfirm(message, $event)"
          @cancel="onCancel(message)"
        />

        <div v-else-if="message.kind === 'error'" class="error-card">
          <p>{{ message.error }}</p>
          <div class="error-actions">
            <van-button size="small" plain @click="manualRecord(message)">手动记录</van-button>
            <van-button size="small" type="primary" @click="retry(message)">重试</van-button>
          </div>
        </div>
      </template>
    </main>

    <footer class="input-bar">
      <van-field
        v-model="input"
        class="chat-input"
        type="text"
        placeholder="例如：午餐美团 35.5 元"
        maxlength="200"
        :disabled="!ready"
        @keyup.enter="send"
      />
      <van-button
        type="primary"
        class="send-btn"
        :loading="sending"
        :disabled="!ready || !input.trim()"
        @click="send"
      >
        发送
      </van-button>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref } from 'vue'
import { showToast } from 'vant'

import { parseAiText } from '@/api/ai'
import AiDraftCard from '@/components/AiDraftCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import MessageBubble from '@/components/MessageBubble.vue'
import { useAccountStore } from '@/stores/account'
import { useAppStore } from '@/stores/app'
import { useCategoryStore } from '@/stores/category'
import { useStatsStore } from '@/stores/stats'
import { useTransactionStore } from '@/stores/transaction'
import type { AiDraft, TransactionPayload } from '@/types'
import { formatMoney, nowDateTime } from '@/utils/date'

interface ChatItem {
  id: number
  kind: 'user' | 'parsing' | 'draft' | 'error'
  text?: string
  draft?: AiDraft
  saved?: boolean
  saving?: boolean
  error?: string
  retryText?: string
}

const appStore = useAppStore()
const accountStore = useAccountStore()
const categoryStore = useCategoryStore()
const statsStore = useStatsStore()
const transactionStore = useTransactionStore()

const input = ref('')
const sending = ref(false)
const ready = ref(false)
const messages = ref<ChatItem[]>([])
const listRef = ref<HTMLElement | null>(null)

let sequence = 0
const nextId = () => ++sequence

const monthLabel = computed(() => `${Number(appStore.month.split('-')[1])}月`)

onMounted(async () => {
  await Promise.allSettled([
    accountStore.loadAccounts(),
    categoryStore.loadCategories(),
    statsStore.load(appStore.month),
  ])
  ready.value = true
})

function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

async function send() {
  const text = input.value.trim()
  if (!text || sending.value || !ready.value) {
    return
  }
  input.value = ''
  messages.value.push({ id: nextId(), kind: 'user', text })
  const placeholderId = nextId()
  messages.value.push({ id: placeholderId, kind: 'parsing' })
  scrollToBottom()
  await parseInto(placeholderId, text)
}

async function parseInto(messageId: number, text: string) {
  sending.value = true
  try {
    const draft = await parseAiText(text)
    replaceMessage(messageId, {
      id: messageId,
      kind: 'draft',
      draft,
      saved: false,
      saving: false,
    })
  } catch {
    replaceMessage(messageId, {
      id: messageId,
      kind: 'error',
      error: '没能识别这笔账，可以重试或手动记录',
      retryText: text,
    })
  } finally {
    sending.value = false
    scrollToBottom()
  }
}

function replaceMessage(messageId: number, next: ChatItem) {
  const index = messages.value.findIndex((item) => item.id === messageId)
  if (index >= 0) {
    messages.value[index] = next
  }
}

async function retry(message: ChatItem) {
  if (!message.retryText || sending.value) {
    return
  }
  replaceMessage(message.id, { id: message.id, kind: 'parsing' })
  await parseInto(message.id, message.retryText)
}

function manualRecord(message: ChatItem) {
  const draft: AiDraft = {
    type: 'expense',
    amount: 0,
    category: '其他支出',
    account: accountStore.defaultAccount?.name ?? '现金',
    occurredAt: nowDateTime(),
    note: '',
    confidence: 0.5,
    rawText: message.retryText ?? '手动记录',
  }
  replaceMessage(message.id, {
    id: message.id,
    kind: 'draft',
    draft,
    saved: false,
    saving: false,
  })
}

async function onConfirm(message: ChatItem, payload: TransactionPayload) {
  if (message.saving || message.saved) {
    return
  }
  message.saving = true
  try {
    await transactionStore.create(payload)
    message.saved = true
    showToast('记账成功')
    await Promise.all([
      statsStore.load(appStore.month),
      transactionStore.load(appStore.month, 'all'),
    ])
  } finally {
    message.saving = false
    scrollToBottom()
  }
}

function onCancel(message: ChatItem) {
  messages.value = messages.value.filter((item) => item.id !== message.id)
}
</script>

<style scoped>
.chat-view {
  display: flex;
  flex-direction: column;
  height: calc(100dvh - 50px - env(safe-area-inset-bottom));
  background: var(--app-bg);
}

.chat-header {
  padding: calc(16px + env(safe-area-inset-top)) 16px 14px;
  background: linear-gradient(135deg, #c67e48 0%, #d99a6c 100%);
  color: #fff;
  border-radius: 0 0 24px 24px;
  box-shadow: 0 8px 20px rgba(198, 126, 72, 0.22);
}

.header-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.eyebrow {
  margin: 0 0 4px;
  font-size: 12px;
  opacity: 0.85;
  letter-spacing: 1px;
}

h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
}

.logo {
  font-size: 30px;
  line-height: 1;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-top: 14px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(4px);
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.summary-item span {
  font-size: 12px;
  opacity: 0.8;
}

.summary-item strong {
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
}

.summary-item .income {
  color: #eafff2;
}

.summary-item .expense {
  color: #ffe6e6;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  -webkit-overflow-scrolling: touch;
}

.parsing-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 14px;
  background: var(--app-surface);
  color: var(--app-text-muted);
  font-size: 13px;
  width: fit-content;
}

.error-card {
  align-self: center;
  max-width: 88%;
  padding: 14px 16px;
  border-radius: 14px;
  background: #fff1f0;
  color: #c0392b;
  text-align: center;
  font-size: 13px;
}

.error-card p {
  margin: 0 0 10px;
}

.error-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.input-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 10px 14px calc(10px + env(safe-area-inset-bottom));
  background: var(--app-surface);
  border-top: 1px solid var(--app-border);
}

.chat-input {
  flex: 1;
  padding: 8px 14px;
  border-radius: 999px;
  background: var(--app-bg);
}

.send-btn {
  min-width: 76px;
  border-radius: 999px;
}
</style>
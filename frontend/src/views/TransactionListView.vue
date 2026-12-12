<template>
  <div class="list-page">
    <header class="page-header">
      <MonthPicker v-model="month" />
      <span class="count">共 {{ transactionStore.list.length }} 笔</span>
    </header>

    <van-tabs v-model:active="activeTab" shrink class="type-tabs">
      <van-tab title="全部" />
      <van-tab title="支出" />
      <van-tab title="收入" />
    </van-tabs>

    <main class="content">
      <EmptyState v-if="!transactionStore.loading && groups.length === 0" text="本月还没有账目" />

      <section v-for="group in groups" :key="group.date" class="group">
        <div class="group-header">
          <span class="date-label">{{ group.label }}</span>
          <span class="day-total">
            <span v-if="group.expense > 0" class="expense">支 ¥{{ formatMoney(group.expense) }}</span>
            <span v-if="group.income > 0" class="income">收 ¥{{ formatMoney(group.income) }}</span>
          </span>
        </div>

        <div class="group-items">
          <van-swipe-cell v-for="tx in group.items" :key="tx.id">
            <div class="tx-item" @click="openEdit(tx)">
              <span class="tx-icon">{{ categoryIcon(tx) }}</span>
              <div class="tx-main">
                <span class="tx-title">{{ tx.categoryName || '未分类' }}</span>
                <span class="tx-sub">{{ tx.note || tx.accountName }}</span>
              </div>
              <span class="tx-amount" :class="tx.type">
                {{ tx.type === 'expense' ? '-' : '+' }}¥{{ formatMoney(tx.amount) }}
              </span>
            </div>
            <template #right>
              <van-button square type="primary" text="编辑" class="swipe-btn" @click="openEdit(tx)" />
              <van-button square type="danger" text="删除" class="swipe-btn" @click="remove(tx)" />
            </template>
          </van-swipe-cell>
        </div>
      </section>
    </main>

    <van-popup v-model:show="showEdit" position="bottom" round>
      <div class="edit-panel">
        <h3>编辑账目</h3>
        <TransactionForm
          v-if="editForm"
          v-model="editForm"
          :accounts="accountStore.accounts"
          :categories="categoryStore.categories"
        />
        <div class="edit-actions">
          <van-button block plain @click="showEdit = false">取消</van-button>
          <van-button block type="primary" :loading="saving" @click="saveEdit">保存</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { showConfirmDialog, showToast } from 'vant'

import EmptyState from '@/components/EmptyState.vue'
import MonthPicker from '@/components/MonthPicker.vue'
import TransactionForm from '@/components/TransactionForm.vue'
import { useAccountStore } from '@/stores/account'
import { useAppStore } from '@/stores/app'
import { useCategoryStore } from '@/stores/category'
import { useStatsStore } from '@/stores/stats'
import { useTransactionStore } from '@/stores/transaction'
import type { TransactionFormData, TransactionPayload, TransactionVO, TxType } from '@/types'
import { formatMoney } from '@/utils/date'

interface Group {
  date: string
  label: string
  expense: number
  income: number
  items: TransactionVO[]
}

const appStore = useAppStore()
const accountStore = useAccountStore()
const categoryStore = useCategoryStore()
const transactionStore = useTransactionStore()
const statsStore = useStatsStore()

const activeTab = ref(0)
const editingTx = ref<TransactionVO | null>(null)
const editForm = ref<TransactionFormData | null>(null)
const showEdit = ref(false)
const saving = ref(false)

const month = computed({
  get: () => appStore.month,
  set: (value: string) => appStore.setMonth(value),
})

const tabTypes: Array<TxType | 'all'> = ['all', 'expense', 'income']

const groups = computed<Group[]>(() => {
  const map = new Map<string, Group>()
  for (const tx of transactionStore.list) {
    const date = tx.occurredAt.slice(0, 10)
    let group = map.get(date)
    if (!group) {
      group = { date, label: groupLabel(date), expense: 0, income: 0, items: [] }
      map.set(date, group)
    }
    group.items.push(tx)
    if (tx.type === 'expense') {
      group.expense += tx.amount
    } else {
      group.income += tx.amount
    }
  }
  return [...map.values()].sort((a, b) => b.date.localeCompare(a.date))
})

onMounted(async () => {
  await Promise.all([accountStore.loadAccounts(), categoryStore.loadCategories()])
  await loadList()
})

watch([() => appStore.month, activeTab], loadList)

async function loadList() {
  await transactionStore.load(appStore.month, tabTypes[activeTab.value])
}

function groupLabel(date: string): string {
  const [year, monthValue, day] = date.split('-').map(Number)
  const weekday = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][
    new Date(year, monthValue - 1, day).getDay()
  ]
  return `${monthValue}月${String(day).padStart(2, '0')}日 ${weekday}`
}

function categoryIcon(tx: TransactionVO): string {
  return (
    categoryStore.categories.find(
      (item) => item.name === tx.categoryName && item.type === tx.type,
    )?.icon || (tx.type === 'expense' ? '💸' : '💰')
  )
}

function openEdit(tx: TransactionVO) {
  editingTx.value = tx
  editForm.value = {
    type: tx.type,
    amount: tx.amount,
    accountId: accountStore.accounts.find((item) => item.name === tx.accountName)?.id ?? null,
    categoryId:
      categoryStore.categories.find(
        (item) => item.name === tx.categoryName && item.type === tx.type,
      )?.id ?? null,
    occurredAt: tx.occurredAt,
    note: tx.note || '',
  }
  showEdit.value = true
}

async function saveEdit() {
  if (!editingTx.value || !editForm.value) {
    return
  }
  const amount = Number(editForm.value.amount)
  if (!Number.isFinite(amount) || amount <= 0) {
    showToast('请输入有效金额')
    return
  }
  if (!editForm.value.accountId) {
    showToast('请选择账户')
    return
  }

  const payload: TransactionPayload = {
    type: editForm.value.type,
    amount,
    accountId: editForm.value.accountId,
    categoryId: editForm.value.categoryId,
    occurredAt: editForm.value.occurredAt,
    note: editForm.value.note || undefined,
  }

  saving.value = true
  try {
    await transactionStore.update(editingTx.value.id, payload)
    showEdit.value = false
    showToast('已更新')
    await loadList()
    statsStore.load(appStore.month)
  } finally {
    saving.value = false
  }
}

async function remove(tx: TransactionVO) {
  try {
    await showConfirmDialog({
      title: '删除账目',
      message: `确认删除「${tx.categoryName || '未分类'} ¥${formatMoney(tx.amount)}」吗？`,
    })
  } catch {
    return
  }

  await transactionStore.remove(tx.id)
  showToast('已删除')
  await loadList()
  statsStore.load(appStore.month)
}
</script>

<style scoped>
.list-page {
  min-height: 100dvh;
  padding-bottom: calc(62px + env(safe-area-inset-bottom));
  background: var(--app-bg);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: calc(16px + env(safe-area-inset-top)) 16px 8px;
}

.count {
  font-size: 13px;
  color: var(--app-text-muted);
}

.type-tabs {
  --van-tabs-nav-background: transparent;
  margin-bottom: 4px;
}

.content {
  padding: 4px 16px 16px;
}

.group {
  margin-top: 12px;
}

.group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 4px;
  font-size: 12px;
  color: var(--app-text-muted);
}

.date-label {
  font-weight: 600;
  color: var(--app-text);
}

.day-total {
  display: flex;
  gap: 10px;
}

.day-total .expense {
  color: var(--app-expense);
}

.day-total .income {
  color: var(--app-income);
}

.group-items {
  border-radius: 14px;
  overflow: hidden;
}

.tx-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: var(--app-surface);
}

.tx-item + .tx-item {
  border-top: 1px solid var(--app-border);
}

.tx-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: var(--app-bg);
  font-size: 20px;
}

.tx-main {
  display: flex;
  flex-direction: column;
  gap: 3px;
  flex: 1;
  min-width: 0;
}

.tx-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--app-text);
}

.tx-sub {
  font-size: 12px;
  color: var(--app-text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tx-amount {
  font-size: 16px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.tx-amount.expense {
  color: var(--app-expense);
}

.tx-amount.income {
  color: var(--app-income);
}

.swipe-btn {
  height: 100%;
}

.edit-panel {
  padding: 20px 16px calc(16px + env(safe-area-inset-bottom));
}

.edit-panel h3 {
  margin: 0 0 14px;
  font-size: 17px;
  text-align: center;
}

.edit-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}
</style>
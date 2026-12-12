<template>
  <div class="transaction-form">
    <van-cell-group :border="false">
      <van-field
        v-model="form.amount"
        type="number"
        inputmode="decimal"
        label="金额"
        placeholder="0.00"
        input-align="right"
      >
        <template #left-icon><span class="currency">¥</span></template>
      </van-field>

      <van-field label="类型">
        <template #input>
          <van-radio-group v-model="form.type" direction="horizontal" @change="onTypeChange">
            <van-radio name="expense" icon-size="18px">支出</van-radio>
            <van-radio name="income" icon-size="18px">收入</van-radio>
          </van-radio-group>
        </template>
      </van-field>

      <van-field
        label="账户"
        :model-value="accountName"
        readonly
        is-link
        @click="showAccountPicker = true"
      />
      <van-field
        label="分类"
        :model-value="categoryName"
        readonly
        is-link
        @click="showCategoryPicker = true"
      />
      <van-field
        label="时间"
        :model-value="form.occurredAt"
        readonly
        is-link
        @click="openDateTimePicker"
      />
      <van-field v-model="form.note" label="备注" placeholder="可选" maxlength="100" />
    </van-cell-group>

    <van-popup v-model:show="showAccountPicker" position="bottom" round>
      <van-picker
        :columns="accountColumns"
        title="选择账户"
        @confirm="onAccountConfirm"
        @cancel="showAccountPicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCategoryPicker" position="bottom" round>
      <van-picker
        :columns="categoryColumns"
        title="选择分类"
        @confirm="onCategoryConfirm"
        @cancel="showCategoryPicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showDateTimePicker" position="bottom" round>
      <div class="date-time-panel">
        <div class="picker-title">选择时间</div>
        <van-date-picker v-model="dateValues" :show-toolbar="false" />
        <van-time-picker v-model="timeValues" :show-toolbar="false" />
        <div class="picker-actions">
          <van-button block type="primary" @click="confirmDateTime">确定</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'

import type { AccountVO, CategoryVO, TransactionFormData, TxType } from '@/types'

const props = defineProps<{
  accounts: AccountVO[]
  categories: CategoryVO[]
}>()

const form = defineModel<TransactionFormData>({ required: true })

const showAccountPicker = ref(false)
const showCategoryPicker = ref(false)
const showDateTimePicker = ref(false)

const dateValues = ref<string[]>(['2026', '01', '01'])
const timeValues = ref<string[]>(['12', '00'])

const accountName = computed(
  () => props.accounts.find((item) => item.id === form.value.accountId)?.name ?? '请选择',
)

const categoryName = computed(
  () => props.categories.find((item) => item.id === form.value.categoryId)?.name ?? '未分类',
)

const accountColumns = computed(() =>
  props.accounts.map((item) => ({ text: item.name, value: item.id })),
)

const categoryColumns = computed(() =>
  props.categories
    .filter((item) => item.type === form.value.type)
    .map((item) => ({ text: item.name, value: item.id })),
)

function onTypeChange(value: string | number | boolean) {
  const type = value as TxType
  const current = props.categories.find(
    (item) => item.id === form.value.categoryId && item.type === type,
  )
  if (!current) {
    form.value.categoryId = props.categories.find((item) => item.type === type)?.id ?? null
  }
}

function onAccountConfirm(payload: { selectedOptions: Array<{ value?: unknown }> }) {
  const value = payload.selectedOptions?.[0]?.value
  if (typeof value === 'number') {
    form.value.accountId = value
  }
  showAccountPicker.value = false
}

function onCategoryConfirm(payload: { selectedOptions: Array<{ value?: unknown }> }) {
  const value = payload.selectedOptions?.[0]?.value
  if (typeof value === 'number') {
    form.value.categoryId = value
  }
  showCategoryPicker.value = false
}

function openDateTimePicker() {
  const [datePart, timePart] = form.value.occurredAt.split(' ')
  if (datePart) {
    const [year, month, day] = datePart.split('-')
    dateValues.value = [year, month, day]
  }
  if (timePart) {
    const [hour, minute] = timePart.split(':')
    timeValues.value = [hour, minute]
  }
  showDateTimePicker.value = true
}

function confirmDateTime() {
  const [year, month, day] = dateValues.value
  const [hour, minute] = timeValues.value
  form.value.occurredAt = `${year}-${month}-${day} ${hour}:${minute}`
  showDateTimePicker.value = false
}
</script>

<style scoped>
.transaction-form {
  background: var(--app-surface);
  border-radius: 14px;
  overflow: hidden;
}

.currency {
  color: var(--app-text-muted);
  font-weight: 600;
}

.date-time-panel {
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
}

.picker-title {
  padding: 16px;
  font-size: 16px;
  font-weight: 600;
  text-align: center;
}

.picker-actions {
  padding: 8px 16px 0;
}
</style>
<template>
  <div class="month-picker" @click="open">
    <span class="month-text">{{ title }}</span>
    <van-icon name="arrow-down" size="12" />
  </div>

  <van-popup v-model:show="show" position="bottom" round>
    <van-date-picker
      v-model="values"
      :columns-type="['year', 'month']"
      title="选择月份"
      :min-date="minDate"
      :max-date="maxDate"
      @confirm="onConfirm"
      @cancel="show = false"
    />
  </van-popup>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'

const month = defineModel<string>({ required: true })

const show = ref(false)
const values = ref<string[]>(['2026', '12'])
const minDate = new Date(2020, 0, 1)
const maxDate = new Date(2035, 11, 31)

const title = computed(() => {
  const [year, monthValue] = month.value.split('-')
  return `${year}年${Number(monthValue)}月`
})

function open() {
  const [year, monthValue] = month.value.split('-')
  values.value = [year, String(Number(monthValue)).padStart(2, '0')]
  show.value = true
}

function onConfirm(payload: { selectedValues: Array<string | number> }) {
  const [year, monthValue] = payload.selectedValues
  month.value = `${year}-${String(monthValue).padStart(2, '0')}`
  show.value = false
}
</script>

<style scoped>
.month-picker {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(198, 126, 72, 0.12);
  color: var(--app-primary);
  font-size: 14px;
  font-weight: 600;
}

.month-text {
  line-height: 1;
}
</style>
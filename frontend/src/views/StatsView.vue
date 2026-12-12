<template>
  <div class="stats-page">
    <header class="page-header">
      <MonthPicker v-model="month" />
      <span class="sub-title">本月收支概览</span>
    </header>

    <section class="summary-cards">
      <div class="summary-card">
        <span class="label">收入</span>
        <strong class="income">¥{{ formatMoney(statsStore.stats?.income) }}</strong>
      </div>
      <div class="summary-card">
        <span class="label">支出</span>
        <strong class="expense">¥{{ formatMoney(statsStore.stats?.expense) }}</strong>
      </div>
      <div class="summary-card">
        <span class="label">结余</span>
        <strong>¥{{ formatMoney(statsStore.stats?.balance) }}</strong>
      </div>
    </section>

    <section class="chart-card">
      <h2>支出分类占比</h2>
      <EmptyState
        v-if="!chartData.length && !statsStore.loading"
        icon="📊"
        text="本月暂无支出"
      />
      <div v-show="chartData.length > 0" ref="chartRef" class="chart"></div>
    </section>

    <section class="category-card">
      <h2>分类明细</h2>
      <EmptyState
        v-if="!statsStore.stats?.expenseByCategory.length && !statsStore.loading"
        icon="🧾"
        text="暂无分类数据"
      />
      <div
        v-for="item in statsStore.stats?.expenseByCategory ?? []"
        :key="item.categoryName"
        class="category-row"
      >
        <div class="category-head">
          <span class="category-name">
            {{ categoryIcon(item.categoryName) }} {{ item.categoryName }}
          </span>
          <span class="category-amount">¥{{ formatMoney(item.amount) }} · {{ item.percent }}%</span>
        </div>
        <van-progress
          :percentage="Math.min(100, Number(item.percent) || 0)"
          :show-pivot="false"
          :stroke-width="6"
          color="#C67E48"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

import EmptyState from '@/components/EmptyState.vue'
import MonthPicker from '@/components/MonthPicker.vue'
import { useAppStore } from '@/stores/app'
import { useCategoryStore } from '@/stores/category'
import { useStatsStore } from '@/stores/stats'
import { formatMoney } from '@/utils/date'

const appStore = useAppStore()
const statsStore = useStatsStore()
const categoryStore = useCategoryStore()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const month = computed({
  get: () => appStore.month,
  set: (value: string) => appStore.setMonth(value),
})

const chartData = computed(() =>
  (statsStore.stats?.expenseByCategory ?? []).map((item) => ({
    name: item.categoryName,
    value: item.amount,
    itemStyle: {
      color:
        categoryStore.categories.find((category) => category.name === item.categoryName)?.color ||
        undefined,
    },
  })),
)

onMounted(async () => {
  await Promise.all([categoryStore.loadCategories(), statsStore.load(appStore.month)])
  await ensureChart()
  window.addEventListener('resize', handleResize)
})

watch(
  chartData,
  async (data) => {
    if (data.length > 0) {
      await ensureChart()
    }
  },
  { deep: true },
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})

async function ensureChart() {
  await nextTick()
  if (!chartRef.value) {
    return
  }
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.resize()
  renderChart()
}

function handleResize() {
  chart?.resize()
}

function renderChart() {
  if (!chart) {
    return
  }
  chart.setOption(
    {
      tooltip: {
        trigger: 'item',
        formatter: '{b}<br/>¥{c} ({d}%)',
      },
      legend: {
        bottom: 0,
        icon: 'circle',
        itemWidth: 8,
        itemHeight: 8,
        textStyle: { fontSize: 11, color: '#969799' },
      },
      series: [
        {
          type: 'pie',
          radius: ['42%', '68%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          padAngle: 2,
          itemStyle: {
            borderRadius: 6,
            borderColor: '#fff',
            borderWidth: 2,
          },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 14, fontWeight: 600, formatter: '{b}\n{d}%' },
          },
          data: chartData.value,
        },
      ],
    },
    true,
  )
}

function categoryIcon(name: string): string {
  return categoryStore.categories.find((item) => item.name === name)?.icon || '🏷️'
}
</script>

<style scoped>
.stats-page {
  min-height: 100dvh;
  padding: calc(16px + env(safe-area-inset-top)) 16px calc(66px + env(safe-area-inset-bottom));
  background: var(--app-bg);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.sub-title {
  font-size: 12px;
  color: var(--app-text-muted);
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.summary-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 12px;
  border-radius: 16px;
  background: var(--app-surface);
  box-shadow: 0 4px 14px rgba(50, 50, 51, 0.05);
}

.summary-card .label {
  font-size: 12px;
  color: var(--app-text-muted);
}

.summary-card strong {
  font-size: 15px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.summary-card .income {
  color: var(--app-income);
}

.summary-card .expense {
  color: var(--app-expense);
}

.chart-card,
.category-card {
  margin-top: 16px;
  padding: 16px;
  border-radius: 18px;
  background: var(--app-surface);
  box-shadow: 0 4px 14px rgba(50, 50, 51, 0.05);
}

h2 {
  margin: 0 0 12px;
  font-size: 15px;
  font-weight: 600;
}

.chart {
  width: 100%;
  height: 260px;
}

.category-row {
  margin-bottom: 14px;
}

.category-row:last-child {
  margin-bottom: 0;
}

.category-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 13px;
}

.category-name {
  font-weight: 600;
}

.category-amount {
  color: var(--app-text-muted);
  font-variant-numeric: tabular-nums;
}
</style>
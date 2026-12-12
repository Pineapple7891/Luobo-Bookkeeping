import type { MonthlyStatsVO } from '@/types'

import { get } from './request'

export function getMonthlyStats(month: string): Promise<MonthlyStatsVO> {
  return get<MonthlyStatsVO>('/stats/monthly', { month })
}
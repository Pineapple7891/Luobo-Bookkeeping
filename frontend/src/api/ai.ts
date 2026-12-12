import type { AiDraft, AiSettings } from '@/types'

import { get, post, put } from './request'

export function parseAiText(text: string): Promise<AiDraft> {
  return post<AiDraft>('/ai/parse', { text })
}

export function getAiSettings(): Promise<AiSettings> {
  return get<AiSettings>('/settings/ai')
}

export function updateAiSettings(payload: {
  baseUrl?: string
  apiKey?: string
  model?: string
}): Promise<AiSettings> {
  return put<AiSettings>('/settings/ai', payload)
}
import { get } from './request'

export function fetchHealth(): Promise<string> {
  return get<string>('/health')
}
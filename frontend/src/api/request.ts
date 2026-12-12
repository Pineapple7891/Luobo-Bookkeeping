import axios from 'axios'
import { showToast } from 'vant'

import type { AxiosResponse } from 'axios'
import type { Result } from '@/types'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

let unauthorizedHandler: (() => void) | null = null

/**
 * 由 main.ts 注入未登录处理逻辑，避免 request 直接依赖 store/router 形成循环引用。
 */
export function setUnauthorizedHandler(handler: (() => void) | null) {
  unauthorizedHandler = handler
}

export function checkResult(response: AxiosResponse): AxiosResponse {
  const res = response.data as Result<unknown>
  if (res && typeof res.code === 'number' && res.code !== 0) {
    showToast(res.message || '请求失败')
    throw new Error(res.message || '请求失败')
  }
  return response
}

request.interceptors.response.use(
  (response) => checkResult(response),
  (error) => {
    if (error?.response?.status === 401) {
      // 未登录或会话过期：交由上层清理状态并跳转登录页，不重复弹提示。
      unauthorizedHandler?.()
      return Promise.reject(error)
    }
    showToast(error?.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  },
)

export async function get<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  const response = await request.get<Result<T>>(url, { params })
  return response.data.data
}

export async function post<T>(url: string, data?: unknown): Promise<T> {
  const response = await request.post<Result<T>>(url, data)
  return response.data.data
}

export async function put<T>(url: string, data?: unknown): Promise<T> {
  const response = await request.put<Result<T>>(url, data)
  return response.data.data
}

export async function del<T>(url: string): Promise<T> {
  const response = await request.delete<Result<T>>(url)
  return response.data.data
}

export default request
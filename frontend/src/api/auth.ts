import type { AuthUser, ChangePasswordPayload, LoginPayload, RegisterPayload } from '@/types'

import { get, post, put } from './request'

export function login(payload: LoginPayload): Promise<AuthUser> {
  return post<AuthUser>('/auth/login', payload)
}

export function register(payload: RegisterPayload): Promise<AuthUser> {
  return post<AuthUser>('/auth/register', payload)
}

export function logout(): Promise<void> {
  return post<void>('/auth/logout')
}

export function changePassword(payload: ChangePasswordPayload): Promise<void> {
  return put<void>('/auth/password', payload)
}

export function fetchMe(): Promise<AuthUser | null> {
  return get<AuthUser | null>('/auth/me')
}
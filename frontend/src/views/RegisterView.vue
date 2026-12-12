<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="auth-logo">🥕</div>
      <h1>注册账号</h1>
      <p>创建你的专属账本</p>
    </div>

    <van-form class="auth-form" @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.username"
          name="username"
          label="账号"
          placeholder="2-20 位中文、字母、数字或下划线"
          autocomplete="username"
          clearable
          :rules="usernameRules"
        />
        <van-field
          v-model="form.password"
          :type="showPassword ? 'text' : 'password'"
          name="password"
          label="密码"
          placeholder="至少 6 位"
          autocomplete="new-password"
          :right-icon="showPassword ? 'eye-o' : 'closed-eye'"
          @click-right-icon="showPassword = !showPassword"
          :rules="passwordRules"
        />
        <van-field
          v-model="form.confirmPassword"
          :type="showConfirmPassword ? 'text' : 'password'"
          name="confirmPassword"
          label="确认密码"
          placeholder="请再次输入密码"
          autocomplete="new-password"
          :right-icon="showConfirmPassword ? 'eye-o' : 'closed-eye'"
          @click-right-icon="showConfirmPassword = !showConfirmPassword"
          :rules="confirmRules"
        />
      </van-cell-group>

      <div class="auth-actions">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          注册并登录
        </van-button>
      </div>
    </van-form>

    <p class="auth-switch">
      已有账号？<a href="#/login" @click.prevent="goLogin">去登录</a>
    </p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { showToast } from 'vant'
import type { FieldRule } from 'vant'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const submitting = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const form = reactive({ username: '', password: '', confirmPassword: '' })

const usernameRules: FieldRule[] = [
  { required: true, message: '请输入用户名' },
  {
    pattern: /^[A-Za-z0-9_一-龥]{2,20}$/,
    message: '用户名需为 2-20 位中文、字母、数字或下划线',
  },
]

const passwordRules: FieldRule[] = [
  { required: true, message: '请输入密码' },
  {
    validator: (value: string) =>
      typeof value === 'string' && value.length >= 6 && value.length <= 64,
    message: '密码长度需为 6-64 位',
  },
]

const confirmRules: FieldRule[] = [
  { required: true, message: '请再次输入密码' },
  {
    validator: (value: string) => value === form.password,
    message: '两次输入的密码不一致',
  },
]

function redirectTarget(): string {
  const redirect = route.query.redirect
  return typeof redirect === 'string' && redirect.startsWith('/') ? redirect : '/'
}

async function onSubmit() {
  submitting.value = true
  try {
    await authStore.register({ username: form.username.trim(), password: form.password })
    showToast('注册成功')
    await router.replace(redirectTarget())
  } catch {
    // 错误提示已由请求层统一处理
  } finally {
    submitting.value = false
  }
}

function goLogin() {
  router.replace({ path: '/login', query: route.query })
}
</script>
<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="auth-logo">🥕</div>
      <h1>萝卜记账</h1>
      <p>说一句话，账就记好了</p>
    </div>

    <van-form class="auth-form" @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.username"
          name="username"
          label="账号"
          placeholder="请输入用户名"
          autocomplete="username"
          clearable
          :rules="[{ required: true, message: '请输入用户名' }]"
        />
        <van-field
          v-model="form.password"
          :type="showPassword ? 'text' : 'password'"
          name="password"
          label="密码"
          placeholder="请输入密码"
          autocomplete="current-password"
          :right-icon="showPassword ? 'eye-o' : 'closed-eye'"
          @click-right-icon="showPassword = !showPassword"
          :rules="[{ required: true, message: '请输入密码' }]"
        />
      </van-cell-group>

      <div class="auth-actions">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          登录
        </van-button>
        <van-button round block plain type="primary" @click="goRegister">注册新账号</van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { showToast } from 'vant'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const submitting = ref(false)
const showPassword = ref(false)
const form = reactive({ username: '', password: '' })

function redirectTarget(): string {
  const redirect = route.query.redirect
  return typeof redirect === 'string' && redirect.startsWith('/') ? redirect : '/'
}

async function onSubmit() {
  submitting.value = true
  try {
    await authStore.login({ username: form.username.trim(), password: form.password })
    showToast('登录成功')
    await router.replace(redirectTarget())
  } catch {
    // 错误提示已由请求层统一处理
  } finally {
    submitting.value = false
  }
}

function goRegister() {
  router.push({ path: '/register', query: route.query })
}
</script>
<template>
  <div class="settings-page">
    <header class="page-header">
      <h1>我的</h1>
      <p>账户、分类与 AI 配置</p>
    </header>

    <section class="section">
      <div class="section-title"><span>账号</span></div>
      <van-cell-group inset>
        <van-cell title="当前账号" :value="authStore.user?.username || '未登录'" />
        <van-cell title="切换账号" label="登录其他账号" is-link @click="router.push('/login')" />
        <van-cell title="修改密码" is-link @click="openPasswordDialog" />
      </van-cell-group>
      <van-button block plain type="danger" class="logout-btn" @click="logout">
        退出登录
      </van-button>
    </section>

    <section class="section">
      <div class="section-title">
        <span>账户管理</span>
        <van-button size="mini" plain type="primary" @click="openCreateAccount">新增</van-button>
      </div>
      <van-cell-group inset>
        <van-swipe-cell v-for="account in accountStore.accounts" :key="account.id">
          <van-cell
            :title="account.name"
            :label="accountTypeLabel(account.type) + (account.isDefault ? ' · 默认账户' : '')"
            is-link
            @click="openEditAccount(account)"
          >
            <template #value>
              <span class="amount">¥{{ formatMoney(account.balance) }}</span>
            </template>
          </van-cell>
          <template #right>
            <van-button square type="danger" text="删除" @click="removeAccount(account)" />
          </template>
        </van-swipe-cell>
      </van-cell-group>
    </section>

    <section class="section">
      <div class="section-title">
        <span>分类管理</span>
        <van-button size="mini" plain type="primary" @click="openCreateCategory('expense')">
          新增
        </van-button>
      </div>
      <van-cell-group inset>
        <div class="group-label">支出分类</div>
        <van-swipe-cell v-for="category in expenseCategories" :key="category.id">
          <van-cell
            :title="`${category.icon || '🏷️'} ${category.name}`"
            is-link
            @click="openEditCategory(category)"
          />
          <template #right>
            <van-button square type="danger" text="删除" @click="removeCategory(category)" />
          </template>
        </van-swipe-cell>

        <div class="group-label">收入分类</div>
        <van-swipe-cell v-for="category in incomeCategories" :key="category.id">
          <van-cell
            :title="`${category.icon || '🏷️'} ${category.name}`"
            is-link
            @click="openEditCategory(category)"
          />
          <template #right>
            <van-button square type="danger" text="删除" @click="removeCategory(category)" />
          </template>
        </van-swipe-cell>
      </van-cell-group>
    </section>

    <section class="section">
      <div class="section-title"><span>AI 设置</span></div>
      <van-cell-group inset>
        <van-field v-model="aiForm.baseUrl" label="Base URL" placeholder="https://api.deepseek.com/v1" />
        <van-field
          v-model="aiForm.apiKey"
          type="password"
          label="API Key"
          :placeholder="aiKeyPlaceholder"
        />
        <van-field v-model="aiForm.model" label="模型" placeholder="deepseek-chat" />
      </van-cell-group>
      <p class="hint">未配置 API Key 时自动使用规则解析。</p>
      <van-button block type="primary" class="save-btn" @click="saveAiSettings">
        保存 AI 设置
      </van-button>
    </section>

    <section class="section">
      <div class="section-title"><span>数据</span></div>
      <van-cell-group inset>
        <van-cell title="导出本月 CSV" label="导出当前月份的全部账目" is-link @click="exportCsv('month')" />
        <van-cell title="导出全部 CSV" label="导出所有月份的账目" is-link @click="exportCsv('all')" />
      </van-cell-group>
    </section>

    <section class="about">
      <p>萝卜记账 v0.0.1</p>
      <p>数据仅保存在你的服务器上</p>
    </section>

    <van-popup v-model:show="showAccountDialog" position="bottom" round>
      <div class="dialog-panel">
        <h3>{{ editingAccount ? '编辑账户' : '新增账户' }}</h3>
        <van-cell-group inset>
          <van-field
            v-model="accountForm.name"
            label="名称"
            placeholder="如：招商银行卡"
            maxlength="20"
          />
          <van-field
            label="类型"
            :model-value="accountTypeLabel(accountForm.type)"
            readonly
            is-link
            @click="showAccountTypePicker = true"
          />
          <van-field
            v-if="!editingAccount"
            v-model="accountForm.balance"
            type="number"
            inputmode="decimal"
            label="初始余额"
            placeholder="0.00"
            input-align="right"
          />
          <van-field label="默认账户">
            <template #input>
              <van-switch v-model="accountForm.isDefault" size="20px" />
            </template>
          </van-field>
        </van-cell-group>
        <div class="dialog-actions">
          <van-button block plain @click="showAccountDialog = false">取消</van-button>
          <van-button block type="primary" :loading="saving" @click="saveAccount">保存</van-button>
        </div>
      </div>
    </van-popup>

    <van-popup v-model:show="showAccountTypePicker" position="bottom" round>
      <van-picker
        :columns="accountTypeColumns"
        title="账户类型"
        @confirm="onAccountTypeConfirm"
        @cancel="showAccountTypePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCategoryDialog" position="bottom" round>
      <div class="dialog-panel">
        <h3>{{ editingCategory ? '编辑分类' : '新增分类' }}</h3>
        <van-cell-group inset>
          <van-field
            v-model="categoryForm.name"
            label="名称"
            placeholder="如：宠物"
            maxlength="20"
          />
          <van-field label="类型">
            <template #input>
              <van-radio-group v-model="categoryForm.type" direction="horizontal">
                <van-radio name="expense">支出</van-radio>
                <van-radio name="income">收入</van-radio>
              </van-radio-group>
            </template>
          </van-field>
          <van-field v-model="categoryForm.icon" label="图标" placeholder="如 🐱（可选）" maxlength="8" />
          <van-field v-model="categoryForm.color" label="颜色" placeholder="#C67E48（可选）" />
        </van-cell-group>
        <div class="dialog-actions">
          <van-button block plain @click="showCategoryDialog = false">取消</van-button>
          <van-button block type="primary" :loading="saving" @click="saveCategory">保存</van-button>
        </div>
      </div>
    </van-popup>

    <van-popup v-model:show="showPasswordDialog" position="bottom" round>
      <div class="dialog-panel">
        <h3>修改密码</h3>
        <van-form @submit="savePassword">
          <van-cell-group inset>
            <van-field
              v-model="passwordForm.oldPassword"
              :type="showOldPassword ? 'text' : 'password'"
              label="原密码"
              placeholder="请输入原密码"
              autocomplete="current-password"
              :right-icon="showOldPassword ? 'eye-o' : 'closed-eye'"
              @click-right-icon="showOldPassword = !showOldPassword"
              :rules="[{ required: true, message: '请输入原密码' }]"
            />
            <van-field
              v-model="passwordForm.newPassword"
              :type="showNewPassword ? 'text' : 'password'"
              label="新密码"
              placeholder="6-64 位"
              autocomplete="new-password"
              :right-icon="showNewPassword ? 'eye-o' : 'closed-eye'"
              @click-right-icon="showNewPassword = !showNewPassword"
              :rules="newPasswordRules"
            />
            <van-field
              v-model="passwordForm.confirmPassword"
              :type="showNewPassword ? 'text' : 'password'"
              label="确认新密码"
              placeholder="请再次输入新密码"
              autocomplete="new-password"
              :rules="confirmPasswordRules"
            />
          </van-cell-group>
          <div class="dialog-actions">
            <van-button block plain @click="showPasswordDialog = false">取消</van-button>
            <van-button block type="primary" native-type="submit" :loading="saving">保存</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { showConfirmDialog, showToast } from 'vant'
import type { FieldRule } from 'vant'
import { useRouter } from 'vue-router'

import { getAiSettings, updateAiSettings } from '@/api/ai'
import { listTransactions } from '@/api/transaction'
import { useAccountStore } from '@/stores/account'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { useCategoryStore } from '@/stores/category'
import type {
  AccountPayload,
  AccountType,
  AccountVO,
  CategoryPayload,
  CategoryVO,
  TxType,
} from '@/types'
import { formatMoney } from '@/utils/date'

const appStore = useAppStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()
const categoryStore = useCategoryStore()
const router = useRouter()

const saving = ref(false)

const accountTypes: Array<{ text: string; value: AccountType }> = [
  { text: '现金', value: 'cash' },
  { text: '银行卡', value: 'bank' },
  { text: '信用卡', value: 'credit' },
  { text: '支付宝', value: 'alipay' },
  { text: '微信', value: 'wechat' },
  { text: '其他', value: 'other' },
]

const accountTypeColumns = accountTypes.map((item) => ({ text: item.text, value: item.value }))

const expenseCategories = computed(() => categoryStore.categoriesByType('expense'))
const incomeCategories = computed(() => categoryStore.categoriesByType('income'))

const showAccountDialog = ref(false)
const showAccountTypePicker = ref(false)
const editingAccount = ref<AccountVO | null>(null)
const accountForm = reactive<{
  name: string
  type: AccountType
  balance: number | string
  isDefault: boolean
}>({
  name: '',
  type: 'cash',
  balance: 0,
  isDefault: false,
})

const showCategoryDialog = ref(false)
const editingCategory = ref<CategoryVO | null>(null)
const categoryForm = reactive<{
  name: string
  type: TxType
  icon: string
  color: string
}>({
  name: '',
  type: 'expense',
  icon: '',
  color: '',
})

const aiForm = reactive({ baseUrl: '', apiKey: '', model: '' })
const aiKeyMasked = ref('')

const showPasswordDialog = ref(false)
const showOldPassword = ref(false)
const showNewPassword = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const newPasswordRules: FieldRule[] = [
  { required: true, message: '请输入新密码' },
  {
    validator: (value: string) =>
      typeof value === 'string' && value.length >= 6 && value.length <= 64,
    message: '密码长度需为 6-64 位',
  },
]

const confirmPasswordRules: FieldRule[] = [
  { required: true, message: '请再次输入新密码' },
  {
    validator: (value: string) => value === passwordForm.newPassword,
    message: '两次输入的密码不一致',
  },
]

const aiKeyPlaceholder = computed(() =>
  aiKeyMasked.value ? `已配置 ${aiKeyMasked.value}，留空不修改` : '未配置时使用规则解析',
)

onMounted(async () => {
  await Promise.all([
    accountStore.loadAccounts(),
    categoryStore.loadCategories(),
    loadAiSettings(),
  ])
})

function accountTypeLabel(type: string): string {
  return accountTypes.find((item) => item.value === type)?.text ?? '其他'
}

function openCreateAccount() {
  editingAccount.value = null
  accountForm.name = ''
  accountForm.type = 'cash'
  accountForm.balance = 0
  accountForm.isDefault = accountStore.accounts.length === 0
  showAccountDialog.value = true
}

function openEditAccount(account: AccountVO) {
  editingAccount.value = account
  accountForm.name = account.name
  accountForm.type = account.type as AccountType
  accountForm.balance = account.balance
  accountForm.isDefault = account.isDefault
  showAccountDialog.value = true
}

function onAccountTypeConfirm(payload: { selectedOptions: Array<{ value?: unknown }> }) {
  const value = payload.selectedOptions?.[0]?.value
  if (typeof value === 'string') {
    accountForm.type = value as AccountType
  }
  showAccountTypePicker.value = false
}

async function saveAccount() {
  if (!accountForm.name.trim()) {
    showToast('请输入账户名称')
    return
  }

  const payload: AccountPayload = {
    name: accountForm.name.trim(),
    type: accountForm.type,
    isDefault: accountForm.isDefault,
  }
  if (!editingAccount.value) {
    payload.balance = Number(accountForm.balance) || 0
  }

  saving.value = true
  try {
    if (editingAccount.value) {
      await accountStore.updateAccount(editingAccount.value.id, payload)
    } else {
      await accountStore.createAccount(payload)
    }
    showAccountDialog.value = false
    showToast('已保存')
  } finally {
    saving.value = false
  }
}

async function removeAccount(account: AccountVO) {
  try {
    await showConfirmDialog({
      title: '删除账户',
      message: `确认删除「${account.name}」吗？`,
    })
  } catch {
    return
  }
  await accountStore.removeAccount(account.id)
  showToast('已删除')
}

function openCreateCategory(type: TxType) {
  editingCategory.value = null
  categoryForm.name = ''
  categoryForm.type = type
  categoryForm.icon = ''
  categoryForm.color = ''
  showCategoryDialog.value = true
}

function openEditCategory(category: CategoryVO) {
  editingCategory.value = category
  categoryForm.name = category.name
  categoryForm.type = category.type
  categoryForm.icon = category.icon || ''
  categoryForm.color = category.color || ''
  showCategoryDialog.value = true
}

async function saveCategory() {
  if (!categoryForm.name.trim()) {
    showToast('请输入分类名称')
    return
  }

  const payload: CategoryPayload = {
    name: categoryForm.name.trim(),
    type: categoryForm.type,
    icon: categoryForm.icon.trim() || undefined,
    color: categoryForm.color.trim() || undefined,
    sortOrder: editingCategory.value?.sortOrder ?? 999,
  }

  saving.value = true
  try {
    if (editingCategory.value) {
      await categoryStore.updateCategory(editingCategory.value.id, payload)
    } else {
      await categoryStore.createCategory(payload)
    }
    showCategoryDialog.value = false
    showToast('已保存')
  } finally {
    saving.value = false
  }
}

async function removeCategory(category: CategoryVO) {
  try {
    await showConfirmDialog({
      title: '删除分类',
      message: `确认删除「${category.name}」吗？`,
    })
  } catch {
    return
  }
  await categoryStore.removeCategory(category.id)
  showToast('已删除')
}

async function loadAiSettings() {
  const settings = await getAiSettings()
  aiForm.baseUrl = settings.baseUrl
  aiForm.model = settings.model
  aiForm.apiKey = ''
  aiKeyMasked.value = settings.apiKey
}

async function saveAiSettings() {
  saving.value = true
  try {
    const settings = await updateAiSettings({
      baseUrl: aiForm.baseUrl.trim() || undefined,
      apiKey: aiForm.apiKey.trim() || undefined,
      model: aiForm.model.trim() || undefined,
    })
    aiForm.baseUrl = settings.baseUrl
    aiForm.model = settings.model
    aiForm.apiKey = ''
    aiKeyMasked.value = settings.apiKey
    showToast('AI 设置已保存')
  } finally {
    saving.value = false
  }
}

async function logout() {
  try {
    await showConfirmDialog({
      title: '退出登录',
      message: '确认退出当前账号吗？',
    })
  } catch {
    return
  }
  await authStore.logout()
  await router.replace('/login')
}

function openPasswordDialog() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  showOldPassword.value = false
  showNewPassword.value = false
  showPasswordDialog.value = true
}

async function savePassword() {
  saving.value = true
  try {
    await authStore.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    showPasswordDialog.value = false
    showToast('密码已修改')
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    saving.value = false
  }
}

async function exportCsv(scope: 'month' | 'all') {
  const month = scope === 'all' ? 'all' : appStore.month
  const list = await listTransactions(month, 'all')
  if (list.length === 0) {
    showToast(scope === 'all' ? '还没有账目可导出' : '本月没有账目可导出')
    return
  }

  const header = ['日期', '类型', '金额', '账户', '分类', '备注', '来源']
  const rows = list.map((item) => [
    item.occurredAt,
    item.type === 'expense' ? '支出' : '收入',
    formatMoney(item.amount),
    item.accountName,
    item.categoryName || '',
    item.note || '',
    item.source === 'ai' ? 'AI' : '手动',
  ])
  const escape = (value: string) => `"${value.replace(/"/g, '""')}"`
  const csv =
    '﻿' +
    [header, ...rows]
      .map((row) => row.map((cell) => escape(String(cell))).join(','))
      .join('\r\n')

  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `萝卜记账-${scope === 'all' ? '全部' : appStore.month}.csv`
  link.click()
  URL.revokeObjectURL(url)
  showToast(scope === 'all' ? '已导出全部账目' : '已导出本月 CSV')
}
</script>

<style scoped>
.settings-page {
  min-height: 100dvh;
  padding: calc(16px + env(safe-area-inset-top)) 16px calc(66px + env(safe-area-inset-bottom));
  background: var(--app-bg);
}

.page-header {
  margin-bottom: 16px;
}

.page-header h1 {
  margin: 0 0 4px;
  font-size: 24px;
}

.page-header p {
  margin: 0;
  font-size: 13px;
  color: var(--app-text-muted);
}

.section {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 4px 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--app-text);
}

.group-label {
  padding: 10px 16px 4px;
  font-size: 12px;
  color: var(--app-text-muted);
}

.amount {
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.hint {
  margin: 8px 8px 0;
  font-size: 12px;
  color: var(--app-text-muted);
  line-height: 1.5;
}

.save-btn {
  margin-top: 12px;
}

.logout-btn {
  margin-top: 12px;
}

.about {
  padding: 8px 4px 16px;
  text-align: center;
  font-size: 12px;
  color: var(--app-text-muted);
  line-height: 1.8;
}

.about p {
  margin: 0;
}

.dialog-panel {
  padding: 20px 16px calc(16px + env(safe-area-inset-bottom));
}

.dialog-panel h3 {
  margin: 0 0 14px;
  font-size: 17px;
  text-align: center;
}

.dialog-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}
</style>

<template>
  <div class="login-page">
    <div class="card">
      <h1>健行无忧</h1>
      <h2>登录</h2>
      <input v-model="username" placeholder="用户名" />
      <input v-model="password" type="password" placeholder="密码" />
      <p v-if="error" class="error">{{ error }}</p>
      <button @click="handleLogin">登录</button>
      <p>还没有账号？<router-link to="/register">立即注册</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/index'

const router = useRouter()
const username = ref('')
const password = ref('')
const error = ref('')

async function handleLogin() {
  try {
    const res = await login(username.value, password.value)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userId', res.data.userId)
    router.push('/')
  } catch (e) {
    error.value = '登录失败，请检查用户名和密码'
  }
}
</script>

<style scoped>
.login-page { display: flex; justify-content: center; align-items: center; min-height: 100vh; background: #f5f7fa; }
.card { background: white; padding: 40px; border-radius: 16px; box-shadow: 0 4px 24px rgba(0,0,0,0.1); width: 360px; }
.card h1 { text-align: center; color: #2563eb; margin-bottom: 8px; }
.card h2 { text-align: center; margin-bottom: 24px; color: #555; }
.card input { width: 100%; padding: 12px 16px; margin-bottom: 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; }
.card button { width: 100%; padding: 12px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 16px; cursor: pointer; }
.card button:hover { background: #1d4ed8; }
.error { color: #dc2626; margin-bottom: 12px; text-align: center; }
</style>
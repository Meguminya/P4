
<template>
  <div class="register-page">
    <div class="card">
      <h1>健行无忧</h1>
      <h2>注册</h2>
      <input v-model="form.username" placeholder="用户名" />
      <input v-model="form.password" type="password" placeholder="密码（至少6位）" />
      <input v-model="form.confirmPassword" type="password" placeholder="确认密码" />
      <input v-model="form.email" placeholder="邮箱" />
      <p v-if="error" class="error">{{ error }}</p>
      <button @click="handleRegister">注册</button>
      <p>已有账号？<router-link to="/login">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/index'

const router = useRouter()
const form = reactive({ username: '', password: '', confirmPassword: '', email: '' })
const error = ref('')

async function handleRegister() {
  try {
    await register(form)
    router.push('/login')
  } catch (e) {
    error.value = '注册失败，请检查信息'
  }
}
</script>

<style scoped>
.register-page { display: flex; justify-content: center; align-items: center; min-height: 100vh; background: #f5f7fa; }
.card { background: white; padding: 40px; border-radius: 16px; box-shadow: 0 4px 24px rgba(0,0,0,0.1); width: 360px; }
.card h1 { text-align: center; color: #2563eb; margin-bottom: 8px; }
.card h2 { text-align: center; margin-bottom: 24px; color: #555; }
.card input { width: 100%; padding: 12px 16px; margin-bottom: 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; }
.card button { width: 100%; padding: 12px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 16px; cursor: pointer; }
.error { color: #dc2626; margin-bottom: 12px; text-align: center; }
</style>
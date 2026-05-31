<template>
  <div class="register-page">
    <aside class="brand-side">
      <div class="brand-content">
        <div class="brand-top">
          <h1 class="brand-title">健行无忧</h1>
          <p class="brand-subtitle">Kinetic Archive</p>
        </div>
        <div class="brand-middle">
          <h2 class="brand-slogan">开启您的<br/>健康公益之旅</h2>
          <p class="brand-desc">在 Kinetic Archive，每一份汗水都将转化为社会温暖。</p>
        </div>
      </div>
      <div class="brand-bg-deco"></div>
      <img class="brand-img" src="https://lh3.googleusercontent.com/aida-public/AB6AXuB0d5q4BlkAKGr11I3HntJWqIQtpYxDMgR8Nu6iiLgvZ_g47A1M2mAhIoY_oyRkX58zJ6E5HZ-WwsxUwiKEDjI7Ux4q42c0UDHVd1h71NRWp-L_tkrr__eSvp89l613gL8O1Plt9Z_TL4lvhDKq26ugk9LphXbmT7BGdqljxMqEGnWMvNbV3ogf86Z5MsFRywXurzIcbzCUaMQgR-cu4O4npLb4Iz9bwTee1Oz1dUONlcHo_clu3Uod2Q267mUMEOaaKqphxZeH1hr3" alt=""/>
    </aside>
    <main class="form-side">
      <div class="form-container">
        <div class="mobile-brand">
          <h1 class="mobile-title">健行无忧</h1>
          <p class="mobile-subtitle">Kinetic Archive</p>
        </div>
        <div class="form-header">
          <h2 class="form-heading">创建账号</h2>
          <p class="form-desc">加入我们，开启您的健康公益之旅</p>
        </div>
        <form @submit.prevent="handleRegister" class="register-form">
          <div class="input-group">
            <span class="input-icon material-symbols-outlined">person</span>
            <input v-model="form.username" class="form-input" placeholder="用户名" type="text" />
          </div>
          <div class="input-group">
            <span class="input-icon material-symbols-outlined">lock</span>
            <input v-model="form.password" class="form-input" placeholder="密码（至少6位）" type="password" />
          </div>
          <div class="input-group">
            <span class="input-icon material-symbols-outlined">lock</span>
            <input v-model="form.confirmPassword" class="form-input" placeholder="确认密码" type="password" />
          </div>
          <div class="input-group">
            <span class="input-icon material-symbols-outlined">email</span>
            <input v-model="form.email" class="form-input" placeholder="邮箱" type="email" />
          </div>
          <p v-if="error" class="form-error">{{ error }}</p>
          <button type="submit" class="submit-btn">
            <span>注册新账号</span>
            <span class="material-symbols-outlined">person_add</span>
          </button>
        </form>
        <p class="login-link">已有账号？<router-link to="/login">立即登录</router-link></p>
      </div>
    </main>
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
.register-page { display: flex; min-height: 100vh; }
.brand-side {
  display: none; width: 40%; background: linear-gradient(135deg, var(--color-sidebar) 0%, var(--color-accent) 100%);
  padding: 64px; flex-direction: column; justify-content: space-between; position: relative; overflow: hidden;
}
@media (min-width: 1024px) { .brand-side { display: flex; } }
.brand-content { position: relative; z-index: 10; }
.brand-title { font-size: 36px; font-weight: 900; color: var(--color-surface); letter-spacing: -0.02em; margin-bottom: 4px; }
.brand-subtitle { color: var(--color-sidebar-text); font-size: 20px; text-transform: uppercase; letter-spacing: 0.1em; opacity: 0.8; }
.brand-slogan { font-size: 60px; font-weight: 800; color: var(--color-surface); line-height: 1.1; margin-bottom: 32px; }
.brand-desc { color: rgba(255,255,255,0.7); font-size: 18px; max-width: 420px; line-height: 1.6; }
.brand-bg-deco {
  position: absolute; bottom: -80px; right: -80px; width: 384px; height: 384px;
  background: var(--color-success); border-radius: 50%; mix-blend-mode: screen; opacity: 0.2; filter: blur(48px);
}
.brand-img {
  position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover;
  mix-blend-mode: overlay; opacity: 0.3; filter: grayscale(100%);
}
.form-side {
  flex: 1; display: flex; align-items: center; justify-content: center; padding: 32px;
  background: var(--color-bg);
}
.form-container { width: 100%; max-width: 460px; }
.mobile-brand { text-align: center; margin-bottom: 48px; }
@media (min-width: 1024px) { .mobile-brand { display: none; } }
.mobile-title { font-size: 28px; font-weight: 900; background: var(--gradient-primary); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; letter-spacing: -0.02em; }
.mobile-subtitle { font-size: 12px; color: var(--color-ink-secondary); text-transform: uppercase; letter-spacing: 0.05em; }
.form-header { margin-bottom: 40px; text-align: center; }
@media (min-width: 1024px) { .form-header { text-align: left; } }
.form-heading { font-size: 32px; font-weight: 700; color: var(--color-ink); margin-bottom: 8px; }
.form-desc { color: var(--color-ink-secondary); font-size: 16px; }
.register-form { display: flex; flex-direction: column; gap: 16px; }
.input-group {
  display: flex; align-items: center; gap: 12px; padding: 14px 16px; background: var(--color-surface-hover);
  border-radius: var(--radius-md); transition: all var(--transition-fast);
}
.input-group:focus-within { background: var(--color-surface); box-shadow: 0 0 0 2px var(--color-primary); }
.input-icon { color: var(--color-ink-muted); font-size: 24px; }
.form-input {
  flex: 1; border: none; background: transparent; font-family: var(--font-family);
  font-size: 15px; color: var(--color-ink); outline: none;
}
.form-input::placeholder { color: var(--color-ink-muted); }
.form-error { color: var(--color-error); font-size: 14px; text-align: center; }
.submit-btn {
  width: 100%; padding: 16px; margin-top: 4px; background: var(--gradient-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-sm); font-family: var(--font-family);
  font-size: var(--font-size-lg); font-weight: var(--font-weight-bold);
  display: flex; align-items: center; justify-content: center; gap: 8px;
  cursor: pointer; transition: all var(--transition-fast); box-shadow: var(--shadow-md);
}
.submit-btn:hover { opacity: 0.85; transform: scale(1.01); }
.submit-btn:active { transform: scale(0.95); }
.submit-btn:disabled { opacity: 0.5; cursor: not-allowed; transform: none; }
.login-link { text-align: center; margin-top: 32px; color: var(--color-ink-secondary); font-size: 14px; }
.login-link a { color: var(--color-accent); font-weight: 700; text-decoration: none; }
.login-link a:hover { text-decoration: underline; }
</style>

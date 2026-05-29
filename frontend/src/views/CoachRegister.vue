<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="sidebar-brand">
        <div class="brand-icon">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">directions_run</span>
        </div>
        <div>
          <h1 class="sidebar-title">健行无忧</h1>
          <p class="sidebar-sub">Kinetic Archive</p>
        </div>
      </div>
      <nav class="sidebar-nav">
        <a class="nav-item" href="#" @click.prevent="$router.push('/')">
          <span class="material-symbols-outlined">explore</span>
          <span>任务广场</span>
        </a>
        <a class="nav-item active" href="#">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">fitness_center</span>
          <span>申请成为教练</span>
        </a>
      </nav>
      <div class="sidebar-footer">
        <a class="nav-item logout" href="#" @click.prevent="handleLogout">
          <span class="material-symbols-outlined">logout</span>
          <span>退出登录</span>
        </a>
      </div>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <h2 class="topbar-title">申请成为教练</h2>
      </header>
      <main class="content">
        <div class="form-card">
          <div class="form-card-header">
            <span class="form-icon material-symbols-outlined">fitness_center</span>
            <div>
              <h3>专业教练认证</h3>
              <p>填写信息后提交，审核通过后即可接取任务</p>
            </div>
          </div>
          <form @submit.prevent="handleApply" class="apply-form">
            <div class="form-group">
              <label>个人简介</label>
              <textarea v-model="form.bio" class="form-textarea" placeholder="请介绍您的教学经验、专长领域等（如：5年篮球教学经验）" rows="4"></textarea>
            </div>
            <div class="form-group">
              <label>擅长运动</label>
              <select v-model="form.expertise" class="form-select">
                <option value="">请选择</option>
                <option value="BASKETBALL">篮球</option>
                <option value="YOGA">瑜伽</option>
                <option value="RUNNING">跑步</option>
                <option value="TAIJI">太极</option>
              </select>
            </div>
            <div class="form-group">
              <label>证书信息（选填）</label>
              <input v-model="form.certificate" class="form-input" placeholder="如：中国田径协会认证教练" />
            </div>
            <p v-if="message" class="form-message" :class="messageType">{{ message }}</p>
            <button type="submit" class="submit-btn" :disabled="submitting">
              <span class="material-symbols-outlined">verified</span>
              {{ submitting ? '提交中...' : '提交申请' }}
            </button>
          </form>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { applyCoach } from '../api/index'

const router = useRouter()
const form = reactive({ bio: '', expertise: '', certificate: '' })
const message = ref('')
const messageType = ref('')
const submitting = ref(false)

async function handleApply() {
  if (!form.bio || !form.expertise) {
    message.value = '请填写完整信息'
    messageType.value = 'error'
    return
  }
  submitting.value = true
  try {
    await applyCoach(form)
    message.value = '申请已提交，等待审核'
    messageType.value = 'success'
    setTimeout(() => router.push('/'), 1500)
  } catch (e) {
    message.value = '提交失败，请重试'
    messageType.value = 'error'
  } finally {
    submitting.value = false
  }
}

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  router.push('/login')
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 260px; background: #f2f4f6; display: flex; flex-direction: column;
  padding: 32px 16px; position: fixed; top: 0; left: 0; height: 100vh; z-index: 50;
}
.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 0 8px; margin-bottom: 40px; }
.brand-icon { width: 44px; height: 44px; background: #0052cb; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; }
.sidebar-title { font-size: 22px; font-weight: 900; color: #0052cb; letter-spacing: -0.02em; line-height: 1; }
.sidebar-sub { font-size: 10px; color: #727787; text-transform: uppercase; letter-spacing: 0.1em; }
.sidebar-nav { flex: 1; display: flex; flex-direction: column; gap: 4px; }
.nav-item { display: flex; align-items: center; gap: 12px; padding: 14px 16px; border-radius: 12px; color: #424655; text-decoration: none; font-size: 14px; transition: all 0.15s; cursor: pointer; }
.nav-item:hover { background: #e6e8ea; color: #191c1e; }
.nav-item.active { background: #0052cb; color: #fff; font-weight: 700; box-shadow: 0 4px 12px rgba(0,82,203,0.2); }
.nav-item.logout { margin-top: 8px; color: #ba1a1a; }
.nav-item.logout:hover { background: rgba(186,26,26,0.08); }
.main-area { margin-left: 260px; flex: 1; display: flex; flex-direction: column; min-height: 100vh; }
.topbar { display: flex; justify-content: space-between; align-items: center; padding: 20px 40px; background: rgba(247,249,251,0.9); backdrop-filter: blur(12px); position: sticky; top: 0; z-index: 40; }
.topbar-title { font-size: 22px; font-weight: 700; }
.content { flex: 1; padding: 40px; max-width: 700px; }
.form-card { background: #fff; border-radius: 16px; padding: 40px; }
.form-card-header { display: flex; align-items: center; gap: 16px; margin-bottom: 32px; }
.form-icon { font-size: 48px; color: #0052cb; background: #dae2ff; padding: 12px; border-radius: 16px; }
.form-card-header h3 { font-size: 20px; font-weight: 800; margin-bottom: 4px; }
.form-card-header p { font-size: 14px; color: #727787; }
.apply-form { display: flex; flex-direction: column; gap: 20px; }
.form-group { display: flex; flex-direction: column; gap: 8px; }
.form-group label { font-size: 14px; font-weight: 600; color: #191c1e; }
.form-textarea, .form-select, .form-input {
  padding: 14px 16px; border: 2px solid #eceef0; border-radius: 12px; font-family: 'Lexend', sans-serif;
  font-size: 14px; color: #191c1e; background: #fff; outline: none; transition: border-color 0.2s;
}
.form-textarea:focus, .form-select:focus, .form-input:focus { border-color: #0052cb; }
.form-textarea { resize: vertical; min-height: 120px; }
.form-select { appearance: none; cursor: pointer; }
.form-message { padding: 12px; border-radius: 10px; font-size: 14px; text-align: center; }
.form-message.error { background: #fee2e2; color: #ba1a1a; }
.form-message.success { background: #d1fae5; color: #059669; }
.submit-btn {
  width: 100%; padding: 16px; margin-top: 8px; background: #0052cb; color: #fff; border: none; border-radius: 12px;
  font-family: 'Plus Jakarta Sans', sans-serif; font-size: 16px; font-weight: 700;
  display: flex; align-items: center; justify-content: center; gap: 8px; cursor: pointer; transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(0,82,203,0.2);
}
.submit-btn:hover { background: #0069fe; transform: scale(1.01); }
.submit-btn:active { transform: scale(0.95); }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }
</style>

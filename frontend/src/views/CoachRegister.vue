<template>
  <AppLayout title="申请成为教练" contentClass="coach-register-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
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
  </AppLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { applyCoach } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '用户')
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
</script>

<style scoped>
.coach-register-content { max-width: 700px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary);
  color: var(--color-surface); display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; cursor: pointer;
}
.form-card { background: var(--color-surface); border-radius: var(--radius-md); padding: 40px; box-shadow: var(--shadow-sm); }
.form-card-header { display: flex; align-items: center; gap: 16px; margin-bottom: 32px; }
.form-icon { font-size: 48px; color: var(--color-primary); background: var(--color-primary-light); padding: 12px; border-radius: var(--radius-lg); }
.form-card-header h3 { font-size: 20px; font-weight: 800; margin-bottom: 4px; color: var(--color-ink); }
.form-card-header p { font-size: 14px; color: var(--color-ink-muted); }
.apply-form { display: flex; flex-direction: column; gap: 20px; }
.form-group { display: flex; flex-direction: column; gap: 8px; }
.form-group label { font-size: 14px; font-weight: 600; color: var(--color-ink); }
.form-textarea, .form-select, .form-input {
  padding: 14px 16px; border: 2px solid var(--color-border); border-radius: var(--radius-md); font-family: var(--font-family);
  font-size: 14px; color: var(--color-ink); background: var(--color-surface); outline: none;
  transition: border-color var(--transition-fast);
}
.form-textarea:focus, .form-select:focus, .form-input:focus { border-color: var(--color-primary); }
.form-textarea { resize: vertical; min-height: 120px; }
.form-select { appearance: none; cursor: pointer; }
.form-message { padding: 12px; border-radius: var(--radius-sm); font-size: 14px; text-align: center; }
.form-message.error { background: var(--color-error-bg); color: var(--color-error); }
.form-message.success { background: var(--color-success-bg); color: var(--color-success); }
.submit-btn {
  width: 100%; padding: 16px; margin-top: 8px; background: var(--gradient-primary); color: var(--color-surface); border: none; border-radius: var(--radius-sm);
  font-family: var(--font-family); font-size: var(--font-size-md); font-weight: var(--font-weight-bold);
  display: flex; align-items: center; justify-content: center; gap: 8px; cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-md);
}
.submit-btn:hover { opacity: 0.85; transform: translateY(-1px); }
.submit-btn:active { transform: scale(0.98); }
.submit-btn:disabled { opacity: 0.5; cursor: not-allowed; transform: none; }
</style>
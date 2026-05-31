
<template>
  <div class="create-page">
    <div class="card">
      <h1>发布任务</h1>
      <input v-model="form.title" placeholder="任务标题" />
      <textarea v-model="form.description" placeholder="任务描述"></textarea>
      <select v-model="form.category">
        <option value="">选择运动分类</option>
        <option value="BASKETBALL">篮球</option>
        <option value="YOGA">瑜伽</option>
        <option value="RUNNING">跑步</option>
        <option value="TAIJI">太极</option>
      </select>
      <select v-model="form.type">
        <option value="FITNESS_GUIDE">付费指导</option>
        <option value="CHARITY_WORK">公益服务</option>
      </select>
      <input v-model="form.budget" type="number" placeholder="预算金额（元）" />
      <input v-model="form.location" placeholder="地点" />
      <p v-if="error" class="error">{{ error }}</p>
      <button @click="handleCreate" :disabled="submitting">
        {{ submitting ? '提交中...' : '发布任务' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createTask } from '../api/index'

const router = useRouter()
const form = reactive({
  title: '', description: '', category: '', type: 'FITNESS_GUIDE',
  budget: null, location: '',
})
const error = ref('')
const submitting = ref(false)

async function handleCreate() {
  if (!form.title) {
    error.value = '请输入任务标题'
    return
  }
  submitting.value = true
  error.value = ''
  try {
    const res = await createTask(form)
    if (res.success) {
      router.push('/')
    } else {
      error.value = res.message || '发布失败，请重试'
    }
  } catch (e) {
    const msg = e.response?.data?.message || e.message || '网络错误，请稍后重试'
    error.value = msg
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.create-page { max-width: 600px; margin: 40px auto; padding: 0 20px; }
.card {
  background: var(--color-surface); padding: 40px; border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
}
.card h1 { margin-bottom: 24px; color: var(--color-ink); }
.card input, .card textarea, .card select {
  width: 100%; padding: 12px 16px; margin-bottom: 12px;
  border: 1px solid var(--color-border); border-radius: var(--radius-sm);
  font-size: 14px; font-family: var(--font-family); box-sizing: border-box;
  color: var(--color-ink); background: var(--color-surface);
  transition: border-color var(--transition-fast);
}
.card input:focus, .card textarea:focus, .card select:focus {
  border-color: var(--color-primary); outline: none;
}
.card textarea { min-height: 100px; resize: vertical; }
.card button {
  width: 100%; padding: 12px; background: var(--gradient-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-sm); font-size: 16px; cursor: pointer;
  font-family: var(--font-family); font-weight: var(--font-weight-semibold);
  transition: opacity var(--transition-fast);
}
.card button:hover { opacity: 0.85; }
.card button:disabled { opacity: 0.5; cursor: not-allowed; }
.error { color: var(--color-error); margin-bottom: 12px; }
</style>
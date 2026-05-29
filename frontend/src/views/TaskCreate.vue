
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
.card { background: white; padding: 40px; border-radius: 16px; box-shadow: 0 4px 24px rgba(0,0,0,0.1); }
.card h1 { margin-bottom: 24px; }
.card input, .card textarea, .card select { width: 100%; padding: 12px 16px; margin-bottom: 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; }
.card textarea { min-height: 100px; resize: vertical; }
.card button { width: 100%; padding: 12px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 16px; cursor: pointer; }
.card button:hover { background: #1d4ed8; }
.error { color: #dc2626; margin-bottom: 12px; }
</style>
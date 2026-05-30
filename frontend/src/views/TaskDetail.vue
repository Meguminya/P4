<template>
  <div class="detail-page">
    <div class="card" v-if="task">
      <div class="header">
        <button class="back-btn" @click="goBack">← 返回</button>
        <span class="status" :class="task.status">{{ statusText }}</span>
      </div>
      <h1>{{ task.title }}</h1>
      <div class="meta">
        <p><strong>发布者：</strong>{{ task.publisherName }}</p>
        <p><strong>分类：</strong>{{ task.category || '未指定' }}</p>
        <p><strong>类型：</strong>{{ task.type === 'FITNESS_GUIDE' ? '付费指导' : '公益服务' }}</p>
        <p v-if="task.budget"><strong>预算：</strong>{{ task.budget }} 元</p>
        <p v-if="task.location"><strong>地点：</strong>{{ task.location }}</p>
        <p v-if="task.scheduledDate"><strong>预定日期：</strong>{{ task.scheduledDate }}</p>
        <p><strong>发布时间：</strong>{{ task.createdAt }}</p>
      </div>
      <div class="description" v-if="task.description">
        <h3>任务描述</h3>
        <p>{{ task.description }}</p>
      </div>
      <div class="card-actions" v-if="task.status === 'OPEN'">
        <button class="accept-btn" @click="handleAccept" :disabled="accepting">
          {{ accepting ? '接单中...' : '接取任务' }}
        </button>
      </div>
      <p v-if="message" class="action-message" :class="{ success: msgType === 'success', error: msgType === 'error' }">{{ message }}</p>
    </div>
    <div class="loading" v-else-if="loading">加载中...</div>
    <div class="error-msg" v-else>{{ error }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskById, createOrder } from '../api/index'

const route = useRoute()
const router = useRouter()
const task = ref(null)
const loading = ref(true)
const error = ref('')
const message = ref('')
const msgType = ref('')
const accepting = ref(false)

const statusMap = {
  PENDING: '待审核', OPEN: '已开放', IN_PROGRESS: '进行中',
  COMPLETED: '已完成', CANCELLED: '已取消'
}
const statusText = ref('')

onMounted(async () => {
  try {
    const res = await getTaskById(route.params.id)
    if (res.success) {
      task.value = res.data
      statusText.value = statusMap[res.data.status] || res.data.status
    } else {
      error.value = res.message || '获取任务失败'
    }
  } catch (e) {
    error.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
})

async function handleAccept() {
  accepting.value = true
  message.value = ''
  msgType.value = ''
  try {
    const res = await createOrder(task.value.id)
    if (res.success) {
      message.value = '接单成功！任务已进入进行中状态'
      msgType.value = 'success'
      task.value.status = 'IN_PROGRESS'
      statusText.value = '进行中'
      setTimeout(() => {
        router.push('/coach/orders')
      }, 1500)
    } else {
      message.value = '接单失败：' + (res.message || '请重试')
      msgType.value = 'error'
    }
  } catch (e) {
    const errorMsg = e.response?.data?.message || e.response?.data?.msg || '网络异常，请重试'
    message.value = '接单失败：' + errorMsg
    msgType.value = 'error'
  } finally {
    accepting.value = false
  }
}

function goBack() {
  router.push('/')
}
</script>

<style scoped>
.detail-page { max-width: 700px; margin: 40px auto; padding: 0 20px; }
.card { background: white; padding: 40px; border-radius: 16px; box-shadow: 0 4px 24px rgba(0,0,0,0.1); }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-btn { background: none; border: 1px solid #ddd; padding: 8px 16px; border-radius: 8px; cursor: pointer; font-size: 14px; }
.back-btn:hover { background: #f5f5f5; }
.status { padding: 4px 12px; border-radius: 12px; font-size: 13px; font-weight: 500; }
.status.OPEN { background: #dbeafe; color: #2563eb; }
.status.IN_PROGRESS { background: #fef3c7; color: #d97706; }
.status.COMPLETED { background: #d1fae5; color: #059669; }
.status.PENDING { background: #f3f4f6; color: #6b7280; }
.status.CANCELLED { background: #fee2e2; color: #dc2626; }
.card h1 { font-size: 24px; margin-bottom: 20px; }
.meta p { margin-bottom: 8px; color: #555; font-size: 14px; }
.description { margin-top: 24px; padding-top: 24px; border-top: 1px solid #eee; }
.description h3 { margin-bottom: 12px; font-size: 16px; }
.description p { line-height: 1.8; color: #555; }
.card-actions { margin-top: 24px; padding-top: 24px; border-top: 1px solid #eee; }
.accept-btn {
  width: 100%; padding: 14px; background: #059669; color: #fff; border: none; border-radius: 12px;
  font-family: 'Plus Jakarta Sans', sans-serif; font-size: 16px; font-weight: 700; cursor: pointer;
  transition: all 0.2s;
}
.accept-btn:hover { background: #047857; }
.accept-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.action-message { margin-top: 12px; padding: 10px; border-radius: 8px; text-align: center; font-size: 14px; }
.action-message.success { background: #d1fae5; color: #059669; }
.action-message.error { background: #fee2e2; color: #dc2626; }
.loading, .error-msg { text-align: center; padding: 60px; color: #999; }
.error-msg { color: #dc2626; }
</style>

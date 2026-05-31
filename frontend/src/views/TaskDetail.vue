<template>
  <AppLayout title="任务详情" contentClass="detail-content">
    <div class="card" v-if="task">
      <div class="header">
        <button class="back-btn" @click="goBack" aria-label="返回任务列表">
          <span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>
          返回
        </button>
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
    <div class="error-state" v-else>
      <span class="material-symbols-outlined empty-icon" aria-hidden="true">error</span>
      <p>{{ error }}</p>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskById, createOrder } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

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
.detail-content { max-width: 700px; }

.card {
  background: var(--color-surface); padding: 40px; border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-btn {
  display: flex; align-items: center; gap: 4px; background: none;
  border: 1px solid var(--color-border); padding: 8px 16px; border-radius: var(--radius-sm);
  cursor: pointer; font-size: 14px; font-family: var(--font-family); color: var(--color-ink-secondary);
}
.back-btn:hover { background: var(--color-surface-hover); }
.back-btn .material-symbols-outlined { font-size: 18px; }
.status { padding: 4px 12px; border-radius: 12px; font-size: var(--font-size-sm); font-weight: var(--font-weight-medium); }
.status.OPEN { background: var(--color-info-bg); color: var(--color-info); }
.status.IN_PROGRESS { background: var(--color-warning-bg); color: var(--color-warning); }
.status.COMPLETED { background: var(--color-success-bg); color: var(--color-success); }
.status.PENDING { background: var(--color-surface-hover); color: var(--color-ink-muted); }
.status.CANCELLED { background: var(--color-error-bg); color: var(--color-error); }
.card h1 { font-size: var(--font-size-2xl); margin-bottom: 20px; }
.meta p { margin-bottom: 8px; color: var(--color-ink-secondary); font-size: var(--font-size-base); }
.description { margin-top: 24px; padding-top: 24px; border-top: 1px solid var(--color-border-light); }
.description h3 { margin-bottom: 12px; font-size: var(--font-size-md); }
.description p { line-height: 1.8; color: var(--color-ink-secondary); }
.card-actions { margin-top: 24px; padding-top: 24px; border-top: 1px solid var(--color-border-light); }
.accept-btn {
  width: 100%; padding: 14px; background: var(--color-success); color: var(--color-surface);
  border: none; border-radius: var(--radius-lg); font-family: var(--font-family);
  font-size: var(--font-size-md); font-weight: var(--font-weight-bold); cursor: pointer;
  transition: background var(--transition-fast);
}
.accept-btn:hover { background: #047857; }
.accept-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.action-message { margin-top: 12px; padding: 10px; border-radius: var(--radius-sm); text-align: center; font-size: var(--font-size-base); }
.action-message.success { background: var(--color-success-bg); color: var(--color-success); }
.action-message.error { background: var(--color-error-bg); color: var(--color-error); }
.loading { text-align: center; padding: 60px; color: var(--color-ink-muted); }
.error-state { text-align: center; padding: 80px 20px; color: var(--color-error); }
.error-state .empty-icon { font-size: 48px; display: block; margin-bottom: 12px; }
.error-state p { font-size: var(--font-size-md); }
</style>

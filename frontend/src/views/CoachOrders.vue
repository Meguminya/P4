<template>
  <AppLayout title="我的接单" contentClass="coach-orders-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div v-if="loading" class="empty-state">
      <span class="material-symbols-outlined empty-icon">hourglass_top</span>
      <p>加载中...</p>
    </div>
    <div v-else-if="orders.length === 0" class="empty-state">
      <span class="material-symbols-outlined empty-icon">receipt_long</span>
      <p>暂无接单记录</p>
      <button class="create-btn" @click="$router.push('/')">去任务广场看看</button>
    </div>
    <div v-else class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-status" :class="order.status">{{ statusMap[order.status] || order.status }}</span>
          <span class="order-date">{{ order.createdAt ? order.createdAt.substring(0, 10) : '' }}</span>
        </div>
        <h3 class="order-title">{{ order.taskTitle }}</h3>
        <div class="order-meta">
          <div class="order-amount" v-if="order.amount">
            <span class="meta-label">报酬</span>
            <span class="meta-value">¥{{ order.amount }}</span>
          </div>
        </div>
        <div class="order-actions" v-if="order.status === 'UNPAID'">
          <button class="action-btn" @click="handleComplete(order.id)">完成任务</button>
        </div>
        <div v-if="order.status === 'COMPLETED' && orderReviews[order.id]" class="review-display">
          <div class="review-stars">{{ '★'.repeat(orderReviews[order.id].rating) }}{{ '☆'.repeat(5 - orderReviews[order.id].rating) }}</div>
          <p class="review-comment" v-if="orderReviews[order.id].comment">{{ orderReviews[order.id].comment }}</p>
        </div>
        <div v-else-if="order.status === 'COMPLETED' && !orderReviews[order.id]" class="no-review-hint">
          <span>暂无评价</span>
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyOrders, completeOrder, getOrderReviews } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const orders = ref([])
const loading = ref(true)
const orderReviews = ref({})
const username = ref(localStorage.getItem('username') || '用户')

const statusMap = {
  UNPAID: '待支付', PAID: '已支付', COMPLETED: '已完成',
  CANCELLED: '已取消', REFUNDED: '已退款'
}

onMounted(async () => {
  try {
    const res = await getMyOrders()
    if (res.success) {
      orders.value = res.data || []
      for (const order of orders.value) {
        if (order.status === 'COMPLETED') {
          const reviewRes = await getOrderReviews(order.id)
          if (reviewRes.success && reviewRes.data.length > 0) {
            orderReviews.value[order.id] = reviewRes.data[0]
          }
        }
      }
    } else {
      console.error('获取订单列表失败:', res.message)
    }
  } catch (e) {
    console.error('获取订单列表失败', e)
  } finally {
    loading.value = false
  }
})

async function handleComplete(id) {
  try {
    const res = await completeOrder(id)
    if (res.success) {
      const order = orders.value.find(o => o.id === id)
      if (order) {
        order.status = 'COMPLETED'
      }
    } else {
      alert('完成订单失败：' + (res.message || '请重试'))
    }
  } catch (e) {
    const errorMsg = e.response?.data?.message || e.response?.data?.msg || '网络异常'
    alert('完成订单失败：' + errorMsg)
  }
}
</script>

<style scoped>
.coach-orders-content { max-width: 800px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary);
  color: var(--color-surface); display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; cursor: pointer;
}
.order-list { display: flex; flex-direction: column; gap: 16px; }
.order-card { background: var(--color-surface); border-radius: var(--radius-md); padding: 24px; box-shadow: var(--shadow-sm); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.order-status { padding: 4px 12px; border-radius: var(--radius-pill); font-size: 12px; font-weight: 600; }
.order-status.UNPAID { background: var(--color-warning-bg); color: var(--color-warning); }
.order-status.PAID { background: var(--color-info-bg); color: var(--color-info); }
.order-status.COMPLETED { background: var(--color-success-bg); color: var(--color-success); }
.order-status.CANCELLED { background: var(--color-error-bg); color: var(--color-error); }
.order-date { font-size: 13px; color: var(--color-ink-muted); }
.order-title { font-size: 18px; font-weight: 700; margin-bottom: 12px; color: var(--color-ink); }
.order-meta { display: flex; gap: 24px; margin-bottom: 12px; }
.meta-label { font-size: 11px; color: var(--color-ink-muted); text-transform: uppercase; font-weight: 700; display: block; }
.meta-value { font-size: 20px; font-weight: 900; color: var(--color-primary); }
.action-btn {
  padding: 10px 24px; background: var(--color-success); color: var(--color-surface); border: none; border-radius: var(--radius-sm);
  font-family: var(--font-family); font-size: var(--font-size-base); font-weight: var(--font-weight-bold); cursor: pointer;
  transition: background var(--transition-fast);
}
.action-btn:hover { background: #047857; }
.empty-state { text-align: center; padding: 80px 20px; color: var(--color-ink-muted); }
.empty-icon { font-size: 64px; margin-bottom: 16px; }
.empty-state p { font-size: 16px; margin-bottom: 16px; }
.create-btn {
  padding: 12px 32px; background: var(--gradient-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-sm); font-family: var(--font-family);
  font-size: 15px; font-weight: var(--font-weight-bold); cursor: pointer;
  transition: opacity var(--transition-fast);
}
.create-btn:hover { opacity: 0.85; }
.review-display { margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--color-border-light); }
.review-stars { color: var(--color-star); font-size: 18px; letter-spacing: 2px; }
.review-comment { color: var(--color-ink-secondary); font-size: 14px; margin-top: 6px; line-height: 1.6; }
.no-review-hint { margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--color-border-light); color: var(--color-ink-muted); font-size: 13px; }
</style>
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
        <a class="nav-item" href="#" @click.prevent="$router.push('/coach/apply')">
          <span class="material-symbols-outlined">fitness_center</span>
          <span>申请教练</span>
        </a>
        <a class="nav-item active" href="#">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">assignment</span>
          <span>我的接单</span>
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
        <h2 class="topbar-title">我的接单</h2>
      </header>
      <main class="content">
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
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyOrders, completeOrder, getOrderReviews } from '../api/index'

const router = useRouter()
const orders = ref([])
const loading = ref(true)
const orderReviews = ref({})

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
.content { flex: 1; padding: 40px; max-width: 800px; }
.order-list { display: flex; flex-direction: column; gap: 16px; }
.order-card { background: #fff; border-radius: 16px; padding: 24px; transition: all 0.2s; }
.order-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.04); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.order-status { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
.order-status.UNPAID { background: #fef3c7; color: #d97706; }
.order-status.PAID { background: #dbeafe; color: #2563eb; }
.order-status.COMPLETED { background: #d1fae5; color: #059669; }
.order-status.CANCELLED { background: #fee2e2; color: #dc2626; }
.order-date { font-size: 13px; color: #727787; }
.order-title { font-size: 18px; font-weight: 700; margin-bottom: 12px; }
.order-meta { display: flex; gap: 24px; margin-bottom: 12px; }
.meta-label { font-size: 11px; color: #727787; text-transform: uppercase; font-weight: 700; display: block; }
.meta-value { font-size: 20px; font-weight: 900; color: #0052cb; }
.action-btn {
  padding: 10px 24px; background: #059669; color: #fff; border: none; border-radius: 10px;
  font-family: 'Plus Jakarta Sans', sans-serif; font-size: 14px; font-weight: 700; cursor: pointer;
  transition: all 0.2s;
}
.action-btn:hover { background: #047857; }
.empty-state { text-align: center; padding: 80px 20px; color: #727787; }
.empty-icon { font-size: 64px; margin-bottom: 16px; }
.empty-state p { font-size: 16px; margin-bottom: 16px; }
.create-btn { padding: 12px 32px; background: #0052cb; color: #fff; border: none; border-radius: 12px; font-family: 'Plus Jakarta Sans', sans-serif; font-size: 15px; font-weight: 700; cursor: pointer; }
.review-display { margin-top: 12px; padding-top: 12px; border-top: 1px solid #eee; }
.review-stars { color: #f59e0b; font-size: 18px; letter-spacing: 2px; }
.review-comment { color: #555; font-size: 14px; margin-top: 6px; line-height: 1.6; }
.no-review-hint { margin-top: 12px; padding-top: 12px; border-top: 1px solid #eee; color: #999; font-size: 13px; }
</style>

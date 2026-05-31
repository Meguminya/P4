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
        <a class="nav-item" href="#" @click.prevent="$router.push('/tasks/new')">
          <span class="material-symbols-outlined">add_circle</span>
          <span>发布任务</span>
        </a>
        <a class="nav-item active" href="#">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">receipt_long</span>
          <span>我的订单</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/coach/orders')">
          <span class="material-symbols-outlined">assignment</span>
          <span>我的接单</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/reviews')">
          <span class="material-symbols-outlined">reviews</span>
          <span>评价中心</span>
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
        <h2 class="topbar-title">我的订单</h2>
      </header>
      <main class="content">
        <div v-if="loading" class="empty-state">
          <span class="material-symbols-outlined empty-icon">hourglass_top</span>
          <p>加载中...</p>
        </div>
        <div v-else-if="orders.length === 0" class="empty-state">
          <span class="material-symbols-outlined empty-icon">receipt_long</span>
          <p>暂无订单</p>
          <button class="create-btn" @click="$router.push('/')">去任务广场发布任务</button>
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
              <div class="order-coach" v-if="order.coachName">
                <span class="meta-label">教练</span>
                <span class="meta-value coach-name">{{ order.coachName }}</span>
              </div>
            </div>

            <div v-if="order.status === 'COMPLETED'" class="review-section">
              <div v-if="!order.reviewed" class="review-form">
                <div class="review-form-title">评价教练</div>
                <div class="stars">
                  <span v-for="n in 5" :key="n"
                    class="star" :class="{ active: n <= reviewForms[order.id].rating }"
                    @click="reviewForms[order.id].rating = n">★</span>
                </div>
                <textarea
                  v-model="reviewForms[order.id].comment"
                  placeholder="写下你的评价（选填）"
                  rows="3"
                  maxlength="500"
                  class="review-textarea"
                ></textarea>
                <button
                  class="review-submit-btn"
                  :disabled="reviewSubmitting[order.id]"
                  @click="submitReview(order.id)"
                >
                  {{ reviewSubmitting[order.id] ? '提交中...' : '提交评价' }}
                </button>
                <p v-if="reviewMessage[order.id]" class="review-msg" :class="{ ok: reviewMsgOk[order.id], err: !reviewMsgOk[order.id] }">
                  {{ reviewMessage[order.id] }}
                </p>
              </div>
              <div v-else class="reviewed-badge">
                <span class="reviewed-icon">✓</span>
                <span>已评价</span>
              </div>
            </div>

            <div v-if="order.status === 'COMPLETED'" class="order-action-row">
              <a class="view-reviews-link" href="#" @click.prevent="$router.push('/reviews')">查看我的评价</a>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPublishedOrders, createReview } from '../api/index'

const router = useRouter()
const orders = ref([])
const loading = ref(true)

const statusMap = {
  UNPAID: '待支付', PAID: '已支付', COMPLETED: '已完成',
  CANCELLED: '已取消', REFUNDED: '已退款'
}

const reviewForms = reactive({})
const reviewSubmitting = reactive({})
const reviewMessage = reactive({})
const reviewMsgOk = reactive({})

onMounted(async () => {
  try {
    const res = await getPublishedOrders()
    if (res.success) {
      orders.value = res.data || []
      for (const order of orders.value) {
        if (order.status === 'COMPLETED' && !order.reviewed) {
          reviewForms[order.id] = { rating: 0, comment: '' }
        }
      }
    }
  } catch (e) {
    console.error('获取订单失败', e)
  } finally {
    loading.value = false
  }
})

async function submitReview(orderId) {
  const form = reviewForms[orderId]
  if (!form || form.rating < 1 || form.rating > 5) {
    reviewMessage[orderId] = '请选择评分'
    reviewMsgOk[orderId] = false
    return
  }
  reviewSubmitting[orderId] = true
  reviewMessage[orderId] = ''
  try {
    const res = await createReview({
      orderId: orderId,
      rating: form.rating,
      comment: form.comment || null
    })
    if (res.success) {
      reviewMessage[orderId] = '评价成功！'
      reviewMsgOk[orderId] = true
      const order = orders.value.find(o => o.id === orderId)
      if (order) order.reviewed = true
    } else {
      reviewMessage[orderId] = res.message || '评价失败'
      reviewMsgOk[orderId] = false
    }
  } catch (e) {
    reviewMessage[orderId] = e.response?.data?.message || '网络错误'
    reviewMsgOk[orderId] = false
  } finally {
    reviewSubmitting[orderId] = false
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
.empty-state { text-align: center; padding: 60px 20px; }
.empty-icon { font-size: 48px; color: #ccc; display: block; margin-bottom: 12px; }
.empty-state p { color: #727787; font-size: 16px; margin-bottom: 16px; }
.create-btn { padding: 10px 24px; background: #0052cb; color: #fff; border: none; border-radius: 10px; font-size: 14px; cursor: pointer; }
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
.meta-value { font-size: 18px; font-weight: 700; color: #0052cb; }
.coach-name { font-size: 16px; color: #333; }

.review-section { margin-top: 16px; padding-top: 16px; border-top: 1px solid #eee; }
.review-form-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 10px; }
.stars { display: flex; gap: 4px; margin-bottom: 10px; }
.star { font-size: 28px; cursor: pointer; color: #ddd; transition: color 0.15s; user-select: none; }
.star.active { color: #f59e0b; }
.star:hover { color: #f59e0b; }
.review-textarea { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; resize: vertical; box-sizing: border-box; font-family: inherit; }
.review-submit-btn { margin-top: 10px; padding: 8px 24px; background: #059669; color: #fff; border: none; border-radius: 8px; font-size: 14px; cursor: pointer; }
.review-submit-btn:hover { background: #047857; }
.review-submit-btn:disabled { background: #a7f3d0; cursor: not-allowed; }
.review-msg { margin-top: 8px; font-size: 13px; }
.review-msg.ok { color: #059669; }
.review-msg.err { color: #dc2626; }

.reviewed-badge { display: inline-flex; align-items: center; gap: 6px; padding: 6px 14px; background: #d1fae5; color: #059669; border-radius: 20px; font-size: 13px; font-weight: 600; }
.reviewed-icon { font-size: 16px; }

.order-action-row { margin-top: 12px; }
.view-reviews-link { font-size: 13px; color: #2563eb; text-decoration: none; }
.view-reviews-link:hover { text-decoration: underline; }
</style>
<template>
  <div class="layout">
    <AppSidebar />
    <div class="main-area">
      <header class="topbar">
        <h2 class="topbar-title">个人中心</h2>
      </header>
      <main class="content">
        <div class="profile-card">
          <div class="profile-avatar">{{ username.charAt(0).toUpperCase() }}</div>
          <div class="profile-info">
            <h3 class="profile-name">{{ username }}</h3>
            <span class="profile-role">{{ isCoach ? '教练' : '普通用户' }}</span>
          </div>
        </div>

        <div class="tab-bar">
          <button v-for="t in tabs" :key="t.key"
            class="tab-btn" :class="{ active: activeTab === t.key }"
            @click="activeTab = t.key">{{ t.label }}</button>
        </div>

        <div v-if="activeTab === 'info'" class="tab-content">
          <div class="info-grid">
            <div class="info-field">
              <label>用户名</label>
              <span>{{ username }}</span>
            </div>
            <div class="info-field">
              <label>角色</label>
              <span>{{ isCoach ? '教练' : '普通用户' }}</span>
            </div>
            <div class="info-field">
              <label>注册时间</label>
              <span>—</span>
            </div>
          </div>
        </div>

        <div v-if="activeTab === 'orders'" class="tab-content">
          <div v-if="orderLoading" class="loading-hint">加载中...</div>
          <div v-else-if="publishedOrders.length === 0" class="empty-hint">暂无订单，去<a href="#" @click.prevent="$router.push('/')">任务广场</a>发布任务吧</div>
          <div v-else class="order-list">
            <div v-for="order in publishedOrders" :key="order.id" class="order-card">
              <div class="order-header">
                <span class="order-status" :class="order.status">{{ statusMap[order.status] || order.status }}</span>
                <span class="order-date">{{ order.createdAt ? order.createdAt.substring(0, 10) : '' }}</span>
              </div>
              <h3 class="order-title">{{ order.taskTitle }}</h3>
              <div class="order-meta">
                <div v-if="order.amount"><span class="meta-label">报酬</span><span class="meta-value">¥{{ order.amount }}</span></div>
                <div v-if="order.coachName"><span class="meta-label">教练</span><span class="meta-value coach-name">{{ order.coachName }}</span></div>
              </div>
              <div v-if="order.status === 'COMPLETED' && !order.reviewed" class="review-inline">
                <div class="stars">
                  <span v-for="n in 5" :key="n"
                    class="star" :class="{ active: n <= (profileReviews[order.id] ? profileReviews[order.id].rating : 0) }"
                    @click="profileReviews[order.id] = { ...profileReviews[order.id], rating: n }">★</span>
                </div>
                <textarea v-model="profileReviews[order.id].comment"
                  placeholder="写下评价..." rows="2" maxlength="500" class="review-textarea"></textarea>
                <button class="review-btn" :disabled="reviewing"
                  @click="submitInlineReview(order.id)">{{ reviewing ? '提交中...' : '提交评价' }}</button>
                <p v-if="reviewMsg[order.id]" class="review-msg" :class="reviewMsgOk[order.id] ? 'ok' : 'err'">{{ reviewMsg[order.id] }}</p>
              </div>
              <div v-else-if="order.status === 'COMPLETED' && order.reviewed" class="reviewed-badge"><span class="reviewed-icon">✓</span> 已评价</div>
            </div>
          </div>
        </div>

        <div v-if="activeTab === 'reviews'" class="tab-content">
          <div v-if="reviewLoading" class="loading-hint">加载中...</div>
          <div v-else-if="myReviews.length === 0" class="empty-hint">暂无评价记录</div>
          <div v-else class="review-list">
            <div v-for="r in myReviews" :key="r.id" class="review-card">
              <div class="review-header">
                <span class="review-stars">{{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}</span>
                <span class="review-order">订单 #{{ r.orderId }}</span>
                <span class="review-time">{{ r.createdAt }}</span>
              </div>
              <p class="review-comment" v-if="r.comment">{{ r.comment }}</p>
            </div>
          </div>
        </div>

        <div v-if="activeTab === 'coach'" class="tab-content">
          <div v-if="coachLoading" class="loading-hint">加载中...</div>
          <div v-else-if="isCoach" class="coach-dashboard">
            <div class="coach-stats">
              <div class="stat-card">
                <span class="stat-value">—</span>
                <span class="stat-label">接单数</span>
              </div>
              <div class="stat-card">
                <span class="stat-value">—</span>
                <span class="stat-label">总收入</span>
              </div>
              <div class="stat-card">
                <span class="stat-value">—</span>
                <span class="stat-label">好评率</span>
              </div>
            </div>
            <div class="coach-links">
              <button class="link-btn" @click="$router.push('/coach/orders')">管理接单</button>
            </div>
          </div>
          <div v-else class="empty-hint">
            <p>你还不是教练</p>
            <button class="apply-btn" @click="$router.push('/coach/apply')">申请成为教练</button>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPublishedOrders, getMyReviews, getCoachProfile, createReview } from '../api/index'
import AppSidebar from '../components/AppSidebar.vue'

const username = ref(localStorage.getItem('token') ? '用户' : '')
const activeTab = ref('orders')
const isCoach = ref(false)
const coachLoading = ref(true)

const tabs = [
  { key: 'info', label: '个人信息' },
  { key: 'orders', label: '我的订单' },
  { key: 'reviews', label: '评价记录' },
  { key: 'coach', label: '教练中心' },
]

const statusMap = {
  UNPAID: '待支付', PAID: '已支付', COMPLETED: '已完成',
  CANCELLED: '已取消', REFUNDED: '已退款'
}

const publishedOrders = ref([])
const orderLoading = ref(true)
const myReviews = ref([])
const reviewLoading = ref(true)
const profileReviews = reactive({})
const reviewing = ref(false)
const reviewMsg = reactive({})
const reviewMsgOk = reactive({})

onMounted(async () => {
  try {
    const res = await getCoachProfile()
    isCoach.value = !!(res && res.success && res.data)
  } catch (e) {
    isCoach.value = false
  } finally {
    coachLoading.value = false
  }

  try {
    const res = await getPublishedOrders()
    if (res.success) {
      publishedOrders.value = res.data || []
      for (const order of publishedOrders.value) {
        if (order.status === 'COMPLETED' && !order.reviewed) {
          profileReviews[order.id] = { rating: 0, comment: '' }
        }
      }
    }
  } catch (e) {
    console.error('加载订单失败', e)
  } finally {
    orderLoading.value = false
  }

  try {
    const res = await getMyReviews()
    if (res.success) {
      myReviews.value = res.data || []
    }
  } catch (e) {
    console.error('加载评价失败', e)
  } finally {
    reviewLoading.value = false
  }
})

async function submitInlineReview(orderId) {
  const form = profileReviews[orderId]
  if (!form || form.rating < 1 || form.rating > 5) {
    reviewMsg[orderId] = '请选择评分'
    reviewMsgOk[orderId] = false
    return
  }
  reviewing.value = true
  try {
    const res = await createReview({ orderId, rating: form.rating, comment: form.comment || null })
    if (res.success) {
      reviewMsg[orderId] = '评价成功'
      reviewMsgOk[orderId] = true
    } else {
      reviewMsg[orderId] = res.message || '评价失败'
      reviewMsgOk[orderId] = false
    }
  } catch (e) {
    reviewMsg[orderId] = e.response?.data?.message || '网络错误'
    reviewMsgOk[orderId] = false
  } finally {
    reviewing.value = false
  }
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.main-area { margin-left: 260px; flex: 1; display: flex; flex-direction: column; min-height: 100vh; }
.topbar { display: flex; justify-content: space-between; align-items: center; padding: 20px 40px; background: rgba(247,249,251,0.9); backdrop-filter: blur(12px); position: sticky; top: 0; z-index: 40; }
.topbar-title { font-size: 22px; font-weight: 700; }
.content { flex: 1; padding: 32px 40px; max-width: 900px; }

.profile-card {
  display: flex; align-items: center; gap: 20px; padding: 28px 32px;
  background: #fff; border-radius: 16px; margin-bottom: 24px;
}
.profile-avatar {
  width: 64px; height: 64px; border-radius: 50%; background: #0052cb;
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 28px; font-weight: 800;
}
.profile-name { font-size: 22px; font-weight: 700; margin: 0 0 4px; }
.profile-role { font-size: 13px; color: #727787; padding: 2px 10px; background: #eef2ff; border-radius: 12px; }

.tab-bar { display: flex; gap: 4px; margin-bottom: 24px; background: #fff; border-radius: 12px; padding: 4px; }
.tab-btn {
  flex: 1; padding: 12px 0; border: none; background: transparent; border-radius: 10px;
  font-size: 14px; font-weight: 600; color: #727787; cursor: pointer; transition: all 0.15s;
}
.tab-btn.active { background: #0052cb; color: #fff; }
.tab-btn:hover:not(.active) { background: #f2f4f6; }

.tab-content { min-height: 300px; }

.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.info-field { background: #fff; padding: 20px 24px; border-radius: 14px; }
.info-field label { font-size: 11px; color: #727787; text-transform: uppercase; font-weight: 700; display: block; margin-bottom: 6px; }
.info-field span { font-size: 16px; font-weight: 600; }

.loading-hint { text-align: center; padding: 60px 20px; color: #727787; }
.empty-hint { text-align: center; padding: 60px 20px; color: #727787; font-size: 15px; }
.empty-hint a { color: #0052cb; }

.order-list { display: flex; flex-direction: column; gap: 12px; }
.order-card { background: #fff; border-radius: 14px; padding: 20px 24px; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.order-status { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
.order-status.UNPAID { background: #fef3c7; color: #d97706; }
.order-status.PAID { background: #dbeafe; color: #2563eb; }
.order-status.COMPLETED { background: #d1fae5; color: #059669; }
.order-status.CANCELLED { background: #fee2e2; color: #dc2626; }
.order-date { font-size: 13px; color: #727787; }
.order-title { font-size: 16px; font-weight: 700; margin-bottom: 10px; }
.order-meta { display: flex; gap: 24px; margin-bottom: 12px; }
.meta-label { font-size: 11px; color: #727787; text-transform: uppercase; font-weight: 700; display: block; }
.meta-value { font-size: 16px; font-weight: 700; color: #0052cb; }
.coach-name { font-size: 14px; color: #333; }

.review-inline { margin-top: 10px; padding-top: 12px; border-top: 1px solid #eee; }
.stars { display: flex; gap: 4px; margin-bottom: 8px; }
.star { font-size: 26px; cursor: pointer; color: #ddd; transition: color 0.2s; user-select: none; }
.star.active { color: #f59e0b; }
.review-textarea { width: 100%; padding: 8px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 13px; resize: vertical; box-sizing: border-box; margin-bottom: 8px; }
.review-btn { padding: 8px 20px; background: #059669; color: #fff; border: none; border-radius: 8px; font-size: 13px; font-weight: 600; cursor: pointer; }
.review-btn:disabled { background: #a7f3d0; cursor: not-allowed; }
.review-msg { font-size: 12px; margin-top: 4px; }
.review-msg.ok { color: #059669; }
.review-msg.err { color: #dc2626; }
.reviewed-badge { margin-top: 10px; padding-top: 12px; border-top: 1px solid #eee; color: #059669; font-size: 13px; font-weight: 600; }
.reviewed-icon { margin-right: 4px; }

.review-list { display: flex; flex-direction: column; gap: 10px; }
.review-card { background: #fff; padding: 16px 20px; border-radius: 14px; }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 6px; flex-wrap: wrap; }
.review-stars { color: #f59e0b; font-size: 16px; }
.review-order { font-weight: 600; color: #0052cb; font-size: 13px; }
.review-time { color: #999; font-size: 12px; margin-left: auto; }
.review-comment { color: #555; font-size: 14px; line-height: 1.6; }

.coach-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; margin-bottom: 24px; }
.stat-card { background: #fff; padding: 20px; border-radius: 14px; text-align: center; }
.stat-value { font-size: 28px; font-weight: 900; color: #0052cb; display: block; }
.stat-label { font-size: 12px; color: #727787; text-transform: uppercase; font-weight: 600; display: block; margin-top: 4px; }
.coach-links { display: flex; gap: 12px; }
.link-btn { padding: 10px 24px; background: #0052cb; color: #fff; border: none; border-radius: 10px; font-size: 14px; font-weight: 600; cursor: pointer; }
.apply-btn { margin-top: 12px; padding: 12px 32px; background: #0052cb; color: #fff; border: none; border-radius: 12px; font-size: 15px; font-weight: 700; cursor: pointer; }
</style>
<template>
  <AppLayout title="个人中心" contentClass="profile-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')" :aria-label="username + '的头像'">
        <img v-if="avatarPreview" :src="avatarPreview" class="header-avatar-img" />
        <span v-else>{{ username.charAt(0).toUpperCase() }}</span>
      </div>
    </template>

    <div class="profile-card">
      <div class="profile-avatar">
        <img v-if="avatarPreview" :src="avatarPreview" class="profile-avatar-img" />
        <span v-else class="profile-avatar-letter">{{ username.charAt(0).toUpperCase() }}</span>
      </div>
      <div class="profile-info">
        <h3 class="profile-name">{{ username }}</h3>
        <span class="profile-role">{{ isCoach ? '教练' : '普通用户' }}</span>
      </div>
    </div>

    <AbilityRadar :data="userStats" />

    <div class="tab-bar">
      <button v-for="t in tabs" :key="t.key"
        class="tab-btn" :class="{ active: activeTab === t.key }"
        @click="activeTab = t.key">{{ t.label }}</button>
    </div>

    <div v-if="activeTab === 'info'" class="tab-content">
      <div class="info-edit-section">
        <div class="avatar-upload">
          <div class="avatar-preview">
            <img v-if="avatarPreview" :src="avatarPreview" class="avatar-img" />
            <span v-else class="avatar-letter">{{ username.charAt(0).toUpperCase() }}</span>
          </div>
          <label class="avatar-upload-btn">
            <span class="material-symbols-outlined">photo_camera</span>
            更换头像
            <input type="file" accept="image/*" hidden @change="handleAvatarChange" />
          </label>
        </div>
        <div class="edit-fields">
          <div class="edit-field">
            <label>手机号</label>
            <input v-model="profile.phone" placeholder="输入手机号" />
          </div>
          <div class="edit-field">
            <label>邮箱</label>
            <input v-model="profile.email" placeholder="输入邮箱" />
          </div>
          <div class="edit-field edit-field-full">
            <label>个人简介</label>
            <textarea v-model="profile.bio" placeholder="介绍一下自己..." rows="3" maxlength="200"></textarea>
          </div>
        </div>
        <p v-if="saveMsg" class="save-msg" :class="saveOk ? 'ok' : 'err'">{{ saveMsg }}</p>
        <button class="save-profile-btn" @click="saveProfile">保存修改</button>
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
            <span class="stat-value">{{ coachStats.orderCount }}</span>
            <span class="stat-label">接单数</span>
          </div>
          <div class="stat-card">
            <span class="stat-value">¥{{ coachStats.totalRevenue }}</span>
            <span class="stat-label">总收入</span>
          </div>
          <div class="stat-card">
            <span class="stat-value">{{ coachStats.goodRate }}%</span>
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
  </AppLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPublishedOrders, getMyReviews, getCoachProfile, createReview, getMyOrders, getCoachRevenueSummary, getOrderReviews } from '../api/index'
import AppLayout from '../components/AppLayout.vue'
import AbilityRadar from '../components/AbilityRadar.vue'

const username = ref(localStorage.getItem('username') || '用户')
const activeTab = ref('orders')
const userStats = ref({
  endurance: 3,
  flexibility: 4,
  strength: 2,
  coordination: 5,
  charity: 8
})
const isCoach = ref(false)
const coachLoading = ref(true)
const coachStats = reactive({ orderCount: 0, totalRevenue: 0, goodRate: 0 })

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

const avatarPreview = ref(localStorage.getItem('avatarPreview') || '')
const profile = reactive({
  phone: localStorage.getItem('profilePhone') || '',
  email: localStorage.getItem('profileEmail') || '',
  bio: localStorage.getItem('profileBio') || '',
})
const saveMsg = ref('')
const saveOk = ref(false)

function handleAvatarChange(e) {
  const file = e.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (ev) => {
    avatarPreview.value = ev.target.result
    localStorage.setItem('avatarPreview', ev.target.result)
    window.dispatchEvent(new Event('avatar-updated'))
  }
  reader.readAsDataURL(file)
}

function saveProfile() {
  localStorage.setItem('profilePhone', profile.phone)
  localStorage.setItem('profileEmail', profile.email)
  localStorage.setItem('profileBio', profile.bio)
  saveMsg.value = '保存成功'
  saveOk.value = true
  setTimeout(() => { saveMsg.value = '' }, 2000)
}

onMounted(async () => {
  try {
    const res = await getCoachProfile()
    isCoach.value = !!(res && res.success && res.data)
    if (isCoach.value) {
      const [ordersRes, revenueRes] = await Promise.all([getMyOrders(), getCoachRevenueSummary()])
      const completedOrders = (ordersRes.success ? (ordersRes.data || []).filter(o => o.status === 'COMPLETED') : [])
      coachStats.orderCount = completedOrders.length
      coachStats.totalRevenue = revenueRes.success ? (revenueRes.data.totalRevenue || 0) : 0
      let totalReviews = 0
      let positiveReviews = 0
      for (const order of completedOrders) {
        const reviewRes = await getOrderReviews(order.id)
        const reviews = reviewRes.success ? (reviewRes.data || []) : []
        totalReviews += reviews.length
        positiveReviews += reviews.filter(r => r.rating >= 4).length
      }
      coachStats.goodRate = totalReviews === 0 ? 0 : Math.round((positiveReviews / totalReviews) * 100)
    }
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
.profile-content { max-width: 900px; }

.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: var(--font-weight-bold); cursor: pointer; overflow: hidden;
}
.header-avatar-img { width: 100%; height: 100%; object-fit: cover; }

.profile-card {
  display: flex; align-items: center; gap: 20px; padding: 28px 32px;
  background: var(--color-surface); border-radius: var(--radius-lg);
  margin-bottom: 24px; box-shadow: var(--shadow-sm);
}
.profile-avatar {
  width: 72px; height: 72px; border-radius: 50%; background: var(--gradient-primary);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 28px; font-weight: var(--font-weight-black); overflow: hidden; flex-shrink: 0;
}
.profile-avatar-letter { color: #fff; }
.profile-avatar-img { width: 100%; height: 100%; object-fit: cover; }
.profile-name { font-size: 22px; font-weight: var(--font-weight-bold); margin: 0 0 4px; color: var(--color-ink); }
.profile-role { font-size: 13px; color: var(--color-primary); padding: 2px 12px; background: var(--color-primary-light); border-radius: var(--radius-pill); font-weight: var(--font-weight-semibold); }

.tab-bar { display: flex; gap: 4px; margin-bottom: 24px; background: var(--color-surface); border-radius: var(--radius-lg); padding: 6px; box-shadow: var(--shadow-sm); }
.tab-btn {
  flex: 1; padding: 12px 0; border: none; background: transparent; border-radius: var(--radius-md);
  font-family: var(--font-family); font-size: var(--font-size-base); font-weight: var(--font-weight-semibold);
  color: var(--color-ink-secondary); cursor: pointer; transition: all var(--transition-fast);
}
.tab-btn.active { background: var(--gradient-primary); color: #fff; font-weight: var(--font-weight-bold); box-shadow: var(--shadow-sm); }
.tab-btn:hover:not(.active) { background: var(--color-surface-hover); }

.tab-content { min-height: 300px; }

.info-edit-section { display: flex; flex-direction: column; gap: 20px; }
.avatar-upload { display: flex; align-items: center; gap: 20px; }
.avatar-preview {
  width: 88px; height: 88px; border-radius: 50%; background: var(--color-primary-light);
  display: flex; align-items: center; justify-content: center; overflow: hidden; flex-shrink: 0;
}
.avatar-letter { font-size: 36px; font-weight: var(--font-weight-black); color: var(--color-primary); }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.avatar-upload-btn {
  display: flex; align-items: center; gap: 6px; padding: 10px 18px;
  border: 2px solid var(--color-border); border-radius: var(--radius-md); font-size: var(--font-size-sm);
  color: var(--color-ink-secondary); cursor: pointer; font-family: var(--font-family);
  font-weight: var(--font-weight-medium); transition: all var(--transition-fast);
}
.avatar-upload-btn:hover { border-color: var(--color-primary); color: var(--color-primary); background: var(--color-primary-light); }
.edit-fields { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.edit-field-full { grid-column: 1 / -1; }
.edit-field label {
  font-size: var(--font-size-xs); color: var(--color-ink-muted); text-transform: uppercase;
  font-weight: var(--font-weight-bold); display: block; margin-bottom: 6px; letter-spacing: 0.04em;
}
.edit-field input, .edit-field textarea {
  width: 100%; padding: 12px 16px; border: 2px solid var(--color-border); border-radius: var(--radius-md);
  font-size: var(--font-size-base); font-family: var(--font-family); box-sizing: border-box;
  background: var(--color-bg); transition: border-color var(--transition-fast);
}
.edit-field input:focus, .edit-field textarea:focus {
  outline: none; border-color: var(--color-primary); background: var(--color-surface);
}
.edit-field textarea { resize: vertical; }
.save-msg { font-size: var(--font-size-sm); margin: 0; }
.save-msg.ok { color: var(--color-success); }
.save-msg.err { color: var(--color-error); }
.save-profile-btn {
  padding: 12px 28px; background: var(--gradient-primary); color: #fff; border: none;
  border-radius: var(--radius-md); font-size: var(--font-size-base); font-weight: var(--font-weight-bold);
  font-family: var(--font-family); cursor: pointer; align-self: flex-start;
  box-shadow: 0 4px 12px rgba(249,115,22,0.25); transition: transform var(--transition-fast);
}
.save-profile-btn:hover { transform: translateY(-1px); }
.save-profile-btn:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 2px; }

.loading-hint { text-align: center; padding: 60px 20px; color: var(--color-ink-muted); }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--color-ink-muted); font-size: 15px; }
.empty-hint a { color: var(--color-primary); font-weight: var(--font-weight-semibold); }

.order-list { display: flex; flex-direction: column; gap: 12px; }
.order-card { background: var(--color-surface); border-radius: var(--radius-lg); padding: 20px 24px; box-shadow: var(--shadow-sm); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.order-status { padding: 4px 12px; border-radius: var(--radius-pill); font-size: var(--font-size-xs); font-weight: var(--font-weight-bold); }
.order-status.UNPAID { background: var(--color-warning-bg); color: var(--color-warning); }
.order-status.PAID { background: var(--color-info-bg); color: var(--color-info); }
.order-status.COMPLETED { background: var(--color-success-bg); color: var(--color-success); }
.order-status.CANCELLED { background: var(--color-error-bg); color: var(--color-error); }
.order-date { font-size: var(--font-size-sm); color: var(--color-ink-muted); }
.order-title { font-size: 16px; font-weight: var(--font-weight-bold); margin-bottom: 10px; }
.order-meta { display: flex; gap: 24px; margin-bottom: 12px; }
.meta-label { font-size: 11px; color: var(--color-ink-muted); text-transform: uppercase; font-weight: var(--font-weight-bold); display: block; }
.meta-value { font-size: 16px; font-weight: var(--font-weight-bold); color: var(--color-primary); }
.coach-name { font-size: var(--font-size-base); color: var(--color-ink-secondary); }

.review-inline { margin-top: 10px; padding-top: 12px; border-top: 1px solid var(--color-border-light); }
.stars { display: flex; gap: 4px; margin-bottom: 8px; }
.star { font-size: 28px; cursor: pointer; color: var(--color-border); transition: color var(--transition-fast); user-select: none; }
.star.active { color: var(--color-star); }
.review-textarea { width: 100%; padding: 10px 14px; border: 2px solid var(--color-border); border-radius: var(--radius-sm); font-size: var(--font-size-sm); font-family: var(--font-family); resize: vertical; box-sizing: border-box; margin-bottom: 8px; }
.review-textarea:focus { outline: none; border-color: var(--color-primary); }
.review-btn { padding: 8px 20px; background: var(--color-success); color: #fff; border: none; border-radius: var(--radius-sm); font-size: var(--font-size-sm); font-weight: var(--font-weight-bold); cursor: pointer; font-family: var(--font-family); }
.review-btn:disabled { background: var(--color-success-bg); color: var(--color-success); cursor: not-allowed; }
.review-msg { font-size: var(--font-size-xs); margin-top: 4px; }
.review-msg.ok { color: var(--color-success); }
.review-msg.err { color: var(--color-error); }
.reviewed-badge { margin-top: 10px; padding-top: 12px; border-top: 1px solid var(--color-border-light); color: var(--color-success); font-size: var(--font-size-sm); font-weight: var(--font-weight-semibold); }
.reviewed-icon { margin-right: 4px; }

.review-list { display: flex; flex-direction: column; gap: 10px; }
.review-card { background: var(--color-surface); padding: 16px 20px; border-radius: var(--radius-lg); }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 6px; flex-wrap: wrap; }
.review-stars { color: var(--color-star); font-size: 16px; }
.review-order { font-size: var(--font-size-xs); color: var(--color-ink-muted); background: var(--color-surface-hover); padding: 2px 8px; border-radius: var(--radius-pill); }
.review-time { font-size: var(--font-size-xs); color: var(--color-ink-muted); margin-left: auto; }
.review-comment { font-size: var(--font-size-base); color: var(--color-ink-secondary); line-height: 1.5; }

.coach-dashboard { display: flex; flex-direction: column; gap: 20px; }
.coach-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.stat-card { background: var(--color-surface); border-radius: var(--radius-lg); padding: 24px; text-align: center; box-shadow: var(--shadow-sm); }
.stat-value { font-size: 28px; font-weight: var(--font-weight-black); color: var(--color-primary); display: block; }
.stat-label { font-size: var(--font-size-sm); color: var(--color-ink-muted); margin-top: 4px; display: block; }
.coach-links { display: flex; gap: 12px; }
.link-btn {
  padding: 10px 20px; background: var(--color-primary); color: #fff; border: none;
  border-radius: var(--radius-md); font-family: var(--font-family); font-size: var(--font-size-base);
  font-weight: var(--font-weight-bold); cursor: pointer;
}
.apply-btn {
  padding: 12px 32px; background: var(--gradient-primary); color: #fff; border: none;
  border-radius: var(--radius-md); font-family: var(--font-family); font-size: 15px;
  font-weight: var(--font-weight-bold); cursor: pointer; margin-top: 16px;
  box-shadow: 0 4px 12px rgba(249,115,22,0.25);
}

@media (max-width: 768px) {
  .profile-card { flex-direction: column; text-align: center; padding: 24px; }
  .coach-stats { grid-template-columns: 1fr; }
  .edit-fields { grid-template-columns: 1fr; }
}
</style>
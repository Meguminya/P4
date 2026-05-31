<template>
  <AppLayout title="我的订单" contentClass="orders-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>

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
      <div v-for="order in orders" :key="order.id ? order.id : ('task-' + order.taskId)" class="order-card">
        <div class="order-header">
          <span class="order-status" :class="order.status">{{ statusMap[order.status] || order.status }}</span>
          <span class="order-date">{{ order.createdAt ? (order.createdAt.substring(0, 10)) : '' }}</span>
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

          <div class="order-publisher" v-if="order.publisherName">
            <span class="meta-label">发布者</span>
            <span class="meta-value">{{ order.publisherName }}</span>
          </div>
        </div>

        <!-- 只有真实订单 (存在 order.id) 才能被评价 -->
        <div v-if="order.id && order.status === 'COMPLETED'" class="review-section">
          <div v-if="!order.reviewed" class="review-form">
            <div class="review-form-title">评价教练</div>
            <div class="stars">
              <span v-for="n in 5" :key="n"
                class="star" :class="{ active: n <= (reviewForms[order.id] ? reviewForms[order.id].rating : 0) }"
                @click="(reviewForms[order.id] || (reviewForms[order.id] = { rating: 0, comment: '' })).rating = n">★</span>
            </div>
            <textarea
              v-model="(reviewForms[order.id] || (reviewForms[order.id] = { rating: 0, comment: '' })).comment"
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

        <div v-if="order.id && order.status === 'COMPLETED'" class="order-action-row">
          <a class="view-reviews-link" href="#" @click.prevent="$router.push('/reviews')">查看我的评价</a>
        </div>

        <!-- 未被接单的任务条目提示 -->
        <div v-if="!order.id && order.status === 'OPEN'" class="untaken-note">
          <p class="muted">该任务尚未被教练接单，发布后会显示为订单条目。</p>
        </div>

      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPublishedOrders, createReview, getMyTasks } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const orders = ref([])
const loading = ref(true)
const username = ref(localStorage.getItem('username') || '用户')
const currentUserId = Number(localStorage.getItem('userId') || 0)

const statusMap = {
  UNPAID: '待支付', PAID: '已支付', COMPLETED: '已完成',
  CANCELLED: '已取消', REFUNDED: '已退款', OPEN: '未接单'
}

const reviewForms = reactive({})
const reviewSubmitting = reactive({})
const reviewMessage = reactive({})
const reviewMsgOk = reactive({})

onMounted(async () => {
  try {
    const [tasksResult, ordersResult] = await Promise.allSettled([getMyTasks(), getPublishedOrders()])

    const tasksRes = tasksResult.status === 'fulfilled' ? tasksResult.value : null
    const ordersRes = ordersResult.status === 'fulfilled' ? ordersResult.value : null

    const tasksList = (tasksRes && tasksRes.success && Array.isArray(tasksRes.data)) ? tasksRes.data : []
    const ordersList = (ordersRes && ordersRes.success && Array.isArray(ordersRes.data)) ? ordersRes.data : []
    const publishedTasks = tasksList.filter(t => t.publisherId === currentUserId)

    const taskDerived = publishedTasks.map(t => ({
      id: null,
      taskId: t.id,
      taskTitle: t.title,
      status: t.status || 'OPEN',
      amount: t.budget,
      coachName: null,
      publisherName: null,
      reviewed: false,
      createdAt: t.createdAt
    }))

    const existingTaskIds = new Set(ordersList.map(o => o.taskId))
    const tasksNotTaken = taskDerived.filter(t => !existingTaskIds.has(t.taskId))
    orders.value = [...ordersList, ...tasksNotTaken]

    for (const order of orders.value) {
      if (order.id && order.status === 'COMPLETED' && !order.reviewed) {
        reviewForms[order.id] = { rating: 0, comment: '' }
      }
    }

    if (tasksResult.status === 'rejected' || ordersResult.status === 'rejected') {
      console.error('部分订单数据加载失败', {
        tasksError: tasksResult.status === 'rejected' ? tasksResult.reason : null,
        ordersError: ordersResult.status === 'rejected' ? ordersResult.reason : null,
      })
    }
  } catch (e) {
    console.error('获取订单/任务失败', e)
  } finally {
    loading.value = false
  }
})

async function submitReview(orderId) {
  if (!orderId) return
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

</script>

<style scoped>
.orders-content { max-width: 800px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary);
  color: var(--color-surface); display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; cursor: pointer;
}
.empty-state { text-align: center; padding: 60px 20px; }
.empty-icon { font-size: 48px; color: var(--color-border); display: block; margin-bottom: 12px; }
.empty-state p { color: var(--color-ink-muted); font-size: 16px; margin-bottom: 16px; }
.create-btn {
  padding: 10px 24px; background: var(--gradient-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-sm); font-size: 14px; cursor: pointer;
  font-family: var(--font-family); transition: opacity var(--transition-fast);
}
.create-btn:hover { opacity: 0.85; }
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
.meta-value { font-size: 18px; font-weight: 700; color: var(--color-primary); }
.coach-name { font-size: 16px; color: var(--color-ink); }

.review-section { margin-top: 16px; padding-top: 16px; border-top: 1px solid var(--color-border-light); }
.review-form-title { font-size: 14px; font-weight: 600; color: var(--color-ink); margin-bottom: 10px; }
.stars { display: flex; gap: 4px; margin-bottom: 10px; }
.star { font-size: 28px; cursor: pointer; color: var(--color-border); transition: color var(--transition-fast); user-select: none; }
.star.active { color: var(--color-star); }
.star:hover { color: var(--color-star); }
.review-textarea { width: 100%; padding: 10px 12px; border: 1px solid var(--color-border); border-radius: var(--radius-sm); font-size: 14px; resize: vertical; box-sizing: border-box; font-family: inherit; }
.review-submit-btn { margin-top: 10px; padding: 8px 24px; background: var(--color-success); color: var(--color-surface); border: none; border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; transition: background var(--transition-fast); }
.review-submit-btn:hover { background: #047857; }
.review-submit-btn:disabled { background: var(--color-success-bg); cursor: not-allowed; }
.review-msg { margin-top: 8px; font-size: 13px; }
.review-msg.ok { color: var(--color-success); }
.review-msg.err { color: var(--color-error); }

.reviewed-badge { display: inline-flex; align-items: center; gap: 6px; padding: 6px 14px; background: var(--color-success-bg); color: var(--color-success); border-radius: var(--radius-pill); font-size: 13px; font-weight: 600; }
.reviewed-icon { font-size: 16px; }

.order-action-row { margin-top: 12px; }
.view-reviews-link { font-size: 13px; color: var(--color-info); text-decoration: none; }
.view-reviews-link:hover { text-decoration: underline; }

.untaken-note { margin-top: 12px; color: var(--color-ink-muted); font-size: 13px; }
.muted { color: var(--color-ink-muted); }
</style>
<template>
  <div class="review-page">
    <h1>评价中心</h1>

    <div class="card">
      <h2>创建评价</h2>
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label>订单ID</label>
          <input v-model.number="form.orderId" type="number" placeholder="请输入订单ID" required />
        </div>
        <div class="form-group">
          <label>评分</label>
          <div class="stars">
            <span v-for="n in 5" :key="n"
              class="star" :class="{ active: n <= form.rating }"
              @click="form.rating = n">★</span>
          </div>
        </div>
        <div class="form-group">
          <label>评价内容</label>
          <textarea v-model="form.comment" placeholder="写下你的评价（选填）" rows="4" maxlength="500"></textarea>
        </div>
        <button type="submit" class="submit-btn" :disabled="submitting">
          {{ submitting ? '提交中...' : '提交评价' }}
        </button>
        <p v-if="message" class="msg" :class="{ success: msgOk, error: !msgOk }">{{ message }}</p>
      </form>
    </div>

    <div class="card">
      <h2>我的评价记录</h2>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="reviews.length === 0" class="empty">暂无评价记录</div>
      <div v-else class="review-list">
        <div v-for="r in reviews" :key="r.id" class="review-item">
          <div class="review-header">
            <span class="review-stars">{{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}</span>
            <span class="review-order">订单 #{{ r.orderId }}</span>
            <span class="review-time">{{ r.createdAt }}</span>
          </div>
          <p class="review-comment" v-if="r.comment">{{ r.comment }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { createReview, getMyReviews } from '../api/index'

const form = reactive({ orderId: null, rating: 0, comment: '' })
const submitting = ref(false)
const message = ref('')
const msgOk = ref(false)
const reviews = ref([])
const loading = ref(true)

onMounted(() => {
  loadMyReviews()
})

async function loadMyReviews() {
  loading.value = true
  try {
    const res = await getMyReviews()
    if (res.success) {
      reviews.value = res.data || []
    }
  } catch (e) {
    message.value = '加载评价失败'
    msgOk.value = false
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  if (!form.orderId || form.rating < 1 || form.rating > 5) {
    message.value = '请填写完整的评价信息'
    msgOk.value = false
    return
  }
  submitting.value = true
  message.value = ''
  try {
    const res = await createReview({
      orderId: form.orderId,
      rating: form.rating,
      comment: form.comment || null
    })
    if (res.success) {
      message.value = '评价成功！'
      msgOk.value = true
      form.orderId = null
      form.rating = 0
      form.comment = ''
      await loadMyReviews()
    } else {
      message.value = res.message || '评价失败'
      msgOk.value = false
    }
  } catch (e) {
    message.value = e.response?.data?.message || '网络错误'
    msgOk.value = false
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.review-page { max-width: 700px; margin: 40px auto; padding: 0 20px; }
h1 { font-size: 28px; margin-bottom: 24px; text-align: center; }
.card { background: white; padding: 32px; border-radius: 16px; box-shadow: 0 4px 24px rgba(0,0,0,0.1); margin-bottom: 24px; }
.card h2 { font-size: 20px; margin-bottom: 20px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; margin-bottom: 6px; font-weight: 500; color: #333; }
.form-group input,
.form-group textarea { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; box-sizing: border-box; }
.form-group textarea { resize: vertical; }
.stars { display: flex; gap: 4px; }
.star { font-size: 32px; cursor: pointer; color: #ddd; transition: color 0.2s; user-select: none; }
.star.active { color: #f59e0b; }
.star:hover { color: #f59e0b; }
.submit-btn { width: 100%; padding: 12px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 16px; cursor: pointer; }
.submit-btn:hover { background: #1d4ed8; }
.submit-btn:disabled { background: #93c5fd; cursor: not-allowed; }
.msg { margin-top: 12px; text-align: center; padding: 8px; border-radius: 6px; }
.msg.success { background: #d1fae5; color: #059669; }
.msg.error { background: #fee2e2; color: #dc2626; }
.loading { text-align: center; color: #999; }
.empty { text-align: center; color: #999; padding: 20px 0; }
.review-list { display: flex; flex-direction: column; gap: 12px; }
.review-item { padding: 16px; border: 1px solid #eee; border-radius: 10px; }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; flex-wrap: wrap; }
.review-stars { color: #f59e0b; font-size: 18px; }
.review-order { font-weight: 500; color: #2563eb; }
.review-time { color: #999; font-size: 13px; }
.review-comment { color: #555; line-height: 1.6; }
</style>
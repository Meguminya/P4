<template>
  <AppLayout title="评价记录" contentClass="review-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div v-if="loading" class="empty-state">
      <span class="material-symbols-outlined empty-icon">hourglass_top</span>
      <p>加载中...</p>
    </div>
    <div v-else-if="reviews.length === 0" class="empty-state">
      <span class="material-symbols-outlined empty-icon">rate_review</span>
      <p>暂无评价记录</p>
    </div>
    <div v-else class="review-list">
      <div v-for="r in reviews" :key="r.id" class="review-card">
        <div class="review-header">
          <span class="review-stars">{{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}</span>
          <span class="review-order">订单 #{{ r.orderId }}</span>
          <span class="review-time">{{ r.createdAt }}</span>
        </div>
        <p class="review-comment" v-if="r.comment">{{ r.comment }}</p>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyReviews } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const reviews = ref([])
const loading = ref(true)
const username = ref(localStorage.getItem('username') || '用户')

onMounted(async () => {
  try {
    const res = await getMyReviews()
    if (res.success) {
      reviews.value = res.data || []
    }
  } catch (e) {
    console.error('加载评价失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.review-content { max-width: 800px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary); color: var(--color-surface);
  display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 700; cursor: pointer;
}
.empty-state { text-align: center; padding: 80px 20px; color: var(--color-ink-muted); }
.empty-icon { font-size: 64px; margin-bottom: 16px; display: block; }
.empty-state p { font-size: 16px; }
.review-list { display: flex; flex-direction: column; gap: 12px; }
.review-card { background: var(--color-surface); padding: 20px 24px; border-radius: var(--radius-md); box-shadow: var(--shadow-sm); }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; flex-wrap: wrap; }
.review-stars { color: var(--color-star); font-size: 18px; }
.review-order { font-weight: 600; color: var(--color-primary); font-size: 14px; }
.review-time { color: var(--color-ink-muted); font-size: 13px; margin-left: auto; }
.review-comment { color: var(--color-ink-secondary); font-size: 14px; line-height: 1.6; margin-top: 4px; }
</style>
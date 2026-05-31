<template>
  <div class="layout">
    <AppSidebar />
    <div class="main-area">
      <header class="topbar">
        <h2 class="topbar-title">评价记录</h2>
        <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
      </header>
      <main class="content">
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
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyReviews } from '../api/index'
import AppSidebar from '../components/AppSidebar.vue'

const reviews = ref([])
const loading = ref(true)
const username = ref(localStorage.getItem('token') ? '用户' : '')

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
.layout { display: flex; min-height: 100vh; }
.main-area { margin-left: 260px; flex: 1; display: flex; flex-direction: column; min-height: 100vh; }
.topbar { display: flex; justify-content: space-between; align-items: center; padding: 20px 40px; background: rgba(247,249,251,0.9); backdrop-filter: blur(12px); position: sticky; top: 0; z-index: 40; }
.topbar-title { font-size: 22px; font-weight: 700; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: #0052cb;
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; cursor: pointer;
}
.content { flex: 1; padding: 40px; max-width: 800px; }
.empty-state { text-align: center; padding: 80px 20px; color: #727787; }
.empty-icon { font-size: 64px; margin-bottom: 16px; display: block; }
.empty-state p { font-size: 16px; }
.review-list { display: flex; flex-direction: column; gap: 12px; }
.review-card { background: #fff; padding: 20px 24px; border-radius: 14px; }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; flex-wrap: wrap; }
.review-stars { color: #f59e0b; font-size: 18px; }
.review-order { font-weight: 600; color: #0052cb; font-size: 14px; }
.review-time { color: #999; font-size: 13px; margin-left: auto; }
.review-comment { color: #555; font-size: 14px; line-height: 1.6; margin-top: 4px; }
</style>
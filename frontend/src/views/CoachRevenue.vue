<template>
  <AppLayout title="收益管理" contentClass="revenue-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div class="summary-cards">
      <div class="summary-card">
        <div class="summary-value">¥{{ summary.totalRevenue || 0 }}</div>
        <div class="summary-label">总收入</div>
      </div>
      <div class="summary-card">
        <div class="summary-value">{{ summary.orderCount || 0 }}</div>
        <div class="summary-label">完成订单</div>
      </div>
    </div>
    <h3>收益明细</h3>
    <div v-if="records.length === 0" class="empty">暂无收益记录</div>
    <div v-for="r in records" :key="r.id" class="record-item">
      <div>
        <div class="record-type">{{ r.type }}</div>
        <div class="record-time">{{ r.createdAt ? r.createdAt.substring(0, 10) : '' }}</div>
      </div>
      <span class="record-amount">+¥{{ r.amount }}</span>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCoachRevenueSummary, getCoachRevenueRecords } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const username = ref(localStorage.getItem('username') || '用户')
const summary = ref({ totalRevenue: 0, orderCount: 0 })
const records = ref([])

onMounted(async () => {
  try {
    const [s, r] = await Promise.all([getCoachRevenueSummary(), getCoachRevenueRecords()])
    if (s.success) summary.value = s.data
    if (r.success) records.value = r.data || []
  } catch (e) { console.error('加载收益失败', e) }
})
</script>

<style scoped>
.revenue-content { max-width: 800px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary); color: var(--color-surface);
  display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 700; cursor: pointer;
}
.summary-cards { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 32px; }
.summary-card { background: var(--color-surface); border-radius: var(--radius-md); padding: 24px; text-align: center; box-shadow: var(--shadow-sm); }
.summary-value { font-size: 32px; font-weight: 900; color: var(--color-primary); }
.summary-label { font-size: 13px; color: var(--color-ink-muted); margin-top: 4px; }
h3 { font-size: 18px; font-weight: 700; margin-bottom: 16px; color: var(--color-ink); }
.empty { text-align: center; padding: 40px 0; color: var(--color-ink-muted); }
.record-item { display: flex; justify-content: space-between; align-items: center; padding: 14px 0; border-bottom: 1px solid var(--color-border-light); }
.record-type { font-size: 14px; font-weight: 500; color: var(--color-ink); }
.record-time { font-size: 12px; color: var(--color-ink-muted); margin-top: 2px; }
.record-amount { font-size: 16px; font-weight: 700; color: var(--color-success); }
</style>
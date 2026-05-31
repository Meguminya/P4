<template>
  <AppLayout title="积分与等级" contentClass="points-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div class="points-header">
      <div class="points-value">{{ info.points || 0 }}</div>
      <div class="points-label">当前积分</div>
      <div class="level-badge" :class="'level-' + (info.level || 1)">{{ info.levelLabel || '铜牌会员' }}</div>
    </div>
    <div class="level-info">
      <div class="level-bar">
        <div class="level-bar-fill" :style="{ width: levelProgress + '%' }"></div>
      </div>
      <div class="level-steps">
        <span>铜牌</span><span>银牌</span><span>金牌</span><span>钻石</span>
      </div>
    </div>
    <div class="records-section">
      <h3>积分记录</h3>
      <div v-if="records.length === 0" class="empty">暂无积分记录</div>
      <div v-for="r in records" :key="r.id" class="record-item">
        <div class="record-reason">{{ r.reason }}</div>
        <div class="record-meta">
          <span class="record-time">{{ r.createdAt ? r.createdAt.substring(0, 10) : '' }}</span>
          <span class="record-points" :class="r.points > 0 ? 'earn' : 'spend'">
            {{ r.points > 0 ? '+' : '' }}{{ r.points }}
          </span>
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyPoints, getPointsHistory } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const username = ref(localStorage.getItem('username') || '用户')
const info = ref({ points: 0, level: 1, levelLabel: '铜牌会员' })
const records = ref([])

const levelProgress = computed(() => {
  const p = info.value.points || 0
  if (p >= 1000) return 100
  if (p >= 500) return 66 + ((p - 500) / 500) * 34
  if (p >= 100) return 33 + ((p - 100) / 400) * 33
  return (p / 100) * 33
})

onMounted(async () => {
  try {
    const res = await getMyPoints()
    if (res.success) info.value = res.data
  } catch (e) { console.error('加载积分失败', e) }

  try {
    const res = await getPointsHistory()
    if (res.success) records.value = res.data || []
  } catch (e) { console.error('加载记录失败', e) }
})
</script>

<style scoped>
.points-content { max-width: 800px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary); color: var(--color-surface);
  display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 700; cursor: pointer;
}
.points-header { text-align: center; padding: 40px 0 24px; }
.points-value { font-size: 48px; font-weight: 900; background: var(--gradient-primary); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; }
.points-label { font-size: 14px; color: var(--color-ink-muted); margin: 4px 0 12px; }
.level-badge { display: inline-block; padding: 6px 20px; border-radius: var(--radius-pill); font-size: 14px; font-weight: 700; }
.level-badge.level-1 { background: var(--color-warning-bg); color: var(--color-warning); }
.level-badge.level-2 { background: var(--color-border-light); color: var(--color-ink-secondary); }
.level-badge.level-3 { background: var(--color-warning-bg); color: var(--color-warning); }
.level-badge.level-4 { background: var(--color-accent-light); color: var(--color-accent); }
.level-info { padding: 0 0 32px; }
.level-bar { height: 6px; background: var(--color-border-light); border-radius: 3px; overflow: hidden; }
.level-bar-fill { height: 100%; background: var(--gradient-primary); border-radius: 3px; transition: width 0.4s; }
.level-steps { display: flex; justify-content: space-between; margin-top: 6px; font-size: 11px; color: var(--color-ink-muted); }
.records-section h3 { font-size: 18px; font-weight: 700; margin-bottom: 16px; color: var(--color-ink); }
.empty { color: var(--color-ink-muted); padding: 40px 0; text-align: center; }
.record-item { display: flex; justify-content: space-between; align-items: center; padding: 14px 0; border-bottom: 1px solid var(--color-border-light); }
.record-reason { font-size: 14px; font-weight: 500; color: var(--color-ink); }
.record-meta { display: flex; align-items: center; gap: 16px; }
.record-time { font-size: 12px; color: var(--color-ink-muted); }
.record-points { font-weight: 700; font-size: 14px; }
.record-points.earn { color: var(--color-success); }
.record-points.spend { color: var(--color-error); }
</style>
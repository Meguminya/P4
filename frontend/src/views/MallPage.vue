<template>
  <AppLayout title="积分商城" contentClass="mall-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div class="balance-bar">可用积分: <strong>{{ myPoints }}</strong></div>
    <div class="item-grid">
      <div v-for="item in items" :key="item.id" class="item-card">
        <div class="item-name">{{ item.name }}</div>
        <p class="item-desc" v-if="item.description">{{ item.description }}</p>
        <div class="item-footer">
          <span class="item-points">{{ item.points }} 积分</span>
          <span class="item-stock">库存: {{ item.stock }}</span>
        </div>
        <button class="exchange-btn" @click="handleExchange(item)" :disabled="myPoints < item.points || item.stock <= 0">
          {{ myPoints < item.points ? '积分不足' : item.stock <= 0 ? '已售罄' : '立即兑换' }}
        </button>
      </div>
    </div>
    <div class="records-section">
      <h3>兑换记录</h3>
      <div v-if="records.length === 0" class="empty">暂无兑换记录</div>
      <div v-for="r in records" :key="r.id" class="record-item">
        <span>{{ r.itemName }}</span>
        <span class="record-status" :class="r.status">{{ r.status === 'COMPLETED' ? '已完成' : '处理中' }}</span>
        <span class="record-pts">-{{ r.points }}积分</span>
      </div>
    </div>
    <p v-if="msg" class="msg" :class="msgOk ? 'ok' : 'err'">{{ msg }}</p>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMallItems, exchangeMallItem, getExchangeRecords, getMyPoints } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const username = ref(localStorage.getItem('username') || '用户')
const myPoints = ref(0)
const items = ref([])
const records = ref([])
const msg = ref('')
const msgOk = ref(false)

onMounted(async () => {
  try {
    const [pts, mallItems, mallRecords] = await Promise.allSettled([
      getMyPoints(), getMallItems(), getExchangeRecords()
    ])
    if (pts.status === 'fulfilled' && pts.value.success) myPoints.value = pts.value.data.points || 0
    if (mallItems.status === 'fulfilled' && mallItems.value.success) items.value = mallItems.value.data || []
    if (mallRecords.status === 'fulfilled' && mallRecords.value.success) records.value = mallRecords.value.data || []
  } catch (e) { console.error('加载商城失败', e) }
})

async function handleExchange(item) {
  msg.value = ''
  try {
    const res = await exchangeMallItem(item.id)
    if (res.success) {
      msg.value = '兑换成功!'
      msgOk.value = true
      myPoints.value -= item.points
      const itemsRes = await getMallItems()
      if (itemsRes.success) items.value = itemsRes.data || []
      const recRes = await getExchangeRecords()
      if (recRes.success) records.value = recRes.data || []
    } else {
      msg.value = res.message || '兑换失败'
      msgOk.value = false
    }
  } catch (e) {
    msg.value = e.response?.data?.message || '兑换失败'
    msgOk.value = false
  }
}
</script>

<style scoped>
.mall-content { max-width: 900px; }
.header-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: var(--gradient-primary); color: var(--color-surface);
  display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 700; cursor: pointer;
}
.balance-bar { font-size: 16px; padding: 12px 0 20px; color: var(--color-primary); }
.item-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; margin-bottom: 32px; }
.item-card { background: var(--color-surface); border-radius: var(--radius-md); padding: 20px; box-shadow: var(--shadow-sm); }
.item-name { font-size: 16px; font-weight: 700; margin-bottom: 6px; color: var(--color-ink); }
.item-desc { font-size: 13px; color: var(--color-ink-muted); margin-bottom: 12px; }
.item-footer { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 12px; }
.item-points { font-weight: 700; color: var(--color-warning); }
.item-stock { color: var(--color-ink-muted); }
.exchange-btn {
  width: 100%; padding: 10px; background: var(--gradient-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-sm); font-size: 14px; font-weight: 600; cursor: pointer;
  font-family: var(--font-family); transition: opacity var(--transition-fast);
}
.exchange-btn:hover { opacity: 0.85; }
.exchange-btn:disabled { background: var(--color-border); color: var(--color-ink-muted); cursor: not-allowed; }
.records-section h3 { font-size: 18px; font-weight: 700; margin-bottom: 12px; color: var(--color-ink); }
.empty { text-align: center; padding: 24px 0; color: var(--color-ink-muted); }
.record-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid var(--color-border-light); font-size: 14px; color: var(--color-ink); }
.record-status { font-size: 12px; padding: 2px 8px; border-radius: var(--radius-pill); }
.record-status.COMPLETED { background: var(--color-success-bg); color: var(--color-success); }
.record-status.PENDING { background: var(--color-warning-bg); color: var(--color-warning); }
.record-pts { font-weight: 600; color: var(--color-error); }
.msg { font-size: 13px; margin-top: 16px; }
.msg.ok { color: var(--color-success); }
.msg.err { color: var(--color-error); }
</style>
<template>
  <AppLayout title="积分商城" contentClass="mall-content">
    <template #topbar-right>
      <div class="header-avatar" @click="$router.push('/profile')">{{ username.charAt(0).toUpperCase() }}</div>
    </template>
    <div class="balance-bar">可用积分: <strong>{{ myPoints }}</strong></div>
    <div class="item-grid">
      <div v-for="item in items" :key="item.id" class="item-card">
        <img v-if="getItemImage(item.name)" :src="getItemImage(item.name)" :alt="item.name" class="item-image" />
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

const itemImages = {
  '运动水杯': 'https://p26-flow-imagex-sign.byteimg.com/labis/image/c866bf3b2d88ff42000f93fc6b4ea322~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580155&x-signature=3Y%2F%2B8t1rkAcbRfrqcsSl9j5OChU%3D',
  '瑜伽垫': 'https://p3-flow-imagex-sign.byteimg.com/isp-i18n-media/image/0d62a721efdad61ca138ec9c4b9633b8~tplv-a9rns2rl98-pc_smart_face_crop-v1:236:177.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580155&x-signature=nMFCo%2FjTPWI9HdUBRACkP4cqlJ0%3D',
  '弹力带': 'https://p11-flow-imagex-sign.byteimg.com/ecom-shop-material/png_m_cbdcf5528e4a1ba844921556a20c7d2a_sx_608547_www1080-1080~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580156&x-signature=Jm8nehSNeC0h%2FfFVYcMthimK0bQ%3D',
  '运动毛巾': 'https://p11-flow-imagex-sign.byteimg.com/labis/image/a17c78520c8bda7d61ff722bcb525d94~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580157&x-signature=0CB67b4ntSyN9GYVeOgsJa4oSbs%3D',
  '护腕': 'https://p11-flow-imagex-sign.byteimg.com/labis/image/e4144a9515390ea23d7d6f1dc8cb464d~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580157&x-signature=X4IL2ZINW6WvgqJ%2FfeiJgCg53oU%3D',
  '运动发带': 'https://p11-doubao-search-sign.byteimg.com/labis/image/05f6bf11bcd4516d3b3fda952237ae1e~tplv-be4g95zd3a-image.jpeg?lk3s=feb11e32&x-expires=1795772158&x-signature=RheHlKl9hiioygSeCxGFakmXsaM%3D',
  '跳绳': 'https://p11-flow-imagex-sign.byteimg.com/labis/image/ce995d4dd601530d019d5f0b1407e893~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580159&x-signature=Y5aZ9qB%2BJZmcsTJPnKaNnJPcrB8%3D',
  '握力器': 'https://p6-flow-imagex-sign.byteimg.com/tos-cn-i-xv4ileqgde/8e02f9b730c544aa8aefc841532a7489~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580160&x-signature=eQXm0CgTa3jTtmpxR%2BzrPpcQ3lo%3D',
  '瑜伽球': 'https://p6-flow-imagex-sign.byteimg.com/labis/image/6701b2a66185d15e295122e374b3fa8e~tplv-a9rns2rl98-pc_smart_face_crop-v1:426:320.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580160&x-signature=XlUsorbmnN5%2BPc7ohZBDF4Wyvcs%3D',
  '哑铃': 'https://p3-flow-imagex-sign.byteimg.com/tos-cn-i-be4g95zd3a/1067874529461272681~tplv-a9rns2rl98-pc_smart_face_crop-v1:512:384.image?lk3s=8e244e95&rcl=202605311735473E356E7F2E19A2031476&rrcfp=cee388b0&x-expires=2095580162&x-signature=b7haEmW9ZvdyyxaNU7yN44Idm8E%3D'
}

const fallbackItems = [
  { id: 'local-1', name: '运动水杯', description: '轻量便携，适合日常训练补水', points: 200, stock: 20, localDemo: true },
  { id: 'local-2', name: '瑜伽垫', description: '防滑加厚，适合瑜伽与核心训练', points: 500, stock: 10, localDemo: true },
  { id: 'local-3', name: '弹力带', description: '高弹性，适合力量训练与拉伸', points: 150, stock: 30, localDemo: true },
  { id: 'local-4', name: '运动毛巾', description: '速干面料，吸汗透气', points: 120, stock: 25, localDemo: true },
  { id: 'local-5', name: '护腕', description: '加压护腕，有效防护关节', points: 180, stock: 15, localDemo: true },
  { id: 'local-6', name: '运动发带', description: '吸汗防滑，保持干爽', points: 100, stock: 30, localDemo: true },
  { id: 'local-7', name: '跳绳', description: '竞速轴承，流畅不缠绕', points: 250, stock: 20, localDemo: true },
  { id: 'local-8', name: '握力器', description: '可调节阻力，强化握力', points: 160, stock: 20, localDemo: true },
  { id: 'local-9', name: '瑜伽球', description: '加厚防爆，稳定承重', points: 400, stock: 8, localDemo: true },
  { id: 'local-10', name: '哑铃', description: '包胶静音，家用健身必备', points: 600, stock: 5, localDemo: true }
]

function getItemImage(name) {
  return itemImages[name] || ''
}

onMounted(async () => {
  try {
    const [pts, mallItems, mallRecords] = await Promise.allSettled([
      getMyPoints(), getMallItems(), getExchangeRecords()
    ])
    if (pts.status === 'fulfilled' && pts.value.success) myPoints.value = pts.value.data.points || 0
    if (mallItems.status === 'fulfilled' && mallItems.value.success) {
      items.value = (mallItems.value.data || []).length ? (mallItems.value.data || []) : fallbackItems.map(item => ({ ...item }))
    } else {
      items.value = fallbackItems.map(item => ({ ...item }))
    }
    if (mallRecords.status === 'fulfilled' && mallRecords.value.success) records.value = mallRecords.value.data || []
  } catch (e) {
    items.value = fallbackItems.map(item => ({ ...item }))
    console.error('加载商城失败', e)
  }
})

async function handleExchange(item) {
  msg.value = ''
  if (item.localDemo) {
    if (myPoints.value < item.points || item.stock <= 0) {
      msg.value = '积分不足或商品已售罄'
      msgOk.value = false
      return
    }
    myPoints.value -= item.points
    item.stock -= 1
    records.value.unshift({ id: Date.now(), itemName: item.name, status: 'COMPLETED', points: item.points })
    msg.value = '兑换成功!'
    msgOk.value = true
    return
  }
  try {
    const res = await exchangeMallItem(item.id)
    if (res.success) {
      msg.value = '兑换成功!'
      msgOk.value = true
      myPoints.value -= item.points
      const itemsRes = await getMallItems()
      if (itemsRes.success) items.value = (itemsRes.data || []).length ? (itemsRes.data || []) : fallbackItems.map(i => ({ ...i }))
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
.item-image { width: 100%; height: 160px; object-fit: cover; border-radius: var(--radius-sm); margin-bottom: 12px; display: block; background: var(--color-border-light); }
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
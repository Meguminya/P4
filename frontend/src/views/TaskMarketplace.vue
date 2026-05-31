<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="sidebar-brand">
        <div class="brand-icon">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">directions_run</span>
        </div>
        <div>
          <h1 class="sidebar-title">健行无忧</h1>
          <p class="sidebar-sub">Kinetic Archive</p>
        </div>
      </div>
      <nav class="sidebar-nav">
        <a class="nav-item" href="#">
          <span class="material-symbols-outlined">dashboard</span>
          <span>工作台</span>
        </a>
        <a class="nav-item active" href="#">
          <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1">explore</span>
          <span>任务广场</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/tasks/new')">
          <span class="material-symbols-outlined">add_circle</span>
          <span>发布任务</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/orders')">
          <span class="material-symbols-outlined">receipt_long</span>
          <span>我的订单</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/coach/apply')">
          <span class="material-symbols-outlined">fitness_center</span>
          <span>申请教练</span>
        </a>
        <a class="nav-item" href="#" @click.prevent="$router.push('/coach/orders')">
          <span class="material-symbols-outlined">assignment</span>
          <span>我的接单</span>
        </a>
      </nav>
      <div class="sidebar-footer">
        <a class="nav-item logout" href="#" @click.prevent="handleLogout">
          <span class="material-symbols-outlined">logout</span>
          <span>退出登录</span>
        </a>
      </div>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <h2 class="topbar-title">任务广场</h2>
        </div>
        <div class="topbar-right">
          <div class="search-box">
            <span class="material-symbols-outlined search-icon">search</span>
            <input class="search-input" placeholder="搜索任务或发布者..." type="text" />
          </div>
          <div class="user-info">
            <div class="user-avatar">{{ username.charAt(0).toUpperCase() }}</div>
            <div class="user-detail">
              <span class="user-name">{{ username }}</span>
            </div>
          </div>
        </div>
      </header>
      <main class="content">
        <section class="filter-bar">
          <div class="filter-tabs">
            <button class="filter-tab" @click="filterStatus = ''; loadTasks()">全部任务</button>
            <button class="filter-tab active" @click="filterStatus = 'OPEN'; loadTasks()">开放中</button>
            <button class="filter-tab" @click="filterStatus = 'IN_PROGRESS'; loadTasks()">进行中</button>
          </div>
          <button class="refresh-btn" @click="loadTasks" :class="{ spinning: loading }">
            <span class="material-symbols-outlined">refresh</span>
          </button>
        </section>
        <div v-if="loading" class="empty-state">
          <span class="material-symbols-outlined empty-icon">hourglass_top</span>
          <p>加载中...</p>
        </div>
        <div v-else-if="tasks.length === 0" class="empty-state">
          <span class="material-symbols-outlined empty-icon">task_alt</span>
          <p>暂无任务</p>
          <button class="create-btn" @click="$router.push('/tasks/new')">发布第一个任务</button>
        </div>
        <div v-else class="task-grid">
          <div v-for="task in filteredTasks" :key="task.id" class="task-card" @click="$router.push(`/tasks/${task.id}`)">
            <div class="card-header">
              <span class="card-badge" :class="task.type === 'CHARITY_WORK' ? 'badge-welfare' : 'badge-paid'">
                {{ task.type === 'FITNESS_GUIDE' ? '付费指导' : '公益服务' }}
              </span>
            </div>
            <h3 class="card-title">{{ task.title }}</h3>
            <p class="card-desc">{{ task.description || '暂无描述' }}</p>
            <div class="card-publisher">
              <div class="pub-avatar">{{ (task.publisherName || '?').charAt(0).toUpperCase() }}</div>
              <div class="pub-info">
                <span class="pub-name">{{ task.publisherName || '未知用户' }}</span>
                <span class="pub-time">{{ task.createdAt ? task.createdAt.substring(0, 10) : '' }}</span>
              </div>
            </div>
            <div class="card-footer">
              <div class="card-price" v-if="task.budget">
                <span class="price-label">报酬</span>
                <span class="price-value">¥{{ task.budget }}</span>
              </div>
              <div class="card-location" v-if="task.location">
                <span class="material-symbols-outlined">location_on</span>
                {{ task.location }}
              </div>
            </div>
          </div>
        </div>
      </main>
      <button class="fab" @click="$router.push('/tasks/new')">
        <span class="material-symbols-outlined">add</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTasks } from '../api/index'

const router = useRouter()
const tasks = ref([])
const loading = ref(true)
const filterStatus = ref('OPEN')
const username = ref(localStorage.getItem('token') ? '用户' : '')

const filteredTasks = computed(() => {
  if (!filterStatus.value) return tasks.value
  return tasks.value.filter(t => t.status === filterStatus.value)
})

const loadTasks = async () => {
  loading.value = true
  try {
    const params = { size: 50 }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    const res = await getTasks(params)
    tasks.value = (res.success ? res.data : []) || []
    if (!res.success) {
      console.error('获取任务列表失败:', res.message)
    }
  } catch (e) {
    console.error('获取任务列表失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadTasks()
})

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  router.push('/login')
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 260px; background: #f2f4f6; display: flex; flex-direction: column;
  padding: 32px 16px; position: fixed; top: 0; left: 0; height: 100vh; z-index: 50;
}
.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 0 8px; margin-bottom: 40px; }
.brand-icon {
  width: 44px; height: 44px; background: #0052cb; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; color: #fff;
}
.sidebar-title { font-size: 22px; font-weight: 900; color: #0052cb; letter-spacing: -0.02em; line-height: 1; }
.sidebar-sub { font-size: 10px; color: #727787; text-transform: uppercase; letter-spacing: 0.1em; }
.sidebar-nav { flex: 1; display: flex; flex-direction: column; gap: 4px; }
.nav-item {
  display: flex; align-items: center; gap: 12px; padding: 14px 16px; border-radius: 12px;
  color: #424655; text-decoration: none; font-size: 14px; transition: all 0.15s; cursor: pointer;
}
.nav-item:hover { background: #e6e8ea; color: #191c1e; }
.nav-item.active { background: #0052cb; color: #fff; font-weight: 700; box-shadow: 0 4px 12px rgba(0,82,203,0.2); }
.nav-item.logout { margin-top: 8px; color: #ba1a1a; }
.nav-item.logout:hover { background: rgba(186,26,26,0.08); }
.main-area { margin-left: 260px; flex: 1; display: flex; flex-direction: column; min-height: 100vh; }
.topbar {
  display: flex; justify-content: space-between; align-items: center; padding: 20px 40px;
  background: rgba(247,249,251,0.9); backdrop-filter: blur(12px); position: sticky; top: 0; z-index: 40;
}
.topbar-title { font-size: 22px; font-weight: 700; }
.topbar-right { display: flex; align-items: center; gap: 24px; }
.search-box {
  display: flex; align-items: center; gap: 8px; background: #f2f4f6;
  border-radius: 24px; padding: 8px 16px; width: 240px;
}
.search-icon { color: #727787; font-size: 20px; }
.search-input { border: none; background: none; font-family: 'Lexend', sans-serif; font-size: 14px; outline: none; flex: 1; color: #191c1e; }
.user-info { display: flex; align-items: center; gap: 12px; }
.user-avatar {
  width: 40px; height: 40px; border-radius: 50%; background: #dae2ff; color: #0052cb;
  display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 16px;
}
.user-detail { display: flex; flex-direction: column; }
.user-name { font-size: 14px; font-weight: 600; }
.content { flex: 1; padding: 24px 40px 80px; }
.filter-bar { margin-bottom: 24px; display: flex; align-items: center; gap: 12px; }
.filter-tabs { display: flex; gap: 8px; background: #f2f4f6; padding: 4px; border-radius: 12px; display: inline-flex; }
.refresh-btn {
  display: flex; align-items: center; justify-content: center; width: 36px; height: 36px;
  border-radius: 50%; border: none; background: #f2f4f6; cursor: pointer; transition: all 0.3s;
}
.refresh-btn:hover { background: #e6e8ea; }
.refresh-btn.spinning .material-symbols-outlined { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.filter-tab {
  padding: 10px 24px; border-radius: 8px; border: none; font-family: 'Lexend', sans-serif;
  font-size: 14px; font-weight: 500; color: #424655; cursor: pointer; transition: all 0.15s; background: transparent;
}
.filter-tab.active { background: #fff; color: #0052cb; font-weight: 700; box-shadow: 0 1px 3px rgba(0,0,0,0.08); }
.task-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 20px; }
.task-card {
  background: #fff; border-radius: 16px; padding: 24px; cursor: pointer;
  transition: all 0.2s; border: 1px solid transparent;
}
.task-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.06); border-color: rgba(0,82,203,0.15); }
.card-header { margin-bottom: 12px; }
.card-badge {
  display: inline-block; padding: 4px 14px; border-radius: 20px; font-size: 11px; font-weight: 700; letter-spacing: 0.05em;
}
.badge-paid { background: #dae2ff; color: #0040a1; }
.badge-welfare { background: rgba(0,132,90,0.1); color: #005236; }
.card-title { font-size: 18px; font-weight: 800; margin-bottom: 8px; line-height: 1.3; }
.card-desc { font-size: 14px; color: #424655; line-height: 1.5; margin-bottom: 16px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.card-publisher { display: flex; align-items: center; gap: 10px; padding: 12px; background: #f7f9fb; border-radius: 12px; margin-bottom: 12px; }
.pub-avatar {
  width: 36px; height: 36px; border-radius: 50%; background: #0052cb; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 14px;
}
.pub-info { display: flex; flex-direction: column; }
.pub-name { font-size: 13px; font-weight: 600; }
.pub-time { font-size: 11px; color: #727787; }
.card-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 12px; border-top: 1px solid #eceef0; }
.card-price { display: flex; flex-direction: column; }
.price-label { font-size: 10px; color: #727787; text-transform: uppercase; font-weight: 700; letter-spacing: 0.05em; }
.price-value { font-size: 22px; font-weight: 900; color: #0052cb; }
.card-location { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #727787; }
.card-location .material-symbols-outlined { font-size: 16px; }
.empty-state { text-align: center; padding: 80px 20px; color: #727787; }
.empty-icon { font-size: 64px; margin-bottom: 16px; }
.empty-state p { font-size: 16px; margin-bottom: 16px; }
.create-btn {
  padding: 12px 32px; background: #0052cb; color: #fff; border: none; border-radius: 12px;
  font-family: 'Plus Jakarta Sans', sans-serif; font-size: 15px; font-weight: 700; cursor: pointer;
}
.fab {
  position: fixed; bottom: 32px; right: 32px; width: 56px; height: 56px;
  background: #0052cb; color: #fff; border: none; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; cursor: pointer;
  box-shadow: 0 4px 16px rgba(0,82,203,0.3); transition: all 0.2s; z-index: 30;
}
.fab:hover { transform: scale(1.1); }
.fab .material-symbols-outlined { font-size: 28px; }
</style>

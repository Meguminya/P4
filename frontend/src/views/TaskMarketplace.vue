<template>
  <AppLayout title="任务广场" contentClass="marketplace-content" @task-created="loadTasks">
    <template #topbar-right>
      <div class="search-box">
        <span class="material-symbols-outlined search-icon" aria-hidden="true">search</span>
        <input v-model="searchQuery" class="search-input" placeholder="搜索任务或发布者..." type="text" />
      </div>
      <div class="user-info" @click="$router.push('/profile')" role="button" tabindex="0" @keydown.enter="$router.push('/profile')" aria-label="个人中心">
        <div class="user-avatar">
          <img v-if="userAvatar" :src="userAvatar" class="avatar-img" />
          <span v-else>{{ username.charAt(0).toUpperCase() }}</span>
        </div>
        <span class="user-name">{{ username }}</span>
      </div>
    </template>

    <section class="filter-bar">
      <div class="filter-tabs">
        <button
          v-for="tab in filterTabs" :key="tab.value"
          class="filter-tab" :class="{ active: filterStatus === tab.value }"
          @click="filterStatus = tab.value; loadTasks()"
        >{{ tab.label }}</button>
      </div>
      <button class="refresh-btn" @click="loadTasks" :class="{ spinning: loading }" aria-label="刷新任务列表">
        <span class="material-symbols-outlined" aria-hidden="true">refresh</span>
      </button>
    </section>

    <div v-if="loading" class="loading-state">
      <div v-for="n in 3" :key="n" class="skeleton-card">
        <div class="skeleton-line skeleton-badge"></div>
        <div class="skeleton-line skeleton-title"></div>
        <div class="skeleton-line skeleton-desc"></div>
        <div class="skeleton-line skeleton-desc short"></div>
        <div class="skeleton-line skeleton-meta"></div>
      </div>
    </div>

    <div v-else-if="filteredTasks.length === 0" class="empty-state">
      <span class="material-symbols-outlined empty-icon" aria-hidden="true">task_alt</span>
      <p>{{ tasks.length === 0 ? '暂无任务' : '没有匹配的任务' }}</p>
      <button v-if="tasks.length === 0" class="create-btn" @click="openTaskModal">发布第一个任务</button>
    </div>

    <div v-else class="task-grid">
      <div
        v-for="task in filteredTasks" :key="task.id"
        class="task-card"
        role="button"
        tabindex="0"
        :aria-label="'查看任务：' + task.title"
        @click="$router.push(`/tasks/${task.id}`)"
        @keydown.enter="$router.push(`/tasks/${task.id}`)"
        @keydown.space.prevent="$router.push(`/tasks/${task.id}`)"
      >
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
            <span class="material-symbols-outlined" aria-hidden="true">location_on</span>
            {{ task.location }}
          </div>
        </div>
      </div>
    </div>

    <button class="fab" @click="openTaskModal" aria-label="发布新任务">
      <span class="material-symbols-outlined" aria-hidden="true">add</span>
    </button>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getTasks } from '../api/index'
import AppLayout from '../components/AppLayout.vue'
import { useTaskModal } from '../composables/useTaskModal'

const { openTaskModal } = useTaskModal()

const tasks = ref([])
const loading = ref(true)
const filterStatus = ref('OPEN')
const searchQuery = ref('')
const username = ref(localStorage.getItem('username') || '用户')
const userAvatar = ref(localStorage.getItem('avatarPreview') || '')

const filterTabs = [
  { label: '全部任务', value: '' },
  { label: '开放中', value: 'OPEN' },
  { label: '进行中', value: 'IN_PROGRESS' },
]

const filteredTasks = computed(() => {
  let list = tasks.value
  if (filterStatus.value) {
    list = list.filter(t => t.status === filterStatus.value)
  }
  const q = searchQuery.value.trim().toLowerCase()
  if (q) {
    list = list.filter(t =>
      t.title.toLowerCase().includes(q) ||
      (t.publisherName || '').toLowerCase().includes(q)
    )
  }
  return list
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
  } catch (e) {
    console.error('获取任务列表失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadTasks()
})
</script>

<style scoped>
.marketplace-content { padding: 24px 40px 80px; max-width: 1200px; }

.search-box {
  display: flex; align-items: center; gap: 8px;
  background: var(--color-surface-hover); border-radius: var(--radius-pill);
  padding: 8px 16px; width: 240px;
}
.search-icon { color: var(--color-ink-muted); font-size: 20px; }
.search-input {
  border: none; background: none; font-family: var(--font-family);
  font-size: var(--font-size-base); outline: none; flex: 1; color: var(--color-ink);
}

.user-info {
  display: flex; align-items: center; gap: 10px; cursor: pointer;
  padding: 4px; border-radius: var(--radius-md);
}
.user-info:hover { background: var(--color-primary-ghost); }
.user-avatar {
  width: 40px; height: 40px; border-radius: 50%;
  background: var(--gradient-primary); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: var(--font-weight-bold); font-size: 16px; overflow: hidden;
}
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.user-name { font-size: var(--font-size-base); font-weight: var(--font-weight-semibold); }

.filter-bar {
  margin-bottom: 24px; display: flex; align-items: center; gap: 12px;
}
.filter-tabs {
  display: flex; gap: 8px; background: var(--color-surface-hover);
  padding: 4px; border-radius: var(--radius-lg);
}
.filter-tab {
  padding: 10px 24px; border-radius: var(--radius-sm); border: none;
  font-family: var(--font-family); font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium); color: var(--color-ink-secondary);
  cursor: pointer; transition: background var(--transition-fast); background: transparent;
}
.filter-tab.active {
  background: var(--color-surface); color: var(--color-primary);
  font-weight: var(--font-weight-bold); box-shadow: var(--shadow-sm);
}
.refresh-btn {
  display: flex; align-items: center; justify-content: center;
  width: 36px; height: 36px; border-radius: 50%; border: none;
  background: var(--color-surface-hover); cursor: pointer;
  transition: background var(--transition-base);
}
.refresh-btn:hover { background: var(--color-sidebar-hover); }
.refresh-btn.spinning .material-symbols-outlined {
  animation: spin 1s linear infinite;
}
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}
.task-card {
  background: var(--color-surface); border-radius: var(--radius-md);
  padding: 24px; cursor: pointer; transition: box-shadow var(--transition-fast);
  outline: none;
}
.task-card:hover { box-shadow: var(--shadow-md); }
.task-card:focus-visible { box-shadow: 0 0 0 2px var(--color-primary); }

.card-header { margin-bottom: 12px; }
.card-badge {
  display: inline-block; padding: 4px 14px; border-radius: 20px;
  font-size: var(--font-size-xs); font-weight: var(--font-weight-bold);
  letter-spacing: 0.05em;
}
.badge-paid { background: var(--color-paid-bg); color: var(--color-paid); }
.badge-welfare { background: var(--color-charity-bg); color: var(--color-charity); }

.card-title {
  font-size: var(--font-size-lg); font-weight: var(--font-weight-extrabold);
  margin-bottom: 8px; line-height: 1.3;
}
.card-desc {
  font-size: var(--font-size-base); color: var(--color-ink-secondary);
  line-height: 1.5; margin-bottom: 16px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.card-publisher {
  display: flex; align-items: center; gap: 10px; padding: 12px;
  background: var(--color-bg); border-radius: var(--radius-lg); margin-bottom: 12px;
}
.pub-avatar {
  width: 36px; height: 36px; border-radius: 50%;
  background: var(--color-primary); color: var(--color-surface);
  display: flex; align-items: center; justify-content: center;
  font-weight: var(--font-weight-bold); font-size: 14px;
}
.pub-info { display: flex; flex-direction: column; }
.pub-name { font-size: var(--font-size-sm); font-weight: var(--font-weight-semibold); }
.pub-time { font-size: var(--font-size-xs); color: var(--color-ink-muted); }

.card-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding-top: 12px; border-top: 1px solid var(--color-border-light);
}
.card-price { display: flex; flex-direction: column; }
.price-label {
  font-size: var(--font-size-xs); color: var(--color-ink-muted);
  text-transform: uppercase; font-weight: var(--font-weight-bold);
  letter-spacing: 0.05em;
}
.price-value {
  font-size: 22px; font-weight: var(--font-weight-black);
  color: var(--color-primary);
}
.card-location {
  display: flex; align-items: center; gap: 4px;
  font-size: var(--font-size-sm); color: var(--color-ink-muted);
}
.card-location .material-symbols-outlined { font-size: 16px; }

.empty-state { text-align: center; padding: 80px 20px; color: var(--color-ink-muted); }
.empty-icon { font-size: 64px; margin-bottom: 16px; display: block; }
.empty-state p { font-size: var(--font-size-md); margin-bottom: 16px; }
.create-btn {
  padding: 12px 32px; background: var(--color-primary); color: var(--color-surface);
  border: none; border-radius: var(--radius-md);
  font-family: var(--font-family); font-size: 15px;
  font-weight: var(--font-weight-bold); cursor: pointer;
}

.loading-state {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}
.skeleton-card {
  background: var(--color-surface); border-radius: var(--radius-md);
  padding: 24px;
}
.skeleton-line {
  height: 14px; background: linear-gradient(90deg, var(--color-border-light) 25%, var(--color-surface-hover) 50%, var(--color-border-light) 75%);
  background-size: 200% 100%; animation: shimmer 1.5s infinite;
  border-radius: 4px; margin-bottom: 12px;
}
.skeleton-badge { width: 80px; height: 24px; border-radius: 20px; }
.skeleton-title { width: 70%; height: 20px; }
.skeleton-desc { width: 100%; }
.skeleton-desc.short { width: 50%; }
.skeleton-meta { width: 40%; height: 36px; border-radius: 12px; margin-top: 16px; }
@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

.fab {
  position: fixed; bottom: 32px; right: 32px;
  width: 56px; height: 56px; background: var(--gradient-primary);
  color: var(--color-surface); border: none; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; cursor: pointer;
  box-shadow: 0 4px 20px rgba(249,115,22,0.35);
  transition: transform var(--transition-base), box-shadow var(--transition-base);
  z-index: var(--z-dropdown);
}
.fab:hover { transform: scale(1.08); box-shadow: 0 6px 24px rgba(249,115,22,0.45); }
.fab:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 2px; }
.fab .material-symbols-outlined { font-size: 28px; }

@media (max-width: 768px) {
  .marketplace-content { padding: 20px 16px 80px; }
  .search-box { width: 160px; }
  .user-name { display: none; }
  .task-grid { grid-template-columns: 1fr; }
  .loading-state { grid-template-columns: 1fr; }
  .filter-tab { padding: 8px 16px; font-size: 13px; }
  .fab { bottom: 20px; right: 20px; width: 48px; height: 48px; }
}
</style>
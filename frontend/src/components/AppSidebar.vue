<template>
  <aside class="sidebar" :class="{ 'sidebar-open': isOpen }" aria-label="主导航">
    <div class="sidebar-brand">
      <div class="brand-icon">
        <span class="material-symbols-outlined" style="font-variation-settings:'FILL'1" aria-hidden="true">directions_run</span>
      </div>
      <div>
        <h1 class="sidebar-title">健行无忧</h1>
        <p class="sidebar-sub">Kinetic Archive</p>
      </div>
    </div>

    <div class="sidebar-user">
      <div class="sidebar-avatar">
        <img v-if="userAvatar" :src="userAvatar" class="sidebar-avatar-img" />
        <span v-else class="sidebar-avatar-letter">{{ username.charAt(0).toUpperCase() }}</span>
      </div>
      <div class="sidebar-user-info">
        <span class="sidebar-username">{{ username }}</span>
        <span class="sidebar-role">{{ roleLabel }}</span>
      </div>
    </div>

    <nav class="sidebar-nav">
      <template v-for="item in visibleNavItems" :key="item.label">
        <a v-if="item.action === 'taskModal'"
          class="nav-item" :class="{ active: showTaskModal }"
          href="#" @click.prevent="openTaskModal(); $emit('navigate')"
          role="button">
          <span class="material-symbols-outlined" aria-hidden="true">{{ item.icon }}</span>
          <span>{{ item.label }}</span>
        </a>
        <router-link v-else
          class="nav-item" :class="{ active: route.path === item.path }"
          :to="item.path" @click="$emit('navigate')">
          <span class="material-symbols-outlined" aria-hidden="true">{{ item.icon }}</span>
          <span>{{ item.label }}</span>
        </router-link>
      </template>
    </nav>
    <div class="sidebar-footer">
      <a class="nav-item logout" href="#" @click.prevent="handleLogout" role="button">
        <span class="material-symbols-outlined" aria-hidden="true">logout</span>
        <span>退出登录</span>
      </a>
    </div>
  </aside>
</template>

<script setup>
/* global defineProps, defineEmits */
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTaskModal } from '../composables/useTaskModal'

defineProps({ isOpen: { type: Boolean, default: false } })
defineEmits(['navigate'])

const route = useRoute()
const router = useRouter()
const { openTaskModal, showTaskModal } = useTaskModal()

const role = computed(() => localStorage.getItem('userRole') || '')
const username = ref(localStorage.getItem('username') || '用户')
const userAvatar = ref(localStorage.getItem('avatarPreview') || '')

watch(() => localStorage.getItem('avatarPreview'), (val) => {
  userAvatar.value = val || ''
})

const roleLabel = computed(() => {
  const r = role.value
  if (r === 'ADMIN') return '管理员'
  if (r === 'COACH') return '教练'
  return '普通用户'
})

const allNavItems = [
  { path: '/', icon: 'explore', label: '任务广场' },
  { path: null, icon: 'add_circle', label: '发布任务', action: 'taskModal' },
  { path: '/orders', icon: 'receipt_long', label: '我的订单' },
  { path: '/coach/orders', icon: 'assignment', label: '我的接单', role: 'COACH' },
  { path: '/coach/apply', icon: 'fitness_center', label: '申请教练' },
  { path: '/reviews', icon: 'reviews', label: '评价记录' },
  { path: '/points', icon: 'stars', label: '积分中心' },
  { path: '/mall', icon: 'storefront', label: '积分商城' },
  { path: '/coach/revenue', icon: 'payments', label: '收益管理', role: 'COACH' },
  { path: '/admin', icon: 'admin_panel_settings', label: '管理后台', role: 'ADMIN' },
  { path: '/profile', icon: 'person', label: '个人中心' },
]

const visibleNavItems = computed(() => {
  return allNavItems.filter(item => {
    if (item.role === 'COACH' && role.value !== 'COACH' && role.value !== 'ADMIN') return false
    if (item.role === 'ADMIN' && role.value !== 'ADMIN') return false
    if (item.action === 'taskModal') return true
    if (!item.role) return true
    return role.value === item.role || role.value === 'ADMIN'
  })
})

function handleLogout() {
  const keysToRemove = [
    'token', 'userId', 'userRole', 'username',
    'avatarPreview', 'profilePhone', 'profileEmail', 'profileBio'
  ]
  keysToRemove.forEach(k => localStorage.removeItem(k))
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: var(--sidebar-width); background: var(--color-sidebar); display: flex;
  flex-direction: column; padding: 32px 16px; position: fixed; top: 0; left: 0;
  height: 100vh; z-index: var(--z-sidebar); overflow-y: auto;
  transition: transform var(--transition-sidebar);
}
.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 0 8px; margin-bottom: 24px; }
.brand-icon {
  width: 44px; height: 44px; background: var(--gradient-primary); border-radius: var(--radius-md);
  display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0;
}
.sidebar-title {
  font-size: var(--font-size-xl); font-weight: var(--font-weight-black);
  color: #fff; letter-spacing: -0.02em; line-height: 1;
}
.sidebar-sub {
  font-size: 10px; color: var(--color-ink-muted); text-transform: uppercase;
  letter-spacing: 0.1em;
}

.sidebar-user {
  display: flex; align-items: center; gap: 12px; padding: 12px 8px;
  margin-bottom: 20px; border-radius: var(--radius-md);
  background: var(--color-sidebar-hover);
}
.sidebar-avatar {
  width: 40px; height: 40px; border-radius: 50%; flex-shrink: 0;
  background: var(--gradient-primary); display: flex; align-items: center; justify-content: center;
  overflow: hidden;
}
.sidebar-avatar-letter { color: #fff; font-size: 16px; font-weight: var(--font-weight-bold); }
.sidebar-avatar-img { width: 100%; height: 100%; object-fit: cover; }
.sidebar-user-info { display: flex; flex-direction: column; min-width: 0; }
.sidebar-username { color: #fff; font-size: var(--font-size-base); font-weight: var(--font-weight-semibold); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sidebar-role { color: var(--color-ink-muted); font-size: var(--font-size-xs); }

.sidebar-nav { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.nav-item {
  display: flex; align-items: center; gap: 12px; padding: 12px 14px; border-radius: var(--radius-sm);
  color: var(--color-sidebar-text); text-decoration: none;
  font-size: var(--font-size-base); transition: all var(--transition-fast); cursor: pointer;
}
.nav-item:hover { background: var(--color-sidebar-hover); color: #fff; }
.nav-item.active { background: var(--gradient-primary); color: #fff; font-weight: var(--font-weight-bold); box-shadow: var(--shadow-md); }
.nav-item:focus-visible { outline: 2px solid var(--color-primary); outline-offset: -2px; }
.nav-item.logout { margin-top: 8px; color: var(--color-error); }
.nav-item.logout:hover { background: rgba(239,68,68,0.12); }

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
  }
  .sidebar.sidebar-open {
    transform: translateX(0);
  }
}
</style>
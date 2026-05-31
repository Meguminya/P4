<template>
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
      <a class="nav-item" :class="{ active: $route.path === '/' }" href="#" @click.prevent="$router.push('/')">
        <span class="material-symbols-outlined">explore</span>
        <span>任务广场</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/tasks/new' }" href="#" @click.prevent="$router.push('/tasks/new')">
        <span class="material-symbols-outlined">add_circle</span>
        <span>发布任务</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/orders' }" href="#" @click.prevent="$router.push('/orders')">
        <span class="material-symbols-outlined">receipt_long</span>
        <span>我的订单</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/coach/orders' }" href="#" @click.prevent="$router.push('/coach/orders')">
        <span class="material-symbols-outlined">assignment</span>
        <span>我的接单</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/coach/apply' }" href="#" @click.prevent="$router.push('/coach/apply')">
        <span class="material-symbols-outlined">fitness_center</span>
        <span>申请教练</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/reviews' }" href="#" @click.prevent="$router.push('/reviews')">
        <span class="material-symbols-outlined">reviews</span>
        <span>评价记录</span>
      </a>
      <a class="nav-item" :class="{ active: $route.path === '/profile' }" href="#" @click.prevent="$router.push('/profile')">
        <span class="material-symbols-outlined">person</span>
        <span>个人中心</span>
      </a>
    </nav>
    <div class="sidebar-footer">
      <a class="nav-item logout" href="#" @click.prevent="handleLogout">
        <span class="material-symbols-outlined">logout</span>
        <span>退出登录</span>
      </a>
    </div>
  </aside>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('userRole')
  router.push('/login')
}
</script>

<style scoped>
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
</style>
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Marketplace', component: () => import('../views/TaskMarketplace.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/LoginView.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/RegisterView.vue') },
  { path: '/tasks/new', name: 'TaskCreate', component: () => import('../views/TaskCreate.vue') },
  { path: '/tasks/:id', name: 'TaskDetail', component: () => import('../views/TaskDetail.vue') },
  { path: '/orders', name: 'UserOrders', component: () => import('../views/UserOrders.vue') },
  { path: '/coach/apply', name: 'CoachRegister', component: () => import('../views/CoachRegister.vue') },
  { path: '/coach/orders', name: 'CoachOrders', component: () => import('../views/CoachOrders.vue') },
  { path: '/reviews', name: 'Reviews', component: () => import('../views/ReviewPage.vue') },
  { path: '/profile', name: 'ProfilePage', component: () => import('../views/ProfilePage.vue') },
  { path: '/points', name: 'PointsPage', component: () => import('../views/PointsPage.vue') },
  { path: '/mall', name: 'MallPage', component: () => import('../views/MallPage.vue') },
  { path: '/coach/revenue', name: 'CoachRevenue', component: () => import('../views/CoachRevenue.vue') },
  { path: '/admin', name: 'AdminPage', component: () => import('../views/AdminPage.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const publicPages = ['/login', '/register']
  const authRequired = !publicPages.includes(to.path)
  const isLoggedIn = !!localStorage.getItem('token')
  if (authRequired && !isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  if (to.path === '/admin') {
    const role = localStorage.getItem('userRole')
    if (role !== 'ADMIN') {
      return next({ path: '/' })
    }
  }
  next()
})

export default router
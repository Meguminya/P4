import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Marketplace', component: () => import('../views/TaskMarketplace.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/LoginView.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/RegisterView.vue') },
  { path: '/tasks/new', name: 'TaskCreate', component: () => import('../views/TaskCreate.vue') },
  { path: '/tasks/:id', name: 'TaskDetail', component: () => import('../views/TaskDetail.vue') },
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
    return next('/login')
  }
  next()
})

export default router
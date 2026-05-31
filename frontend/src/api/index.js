import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export function login(username, password) {
  return api.post('/auth/login', { username, password })
}

export function register(data) {
  return api.post('/auth/register', data)
}

export function getTasks(params) {
  return api.get('/tasks', { params })
}

export function getTaskById(id) {
  return api.get(`/tasks/${id}`)
}

export function createTask(data) {
  return api.post('/tasks', data, {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getMyTasks() {
  return api.get('/tasks/my', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function applyCoach(data) {
  return api.post('/coaches/apply', data, {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getCoachProfile() {
  return api.get('/coaches/profile', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function createOrder(taskId) {
  return api.post('/order', null, {
    params: { taskId },
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getPublishedOrders() {
  return api.get('/order/published', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function completeOrder(id) {
  return api.put(`/order/${id}/complete`, null, {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getMyOrders() {
  return api.get('/order/my', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function createReview(data) {
  return api.post('/reviews', data, {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getOrderReviews(orderId) {
  return api.get(`/reviews/order/${orderId}`)
}

export function getMyReviews() {
  return api.get('/reviews/my', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getMyPoints() {
  return api.get('/points', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getPointsHistory() {
  return api.get('/points/records', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getMallItems() {
  return api.get('/mall/items')
}

export function exchangeMallItem(itemId) {
  return api.post('/mall/exchange', null, {
    params: { itemId },
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getExchangeRecords() {
  return api.get('/mall/records', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getCoachRevenueSummary() {
  return api.get('/coach/revenue/summary', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getCoachRevenueRecords() {
  return api.get('/coach/revenue/records', {
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getAdminStats() {
  return api.get('/admin/stats')
}

export function getAdminUsers() {
  return api.get('/admin/users')
}

export function getAdminTasks(status) {
  return api.get('/admin/tasks', { params: status ? { status } : {} })
}

export function approveTask(taskId) {
  return api.put(`/admin/tasks/${taskId}/approve`)
}

export function rejectTask(taskId, reason) {
  return api.put(`/admin/tasks/${taskId}/reject`, null, { params: { reason } })
}

export function enableUser(userId) {
  return api.put(`/admin/users/${userId}/enable`)
}

export function disableUser(userId) {
  return api.put(`/admin/users/${userId}/disable`)
}

export default api
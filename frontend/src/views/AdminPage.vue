<template>
  <AppLayout title="管理后台" contentClass="admin-content">
    <div class="admin-banner">
      <span class="material-symbols-outlined banner-icon" aria-hidden="true">admin_panel_settings</span>
      <div>
        <h2 class="banner-title">管理员控制台</h2>
        <p class="banner-desc">管理用户、审核任务、监控平台运行状态</p>
      </div>
    </div>

    <div class="stats-row">
      <div class="stat-box stat-users">
        <span class="material-symbols-outlined stat-icon" aria-hidden="true">group</span>
        <div class="s-num">{{ stats.userCount }}</div>
        <div class="s-label">注册用户</div>
      </div>
      <div class="stat-box stat-tasks">
        <span class="material-symbols-outlined stat-icon" aria-hidden="true">task_alt</span>
        <div class="s-num">{{ stats.taskCount }}</div>
        <div class="s-label">任务总数</div>
      </div>
      <div class="stat-box stat-orders">
        <span class="material-symbols-outlined stat-icon" aria-hidden="true">receipt_long</span>
        <div class="s-num">{{ stats.orderCount }}</div>
        <div class="s-label">订单总数</div>
      </div>
      <div class="stat-box stat-pending">
        <span class="material-symbols-outlined stat-icon" aria-hidden="true">pending_actions</span>
        <div class="s-num">{{ pendingCount }}</div>
        <div class="s-label">待审核</div>
      </div>
    </div>

    <div class="admin-tabs">
      <button v-for="t in adminTabs" :key="t.key"
        class="admin-tab" :class="{ active: activeAdminTab === t.key }"
        @click="activeAdminTab = t.key">{{ t.label }}</button>
    </div>

    <div v-if="activeAdminTab === 'tasks'" class="panel">
      <div class="panel-header">
        <h3>任务审核</h3>
        <select v-model="taskFilter" class="panel-filter" @change="loadTasks">
          <option value="">全部状态</option>
          <option value="PENDING_REVIEW">待审核</option>
          <option value="APPROVED">已通过</option>
          <option value="REJECTED">已驳回</option>
          <option value="OPEN">开放中</option>
          <option value="IN_PROGRESS">进行中</option>
          <option value="COMPLETED">已完成</option>
        </select>
      </div>
      <div v-if="taskLoading" class="loading-hint">加载中...</div>
      <div v-else-if="tasks.length === 0" class="empty-hint">暂无任务数据</div>
      <div v-else class="data-table">
        <div class="table-head">
          <span class="col-title">标题</span>
          <span class="col-type">类型</span>
          <span class="col-status">状态</span>
          <span class="col-action">操作</span>
        </div>
        <div v-for="t in tasks" :key="t.id" class="table-row">
          <span class="col-title">{{ t.title }}</span>
          <span class="col-type">
            <span class="type-badge" :class="t.type === 'FITNESS_GUIDE' ? 'badge-paid' : 'badge-charity'">
              {{ t.type === 'FITNESS_GUIDE' ? '付费' : '公益' }}
            </span>
          </span>
          <span class="col-status">
            <span class="status-badge" :class="'status-' + (t.status || '').toLowerCase()">
              {{ statusLabels[t.status] || t.status }}
            </span>
          </span>
          <span class="col-action">
            <template v-if="t.status === 'PENDING_REVIEW'">
              <button class="action-btn approve" @click="handleApprove(t.id)" :disabled="actionLoading[t.id]">
                {{ actionLoading[t.id] ? '...' : '通过' }}
              </button>
              <button class="action-btn reject" @click="openRejectModal(t)" :disabled="actionLoading[t.id]">驳回</button>
            </template>
            <span v-else class="action-done">—</span>
          </span>
        </div>
      </div>
    </div>

    <div v-if="activeAdminTab === 'users'" class="panel">
      <div class="panel-header">
        <h3>用户管理</h3>
      </div>
      <div v-if="userLoading" class="loading-hint">加载中...</div>
      <div v-else-if="users.length === 0" class="empty-hint">暂无用户数据</div>
      <div v-else class="data-table">
        <div class="table-head">
          <span class="col-uname">用户名</span>
          <span class="col-email">邮箱</span>
          <span class="col-pts">积分</span>
          <span class="col-stat">状态</span>
          <span class="col-action">操作</span>
        </div>
        <div v-for="u in users" :key="u.id" class="table-row">
          <span class="col-uname">{{ u.username }}</span>
          <span class="col-email">{{ u.email || '-' }}</span>
          <span class="col-pts">{{ u.points || 0 }}</span>
          <span class="col-stat">
            <span class="status-badge" :class="u.enabled ? 'status-enabled' : 'status-disabled'">
              {{ u.enabled ? '正常' : '禁用' }}
            </span>
          </span>
          <span class="col-action">
            <button v-if="u.enabled" class="action-btn reject" @click="handleDisable(u.id)" :disabled="userActionLoading[u.id]">
              {{ userActionLoading[u.id] ? '...' : '禁用' }}
            </button>
            <button v-else class="action-btn approve" @click="handleEnable(u.id)" :disabled="userActionLoading[u.id]">
              {{ userActionLoading[u.id] ? '...' : '启用' }}
            </button>
          </span>
        </div>
      </div>
    </div>

    <Teleport to="body">
      <div v-if="showRejectModal" class="modal-overlay" @click.self="showRejectModal = false" @keydown.escape.prevent="showRejectModal = false">
        <div class="reject-dialog">
          <h3>驳回任务</h3>
          <p class="reject-task-title">{{ rejectTarget?.title }}</p>
          <textarea v-model="rejectReason" placeholder="请输入驳回原因..." rows="3" class="modal-textarea"></textarea>
          <div class="reject-actions">
            <button class="action-btn cancel" @click="showRejectModal = false">取消</button>
            <button class="action-btn reject" @click="handleReject" :disabled="rejecting">
              {{ rejecting ? '提交中...' : '确认驳回' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <p v-if="msg" class="toast-msg" :class="msgOk ? 'ok' : 'err'">{{ msg }}</p>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import {
  getAdminStats, getAdminUsers, getAdminTasks,
  approveTask, rejectTask, enableUser, disableUser
} from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const stats = ref({ userCount: 0, taskCount: 0, orderCount: 0 })
const users = ref([])
const tasks = ref([])
const taskFilter = ref('')
const taskLoading = ref(true)
const userLoading = ref(true)
const activeAdminTab = ref('tasks')
const actionLoading = reactive({})
const userActionLoading = reactive({})
const msg = ref('')
const msgOk = ref(false)

const showRejectModal = ref(false)
const rejectTarget = ref(null)
const rejectReason = ref('')
const rejecting = ref(false)

const adminTabs = [
  { key: 'tasks', label: '任务审核' },
  { key: 'users', label: '用户管理' },
]

const statusLabels = {
  PENDING_REVIEW: '待审核',
  APPROVED: '已通过',
  REJECTED: '已驳回',
  OPEN: '开放中',
  IN_PROGRESS: '进行中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
}

const pendingCount = computed(() => tasks.value.filter(t => t.status === 'PENDING_REVIEW').length)

function showToast(text, ok = true) {
  msg.value = text
  msgOk.value = ok
  setTimeout(() => { msg.value = '' }, 2500)
}

async function loadStats() {
  try {
    const s = await getAdminStats()
    if (s.success) stats.value = s.data
  } catch (e) { console.error('加载统计失败', e) }
}

async function loadTasks() {
  taskLoading.value = true
  try {
    const t = await getAdminTasks(taskFilter.value || undefined)
    if (t.success) tasks.value = t.data || []
  } catch (e) { console.error('加载任务失败', e) }
  finally { taskLoading.value = false }
}

async function loadUsers() {
  userLoading.value = true
  try {
    const u = await getAdminUsers()
    if (u.success) users.value = u.data || []
  } catch (e) { console.error('加载用户失败', e) }
  finally { userLoading.value = false }
}

async function handleApprove(taskId) {
  actionLoading[taskId] = true
  try {
    const res = await approveTask(taskId)
    if (res.success) {
      showToast('任务已通过审核')
      await loadTasks()
      await loadStats()
    } else {
      showToast(res.message || '操作失败', false)
    }
  } catch (e) {
    showToast(e.response?.data?.message || '网络错误', false)
  } finally {
    actionLoading[taskId] = false
  }
}

function openRejectModal(task) {
  rejectTarget.value = task
  rejectReason.value = ''
  showRejectModal.value = true
}

async function handleReject() {
  if (!rejectTarget.value) return
  rejecting.value = true
  try {
    const res = await rejectTask(rejectTarget.value.id, rejectReason.value || undefined)
    if (res.success) {
      showRejectModal.value = false
      rejectTarget.value = null
      showToast('任务已驳回')
      await loadTasks()
      await loadStats()
    } else {
      showToast(res.message || '操作失败', false)
    }
  } catch (e) {
    showToast(e.response?.data?.message || '网络错误', false)
  } finally {
    rejecting.value = false
  }
}

async function handleEnable(userId) {
  userActionLoading[userId] = true
  try {
    const res = await enableUser(userId)
    if (res.success) {
      showToast('用户已启用')
      await loadUsers()
    } else {
      showToast(res.message || '操作失败', false)
    }
  } catch (e) {
    showToast(e.response?.data?.message || '网络错误', false)
  } finally {
    userActionLoading[userId] = false
  }
}

async function handleDisable(userId) {
  userActionLoading[userId] = true
  try {
    const res = await disableUser(userId)
    if (res.success) {
      showToast('用户已禁用')
      await loadUsers()
    } else {
      showToast(res.message || '操作失败', false)
    }
  } catch (e) {
    showToast(e.response?.data?.message || '网络错误', false)
  } finally {
    userActionLoading[userId] = false
  }
}

onMounted(async () => {
  await Promise.all([loadStats(), loadTasks(), loadUsers()])
})
</script>

<style scoped>
.admin-content { max-width: 1100px; }

.admin-banner {
  display: flex; align-items: center; gap: 16px; padding: 24px 28px;
  background: var(--gradient-card); border-radius: var(--radius-xl);
  border: 1px solid var(--color-border); margin-bottom: 24px;
}
.banner-icon { font-size: 40px; color: var(--color-primary); }
.banner-title { font-size: var(--font-size-2xl); font-weight: var(--font-weight-black); color: var(--color-ink); margin: 0; }
.banner-desc { color: var(--color-ink-secondary); font-size: var(--font-size-base); margin: 4px 0 0; }

.stats-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 28px; }
.stat-box {
  background: var(--color-surface); border-radius: var(--radius-lg);
  padding: 24px; text-align: center; box-shadow: var(--shadow-sm);
  position: relative; overflow: hidden;
}
.stat-box::before {
  content: ''; position: absolute; top: 0; left: 0; right: 0; height: 3px;
}
.stat-users::before { background: var(--color-primary); }
.stat-tasks::before { background: var(--color-accent); }
.stat-orders::before { background: var(--color-coach); }
.stat-pending::before { background: var(--color-warning); }
.stat-icon { font-size: 24px; color: var(--color-ink-muted); margin-bottom: 8px; display: block; }
.s-num { font-size: 36px; font-weight: var(--font-weight-black); color: var(--color-ink); line-height: 1; }
.s-label { font-size: var(--font-size-sm); color: var(--color-ink-muted); margin-top: 4px; }

.admin-tabs { display: flex; gap: 4px; margin-bottom: 24px; background: var(--color-surface); border-radius: var(--radius-lg); padding: 6px; box-shadow: var(--shadow-sm); }
.admin-tab {
  flex: 1; padding: 12px 0; border: none; background: transparent; border-radius: var(--radius-md);
  font-family: var(--font-family); font-size: var(--font-size-base); font-weight: var(--font-weight-semibold);
  color: var(--color-ink-secondary); cursor: pointer; transition: all var(--transition-fast);
}
.admin-tab.active { background: var(--gradient-primary); color: #fff; font-weight: var(--font-weight-bold); box-shadow: var(--shadow-sm); }
.admin-tab:hover:not(.active) { background: var(--color-surface-hover); }

.panel { background: var(--color-surface); border-radius: var(--radius-lg); box-shadow: var(--shadow-sm); overflow: hidden; }
.panel-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20px 24px; border-bottom: 1px solid var(--color-border-light);
}
.panel-header h3 { font-size: var(--font-size-lg); font-weight: var(--font-weight-bold); margin: 0; }
.panel-filter {
  padding: 8px 14px; border: 2px solid var(--color-border); border-radius: var(--radius-sm);
  font-family: var(--font-family); font-size: var(--font-size-sm); color: var(--color-ink);
  background: var(--color-bg); cursor: pointer;
}

.loading-hint { text-align: center; padding: 60px 20px; color: var(--color-ink-muted); }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--color-ink-muted); font-size: 15px; }

.data-table { padding: 0; }
.table-head {
  display: grid; grid-template-columns: 3fr 1fr 1fr 1.2fr; gap: 12px;
  padding: 14px 24px; font-weight: var(--font-weight-bold); font-size: var(--font-size-xs);
  color: var(--color-ink-muted); text-transform: uppercase; letter-spacing: 0.05em;
  border-bottom: 2px solid var(--color-border);
}
.table-row {
  display: grid; grid-template-columns: 3fr 1fr 1fr 1.2fr; gap: 12px;
  padding: 16px 24px; align-items: center; border-bottom: 1px solid var(--color-border-light);
  font-size: var(--font-size-base); transition: background var(--transition-fast);
}
.table-row:hover { background: var(--color-bg); }
.table-row:last-child { border-bottom: none; }
.col-title { font-weight: var(--font-weight-semibold); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.col-type, .col-status { white-space: nowrap; }

.type-badge {
  display: inline-block; padding: 3px 12px; border-radius: var(--radius-pill);
  font-size: var(--font-size-xs); font-weight: var(--font-weight-bold);
}
.badge-paid { background: var(--color-paid-bg); color: var(--color-paid); }
.badge-charity { background: var(--color-charity-bg); color: var(--color-charity); }

.status-badge {
  display: inline-block; padding: 3px 12px; border-radius: var(--radius-pill);
  font-size: var(--font-size-xs); font-weight: var(--font-weight-bold);
}
.status-pending_review, .status-PENDING_REVIEW { background: var(--color-warning-bg); color: var(--color-warning); }
.status-approved, .status-APPROVED { background: var(--color-info-bg); color: var(--color-info); }
.status-rejected, .status-REJECTED { background: var(--color-error-bg); color: var(--color-error); }
.status-open, .status-OPEN { background: var(--color-success-bg); color: var(--color-success); }
.status-enabled { background: var(--color-success-bg); color: var(--color-success); }
.status-disabled { background: var(--color-error-bg); color: var(--color-error); }

.col-action { display: flex; gap: 8px; justify-content: flex-end; }
.action-btn {
  padding: 6px 16px; border: none; border-radius: var(--radius-sm);
  font-family: var(--font-family); font-size: var(--font-size-xs); font-weight: var(--font-weight-bold);
  cursor: pointer; transition: all var(--transition-fast);
}
.action-btn.approve { background: var(--color-success); color: #fff; }
.action-btn.approve:hover { background: #059669; }
.action-btn.reject { background: var(--color-error); color: #fff; }
.action-btn.reject:hover { background: #DC2626; }
.action-btn.cancel { background: var(--color-bg); color: var(--color-ink-secondary); border: 1px solid var(--color-border); }
.action-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.action-done { color: var(--color-ink-muted); font-size: var(--font-size-sm); }

/* Reject modal */
.modal-overlay {
  position: fixed; inset: 0; background: rgba(28,25,23,0.5);
  backdrop-filter: blur(4px);
  display: flex; align-items: center; justify-content: center; z-index: 200;
}
.reject-dialog {
  background: var(--color-surface); border-radius: var(--radius-xl); padding: 28px;
  width: 480px; max-width: 90vw; box-shadow: var(--shadow-xl);
}
.reject-dialog h3 { font-size: var(--font-size-xl); font-weight: var(--font-weight-bold); margin: 0 0 8px; }
.reject-task-title { color: var(--color-ink-secondary); font-size: var(--font-size-base); margin: 0 0 16px; }
.modal-textarea {
  width: 100%; padding: 12px 16px; border: 2px solid var(--color-border);
  border-radius: var(--radius-md); font-size: var(--font-size-base);
  font-family: var(--font-family); resize: vertical; box-sizing: border-box;
  margin-bottom: 16px;
}
.modal-textarea:focus { outline: none; border-color: var(--color-primary); }
.reject-actions { display: flex; gap: 10px; justify-content: flex-end; }

.toast-msg {
  position: fixed; bottom: 32px; left: 50%; transform: translateX(-50%);
  padding: 12px 28px; border-radius: var(--radius-pill); font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold); z-index: 300;
  animation: toastIn 0.3s ease;
}
.toast-msg.ok { background: var(--color-success); color: #fff; }
.toast-msg.err { background: var(--color-error); color: #fff; }
@keyframes toastIn { from { opacity: 0; transform: translateX(-50%) translateY(12px); } to { opacity: 1; transform: translateX(-50%) translateY(0); } }

@media (max-width: 768px) {
  .stats-row { grid-template-columns: repeat(2, 1fr); }
  .table-head, .table-row { grid-template-columns: 2fr 1fr 1fr 1fr; padding: 12px 16px; gap: 8px; font-size: 12px; }
  .action-btn { padding: 4px 10px; }
}
</style>
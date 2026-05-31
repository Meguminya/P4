<template>
  <div class="app-layout">
    <button class="sidebar-toggle" @click="sidebarOpen = !sidebarOpen" :aria-label="sidebarOpen ? '关闭菜单' : '打开菜单'">
      <span class="material-symbols-outlined" aria-hidden="true">{{ sidebarOpen ? 'close' : 'menu' }}</span>
    </button>

    <div class="sidebar-overlay" v-if="sidebarOpen" @click="sidebarOpen = false" aria-hidden="true"></div>
    <AppSidebar :class="{ 'sidebar-open': sidebarOpen }" @navigate="sidebarOpen = false" />

    <div class="main-area" :class="contentClass">
      <header class="topbar">
        <h2 class="topbar-title">{{ title }}</h2>
        <div class="topbar-right" v-if="$slots['topbar-right']">
          <slot name="topbar-right" />
        </div>
      </header>
      <main class="content">
        <slot />
      </main>
    </div>

    <Teleport to="body">
      <div
        v-if="showTaskModal"
        class="modal-overlay"
        role="dialog"
        aria-modal="true"
        :aria-labelledby="modalTitleId"
        @click.self="closeTaskModal"
        @keydown.escape.prevent="closeTaskModal"
      >
        <div class="modal-content" ref="modalContentRef">
          <div class="modal-header">
            <div class="modal-header-left">
              <span class="modal-icon material-symbols-outlined" aria-hidden="true">add_circle</span>
              <h2 :id="modalTitleId">发布新任务</h2>
            </div>
            <button class="modal-close" @click="closeTaskModal" aria-label="关闭对话框">
              <span class="material-symbols-outlined" aria-hidden="true">close</span>
            </button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label class="form-label" for="task-title">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">title</span>
                任务标题
              </label>
              <input id="task-title" ref="firstInputRef" v-model="form.title" placeholder="例如：寻找周末篮球陪练" class="modal-input" />
            </div>

            <div class="form-group">
              <label class="form-label" for="task-desc">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">description</span>
                任务描述
              </label>
              <textarea id="task-desc" v-model="form.description" placeholder="详细描述你想找什么样的教练、训练目标..." class="modal-textarea"></textarea>
            </div>

            <div class="form-group">
              <label class="form-label" for="task-type">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">category</span>
                任务类型
              </label>
              <div class="type-radio-group">
                <label class="type-radio" :class="{ active: form.type === 'FITNESS_GUIDE' }">
                  <input type="radio" v-model="form.type" value="FITNESS_GUIDE" />
                  <span class="type-radio-badge badge-paid">付费指导</span>
                </label>
                <label class="type-radio" :class="{ active: form.type === 'CHARITY_WORK' }">
                  <input type="radio" v-model="form.type" value="CHARITY_WORK" />
                  <span class="type-radio-badge badge-charity">公益服务</span>
                </label>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="task-category">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">sports</span>
                运动分类
              </label>
              <div class="category-chips">
                <button
                  v-for="cat in presetCategories" :key="cat.value"
                  class="category-chip"
                  :class="{ active: form.category === cat.value }"
                  @click="form.category = form.category === cat.value ? '' : cat.value"
                  type="button"
                >{{ cat.label }}</button>
                <button
                  class="category-chip"
                  :class="{ active: form.category === '__custom__' }"
                  @click="form.category = form.category === '__custom__' ? '' : '__custom__'"
                  type="button"
                >其他</button>
              </div>
              <input
                v-if="form.category === '__custom__'"
                v-model="form.customCategory"
                placeholder="输入运动类型，如：攀岩、飞盘、滑板..."
                class="modal-input custom-input"
              />
            </div>

            <div v-if="form.type === 'CHARITY_WORK'" class="charity-notice">
              <span class="material-symbols-outlined" aria-hidden="true">volunteer_activism</span>
              <span>公益任务将自动获得 <strong>50 积分</strong>奖励，感谢你的爱心！</span>
            </div>

            <div v-if="form.type === 'FITNESS_GUIDE'" class="form-group">
              <label class="form-label" for="task-budget">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">payments</span>
                预算金额（元）
              </label>
              <div class="budget-input-wrap">
                <span class="budget-prefix">¥</span>
                <input id="task-budget" v-model.number="form.budget" type="number" placeholder="0" class="modal-input budget-input" min="0" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="task-location">
                <span class="material-symbols-outlined label-icon" aria-hidden="true">location_on</span>
                地点
              </label>
              <input id="task-location" v-model="form.location" placeholder="如：学校操场、XX体育馆..." class="modal-input" />
            </div>

            <p v-if="error" class="modal-error" role="alert">{{ error }}</p>
            <button class="modal-submit" @click="handleCreate" :disabled="submitting">
              <span v-if="submitting" class="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
              {{ submitting ? '发布中...' : '发布任务' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
/* global defineProps, defineEmits */
import { ref, reactive, watch, nextTick, onUnmounted } from 'vue'
import { createTask } from '../api/index'
import AppSidebar from './AppSidebar.vue'
import { useTaskModal } from '../composables/useTaskModal'

defineProps({
  title: { type: String, default: '' },
  contentClass: { type: [String, Object], default: '' },
})

const emit = defineEmits(['task-created'])

const { showTaskModal, closeTaskModal } = useTaskModal()

const modalTitleId = 'task-modal-title'
const modalContentRef = ref(null)
const firstInputRef = ref(null)
const sidebarOpen = ref(false)

const presetCategories = [
  { label: '篮球', value: 'BASKETBALL' },
  { label: '足球', value: 'FOOTBALL' },
  { label: '瑜伽', value: 'YOGA' },
  { label: '跑步', value: 'RUNNING' },
  { label: '太极', value: 'TAIJI' },
  { label: '游泳', value: 'SWIMMING' },
  { label: '健身', value: 'FITNESS' },
  { label: '羽毛球', value: 'BADMINTON' },
]

watch(showTaskModal, async (val) => {
  if (val) {
    document.body.style.overflow = 'hidden'
    await nextTick()
    firstInputRef.value?.focus()
  } else {
    document.body.style.overflow = ''
  }
})

onUnmounted(() => {
  document.body.style.overflow = ''
})

const form = reactive({
  title: '', description: '', category: '', customCategory: '',
  type: 'FITNESS_GUIDE', budget: null, location: '',
})
const error = ref('')
const submitting = ref(false)

function resetForm() {
  Object.assign(form, {
    title: '', description: '', category: '', customCategory: '',
    type: 'FITNESS_GUIDE', budget: null, location: '',
  })
}

async function handleCreate() {
  if (!form.title) {
    error.value = '请输入任务标题'
    return
  }
  if (!form.category) {
    error.value = '请选择运动分类'
    return
  }
  submitting.value = true
  error.value = ''
  try {
    const payload = {
      title: form.title,
      description: form.description,
      category: form.category === '__custom__' ? (form.customCategory || '其他') : form.category,
      type: form.type,
      budget: form.type === 'CHARITY_WORK' ? 0 : form.budget,
      location: form.location,
    }
    const res = await createTask(payload)
    if (res.success) {
      closeTaskModal()
      resetForm()
      emit('task-created')
    } else {
      error.value = res.message || '发布失败，请重试'
    }
  } catch (e) {
    error.value = e.response?.data?.message || '网络错误，请稍后重试'
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.app-layout { display: flex; min-height: 100vh; }

.sidebar-toggle {
  display: none;
  position: fixed; top: 12px; left: 12px; z-index: var(--z-sidebar-toggle);
  width: var(--touch-target); height: var(--touch-target); border-radius: var(--radius-sm); border: none;
  background: var(--gradient-primary); color: #fff; cursor: pointer;
  align-items: center; justify-content: center; font-size: 24px;
  box-shadow: var(--shadow-md);
}
.sidebar-toggle:focus-visible {
  outline: 2px solid var(--color-primary); outline-offset: 2px;
}
.sidebar-overlay {
  display: none;
  position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: var(--z-sidebar-overlay);
}

.main-area {
  margin-left: var(--sidebar-width); flex: 1; display: flex; flex-direction: column; min-height: 100vh;
}
.topbar {
  display: flex; justify-content: space-between; align-items: center; padding: 20px 40px;
  background: var(--color-bg); border-bottom: 1px solid var(--color-border);
  position: sticky; top: 0; z-index: var(--z-topbar);
}
.topbar-title { font-size: var(--font-size-xl); font-weight: var(--font-weight-bold); }
.topbar-right { display: flex; align-items: center; gap: 24px; }
.content { flex: 1; padding: 40px; }

.modal-overlay {
  position: fixed; inset: 0; background: rgba(28,25,23,0.5);
  backdrop-filter: blur(4px);
  display: flex; align-items: center; justify-content: center; z-index: var(--z-modal);
  animation: fadeIn var(--transition-base);
}
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
.modal-overlay:focus { outline: none; }

.modal-content {
  background: var(--color-surface); border-radius: var(--radius-xl); width: 560px;
  max-height: 90vh; overflow-y: auto; box-shadow: var(--shadow-xl);
  animation: slideUp 0.25s ease;
}
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }

.modal-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24px 28px; border-bottom: 1px solid var(--color-border-light);
  background: var(--gradient-card);
}
.modal-header-left { display: flex; align-items: center; gap: 10px; }
.modal-icon { font-size: 28px; color: var(--color-primary); }
.modal-header h2 { font-size: var(--font-size-xl); font-weight: var(--font-weight-bold); margin: 0; color: var(--color-ink); }
.modal-close {
  background: var(--color-surface); border: 1px solid var(--color-border); cursor: pointer;
  color: var(--color-ink-muted); padding: 6px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  transition: all var(--transition-fast);
}
.modal-close:hover { background: var(--color-error); color: #fff; border-color: var(--color-error); }
.modal-close:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 2px; }

.modal-body { padding: 28px; display: flex; flex-direction: column; gap: 20px; }

.form-group { display: flex; flex-direction: column; gap: 6px; }
.form-label {
  display: flex; align-items: center; gap: 6px;
  font-size: var(--font-size-sm); font-weight: var(--font-weight-bold);
  color: var(--color-ink-secondary); text-transform: uppercase; letter-spacing: 0.04em;
}
.label-icon { font-size: 16px; color: var(--color-primary); }

.modal-input, .modal-textarea {
  width: 100%; padding: 12px 16px; border: 2px solid var(--color-border);
  border-radius: var(--radius-md); font-size: var(--font-size-base);
  box-sizing: border-box; font-family: var(--font-family);
  background: var(--color-bg); transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}
.modal-input:focus, .modal-textarea:focus {
  outline: none; border-color: var(--color-primary); box-shadow: 0 0 0 3px var(--color-primary-ghost);
  background: var(--color-surface);
}
.modal-textarea { min-height: 90px; resize: vertical; }

.type-radio-group { display: flex; gap: 12px; }
.type-radio { flex: 1; }
.type-radio input { display: none; }
.type-radio-badge {
  display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 12px 16px; border-radius: var(--radius-md); border: 2px solid var(--color-border);
  font-weight: var(--font-weight-bold); font-size: var(--font-size-base); cursor: pointer;
  transition: all var(--transition-fast); background: var(--color-bg);
}
.type-radio.active .type-radio-badge { border-color: var(--color-primary); background: var(--color-primary-light); }
.badge-paid { color: var(--color-paid); }
.type-radio.active .badge-paid { border-color: var(--color-paid); background: var(--color-paid-bg); }
.badge-charity { color: var(--color-charity); }
.type-radio.active .badge-charity { border-color: var(--color-charity); background: var(--color-charity-bg); }

.category-chips { display: flex; flex-wrap: wrap; gap: 8px; }
.category-chip {
  padding: 8px 16px; border-radius: var(--radius-pill); border: 2px solid var(--color-border);
  background: var(--color-bg); font-family: var(--font-family); font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium); color: var(--color-ink-secondary); cursor: pointer;
  transition: all var(--transition-fast);
}
.category-chip:hover { border-color: var(--color-primary); color: var(--color-primary); }
.category-chip.active {
  background: var(--color-primary); color: #fff; border-color: var(--color-primary);
  font-weight: var(--font-weight-bold);
}
.custom-input { margin-top: 8px; }

.charity-notice {
  display: flex; align-items: center; gap: 10px; padding: 14px 18px;
  background: var(--color-charity-bg); border-radius: var(--radius-md);
  border: 1px solid rgba(249,115,22,0.2);
  font-size: var(--font-size-sm); color: var(--color-charity);
}
.charity-notice .material-symbols-outlined { font-size: 22px; }

.budget-input-wrap {
  display: flex; align-items: center; border: 2px solid var(--color-border);
  border-radius: var(--radius-md); background: var(--color-bg);
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}
.budget-input-wrap:focus-within {
  border-color: var(--color-primary); box-shadow: 0 0 0 3px var(--color-primary-ghost);
  background: var(--color-surface);
}
.budget-prefix {
  padding: 12px 0 12px 16px; font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold); color: var(--color-ink-muted);
}
.budget-input {
  border: none; background: none; padding-left: 4px;
}
.budget-input:focus { outline: none; box-shadow: none; }

.modal-error { color: var(--color-error); font-size: var(--font-size-sm); margin: 0; padding: 8px 14px; background: var(--color-error-bg); border-radius: var(--radius-sm); }

.modal-submit {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  padding: 14px; background: var(--gradient-primary); color: #fff;
  border: none; border-radius: var(--radius-md);
  font-size: 16px; font-weight: var(--font-weight-bold); cursor: pointer;
  transition: opacity var(--transition-fast), transform var(--transition-fast);
  box-shadow: 0 4px 16px rgba(249,115,22,0.3);
}
.modal-submit:hover { opacity: 0.92; transform: translateY(-1px); }
.modal-submit:disabled { opacity: 0.5; cursor: not-allowed; transform: none; }
.modal-submit:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 2px; }
.spin-icon { animation: spin 0.8s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

@media (max-width: 768px) {
  .sidebar-toggle { display: flex; }
  .sidebar-overlay { display: block; }
  .main-area { margin-left: 0; }
  .topbar { padding: 16px 16px 16px 64px; }
  .topbar-title { font-size: var(--font-size-lg); }
  .content { padding: 20px 16px; }
  .modal-content { width: calc(100vw - 32px); margin: 16px; border-radius: var(--radius-lg); }
  .modal-body { padding: 20px; }
}
</style>
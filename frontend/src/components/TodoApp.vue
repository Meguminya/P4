<template>
  <div class="todo-app">
    <h1>📋 待办事项</h1>

    <!-- 输入区域 -->
    <div class="input-group">
      <input
        v-model="newTodoText"
        @keyup.enter="addTodo"
        placeholder="输入待办事项，按回车添加"
      />
      <button @click="addTodo" :disabled="!newTodoText.trim()">添加</button>
    </div>

    <!-- 过滤按钮组（加分项） -->
    <div class="filters" v-show="todos.length > 0">
      <button
        v-for="f in filters"
        :key="f.value"
        @click="filter = f.value"
        :class="{ active: filter === f.value }"
      >
        {{ f.label }}
      </button>
    </div>

    <!-- 待办列表 -->
    <ul class="todo-list" v-if="filteredTodos.length > 0">
      <li
        v-for="todo in filteredTodos"
        :key="todo.id"
        :class="{ completed: todo.completed }"
      >
        <input type="checkbox" v-model="todo.completed" @change="saveToLocalStorage" />
        <span>{{ todo.text }}</span>
        <button class="delete-btn" @click="removeTodo(todo.id)">✕</button>
      </li>
    </ul>

    <!-- 空状态提示 -->
    <div class="empty-state" v-else>
      <p v-if="todos.length === 0">还没有待办事项，添加一条吧！</p>
      <p v-else>没有符合条件的待办事项</p>
    </div>

    <!-- 底部统计与操作 -->
    <div class="footer" v-show="todos.length > 0">
      <span class="stats">剩余 <strong>{{ incompleteCount }}</strong> 项未完成</span>
      <button
        class="clear-btn"
        v-show="hasCompleted"
        @click="clearCompleted"
      >
        清除已完成 ({{ completedCount }})
      </button>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'

const STORAGE_KEY = 'todo_app_data'

export default {
  name: 'TodoApp',
  setup() {
    // ========== 响应式数据 ==========
    const todos = ref([])
    const newTodoText = ref('')
    const filter = ref('all')

    // 过滤选项配置
    const filters = [
      { label: '全部', value: 'all' },
      { label: '进行中', value: 'active' },
      { label: '已完成', value: 'completed' }
    ]

    // ========== 计算属性 ==========
    // 未完成数量（核心功能）
    const incompleteCount = computed(() =>
      todos.value.filter(t => !t.completed).length
    )

    // 已完成数量（用于清除按钮显示）
    const completedCount = computed(() =>
      todos.value.filter(t => t.completed).length
    )

    // 是否有已完成项
    const hasCompleted = computed(() => completedCount.value > 0)

    // 过滤后的列表（加分项）
    const filteredTodos = computed(() => {
      if (filter.value === 'active') return todos.value.filter(t => !t.completed)
      if (filter.value === 'completed') return todos.value.filter(t => t.completed)
      return todos.value
    })

    // ========== 方法 ==========
    // 添加待办
    function addTodo() {
      const text = newTodoText.value.trim()
      if (!text) return

      todos.value.push({
        id: Date.now(),
        text,
        completed: false
      })
      newTodoText.value = ''
      saveToLocalStorage()
    }

    // 删除待办
    function removeTodo(id) {
      todos.value = todos.value.filter(t => t.id !== id)
      saveToLocalStorage()
    }

    // 清除已完成（加分项）
    function clearCompleted() {
      todos.value = todos.value.filter(t => !t.completed)
      saveToLocalStorage()
    }

    // ========== 持久化 ==========
    function saveToLocalStorage() {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(todos.value))
    }

    function loadFromLocalStorage() {
      const saved = localStorage.getItem(STORAGE_KEY)
      if (saved) {
        try {
          todos.value = JSON.parse(saved)
        } catch (e) {
          console.error('加载数据失败:', e)
        }
      }
    }

    // 组件挂载时加载数据
    onMounted(() => {
      loadFromLocalStorage()
    })

    return {
      todos,
      newTodoText,
      filter,
      filters,
      incompleteCount,
      completedCount,
      hasCompleted,
      filteredTodos,
      addTodo,
      removeTodo,
      clearCompleted,
      saveToLocalStorage
    }
  }
}
</script>

<style scoped>
/* ========== 全局样式 ========== */
.todo-app {
  max-width: 520px;
  margin: 50px auto;
  padding: 30px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

h1 {
  text-align: center;
  color: #2c3e50;
  font-size: 28px;
  margin-bottom: 24px;
  font-weight: 700;
}

/* ========== 输入区域 ========== */
.input-group {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.input-group input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 10px;
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s;
}

.input-group input:focus {
  border-color: #42b983;
}

.input-group button {
  padding: 12px 24px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s, opacity 0.2s;
  white-space: nowrap;
}

.input-group button:hover {
  background: #3aa876;
}

.input-group button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* ========== 过滤按钮 ========== */
.filters {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  justify-content: center;
}

.filters button {
  padding: 6px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 20px;
  background: white;
  color: #666;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.filters button:hover {
  border-color: #42b983;
  color: #42b983;
}

.filters button.active {
  background: #42b983;
  color: white;
  border-color: #42b983;
}

/* ========== 待办列表 ========== */
.todo-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.todo-list li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.15s;
  border-radius: 8px;
}

.todo-list li:hover {
  background: #f9f9f9;
}

.todo-list li:last-child {
  border-bottom: none;
}

.todo-list li input[type="checkbox"] {
  width: 20px;
  height: 20px;
  cursor: pointer;
  accent-color: #42b983;
  flex-shrink: 0;
}

.todo-list li span {
  flex: 1;
  font-size: 15px;
  color: #333;
  word-break: break-word;
}

.todo-list li.completed span {
  text-decoration: line-through;
  color: #bbb;
}

/* ========== 删除按钮 ========== */
.delete-btn {
  width: 30px;
  height: 30px;
  border: none;
  background: transparent;
  color: #ccc;
  font-size: 14px;
  cursor: pointer;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}

.delete-btn:hover {
  background: #fee2e2;
  color: #ef4444;
}

/* ========== 空状态 ========== */
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 15px;
}

/* ========== 底部 ========== */
.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 2px solid #f0f0f0;
}

.stats {
  color: #888;
  font-size: 14px;
}

.stats strong {
  color: #42b983;
  font-weight: 700;
}

.clear-btn {
  padding: 6px 16px;
  border: 1px solid #fecaca;
  border-radius: 8px;
  background: #fef2f2;
  color: #ef4444;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.clear-btn:hover {
  background: #fee2e2;
  border-color: #fca5a5;
}
</style>
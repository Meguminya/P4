# 第10周作业：Todo List 基础版

## 作业说明

使用Vue 3 Composition API实现一个待办事项应用。

## 功能要求

### 1. 数据结构（10分）

```javascript
const todos = ref([
  { id: 1, text: '学习Vue 3', completed: false },
  { id: 2, text: '完成作业', completed: true }
])
```

### 2. 核心功能（50分）

- 添加待办事项（15分）
- 删除待办事项（15分）
- 标记完成/未完成（10分）
- 统计未完成数量（10分）

### 3. 技术要求（30分）

- 使用ref()管理状态
- 使用v-for渲染列表
- 使用v-model双向绑定
- 使用v-if/v-show控制显示
- 使用计算属性统计

### 4. 样式设计（10分）

美观的UI设计

## 参考代码

```vue
<template>
  <div class="todo-app">
    <h1>待办事项</h1>
    
    <!-- 添加待办 -->
    <div class="input-group">
      <input 
        v-model="newTodoText" 
        @keyup.enter="addTodo"
        placeholder="输入待办事项"
      >
      <button @click="addTodo">添加</button>
    </div>
    
    <!-- 待办列表 -->
    <ul class="todo-list">
      <li v-for="todo in todos" :key="todo.id" :class="{ completed: todo.completed }">
        <input type="checkbox" v-model="todo.completed">
        <span>{{ todo.text }}</span>
        <button @click="removeTodo(todo.id)">删除</button>
      </li>
    </ul>
    
    <!-- 统计信息 -->
    <p class="stats">剩余 {{ incompleteCount }} 项未完成</p>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  setup() {
    const todos = ref([
      { id: 1, text: '学习Vue 3', completed: false },
      { id: 2, text: '完成作业', completed: true }
    ])
    
    const newTodoText = ref('')
    
    // 计算未完成数量
    const incompleteCount = computed(() => {
      return todos.value.filter(t => !t.completed).length
    })
    
    // 添加待办
    function addTodo() {
      if (newTodoText.value.trim()) {
        todos.value.push({
          id: Date.now(),
          text: newTodoText.value,
          completed: false
        })
        newTodoText.value = ''
      }
    }
    
    // 删除待办
    function removeTodo(id) {
      todos.value = todos.value.filter(t => t.id !== id)
    }
    
    return {
      todos,
      newTodoText,
      incompleteCount,
      addTodo,
      removeTodo
    }
  }
}
</script>

<style scoped>
.todo-app {
  max-width: 500px;
  margin: 50px auto;
  padding: 20px;
}

h1 {
  text-align: center;
  color: #42b983;
}

.input-group {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

input {
  flex: 1;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

button {
  padding: 8px 16px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.todo-list {
  list-style: none;
  padding: 0;
}

.todo-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-bottom: 1px solid #eee;
}

.todo-list li.completed span {
  text-decoration: line-through;
  color: #999;
}

.stats {
  text-align: center;
  margin-top: 20px;
  color: #666;
}
</style>
```

## 加分项

- localStorage持久化（+10分）
- 过滤功能（全部/进行中/已完成）（+5分）
- 清除已完成项（+5分）

---

**祝作业顺利！**

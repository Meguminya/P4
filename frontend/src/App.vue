<template>
  <img alt="Vue logo" src="./assets/logo.png">
  <HelloWorld msg="Welcome to Your Vue.js App"/>
  <div>
    <h1>当前值：{{ message }}</h1>
    
    <!-- 使用 v-model -->
    <CustomInput v-model="message" />
    
    <!-- 等价于 -->
    <CustomInput
      :modelValue="message"
      @update:modelValue="message = $event"
    />
  </div>
</template>

<script>
import { ref } from 'vue'
import CustomInput from './CustomInput.vue'

export default {
  name: 'App',
  components: {
    CustomInput
  },

  setup() {
    const message = ref('Hello Vue 3')

    return {
      message
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 60px;
}
</style>

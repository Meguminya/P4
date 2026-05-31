import { ref } from 'vue'

const showTaskModal = ref(false)

export function useTaskModal() {
  function openTaskModal() {
    showTaskModal.value = true
  }
  function closeTaskModal() {
    showTaskModal.value = false
  }
  return { showTaskModal, openTaskModal, closeTaskModal }
}
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')

  const isAuthenticated = computed(() => !!token.value)

  function setAuth(tokenVal, usernameVal) {
    token.value = tokenVal
    username.value = usernameVal
    localStorage.setItem('token', tokenVal)
    localStorage.setItem('username', usernameVal)
  }

  function logout() {
    token.value = ''
    username.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  return { token, username, isAuthenticated, setAuth, logout }
})

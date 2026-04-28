import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, register as apiRegister } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || null)
  const userId = ref(localStorage.getItem('userId') || null)
  const username = ref(localStorage.getItem('username') || null)

  const isAuthenticated = computed(() => !!token.value)

  async function login(credentials) {
    const response = await apiLogin(credentials)
    token.value = response.token
    userId.value = response.userId
    username.value = response.username
    
    localStorage.setItem('token', response.token)
    localStorage.setItem('userId', response.userId)
    localStorage.setItem('username', response.username)
  }

  async function register(credentials) {
    const response = await apiRegister(credentials)
    token.value = response.token
    userId.value = response.userId
    username.value = response.username
    
    localStorage.setItem('token', response.token)
    localStorage.setItem('userId', response.userId)
    localStorage.setItem('username', response.username)
  }

  function logout() {
    token.value = null
    userId.value = null
    username.value = null
    
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
  }

  return {
    token,
    userId,
    username,
    isAuthenticated,
    login,
    register,
    logout
  }
})

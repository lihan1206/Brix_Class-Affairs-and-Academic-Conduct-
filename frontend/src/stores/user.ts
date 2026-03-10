import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'
import router from '../router'

export const useUserStore = defineStore('user', () => {
  const user = ref<any>(null)
  const token = ref<string>('')
  const isAuthenticated = ref(false)

  const login = async (loginForm: any) => {
    try {
      const res = await request.post('/users/login', loginForm)
      user.value = res
      if (res.token) {
        token.value = res.token
        localStorage.setItem('token', res.token)
      } else {
        token.value = 'dummy-token' 
      }
      isAuthenticated.value = true
      localStorage.setItem('user', JSON.stringify(res))
      return true
    } catch (error) {
      return false
    }
  }

  const logout = () => {
    user.value = null
    token.value = ''
    isAuthenticated.value = false
    localStorage.removeItem('user')
    localStorage.removeItem('token')
    router.push('/login')
  }

  const loadUser = () => {
    const storedUser = localStorage.getItem('user')
    const storedToken = localStorage.getItem('token')
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
        token.value = storedToken || 'dummy-token'
        isAuthenticated.value = true
      } catch (e) {
        localStorage.removeItem('user')
        localStorage.removeItem('token')
        user.value = null
        token.value = ''
        isAuthenticated.value = false
      }
    }
  }

  return { user, token, isAuthenticated, login, logout, loadUser }
})

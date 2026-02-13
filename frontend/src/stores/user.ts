//用户状态管理
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const username = ref(localStorage.getItem('username') || '')
  const email = ref(localStorage.getItem('email') || '')
  const phone = ref(localStorage.getItem('phone') || '')
  const registerTime = ref(localStorage.getItem('registerTime') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')

  function setUser(data: { token: string; role: string; username: string; email?: string; phone?: string; registerTime?: string }) {
    token.value = data.token
    role.value = data.role
    username.value = data.username
    email.value = data.email || ''
    phone.value = data.phone || ''
    registerTime.value = data.registerTime || ''
    localStorage.setItem('token', data.token)
    localStorage.setItem('role', data.role)
    localStorage.setItem('username', data.username)
    if (data.email) localStorage.setItem('email', data.email)
    if (data.phone) localStorage.setItem('phone', data.phone)
    if (data.registerTime) localStorage.setItem('registerTime', data.registerTime)
  }

  function logout() {
    token.value = ''
    role.value = ''
    username.value = ''
    email.value = ''
    phone.value = ''
    registerTime.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('username')
    localStorage.removeItem('email')
    localStorage.removeItem('phone')
    localStorage.removeItem('registerTime')
  }

  return { token, role, username, email, phone, registerTime, isLoggedIn, isAdmin, setUser, logout }
})

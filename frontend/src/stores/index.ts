import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    role: localStorage.getItem('role') || '',
    coachId: localStorage.getItem('coachId') || ''
  }),
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    setToken(token: string) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setUserInfo(info: any) {
      this.userInfo = info
      localStorage.setItem('userInfo', JSON.stringify(info))
    },
    setRole(role: string) {
      this.role = role
      localStorage.setItem('role', role)
    },
    setCoachId(coachId: string) {
      this.coachId = coachId
      localStorage.setItem('coachId', coachId)
    },
    logout() {
      this.token = ''
      this.userInfo = null
      this.role = ''
      this.coachId = ''
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('role')
      localStorage.removeItem('coachId')
    }
  },
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 'admin',
    isCoach: (state) => state.role === 'coach'
  }
})

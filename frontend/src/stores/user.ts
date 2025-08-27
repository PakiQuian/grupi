import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    isLoggedIn: false,
    userType: null as 'company' | 'user' | null,
    user: null as { name: string; email: string } | null
  }),
  actions: {
    login(type: 'company' | 'user') {
      this.isLoggedIn = true
      this.userType = type
      this.user = {
        name: type === 'company' ? 'Company User' : 'Regular User',
        email: `${type}@example.com`
      }
    },
    logout() {
      this.isLoggedIn = false
      this.userType = null
      this.user = null
    }
  }
})

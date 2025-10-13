import { defineStore } from 'pinia'
import { userService } from '@/services'
import type { User } from '@/models'
import type { LoginCredentials, RegisterData, CompanyRegisterData } from '@/services/UserService'

export const useUserStore = defineStore('user', {
  state: () => ({
    currentUser: null as User | null,
    isAuthenticated: false,
    isLoading: false,
    error: null as string | null
  }),
  
  getters: {
    hasLocation: (state) => {
      return state.currentUser?.location != null
    },
    
    getUserId: (state) => {
      return state.currentUser?.id
    }
  },

  actions: {
    setUser(user: User) {
      this.currentUser = user
      this.isAuthenticated = true
      this.error = null
    },

    async login(credentials: LoginCredentials) {
      this.isLoading = true
      this.error = null
      
      try {
        const response = await userService.login(credentials)
        this.setUser(response.user)
        return response.user
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Login failed'
        throw error
      } finally {
        this.isLoading = false
      }
    },

    async register(userData: RegisterData) {
      this.isLoading = true
      this.error = null
      
      try {
        const response = await userService.register(userData)
        this.setUser(response.user)
        return response.user
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Registration failed'
        throw error
      } finally {
        this.isLoading = false
      }
    },

    async registerCompany(userData: CompanyRegisterData) {
      this.isLoading = true
      this.error = null
      
      try {
        const response = await userService.registerCompany(userData)
        this.setUser(response.user)
        return response.user
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Company registration failed'
        throw error
      } finally {
        this.isLoading = false
      }
    },

    async logout() {
      this.isLoading = true
      
      try {
        await userService.logout()
      } catch (error) {
        console.error('Logout error:', error)
      } finally {
        this.currentUser = null
        this.isAuthenticated = false
        this.error = null
        this.isLoading = false
      }
    },

    async fetchCurrentUser() {
      this.isLoading = true
      this.error = null
      
      try {
        const user = await userService.getCurrentUser()
        this.setUser(user)
        return user
      } catch (error) {
        console.error('Failed to fetch current user:', error)
        this.logout()
        throw error
      } finally {
        this.isLoading = false
      }
    },

    async updateProfile(userData: Partial<User>) {
      this.isLoading = true
      this.error = null
      
      try {
        const updatedUser = await userService.updateProfile(userData)
        this.setUser(updatedUser)
        return updatedUser
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Profile update failed'
        throw error
      } finally {
        this.isLoading = false
      }
    },

    // Initialize auth from stored token
    initializeAuth() {
      const token = localStorage.getItem('auth_token')
      if (token) {
        // If we have a token, try to fetch user data
        this.fetchCurrentUser().catch(() => {
          // If token is invalid, clear it
          this.logout()
        })
      }
    },

    // Clear error state
    clearError() {
      this.error = null
    },

    // Mock login for development
    mockLogin(type: 'company' | 'user') {
      this.currentUser = {
        id: 1,
        name: type === 'company' ? 'Company User' : 'Regular User',
        email: `${type}@example.com`,
        displayName: type === 'company' ? 'Company User' : 'Regular User',
        validated: true,
        admin: false,
        location: {
          id: 1,
          name: 'Buenos Aires'
        },
        company: type === 'company' ? {
          id: 1,
          name: 'Test Company',
          validated: true
        } : undefined
      }
      this.isAuthenticated = true
    }
  }
})

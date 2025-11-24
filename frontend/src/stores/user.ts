import { defineStore } from 'pinia'
import { userService } from '@/services'
import type { User } from '@/models'
import type { LoginCredentials, RegisterData, CompanyRegisterData } from '@/services/UserService'

interface AuthTokens {
  accessToken: string
  refreshToken: string
  userId: number
}

export const useUserStore = defineStore('user', {
  state: () => ({
    currentUser: null as User | null,
    accessToken: null as string | null,
    refreshToken: null as string | null,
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

    setTokens(tokens: AuthTokens) {
      this.accessToken = tokens.accessToken
      this.refreshToken = tokens.refreshToken
      
      // Store tokens in localStorage for persistence
      localStorage.setItem('auth_token', tokens.accessToken)
      localStorage.setItem('refresh_token', tokens.refreshToken)
      localStorage.setItem('user_id', tokens.userId.toString())
    },

    clearTokens() {
      this.accessToken = null
      this.refreshToken = null
      
      localStorage.removeItem('auth_token')
      localStorage.removeItem('refresh_token')
      localStorage.removeItem('user_id')
    },

    /**
     * RESTful "No Verbs" Login Implementation
     * 
     * Step 1 (Handshake): HEAD /api/users with Basic Auth
     * - Extracts X-Auth-Token, X-Refresh-Token, X-User-Id from headers
     * 
     * Step 2 (Hydration): GET /api/users/{userId} with Bearer token
     * - Retrieves full user profile data
     */
    async login(credentials: LoginCredentials) {
      this.isLoading = true
      this.error = null
      
      try {
        // Step 1: Handshake - HEAD request with Basic Auth
        const tokens = await userService.authenticate(credentials)
        
        // Store tokens
        this.setTokens(tokens)
        
        // Step 2: Hydration - GET user profile with Bearer token
        const user = await userService.getById(tokens.userId)
        
        // Update state
        this.setUser(user)
        
        return user
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Login failed'
        this.clearTokens()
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
        this.clearTokens()
        this.error = null
        this.isLoading = false
      }
    },

    async fetchCurrentUser() {
      this.isLoading = true
      this.error = null
      
      try {
        const userId = localStorage.getItem('user_id')
        if (!userId) {
          throw new Error('No user ID found')
        }
        
        const user = await userService.getById(parseInt(userId))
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

    // Initialize auth from stored tokens
    initializeAuth() {
      const token = localStorage.getItem('auth_token')
      const refreshToken = localStorage.getItem('refresh_token')
      
      if (token && refreshToken) {
        this.accessToken = token
        this.refreshToken = refreshToken
        
        // Try to fetch user data
        this.fetchCurrentUser().catch(() => {
          // If tokens are invalid, clear them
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

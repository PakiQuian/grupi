// Re-export the configured axios instance for backward compatibility
export { default as apiClient } from './api'
export { default } from './api'

// Utility functions for auth token management
export const setAuthToken = (token: string) => {
  localStorage.setItem('auth_token', token)
}

export const clearAuthToken = () => {
  localStorage.removeItem('auth_token')
}

export const getAuthToken = () => {
  return localStorage.getItem('auth_token')
}
import { ref, onMounted, onUnmounted } from 'vue'
import { useTheme as useVuetifyTheme } from 'vuetify'

export function useTheme() {
  const vuetifyTheme = useVuetifyTheme()
  const systemTheme = ref<'light' | 'dark'>('light')
  const isAutoTheme = ref(true)
  
  // Get the current system theme
  const getSystemTheme = (): 'light' | 'dark' => {
    if (typeof window === 'undefined') return 'light'
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
  }
  
  // Update the theme
  const updateTheme = (theme: 'light' | 'dark' | 'auto') => {
    if (theme === 'auto') {
      isAutoTheme.value = true
      systemTheme.value = getSystemTheme()
      vuetifyTheme.global.name.value = systemTheme.value
      // Store preference in localStorage
      localStorage.setItem('theme-preference', 'auto')
    } else {
      isAutoTheme.value = false
      vuetifyTheme.global.name.value = theme
      // Store preference in localStorage
      localStorage.setItem('theme-preference', theme)
    }
  }
  
  // Handle system theme change
  const handleSystemThemeChange = (e: MediaQueryListEvent) => {
    if (isAutoTheme.value) {
      systemTheme.value = e.matches ? 'dark' : 'light'
      vuetifyTheme.global.name.value = systemTheme.value
    }
  }
  
  // Initialize theme from localStorage or system preference
  const initializeTheme = () => {
    try {
      const savedPreference = localStorage.getItem('theme-preference')
      
      if (savedPreference && ['light', 'dark', 'auto'].includes(savedPreference)) {
        updateTheme(savedPreference as 'light' | 'dark' | 'auto')
      } else {
        // Default to auto (system preference)
        updateTheme('auto')
      }
    } catch (error) {
      console.warn('Failed to load theme preference from localStorage, using auto mode')
      updateTheme('auto')
    }
  }
  
  // Toggle between light and dark (while maintaining auto if it was auto)
  const toggleTheme = () => {
    if (isAutoTheme.value) {
      // If currently auto, switch to the opposite of current system theme
      const currentTheme = vuetifyTheme.global.name.value
      updateTheme(currentTheme === 'dark' ? 'light' : 'dark')
    } else {
      // If manually set, toggle between light and dark
      const currentTheme = vuetifyTheme.global.name.value
      updateTheme(currentTheme === 'dark' ? 'light' : 'dark')
    }
  }
  
  // Get current theme info
  const getCurrentTheme = () => ({
    current: vuetifyTheme.global.name.value,
    isAuto: isAutoTheme.value,
    system: systemTheme.value
  })
  
  let mediaQuery: MediaQueryList
  
  onMounted(() => {
    // Prevent transition flash on load
    if (typeof document !== 'undefined') {
      document.documentElement.classList.add('no-transition')
      
      // Initialize theme
      initializeTheme()
      
      // Re-enable transitions after a short delay
      setTimeout(() => {
        document.documentElement.classList.remove('no-transition')
      }, 100)
    }
    
    // Listen for system theme changes
    if (typeof window !== 'undefined') {
      mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
      mediaQuery.addEventListener('change', handleSystemThemeChange)
      
      // Update system theme value
      systemTheme.value = getSystemTheme()
    }
  })
  
  onUnmounted(() => {
    if (mediaQuery) {
      mediaQuery.removeEventListener('change', handleSystemThemeChange)
    }
  })
  
  return {
    updateTheme,
    toggleTheme,
    getCurrentTheme,
    isAutoTheme,
    systemTheme
  }
}
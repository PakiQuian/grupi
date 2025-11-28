/**
 * i18n/index.ts
 *
 * Internationalization configuration using vue-i18n
 */

import { createI18n } from 'vue-i18n'
import en from './locales/en.json'
import es from './locales/es.json'

// Define the type for available locales
export type Locale = 'en' | 'es'

// Define the default locale
const defaultLocale: Locale = 'en'

// Get locale from localStorage or use default
const getLocale = (): Locale => {
  const savedLocale = localStorage.getItem('locale') as Locale | null
  return savedLocale && ['en', 'es'].includes(savedLocale) ? savedLocale : defaultLocale
}

// Create i18n instance
const i18n = createI18n({
  legacy: false, // Use Composition API mode (recommended for Vue 3)
  locale: getLocale(),
  fallbackLocale: 'en',
  messages: {
    en,
    es,
  },
  // Enable global scope for $t in templates
  globalInjection: true,
})

// Export function to change locale
export const setLocale = (locale: Locale) => {
  i18n.global.locale.value = locale
  localStorage.setItem('locale', locale)
}

// Export function to get current locale
export const getCurrentLocale = (): Locale => {
  return i18n.global.locale.value as Locale
}

export default i18n


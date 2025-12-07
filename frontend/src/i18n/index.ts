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

console.log('i18n messages loaded:', { en, es })

// Create i18n instance
const i18n = createI18n({
  legacy: false, // Use Composition API mode (recommended for Vue 3)
  locale: getLocale(),
  fallbackLocale: 'en',
  messages: {
    en: {
      ...en,
      back_to_login: "Back to Login",
      recover_password_title: "Recover Your Password",
      recover_password_subtitle: "Enter your email address and we'll send you a link to reset your password.",
      send_recovery_email: "Send Recovery Email",
      email_sent_success_title: "Email sent successfully!",
      email_sent_success_message: "Check your inbox and follow the instructions to reset your password.",
      or: "or",
      remember_password_signin: "Remember your password? Sign In",
      recovery_email_sent_toast: "Password recovery email sent successfully!",
      no_account_found: "No account found with this email address",
      failed_send_recovery_email: "Failed to send recovery email. Please try again.",
      edit_request: "Edit Request",
      units: "units",
      cancel: "Cancel",
      update: "Update",
      join_error: "Failed to join the pool. Please try again.",
      request_updated: "Request updated successfully!"
    },
    es: {
      ...es,
      back_to_login: "Volver al inicio de sesión",
      recover_password_title: "Recupera tu contraseña",
      recover_password_subtitle: "Ingresa tu correo electrónico y te enviaremos un enlace para restablecer tu contraseña.",
      send_recovery_email: "Enviar correo de recuperación",
      email_sent_success_title: "¡Correo enviado con éxito!",
      email_sent_success_message: "Revisa tu bandeja de entrada y sigue las instrucciones para restablecer tu contraseña.",
      or: "o",
      remember_password_signin: "¿Recuerdas tu contraseña? Inicia sesión",
      recovery_email_sent_toast: "¡Correo de recuperación enviado con éxito!",
      no_account_found: "No se encontró ninguna cuenta con este correo electrónico",
      failed_send_recovery_email: "Error al enviar el correo de recuperación. Por favor, inténtalo de nuevo.",
      edit_request: "Editar Solicitud",
      units: "unidades",
      cancel: "Cancelar",
      update: "Actualizar",
      join_error: "Error al unirse al pool. Por favor, intenta de nuevo.",
      request_updated: "¡Solicitud actualizada exitosamente!"
    },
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

// Force HMR update
export default i18n


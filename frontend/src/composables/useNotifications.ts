import { ref } from 'vue'

export interface NotificationMessage {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  code: string
  message: string
  icon: string
  timeout?: number
  visible: boolean
}

const notifications = ref<NotificationMessage[]>([])

export function useNotifications() {

  const addNotification = (
    type: NotificationMessage['type'],
    message: string,
    code: string = '',
    timeout: number = 5000
  ) => {
    const iconMap = {
      success: 'mdi-check-circle',
      error: 'mdi-alert-circle',
      warning: 'mdi-alert',
      info: 'mdi-information'
    }

    const notification: NotificationMessage = {
      id: Date.now().toString() + Math.random().toString(36),
      type,
      code: code || message,
      message,
      icon: iconMap[type],
      timeout,
      visible: true
    }

    notifications.value.push(notification)

    if (timeout > 0) {
      setTimeout(() => {
        removeNotification(notification.id)
      }, timeout)
    }

    return notification.id
  }

  const removeNotification = (id: string) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index > -1) {
      notifications.value.splice(index, 1)
    }
  }

  const clearAll = () => {
    notifications.value = []
  }

  const showSuccess = (message: string, timeout?: number) =>
    addNotification('success', message, '', timeout)

  const showError = (message: string, timeout?: number) =>
    addNotification('error', message, '', timeout)

  const showWarning = (message: string, timeout?: number) =>
    addNotification('warning', message, '', timeout)

  const showInfo = (message: string, timeout?: number) =>
    addNotification('info', message, '', timeout)

  const handleApiError = (error: any) => {
    let message = 'An unexpected error occurred'

    if (error?.response?.data?.message) {
      message = error.response.data.message
    } else if (error?.response?.data?.error) {
      message = error.response.data.error
    } else if (error?.message) {
      if (error.message.includes('Network Error')) {
        message = 'Unable to connect to server. Please check your internet connection.'
      } else if (error.message.includes('timeout')) {
        message = 'Request timed out. Please try again.'
      } else if (error.message.includes('Failed to fetch')) {
        message = 'Unable to connect to server. Please try again later.'
      } else {
        message = error.message
      }
    } else if (error?.code) {
      switch (error.code) {
        case 'ECONNABORTED':
          message = 'Request timed out. Please try again.'
          break
        case 'ERR_NETWORK':
          message = 'Network error. Please check your connection.'
          break
        default:
          message = 'Connection error. Please try again.'
      }
    }

    showError(message)
  }

  return {
    notifications,
    addNotification,
    removeNotification,
    clearAll,
    showSuccess,
    showError,
    showWarning,
    showInfo,
    handleApiError
  }
}
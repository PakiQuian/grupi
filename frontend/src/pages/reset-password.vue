<template>
  <div class="reset-password-page">
    <v-container fluid class="d-flex justify-center align-center min-vh-100 pa-4">
      <v-row justify="center" class="w-100 ma-0">
        <v-col cols="12" sm="10" md="8" lg="5" xl="4">

          <!-- Back to Login Button -->
          <v-btn
            variant="text"
            color="primary"
            class="mb-4"
            to="/login"
            prepend-icon="mdi-chevron-left"
          >
            Back to Login
          </v-btn>

          <!-- Password Reset Card -->
          <v-card class="reset-password-card elevation-12 rounded-xl overflow-hidden">
            <!-- Header -->
            <v-card-title class="reset-password-header pa-8 text-center">
              <div class="logo-section mb-4">
                <div class="logo-wrapper mb-4">
                  <v-img
                    src="@/assets/logo.png"
                    alt="Logo"
                    width="100"
                    class="mx-auto shake rounded-circle"
                    style="background: white; padding: 8px;"
                  />
                </div>
                <h1 class="text-h3 font-weight-bold text-white mb-2">
                  Grupi
                </h1>
                <p class="text-subtitle-1 text-white opacity-90">
                  Reset Your Password
                </p>
              </div>
            </v-card-title>

            <v-card-text class="pa-8">
              <!-- Instructions -->
              <v-alert
                type="info"
                variant="tonal"
                class="mb-6"
                icon="mdi-lock-reset"
              >
                <div class="text-body-2">
                  Enter your new password below. Make sure it's strong and secure.
                </div>
              </v-alert>

              <!-- Reset Form -->
              <v-form @submit.prevent="handleSubmit" ref="resetForm" class="reset-password-form">

                <!-- New Password Field -->
                <v-text-field
                  v-model="form.password"
                  label="New Password"
                  :type="showPassword ? 'text' : 'password'"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-lock"
                  :append-inner-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                  @click:append-inner="showPassword = !showPassword"
                  color="primary"
                  base-color="grey-lighten-1"
                  :rules="passwordRules"
                  :error-messages="formErrors.password"
                  class="mb-4"
                  required
                  :loading="isLoading"
                />

                <!-- Confirm Password Field -->
                <v-text-field
                  v-model="form.passwordConfirmation"
                  label="Confirm New Password"
                  :type="showConfirmPassword ? 'text' : 'password'"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-lock-check"
                  :append-inner-icon="showConfirmPassword ? 'mdi-eye' : 'mdi-eye-off'"
                  @click:append-inner="showConfirmPassword = !showConfirmPassword"
                  color="primary"
                  base-color="grey-lighten-1"
                  :rules="confirmPasswordRules"
                  :error-messages="formErrors.passwordConfirmation"
                  class="mb-4"
                  required
                  :loading="isLoading"
                />

                <!-- Password Strength Indicator -->
                <div v-if="form.password" class="mb-6">
                  <div class="text-body-2 mb-2 font-weight-medium">Password Strength:</div>
                  <v-progress-linear
                    :model-value="passwordStrength.score * 25"
                    :color="passwordStrength.color"
                    height="8"
                    rounded
                    class="mb-2"
                  />
                  <div class="text-caption" :class="`text-${passwordStrength.color}`">
                    {{ passwordStrength.text }}
                  </div>
                </div>

                <!-- Submit Button -->
                <v-btn
                  type="submit"
                  color="primary"
                  size="x-large"
                  block
                  :loading="isLoading"
                  :disabled="!isFormValid"
                  class="reset-btn mb-6"
                  elevation="2"
                >
                  <template #prepend v-if="!isLoading">
                    <v-icon>mdi-content-save</v-icon>
                  </template>
                  Update Password
                </v-btn>

              </v-form>

              <!-- Divider -->
              <v-divider class="my-6">
                <span class="divider-text px-4">need help?</span>
              </v-divider>

              <!-- Help Button -->
              <v-btn
                variant="outlined"
                color="primary"
                size="large"
                block
                to="/forgot-password"
                class="help-btn"
              >
                <template #prepend>
                  <v-icon>mdi-refresh</v-icon>
                </template>
                Request New Reset Link
              </v-btn>

            </v-card-text>
          </v-card>

        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useNotifications } from '@/composables/useNotifications'
import { userService } from '@/services'

// Composables
const router = useRouter()
const route = useRoute()
const { showSuccess, showError } = useNotifications()

// Form data
const form = reactive({
  password: '',
  passwordConfirmation: '',
  recoveryToken: '',
  userId: null as number | null
})

// Form state
const resetForm = ref()
const isLoading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

// Form errors
const formErrors = reactive({
  password: null as string | null,
  passwordConfirmation: null as string | null
})

// Password strength calculation
const passwordStrength = computed(() => {
  const password = form.password
  if (!password) return { score: 0, color: 'grey', text: 'Enter a password' }

  let score = 0

  // Length check
  if (password.length >= 8) score++
  if (password.length >= 12) score++

  // Character variety checks
  if (/[a-z]/.test(password)) score++
  if (/[A-Z]/.test(password)) score++
  if (/[0-9]/.test(password)) score++
  if (/[^A-Za-z0-9]/.test(password)) score++

  // Reduce score for common patterns
  if (/(.)\1{2,}/.test(password)) score--
  if (/123|abc|password|qwerty/i.test(password)) score--

  score = Math.max(0, Math.min(4, score))

  const levels = [
    { color: 'error', text: 'Very Weak' },
    { color: 'warning', text: 'Weak' },
    { color: 'info', text: 'Fair' },
    { color: 'success', text: 'Good' },
    { color: 'success', text: 'Strong' }
  ]

  return { score, ...levels[score] }
})

// Form validation
const isFormValid = computed(() => {
  return form.password &&
         form.passwordConfirmation &&
         !formErrors.password &&
         !formErrors.passwordConfirmation &&
         passwordStrength.value.score >= 2
})

// Validation rules
const passwordRules = [
  (v: string) => {
    if (!v) {
      formErrors.password = 'Password is required'
      return 'Password is required'
    }
    if (v.length < 8) {
      formErrors.password = 'Password must be at least 8 characters'
      return 'Password must be at least 8 characters'
    }
    if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])/.test(v)) {
      formErrors.password = 'Password must contain uppercase, lowercase, and numbers'
      return 'Password must contain uppercase, lowercase, and numbers'
    }
    formErrors.password = null
    return true
  }
]

const confirmPasswordRules = [
  (v: string) => {
    if (!v) {
      formErrors.passwordConfirmation = 'Password confirmation is required'
      return 'Password confirmation is required'
    }
    if (v !== form.password) {
      formErrors.passwordConfirmation = 'Passwords do not match'
      return 'Passwords do not match'
    }
    formErrors.passwordConfirmation = null
    return true
  }
]

// Initialize component
onMounted(() => {
  // Get recovery token and userId from URL params
  const token = route.query.token as string
  const userIdParam = route.query.userId as string

  if (!token) {
    showError('Invalid or missing recovery token')
    router.push('/forgot-password')
    return
  }

  if (!userIdParam) {
    showError('Invalid or missing user ID')
    router.push('/forgot-password')
    return
  }

  form.recoveryToken = token
  const userId = parseInt(userIdParam)
  if (isNaN(userId)) {
    showError('Invalid user ID format')
    router.push('/forgot-password')
    return
  }

  form.userId = userId
})

// Handle form submission
const handleSubmit = async () => {
  if (!resetForm.value) return

  const { valid } = await resetForm.value.validate()
  if (!valid) return

  if (!form.recoveryToken) {
    showError('Invalid recovery token')
    return
  }

  if (!form.userId) {
    showError('Invalid user ID')
    return
  }

  isLoading.value = true

  try {
    // Call password reset API
    await userService.recoverPassword(form.userId, { password: form.password })

    showSuccess('Password updated successfully! You can now log in with your new password.')

    // Redirect to login after successful reset
    setTimeout(() => {
      router.push('/login')
    }, 2000)

  } catch (error: any) {
    console.error('Password reset failed:', error)

    if (error.response?.status === 400) {
      showError('Invalid or expired recovery token. Please request a new password reset.')
    } else if (error.response?.data?.message) {
      showError(error.response.data.message)
    } else {
      showError('Failed to reset password. Please try again.')
    }
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.reset-password-page {
  min-height: 100vh;
  background: #ffffff;
  position: relative;
}

.reset-password-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  position: relative;
  z-index: 1;
  max-width: 450px;
  margin: 0 auto;
}

.reset-password-header {
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-primary)) 0%,
    rgb(var(--v-theme-secondary)) 100%
  );
  position: relative;
  overflow: hidden;
}

.reset-password-header::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(
      circle at 30% 70%,
      rgba(255, 255, 255, 0.1) 0%,
      transparent 50%
    ),
    radial-gradient(
      circle at 70% 30%,
      rgba(255, 255, 255, 0.1) 0%,
      transparent 50%
    );
}

.logo-section {
  position: relative;
  z-index: 2;
}

.logo-wrapper {
  position: relative;
  display: inline-block;
}

.shake {
  cursor: pointer;
  transition: all 0.3s ease;
}

.logo-wrapper:hover .shake {
  transform: scale(1.05);
  animation: shake 0.6s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: scale(1.05) rotate(0deg); }
  25% { transform: scale(1.05) rotate(-5deg); }
  75% { transform: scale(1.05) rotate(5deg); }
}

.reset-password-form {
  position: relative;
}

.reset-btn {
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
}

.help-btn {
  font-weight: 500;
  text-transform: none;
  letter-spacing: 0.3px;
  border-radius: 12px;
  border-width: 2px;
}

.help-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(var(--v-theme-primary), 0.3);
}

.v-btn--variant-text {
  color: rgb(var(--v-theme-primary)) !important;
  font-weight: 500;
}

.v-text-field :deep(.v-field) {
  border-radius: 12px;
  transition: all 0.3s ease;
}

.v-text-field:hover :deep(.v-field) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.v-alert {
  border-radius: 12px;
  border-left: 4px solid rgb(var(--v-theme-info));
}

.v-progress-linear {
  border-radius: 4px;
  overflow: hidden;
}

.divider-text {
  background-color: rgb(var(--v-theme-surface));
  color: rgb(var(--v-theme-on-surface-variant));
  font-size: 0.875rem;
  font-weight: 500;
}

/* Dark theme adjustments */
.v-theme--dark .reset-password-page {
  background: rgb(var(--v-theme-background));
}

.v-theme--dark .reset-password-card {
  background: rgb(var(--v-theme-surface));
  border-color: rgba(255, 255, 255, 0.12);
}

.v-theme--dark .divider-text {
  background-color: rgb(var(--v-theme-surface));
}

/* Mobile responsiveness */
@media (max-width: 600px) {
  .reset-password-header {
    padding: 1.5rem 1rem !important;
  }

  .reset-password-card {
    margin: 0 0.5rem;
  }
}
</style>

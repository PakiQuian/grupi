<template>
  <div class="forgot-password-page">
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

          <!-- Password Recovery Card -->
          <v-card class="forgot-password-card elevation-12 rounded-xl overflow-hidden">
            <!-- Header -->
            <v-card-title class="forgot-password-header pa-8 text-center">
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
                  Recover Your Password
                </p>
              </div>
            </v-card-title>

            <v-card-text class="pa-8">
              <!-- Instructions -->
              <v-alert
                type="info"
                variant="tonal"
                class="mb-6"
                icon="mdi-information-outline"
              >
                <div class="text-body-2">
                  Enter your email address and we'll send you a link to reset your password.
                </div>
              </v-alert>

              <!-- Email Form -->
              <v-form @submit.prevent="handleSubmit" ref="emailForm" class="forgot-password-form">
                
                <!-- Email Field -->
                <v-text-field
                  v-model="form.email"
                  label="Email Address"
                  type="email"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-email"
                  color="primary"
                  base-color="grey-lighten-1"
                  :rules="emailRules"
                  :error-messages="formErrors.email"
                  class="mb-6"
                  required
                  clearable
                  :loading="isLoading"
                />

                <!-- Submit Button -->
                <v-btn
                  type="submit"
                  color="primary"
                  size="x-large"
                  block
                  :loading="isLoading"
                  :disabled="!form.email"
                  class="forgot-btn mb-6"
                  elevation="2"
                >
                  <template #prepend v-if="!isLoading">
                    <v-icon>mdi-email-send</v-icon>
                  </template>
                  Send Recovery Email
                </v-btn>

              </v-form>

              <!-- Success Message -->
              <v-alert
                v-if="emailSent"
                type="success"
                variant="tonal"
                class="mb-4"
                icon="mdi-check-circle"
              >
                <div class="text-subtitle-2">
                  <strong>Email sent successfully!</strong><br>
                  Check your inbox and follow the instructions to reset your password.
                </div>
              </v-alert>

              <!-- Divider -->
              <v-divider class="my-6">
                <span class="divider-text px-4">or</span>
              </v-divider>

              <!-- Back to Login Button -->
              <v-btn
                variant="outlined"
                color="primary"
                size="large"
                block
                to="/login"
                class="back-btn"
              >
                <template #prepend>
                  <v-icon>mdi-chevron-left</v-icon>
                </template>
                Remember your password? Sign In
              </v-btn>

            </v-card-text>
          </v-card>

        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useNotifications } from '@/composables/useNotifications'
import { userService } from '@/services'

// Composables
const router = useRouter()
const { showSuccess, showError } = useNotifications()

// Form data
const form = reactive({
  email: ''
})

// Form state
const emailForm = ref()
const isLoading = ref(false)
const emailSent = ref(false)

// Form errors
const formErrors = reactive({
  email: null as string | null
})

// Validation rules
const emailRules = [
  (v: string) => !!v || 'Email is required',
  (v: string) => /.+@.+\..+/.test(v) || 'Please enter a valid email address',
]

// Handle form submission
const handleSubmit = async () => {
  if (!emailForm.value) return

  const { valid } = await emailForm.value.validate()
  if (!valid) return

  isLoading.value = true

  try {
    // Call password recovery API
    await userService.requestPasswordRecovery({ email: form.email })
    
    emailSent.value = true
    showSuccess('Password recovery email sent successfully!')
    
    // Reset form after successful submission
    setTimeout(() => {
      router.push('/login')
    }, 3000)

  } catch (error: any) {
    console.error('Password recovery request failed:', error)
    
    if (error.response?.status === 404) {
      showError('No account found with this email address')
    } else if (error.response?.data?.message) {
      showError(error.response.data.message)
    } else {
      showError('Failed to send recovery email. Please try again.')
    }
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.forgot-password-page {
  min-height: 100vh;
  background: #ffffff;
  position: relative;
}

.forgot-password-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  position: relative;
  z-index: 1;
  max-width: 450px;
  margin: 0 auto;
}

.forgot-password-header {
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-primary)) 0%,
    rgb(var(--v-theme-secondary)) 100%
  );
  position: relative;
  overflow: hidden;
}

.forgot-password-header::before {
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

.forgot-password-form {
  position: relative;
}

.forgot-password-form .v-text-field :deep(.v-field__prepend-inner .v-icon) {
  color: rgb(var(--v-theme-primary)) !important;
  opacity: 0.8;
}

.forgot-password-form .v-text-field:hover :deep(.v-field__prepend-inner .v-icon) {
  opacity: 1;
}

.forgot-btn {
  height: 56px !important;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-primary)) 0%,
    rgb(var(--v-theme-secondary)) 100%
  ) !important;
  transition: all 0.3s ease;
}

.forgot-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(var(--v-theme-primary), 0.4) !important;
}

.back-btn {
  font-weight: 500;
  text-transform: none;
  letter-spacing: 0.3px;
  border-radius: 12px;
  border-width: 2px;
}

.back-btn:hover {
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

.divider-text {
  background-color: rgb(var(--v-theme-surface));
  color: rgb(var(--v-theme-on-surface-variant));
  font-size: 0.875rem;
  font-weight: 500;
}

/* Dark theme adjustments */
.v-theme--dark .forgot-password-page {
  background: rgb(var(--v-theme-background));
}

.v-theme--dark .forgot-password-card {
  background: rgb(var(--v-theme-surface));
  border-color: rgba(255, 255, 255, 0.12);
}

.v-theme--dark .divider-text {
  background-color: rgb(var(--v-theme-surface));
}

/* Mobile responsiveness */
@media (max-width: 600px) {
  .forgot-password-header {
    padding: 1.5rem 1rem !important;
  }
  
  .forgot-password-card {
    margin: 0 0.5rem;
  }
}
</style>
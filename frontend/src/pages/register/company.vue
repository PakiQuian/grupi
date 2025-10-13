<template>
  <div class="register-company-page">
    <v-container fluid class="d-flex justify-center align-center min-vh-100 pa-4">
      <v-row justify="center" class="w-100 ma-0">
        <v-col cols="12" sm="11" md="10" lg="8" xl="7">
          
          <!-- Back Button -->
          <v-btn
            variant="text"
            color="primary"
            class="mb-4"
            to="/register"
            prepend-icon="mdi-chevron-left"
          >
            {{ $t('back') }}
          </v-btn>

          <!-- Registration Card -->
          <v-card class="register-card elevation-12 rounded-xl overflow-hidden">
            <!-- Header -->
            <v-card-title class="register-header pa-6 text-center">
              <div class="logo-section">
                <div class="logo-wrapper mb-3">
                  <v-img
                    src="@/assets/logo.png"
                    alt="Logo"
                    width="80"
                    class="mx-auto shake rounded-circle"
                    style="background: white; padding: 6px;"
                  />
                </div>
                <h1 class="text-h4 font-weight-bold text-white mb-1">
                  {{ $t('grupi') }}
                </h1>
                <p class="text-subtitle-2 text-white opacity-90">
                  Company Registration
                </p>
              </div>
            </v-card-title>

            <v-card-text class="pa-6">
              <!-- Registration Form -->
              <v-form @submit.prevent="handleRegister" ref="registerForm">
                
                <!-- Personal Information Section -->
                <h3 class="text-h6 font-weight-bold text-primary mb-4">
                  <v-icon class="me-2">mdi-account</v-icon>
                  Personal Information
                </h3>

                <!-- Name Fields -->
                <v-row class="mb-2">
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.firstName"
                      :label="$t('first_name')"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-account"
                      color="primary"
                      :rules="[rules.required]"
                      :error-messages="fieldErrors.firstName"
                      required
                    />
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.lastName"
                      :label="$t('last_name')"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-account"
                      color="primary"
                      :rules="[rules.required]"
                      :error-messages="fieldErrors.lastName"
                      required
                    />
                  </v-col>
                </v-row>

                <!-- Email -->
                <v-text-field
                  v-model="form.email"
                  :label="$t('email')"
                  type="email"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-email"
                  color="primary"
                  :rules="emailRules"
                  :error-messages="fieldErrors.email"
                  class="mb-2"
                  required
                />

                <!-- Password Fields -->
                <v-row class="mb-2">
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.password"
                      :label="$t('password')"
                      :type="showPassword ? 'text' : 'password'"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-lock"
                      :append-inner-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                      @click:append-inner="showPassword = !showPassword"
                      color="primary"
                      :rules="passwordRules"
                      :error-messages="fieldErrors.password"
                      required
                    />
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.passwordConfirmation"
                      :label="$t('repeat_password')"
                      :type="showPasswordConfirm ? 'text' : 'password'"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-lock"
                      :append-inner-icon="showPasswordConfirm ? 'mdi-eye' : 'mdi-eye-off'"
                      @click:append-inner="showPasswordConfirm = !showPasswordConfirm"
                      color="primary"
                      :rules="passwordConfirmRules"
                      :error-messages="fieldErrors.passwordConfirmation"
                      required
                    />
                  </v-col>
                </v-row>

                <!-- Location -->
                <v-select
                  v-model="form.locationId"
                  :label="$t('preferred_location')"
                  :items="locations"
                  item-title="name"
                  item-value="id"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-map-marker"
                  color="primary"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.locationId"
                  class="mb-6"
                  required
                />

                <!-- Divider -->
                <v-divider class="my-6" />

                <!-- Company Information Section -->
                <h3 class="text-h6 font-weight-bold text-primary mb-4">
                  <v-icon class="me-2">mdi-office-building</v-icon>
                  Company Information
                </h3>

                <!-- Company Name and Address -->
                <v-row class="mb-2">
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.companyName"
                      :label="$t('company_name')"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-office-building"
                      color="primary"
                      :rules="[rules.required]"
                      :error-messages="fieldErrors.companyName"
                      required
                    />
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.companyAddress"
                      :label="$t('company_address')"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-map-marker"
                      color="primary"
                      :rules="[rules.required]"
                      :error-messages="fieldErrors.companyAddress"
                      required
                    />
                  </v-col>
                </v-row>

                <!-- Company Email and Phone -->
                <v-row class="mb-2">
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.companyEmail"
                      :label="$t('company_email')"
                      type="email"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-email"
                      color="primary"
                      :rules="emailRules"
                      :error-messages="fieldErrors.companyEmail"
                      required
                    />
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model="form.companyPhone"
                      :label="$t('company_phone')"
                      type="tel"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-phone"
                      color="primary"
                      :rules="[rules.required]"
                      :error-messages="fieldErrors.companyPhone"
                      required
                    />
                  </v-col>
                </v-row>

                <!-- CBU -->
                <v-text-field
                  v-model="form.cbu"
                  :label="$t('cbu')"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-bank"
                  color="primary"
                  :rules="[rules.required, rules.cbu]"
                  :error-messages="fieldErrors.cbu"
                  class="mb-4"
                  required
                />

                <!-- Company Image -->
                <v-file-input
                  v-model="form.companyImage"
                  :label="$t('company_image')"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-camera"
                  color="primary"
                  accept="image/png,image/jpg,image/jpeg"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.companyImage"
                  class="mb-6"
                  required
                />

                <!-- Register Button -->
                <v-btn
                  type="submit"
                  color="primary"
                  size="x-large"
                  block
                  :loading="isLoading"
                  :disabled="!isFormValid"
                  class="register-btn mb-4"
                  elevation="2"
                >
                  <template #prepend v-if="!isLoading">
                    <v-icon>mdi-office-building-plus</v-icon>
                  </template>
                  {{ $t('register') }}
                </v-btn>

                <!-- Login Link -->
                <div class="text-center">
                  <p class="text-body-2 text-grey-darken-1 mb-2">
                    Already have an account?
                  </p>
                  <v-btn
                    variant="text"
                    color="primary"
                    to="/login"
                  >
                    Sign In
                  </v-btn>
                </div>

              </v-form>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useNotifications } from '@/composables/useNotifications'
import { locationService } from '@/services'
import type { Location } from '@/models'

// Composables
const router = useRouter()
const userStore = useUserStore()
const { showSuccess, handleApiError } = useNotifications()

// Refs
const registerForm = ref()
const showPassword = ref(false)
const showPasswordConfirm = ref(false)
const locations = ref<Location[]>([])

// Form data
const form = ref({
  firstName: '',
  lastName: '',
  email: '',
  password: '',
  passwordConfirmation: '',
  locationId: null as number | null,
  companyName: '',
  companyAddress: '',
  companyEmail: '',
  companyPhone: '',
  cbu: '',
  companyImage: [] as File[]
})

// Field-specific errors
const fieldErrors = ref({
  firstName: '',
  lastName: '',
  email: '',
  password: '',
  passwordConfirmation: '',
  locationId: '',
  companyName: '',
  companyAddress: '',
  companyEmail: '',
  companyPhone: '',
  cbu: '',
  companyImage: ''
})

// Computed
const isLoading = computed(() => userStore.isLoading)

const isFormValid = computed(() => {
  return form.value.firstName && 
         form.value.lastName &&
         form.value.email && 
         form.value.password && 
         form.value.passwordConfirmation &&
         form.value.locationId &&
         form.value.companyName &&
         form.value.companyAddress &&
         form.value.companyEmail &&
         form.value.companyPhone &&
         form.value.cbu &&
         form.value.companyImage.length > 0 &&
         form.value.email.includes('@') &&
         form.value.companyEmail.includes('@') &&
         form.value.password === form.value.passwordConfirmation
})

// Validation rules
const rules = {
  required: (v: string | File[]) => {
    if (Array.isArray(v)) {
      return v.length > 0 || 'This field is required'
    }
    return !!v || 'This field is required'
  },
  cbu: (v: string) => {
    if (!v) return 'CBU is required'
    // Basic CBU validation (22 digits)
    const cbuRegex = /^\d{22}$/
    return cbuRegex.test(v) || 'CBU must be 22 digits'
  }
}

const emailRules = [
  (v: string) => !!v || $t('email_required'),
  (v: string) => /.+@.+\..+/.test(v) || $t('email_invalid'),
]

const passwordRules = [
  (v: string) => !!v || $t('password_required'),
  (v: string) => v.length >= 6 || $t('password_min_length'),
]

const passwordConfirmRules = [
  (v: string) => !!v || $t('password_confirm_required'),
  (v: string) => v === form.value.password || $t('passwords_must_match'),
]

// Methods
const handleRegister = async () => {
  if (!registerForm.value) return

  const { valid } = await registerForm.value.validate()
  if (!valid) return

  try {
    // Clear previous errors
    fieldErrors.value = {
      firstName: '',
      lastName: '',
      email: '',
      password: '',
      passwordConfirmation: '',
      locationId: '',
      companyName: '',
      companyAddress: '',
      companyEmail: '',
      companyPhone: '',
      cbu: '',
      companyImage: ''
    }
    
    // Create FormData for file upload
    const formData = new FormData()
    formData.append('firstName', form.value.firstName)
    formData.append('lastName', form.value.lastName)
    formData.append('email', form.value.email)
    formData.append('password', form.value.password)
    formData.append('passwordConfirmation', form.value.passwordConfirmation)
    formData.append('locationId', form.value.locationId!.toString())
    formData.append('companyName', form.value.companyName)
    formData.append('companyAddress', form.value.companyAddress)
    formData.append('companyEmail', form.value.companyEmail)
    formData.append('companyPhone', form.value.companyPhone)
    formData.append('cbu', form.value.cbu)
    
    if (form.value.companyImage.length > 0) {
      formData.append('companyImage', form.value.companyImage[0])
    }
    
    // Attempt registration - This will need to be implemented in UserService
    // await userStore.registerCompany(formData)
    
    // For now, show success message
    showSuccess($t('register_success'))
    
    // Redirect to login or dashboard
    setTimeout(() => {
      router.push('/login')
    }, 2000)
    
  } catch (err) {
    console.error('Registration failed:', err)
    
    // Handle specific field errors if returned by API
    const error = err as any
    if (error?.response?.data?.fieldErrors) {
      fieldErrors.value = error.response.data.fieldErrors
    }
    
    // Show error notification
    handleApiError(err)
  }
}

const loadLocations = async () => {
  try {
    locations.value = await locationService.getAll()
  } catch (error) {
    console.error('Failed to load locations:', error)
    handleApiError(error)
  }
}

// Translation helper
const $t = (key: string) => {
  const translations: Record<string, string> = {
    'grupi': 'Grupi',
    'back': 'Back',
    'first_name': 'First Name',
    'last_name': 'Last Name',
    'email': 'Email',
    'password': 'Password',
    'repeat_password': 'Confirm Password',
    'preferred_location': 'Preferred Location',
    'company_name': 'Company Name',
    'company_address': 'Company Address',
    'company_email': 'Company Email',
    'company_phone': 'Company Phone',
    'cbu': 'CBU (Bank Account)',
    'company_image': 'Company Logo/Image',
    'register': 'Register Company',
    'register_success': 'Company registration successful! Please wait for validation.',
    'email_required': 'Email is required',
    'email_invalid': 'Email must be valid',
    'password_required': 'Password is required',
    'password_min_length': 'Password must be at least 6 characters',
    'password_confirm_required': 'Password confirmation is required',
    'passwords_must_match': 'Passwords must match',
  }
  return translations[key] || key
}

// Lifecycle
onMounted(() => {
  loadLocations()
})
</script>

<style scoped>
.register-company-page {
  min-height: 100vh;
  background: #ffffff;
}

.register-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  max-width: 900px;
  margin: 0 auto;
}

.register-header {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  position: relative;
  overflow: hidden;
}

.register-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 30% 70%, rgba(255,255,255,0.1) 0%, transparent 50%),
    radial-gradient(circle at 70% 30%, rgba(255,255,255,0.1) 0%, transparent 50%);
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
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.1));
}

.shake:hover {
  animation: animate-logo 0.8s ease-in-out;
  transform: scale(1.05);
}

@keyframes animate-logo {
  0%, 100% { transform: scale(1.05) rotate(0deg); }
  25% { transform: scale(1.05) rotate(10deg); }
  50% { transform: scale(1.05) rotate(-10deg); }
  75% { transform: scale(1.05) rotate(5deg); }
}

.register-btn {
  height: 56px !important;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%) !important;
  transition: all 0.3s ease;
}

.register-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(var(--v-theme-primary), 0.4) !important;
}

/* Section headers */
h3.text-primary {
  position: relative;
  display: inline-block;
  color: rgb(var(--v-theme-primary)) !important;
}

h3.text-primary::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  border-radius: 1px;
}

/* Form field improvements */
.v-text-field :deep(.v-field),
.v-select :deep(.v-field),
.v-file-input :deep(.v-field) {
  border-radius: 12px;
  background: #f8f9fa;
}

.v-text-field :deep(.v-field:hover),
.v-select :deep(.v-field:hover),
.v-file-input :deep(.v-field:hover) {
  background: #f1f3f4;
}

.v-text-field :deep(.v-field--focused .v-field__outline),
.v-select :deep(.v-field--focused .v-field__outline),
.v-file-input :deep(.v-field--focused .v-field__outline) {
  border-color: rgb(var(--v-theme-primary)) !important;
}

.v-text-field :deep(.v-field--focused .v-label),
.v-select :deep(.v-field--focused .v-label),
.v-file-input :deep(.v-field--focused .v-label) {
  color: rgb(var(--v-theme-primary)) !important;
}

.v-text-field :deep(.v-field__prepend-inner .v-icon),
.v-select :deep(.v-field__prepend-inner .v-icon),
.v-file-input :deep(.v-field__prepend-inner .v-icon) {
  color: rgb(var(--v-theme-primary));
}

/* Dark theme adjustments */
.v-theme--dark .register-company-page {
  background: #121212 !important;
}

.v-theme--dark .register-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

.v-theme--dark .v-text-field :deep(.v-field),
.v-theme--dark .v-select :deep(.v-field),
.v-theme--dark .v-file-input :deep(.v-field) {
  background: #2a2a2a !important;
  color: white !important;
}

.v-theme--dark .v-text-field :deep(.v-field:hover),
.v-theme--dark .v-select :deep(.v-field:hover),
.v-theme--dark .v-file-input :deep(.v-field:hover) {
  background: #333333 !important;
}

/* Responsive adjustments */
@media (max-width: 600px) {
  .register-card {
    margin: 16px;
  }
  
  .register-header {
    padding: 20px 16px !important;
  }
  
  .v-card-text {
    padding: 20px 16px !important;
  }
}
</style>
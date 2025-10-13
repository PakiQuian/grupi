<template>
  <div class="register-page">
    <v-container fluid class="d-flex justify-center align-center min-vh-100 pa-4">
      <v-row justify="center" class="w-100 ma-0">
        <v-col cols="12" sm="10" md="8" lg="6" xl="5">
          
          <!-- Back Button -->
          <v-btn
            variant="text"
            color="primary"
            class="mb-4"
            to="/login"
            prepend-icon="mdi-chevron-left"
          >
            {{ $t('back') }}
          </v-btn>

          <!-- Registration Card -->
          <v-card class="register-card elevation-12 rounded-xl overflow-hidden">
            <!-- Header -->
            <v-card-title class="register-header pa-8 text-center">
              <div class="logo-section mb-4">
                <div class="logo-wrapper mb-4">
                  <v-img
                    src="@/assets/logo.png"
                    alt="Logo"
                    width="120"
                    class="mx-auto shake rounded-circle"
                    style="background: white; padding: 8px;"
                  />
                </div>
                <h1 class="text-h3 font-weight-bold text-white mb-2">
                  {{ $t('grupi') }}
                </h1>
                <p class="text-subtitle-1 text-white opacity-90">
                  Choose your registration type
                </p>
              </div>
            </v-card-title>

            <v-card-text class="pa-8">
              <!-- Registration Options -->
              <v-row class="mb-4">
                <!-- User Registration -->
                <v-col cols="12" md="6" class="mb-4 mb-md-0">
                  <v-card
                    class="registration-option h-100"
                    hover
                    @click="navigateToUserRegister"
                  >
                    <v-card-text class="pa-6 text-center h-100 d-flex flex-column justify-center">
                      <div class="option-image mb-4">
                        <v-img
                          src="@/assets/user.svg"
                          alt="User Registration"
                          max-width="200"
                          class="mx-auto"
                        />
                      </div>
                      <h3 class="text-h5 font-weight-bold text-primary mb-2">
                        {{ $t('register.user') }}
                      </h3>
                      <p class="text-body-2 text-grey-darken-1">
                        Register as an individual user to participate in pools and purchase products
                      </p>
                    </v-card-text>
                  </v-card>
                </v-col>

                <!-- Company Registration -->
                <v-col cols="12" md="6">
                  <v-card
                    class="registration-option h-100"
                    hover
                    @click="navigateToCompanyRegister"
                  >
                    <v-card-text class="pa-6 text-center h-100 d-flex flex-column justify-center">
                      <div class="option-image mb-4">
                        <v-img
                          src="@/assets/business.svg"
                          alt="Company Registration"
                          max-width="200"
                          class="mx-auto"
                        />
                      </div>
                      <h3 class="text-h5 font-weight-bold text-primary mb-2">
                        {{ $t('register.company') }}
                      </h3>
                      <p class="text-body-2 text-grey-darken-1">
                        Register your company to create pools and sell products
                      </p>
                    </v-card-text>
                  </v-card>
                </v-col>
              </v-row>

              <!-- Divider for mobile -->
              <v-divider class="d-md-none my-6" />
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateToUserRegister = () => {
  router.push('/register/user')
}

const navigateToCompanyRegister = () => {
  router.push('/register/company')
}

// Translation helper
const $t = (key: string) => {
  const translations: Record<string, string> = {
    'grupi': 'Grupi',
    'back': 'Back',
    'register.user': 'Register as User',
    'register.company': 'Register as Company'
  }
  return translations[key] || key
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: #ffffff;
}

.register-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  max-width: 700px;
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

.registration-option {
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  min-height: 300px;
}

.registration-option:hover {
  transform: translateY(-4px);
  border-color: rgb(var(--v-theme-primary));
  box-shadow: 0 8px 25px rgba(var(--v-theme-primary), 0.2);
}

.option-image {
  transition: transform 0.3s ease;
}

.registration-option:hover .option-image {
  transform: scale(1.05);
}

/* Dark theme adjustments */
.v-theme--dark .register-page {
  background: #121212 !important;
}

.v-theme--dark .register-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

.v-theme--dark .registration-option {
  background: #2a2a2a !important;
}

.v-theme--dark .registration-option:hover {
  background: #333333 !important;
}

/* Responsive adjustments */
@media (max-width: 600px) {
  .register-card {
    margin: 16px;
  }
  
  .register-header {
    padding: 24px 16px !important;
  }
  
  .v-card-text {
    padding: 24px 16px !important;
  }
  
  .registration-option {
    min-height: 250px;
  }
}
</style>
<template>
  <v-app-bar color="primary" dark elevation="2" height="64" class="px-4">
    <!-- Brand -->
    <router-link to="/" class="text-decoration-none d-flex align-center navbar-brand">
      <div class="logo-container">
        <v-img src="@/assets/logo.png" alt="logo" width="30" height="30" class="shake" />
      </div>
      <div class="text-h6 font-weight-bold text-white ml-2" style="white-space: nowrap; min-width: max-content;">
        {{ $t('grupi') }}
      </div>
    </router-link>

    <v-spacer />

    <!-- Navigation Links -->
    <div class="d-flex align-center">
      <!-- Main Navigation -->
      <v-btn variant="text" class="mx-1 nav-link-btn" to="/pools">
        <v-icon start>mdi-gavel</v-icon>
        {{ $t('navbar.pools') }}
      </v-btn>
      
      <v-btn variant="text" class="mx-1 nav-link-btn" to="/products">
        <v-icon start>mdi-package-variant</v-icon>
        {{ $t('navbar.products') }}
      </v-btn>

      <!-- Company Navigation -->
      <template v-if="userStore.currentUser && userStore.currentUser.company?.validated">
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/my_pools">
          <v-icon start>mdi-gavel</v-icon>
          {{ $t('navbar.company_pools') }}
        </v-btn>
        
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/my_products">
          <v-icon start>mdi-package-variant</v-icon>
          {{ $t('navbar.company_products') }}
        </v-btn>
      </template>

      <!-- Client Navigation -->
      <template v-if="userStore.currentUser && !userStore.currentUser.company && !userStore.currentUser.admin">
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/my_requests">
          <v-icon start>mdi-hand-pointing-up</v-icon>
          {{ $t('navbar.user_requests') }}
        </v-btn>
      </template>

      <!-- Admin Navigation -->
      <template v-if="userStore.currentUser?.admin">
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/admin/users">
          <v-icon start>mdi-account-group</v-icon>
          {{ $t('navbar.users') }}
        </v-btn>
        
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/admin/companies">
          <v-icon start>mdi-office-building</v-icon>
          {{ $t('navbar.companies') }}
        </v-btn>
      </template>

      <!-- Test Notification Button (for development) -->
      <v-btn 
        variant="text" 
        icon
        class="mx-1"
        @click="testNotification"
        title="Test Notification"
        v-if="isDevelopment"
      >
        <v-icon>mdi-bell</v-icon>
      </v-btn>

      <!-- Theme Toggle -->
      <v-btn 
        variant="text" 
        icon
        class="mx-1"
        @click="toggleTheme"
        :title="getThemeTooltip()"
      >
        <v-icon>{{ getThemeIcon() }}</v-icon>
      </v-btn>

      <!-- User Menu -->
      <template v-if="userStore.currentUser">
        <v-menu offset-y>
          <template #activator="{ props }">
            <v-btn v-bind="props" variant="text" class="ml-2 nav-link-btn">
              <v-icon start>mdi-account</v-icon>
              <span class="text-truncate" style="max-width: 150px;">
                {{ userStore.currentUser.displayName || userStore.currentUser.name }}
              </span>
              
              <!-- Validation Badges -->
              <v-chip 
                v-if="!userStore.currentUser.validated"
                color="error" 
                size="x-small" 
                class="ml-2"
              >
                {{ $t('not_validated') }}
              </v-chip>
              
              <v-chip 
                v-if="userStore.currentUser.validated && userStore.currentUser.company && !userStore.currentUser.company.validated"
                color="error" 
                size="x-small" 
                class="ml-2"
              >
                {{ $t('company_not_validated') }}
              </v-chip>
              
              <v-icon end>mdi-chevron-down</v-icon>
            </v-btn>
          </template>
          
          <v-list>
            <v-list-item to="/profile">
              <template #prepend>
                <v-icon>mdi-cog</v-icon>
              </template>
              <v-list-item-title>{{ $t('profile') }}</v-list-item-title>
            </v-list-item>
            
            <v-list-item @click="toggleTheme">
              <template #prepend>
                <v-icon>{{ getThemeIcon() }}</v-icon>
              </template>
              <v-list-item-title>{{ getThemeMenuText() }}</v-list-item-title>
            </v-list-item>
            
            <v-divider />
            
            <v-list-item @click="handleLogout">
              <template #prepend>
                <v-icon>mdi-power</v-icon>
              </template>
              <v-list-item-title>{{ $t('logout') }}</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>
      </template>

      <!-- Login Button -->
      <template v-else>
        <v-btn variant="text" to="/login" class="mx-1 nav-link-btn">
          <v-icon start>mdi-login</v-icon>
          {{ $t('login') }}
        </v-btn>
      </template>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">
import { useUserStore } from "@/stores/user";
import { useRouter } from 'vue-router';
import { useTheme } from '@/composables/useTheme';
import { useTheme as useVuetifyTheme } from 'vuetify';
import { useNotifications } from '@/composables/useNotifications';

const userStore = useUserStore();
const router = useRouter();
const { toggleTheme, getCurrentTheme } = useTheme();
const vuetifyTheme = useVuetifyTheme();
const { showSuccess, showError, showWarning, showInfo } = useNotifications();

// Development flag
const isDevelopment = import.meta.env.DEV;

// Theme functions
const getThemeIcon = () => {
  const currentTheme = vuetifyTheme.global.name.value;
  return currentTheme === 'dark' ? 'mdi-weather-sunny' : 'mdi-weather-night';
};

const getThemeTooltip = () => {
  const currentTheme = vuetifyTheme.global.name.value;
  const themeInfo = getCurrentTheme();
  
  if (themeInfo.isAuto) {
    return `Auto (${currentTheme === 'dark' ? 'Dark' : 'Light'}) - Click to override`;
  }
  return `Switch to ${currentTheme === 'dark' ? 'Light' : 'Dark'} theme`;
};

const getThemeMenuText = () => {
  const currentTheme = vuetifyTheme.global.name.value;
  const themeInfo = getCurrentTheme();
  
  if (themeInfo.isAuto) {
    return `Theme: Auto (${currentTheme === 'dark' ? 'Dark' : 'Light'})`;
  }
  return `Theme: ${currentTheme === 'dark' ? 'Dark' : 'Light'}`;
};

// Test notification function (development only)
const testNotification = () => {
  const notifications = [
    () => showSuccess('Login successful! Welcome back.'),
    () => showError('Invalid email or password. Please try again.'),
    () => showWarning('Your session will expire in 5 minutes.'),
    () => showInfo('New features available! Check them out.')
  ];
  
  // Show a random notification
  const randomNotification = notifications[Math.floor(Math.random() * notifications.length)];
  randomNotification();
};

const handleLogout = async () => {
  await userStore.logout();
  router.push('/');
};

// Simple translation fallback until i18n is set up
const $t = (key: string) => {
  const translations: Record<string, string> = {
    'grupi': 'Grupi',
    'navbar.pools': 'Pools',
    'navbar.products': 'Products',
    'navbar.company_pools': 'My Pools',
    'navbar.company_products': 'My Products',
    'navbar.user_requests': 'My Requests',
    'navbar.users': 'Users',
    'navbar.companies': 'Companies',
    'not_validated': 'Not Validated',
    'company_not_validated': 'Company Not Validated',
    'profile': 'Profile',
    'logout': 'Logout',
    'login': 'Login',
  };
  return translations[key] || key;
};
</script>

<style scoped>
.navbar-brand {
  transition: transform 0.1s;
  text-decoration: none !important;
  overflow: visible;
}

.navbar-brand:hover {
  transform: scale(1.1);
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 30px;
  min-height: 30px;
  padding-left: 8px;
  padding-right: 8px;
  overflow: visible;
}

.shake {
  transform-origin: center center;
}

.shake:hover {
  animation: animate-logo 1s;
}

@keyframes animate-logo {
  0% { transform: rotate(0deg); }
  25% { transform: rotate(20deg); }
  35% { transform: rotate(-10deg); }
  45% { transform: rotate(10deg); }
  55% { transform: rotate(-5deg); }
  65% { transform: rotate(5deg); }
  75% { transform: rotate(-2deg); }
  100% { transform: rotate(0deg); }
}

.nav-link-btn {
  border-radius: 20px !important;
  transition: background-color 0.3s, color 0.3s;
  margin: 0 4px;
}

.nav-link-btn:hover {
  background-color: rgba(255, 255, 255, 0.1) !important;
  color: #ffffff !important;
}

.nav-link-btn.router-link-active {
  background-color: rgba(255, 255, 255, 0.2) !important;
  color: #ffffff !important;
}

/* Ensure text doesn't get truncated */
.v-toolbar-title {
  white-space: nowrap !important;
  overflow: visible !important;
  text-overflow: clip !important;
}
</style>

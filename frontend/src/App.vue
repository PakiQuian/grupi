<template>
  <v-app>
    <router-view />
    <NotificationContainer />
  </v-app>
</template>

<script lang="ts" setup>
import { useTheme } from '@/composables/useTheme';
import NotificationContainer from '@/components/NotificationContainer.vue';
import { useAuthStore } from '@/stores/auth';

useTheme();

const authStore = useAuthStore();
authStore.initializeAuth();
</script>

<style>
.v-application {
  min-height: 100vh;
  transition: background-color 0.3s ease, color 0.3s ease;
}

/* Ensure proper flexbox behavior for sticky footer */
.min-vh-100 {
  min-height: 100vh;
}

/* Smooth theme transitions */
* {
  transition: background-color 0.3s ease, color 0.3s ease, border-color 0.3s ease;
}

/* Prevent transition on page load */
.v-application.no-transition * {
  transition: none !important;
}

/* Dark theme specific adjustments */
.v-theme--dark {
  --v-theme-surface: #121212;
}

.v-theme--dark .login-page {
  background: #121212 !important;
}

.v-theme--dark .landing-page {
  background: linear-gradient(180deg, #1a1a1a 0%, #121212 100%) !important;
}
</style>

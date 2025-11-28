<template>
  <v-app-bar color="primary" dark elevation="2" height="64" class="px-4">
    <!-- Brand -->
    <router-link
      to="/"
      class="text-decoration-none d-flex align-center navbar-brand ml-2 mr-5"
    >
      <div class="logo-container">
        <v-img
          src="@/assets/logo.png"
          alt="logo"
          width="30"
          height="30"
          class="shake"
        />
      </div>
      <div
        class="text-h6 font-weight-bold text-white ml-2"
        style="white-space: nowrap; min-width: max-content"
      >
        {{ $t("grupi") }}
      </div>
    </router-link>

    <v-spacer />

    <!-- Navigation Links -->
    <div class="d-flex align-center w-100 justify-space-between">
      <!-- Left: Logo, Name, Pools, Products -->
      <div class="d-flex align-center">
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/pools">
          <v-icon start>mdi-gavel</v-icon>
          {{ $t("navbar.pools") }}
        </v-btn>
        <v-btn variant="text" class="mx-1 nav-link-btn" to="/products">
          <v-icon start>mdi-package-variant</v-icon>
          {{ $t("navbar.products") }}
        </v-btn>
      </div>

      <div class="d-flex align-center">
        <v-btn
          v-if="authStore.role === 'ROLE_CLIENT'"
          variant="text"
          class="mx-1 nav-link-btn"
          to="/my_requests"
        >
          <v-icon start>mdi-hand-pointing-up</v-icon>
          {{ $t("navbar.user_requests") }}
        </v-btn>

        <!-- Company: My Pools, My Requests -->
        <template
          v-if="
            authStore.role === 'ROLE_COMPANY_VERIFIED' ||
            authStore.role === 'ROLE_COMPANY_UNVERIFIED' ||
            authStore.role === 'ROLE_COMPANY_PENDING'
          "
        >
          <v-btn variant="text" class="mx-1 nav-link-btn" to="/my_pools">
            <v-icon start>mdi-gavel</v-icon>
            {{ $t("navbar.company_pools") }}
          </v-btn>
          <v-btn variant="text" class="mx-1 nav-link-btn" to="/my_products">
            <v-icon start>mdi-package-variant</v-icon>
            {{ $t("navbar.company_products") }}
          </v-btn>
        </template>

        <!-- Admin: Users, Companies -->
        <template v-if="authStore.role === 'ROLE_ADMIN'">
          <v-btn variant="text" class="mx-1 nav-link-btn" to="/admin/users">
            <v-icon start>mdi-account-group</v-icon>
            {{ $t("navbar.users") }}
          </v-btn>
          <v-btn variant="text" class="mx-1 nav-link-btn" to="/admin/companies">
            <v-icon start>mdi-office-building</v-icon>
            {{ $t("navbar.companies") }}
          </v-btn>
        </template>

        <!-- Language Toggle -->
        <v-menu offset-y>
          <template #activator="{ props }">
            <v-btn
              v-bind="props"
              variant="text"
              icon
              class="mx-1"
              :title="$t('language')"
            >
              <v-icon>mdi-translate</v-icon>
            </v-btn>
          </template>
          <v-list>
            <v-list-item
              @click="changeLocale('en')"
              :class="{ 'bg-primary': currentLocale === 'en' }"
            >
              <template #prepend>
                <v-icon :color="currentLocale === 'en' ? 'white' : ''">
                  {{ currentLocale === 'en' ? 'mdi-check' : '' }}
                </v-icon>
              </template>
              <v-list-item-title
                :class="{ 'text-white': currentLocale === 'en' }"
              >
                {{ $t('language.english') }}
              </v-list-item-title>
            </v-list-item>
            <v-list-item
              @click="changeLocale('es')"
              :class="{ 'bg-primary': currentLocale === 'es' }"
            >
              <template #prepend>
                <v-icon :color="currentLocale === 'es' ? 'white' : ''">
                  {{ currentLocale === 'es' ? 'mdi-check' : '' }}
                </v-icon>
              </template>
              <v-list-item-title
                :class="{ 'text-white': currentLocale === 'es' }"
              >
                {{ $t('language.spanish') }}
              </v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>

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
        <template v-if="authStore.isAuthenticated && userStore.currentUser">
          <v-menu offset-y>
            <template #activator="{ props }">
              <v-btn v-bind="props" variant="text" class="ml-2 user-menu-btn">
                <v-avatar size="32" color="secondary" class="mr-2">
                  <span class="text-caption font-weight-bold">
                    {{ getUserInitials() }}
                  </span>
                </v-avatar>
                <div class="d-flex flex-column align-start">
                  <span class="text-body-2 font-weight-medium">
                    {{ getUserDisplayName() }}
                  </span>
                  <v-chip
                    v-if="!userStore.currentUser.validated"
                    color="error"
                    size="x-small"
                    class="mt-1"
                    density="compact"
                  >
                    {{ $t("not_validated") }}
                  </v-chip>
                  <v-chip
                    v-if="authStore.role === 'ROLE_COMPANY_UNVERIFIED'"
                    color="warning"
                    size="x-small"
                    class="mt-1"
                    density="compact"
                  >
                    {{ $t("waiting_admin_verification") }}
                  </v-chip>
                  <v-chip
                    v-if="authStore.role === 'ROLE_COMPANY_PENDING'"
                    color="info"
                    size="x-small"
                    class="mt-1"
                    density="compact"
                  >
                    {{ $t("company_info_yet_to_add") }}
                  </v-chip>
                </div>
                <v-icon end size="small" class="ml-1">mdi-chevron-down</v-icon>
              </v-btn>
            </template>

            <v-list>
              <!-- User Info Header -->
              <v-list-item class="user-info-header">
                <template #prepend>
                  <v-avatar size="40" color="secondary">
                    <span class="text-body-1 font-weight-bold">
                      {{ getUserInitials() }}
                    </span>
                  </v-avatar>
                </template>
                <v-list-item-title class="font-weight-bold">
                  {{ getUserDisplayName() }}
                </v-list-item-title>
                <v-list-item-subtitle>
                  {{ userStore.currentUser.email }}
                </v-list-item-subtitle>
              </v-list-item>

              <v-divider />

              <!-- Validation Warning -->
              <v-list-item
                v-if="!userStore.currentUser.validated"
                class="validation-warning"
                disabled
              >
                <template #prepend>
                  <v-icon color="error">mdi-alert-circle</v-icon>
                </template>
                <v-list-item-title class="text-error text-caption">
                  {{ $t("account_not_validated") }}
                </v-list-item-title>
              </v-list-item>

              <v-list-item
                v-if="
                  userStore.currentUser.validated &&
                  companyStore.currentCompany &&
                  !companyStore.currentCompany.validated
                "
                class="validation-warning"
                disabled
              >
                <template #prepend>
                  <v-icon color="warning">mdi-alert</v-icon>
                </template>
                <v-list-item-title class="text-warning text-caption">
                  {{ $t("company_not_validated") }}
                </v-list-item-title>
              </v-list-item>

              <v-divider
                v-if="
                  !userStore.currentUser.validated ||
                  (companyStore.currentCompany &&
                    !companyStore.currentCompany.validated)
                "
              />

              <!-- Menu Items -->
              <v-list-item to="/profile">
                <template #prepend>
                  <v-icon>mdi-account-circle</v-icon>
                </template>
                <v-list-item-title>{{ $t("profile") }}</v-list-item-title>
              </v-list-item>

              <v-divider />

              <v-list-item @click="handleLogout">
                <template #prepend>
                  <v-icon color="error">mdi-logout</v-icon>
                </template>
                <v-list-item-title>{{ $t("logout") }}</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>

        <!-- Login Button -->
        <template v-else>
          <v-btn variant="text" to="/login" class="mx-1 nav-link-btn">
            <v-icon start>mdi-login</v-icon>
            {{ $t("login") }}
          </v-btn>
        </template>
      </div>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">
import { ref, computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useAuthStore } from "@/stores/auth";
import { useUserStore } from "@/stores/user";
import { useCompanyStore } from "@/stores/company";
import { useRouter } from "vue-router";
import { useTheme } from "@/composables/useTheme";
import { useTheme as useVuetifyTheme } from "vuetify";
import { setLocale, type Locale } from "@/i18n";

const authStore = useAuthStore();
const userStore = useUserStore();
const companyStore = useCompanyStore();
const router = useRouter();
const { toggleTheme, getCurrentTheme } = useTheme();
const vuetifyTheme = useVuetifyTheme();
const { locale } = useI18n();

// Language toggle - use computed to stay in sync with i18n
const currentLocale = computed<Locale>(() => locale.value as Locale);

const changeLocale = (newLocale: Locale) => {
  setLocale(newLocale);
};

const getThemeIcon = () => {
  const currentTheme = vuetifyTheme.global.name.value;
  return currentTheme === "dark" ? "mdi-weather-sunny" : "mdi-weather-night";
};

const getThemeTooltip = () => {
  const currentTheme = vuetifyTheme.global.name.value;
  const themeInfo = getCurrentTheme();

  if (themeInfo.isAuto) {
    return `Auto (${
      currentTheme === "dark" ? "Dark" : "Light"
    }) - Click to override`;
  }
  return `Switch to ${currentTheme === "dark" ? "Light" : "Dark"} theme`;
};

const handleLogout = async () => {
  await authStore.logout();
  router.push("/");
};

// Get user display name
const getUserDisplayName = () => {
  if (!userStore.currentUser) return "User";
  return (
    userStore.currentUser.firstName ||
    userStore.currentUser.email?.split("@")[0] ||
    "User"
  );
};

// Get user initials
const getUserInitials = () => {
  if (!userStore.currentUser) return "U";

  const user = userStore.currentUser;
  if (user.firstName && user.lastName) {
    return `${user.firstName[0]}${user.lastName[0]}`.toUpperCase();
  }
  if (user.firstName || user.lastName) {
    const name = user.firstName || user.lastName || "";
    return name.substring(0, 2).toUpperCase();
  }
  if (user.email) {
    return user.email.substring(0, 2).toUpperCase();
  }
  return "U";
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
  0% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(20deg);
  }
  35% {
    transform: rotate(-10deg);
  }
  45% {
    transform: rotate(10deg);
  }
  55% {
    transform: rotate(-5deg);
  }
  65% {
    transform: rotate(5deg);
  }
  75% {
    transform: rotate(-2deg);
  }
  100% {
    transform: rotate(0deg);
  }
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

/* User Menu Button */
.user-menu-btn {
  border-radius: 24px !important;
  padding: 4px 12px !important;
  height: auto !important;
  min-height: 40px !important;
  transition: background-color 0.3s;
}

.user-menu-btn:hover {
  background-color: rgba(255, 255, 255, 0.15) !important;
}

/* User Info Header in Menu */
.user-info-header {
  background-color: rgba(0, 0, 0, 0.02);
  pointer-events: none;
}

.v-theme--dark .user-info-header {
  background-color: rgba(255, 255, 255, 0.05);
}

/* Validation Warning */
.validation-warning {
  background-color: rgba(211, 47, 47, 0.08);
  opacity: 1 !important;
}

.v-theme--dark .validation-warning {
  background-color: rgba(211, 47, 47, 0.12);
}

/* Ensure text doesn't get truncated */
.v-toolbar-title {
  white-space: nowrap !important;
  overflow: visible !important;
  text-overflow: clip !important;
}
</style>

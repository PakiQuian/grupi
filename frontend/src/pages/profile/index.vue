<template>
  <v-container class="py-8">
    <v-row justify="center">
      <v-col cols="12" md="8" lg="6">
        <!-- User Profile Card -->
        <v-card v-if="user" class="elevation-4 mb-6">
          <!-- Header with gradient -->
          <v-card-title class="profile-header pa-6 text-center">
            <div class="profile-avatar mb-4">
              <v-avatar size="120" color="primary">
                <span class="text-h3 text-white">
                  {{ getInitials(user) }}
                </span>
              </v-avatar>
            </div>
            <h1 class="text-h4 font-weight-bold text-white mb-2">
              {{ user.displayName || user.firstName || user.name || "User" }}
              {{ user.lastName || "" }}
            </h1>
            <p class="text-subtitle-1 text-white opacity-90">
              {{ user.email }}
            </p>
          </v-card-title>

          <v-divider />

          <!-- User Information -->
          <v-card-text class="pa-6">
            <v-row>
              <!-- Left Column -->
              <v-col cols="12" md="6">
                <v-list class="bg-transparent">
                  <!-- User ID -->
                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-identifier</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >User ID</v-list-item-title
                    >
                    <v-list-item-subtitle>{{ user.id }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" />

                  <!-- Email -->
                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-email</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Email</v-list-item-title
                    >
                    <v-list-item-subtitle>{{ user.email }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" />

                  <!-- Name -->
                  <v-list-item v-if="user.firstName || user.name">
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-account</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Name</v-list-item-title
                    >
                    <v-list-item-subtitle>
                      {{ user.firstName || user.name }} {{ user.lastName || "" }}
                    </v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" v-if="user.firstName || user.name" />

                  <!-- Location -->
                  <v-list-item v-if="user.location">
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-map-marker</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Location</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      user.location.name
                    }}</v-list-item-subtitle>
                  </v-list-item>
                </v-list>
              </v-col>

              <!-- Right Column -->
              <v-col cols="12" md="6">
                <v-list class="bg-transparent">
                  <!-- Company -->
                  <v-list-item v-if="user.company">
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-domain</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Company</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      user.company.name
                    }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" v-if="user.company" />

                  <!-- Verification Status -->
                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon :color="user.validated ? 'success' : 'warning'">
                        {{
                          user.validated ? "mdi-check-circle" : "mdi-clock-alert"
                        }}
                      </v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Account Status</v-list-item-title
                    >
                    <v-list-item-subtitle>
                      <v-chip
                        :color="user.validated ? 'success' : 'warning'"
                        size="small"
                        variant="flat"
                      >
                        {{ user.validated ? "Verified" : "Pending Verification" }}
                      </v-chip>
                    </v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" />

                  <!-- Admin Badge -->
                  <v-list-item v-if="user.admin">
                    <template v-slot:prepend>
                      <v-icon color="error">mdi-shield-crown</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Role</v-list-item-title
                    >
                    <v-list-item-subtitle>
                      <v-chip color="error" size="small" variant="flat">
                        Administrator
                      </v-chip>
                    </v-list-item-subtitle>
                  </v-list-item>
                </v-list>
              </v-col>
            </v-row>
          </v-card-text>

          <!-- Validation Alert -->
          <v-card-text
            v-if="isCurrentUser && user && !user.validated"
            class="pa-6 pt-0"
          >
            <v-alert type="warning" variant="tonal" prominent class="mb-0">
              <template #prepend>
                <v-icon size="32">mdi-shield-alert</v-icon>
              </template>
              <div
                class="d-flex flex-column flex-sm-row align-start align-sm-center justify-space-between"
              >
                <div class="mb-3 mb-sm-0">
                  <div class="text-subtitle-1 font-weight-bold mb-1">
                    Account Validation Required
                  </div>
                  <div class="text-body-2">
                    Please validate your account to access all features.
                  </div>
                </div>
                <v-btn
                  color="warning"
                  variant="elevated"
                  to="/validate-account"
                  prepend-icon="mdi-check-decagram"
                  class="text-none"
                >
                  Validate Now
                </v-btn>
              </div>
            </v-alert>
          </v-card-text>

          <!-- Actions -->
          <v-card-actions class="pa-6 pt-0" v-if="isCurrentUser">
            <v-btn
              color="primary"
              variant="flat"
              size="large"
              block
              prepend-icon="mdi-pencil"
            >
              Edit Profile
            </v-btn>
          </v-card-actions>
        </v-card>

        <!-- Loading State -->
        <v-card v-else-if="isLoading" class="elevation-4">
          <v-card-text class="text-center py-12">
            <v-progress-circular indeterminate color="primary" size="64" />
            <p class="mt-4 text-body-1">Loading user profile...</p>
          </v-card-text>
        </v-card>

        <!-- Error State -->
        <v-card v-else class="elevation-4">
          <v-card-text class="text-center py-12">
            <v-icon size="64" color="error" class="mb-4"
              >mdi-alert-circle</v-icon
            >
            <p class="text-h6 text-error mb-2">User Not Found</p>
            <p class="text-body-2 text-medium-emphasis">
              The user you're looking for doesn't exist or you don't have
              permission to view it.
            </p>
            <v-btn color="primary" variant="flat" class="mt-4" to="/">
              Go Home
            </v-btn>
          </v-card-text>
        </v-card>

        <!-- Company Status Card -->
        <v-card
          v-if="isCurrentUser && isCompanyUser"
          class="elevation-4 company-status-card"
        >
          <!-- Header with gradient -->
          <v-card-title
            :class="`company-header ${companyStatusColor} pa-6 text-center`"
          >
            <div class="company-avatar mb-4">
              <v-avatar
                v-if="currentCompany && companyImageUrl"
                size="120"
                class="elevation-4"
              >
                <v-img
                  :src="companyImageUrl"
                  :alt="currentCompany?.name || 'Company'"
                  cover
                />
              </v-avatar>
              <v-avatar
                v-else
                :color="companyStatusColor"
                size="120"
                class="elevation-4"
              >
                <v-icon size="60" color="white">
                  {{ companyStatusIcon }}
                </v-icon>
              </v-avatar>
            </div>
            <h1 class="text-h4 font-weight-bold text-white mb-2">
              {{ currentCompany?.name || "Company Information" }}
            </h1>
            <v-chip
              :color="companyStatusColor"
              size="small"
              variant="flat"
              class="mt-1"
            >
              {{ companyStatusChip }}
            </v-chip>
          </v-card-title>

          <v-divider />

          <!-- Company Information -->
          <v-card-text class="pa-6">
            <div v-if="!currentCompany" class="text-body-1 mb-4 text-center">
              {{ companyStatusMessage }}
            </div>

            <v-row v-else>
              <!-- Left Column -->
              <v-col cols="12" md="6">
                <v-list class="bg-transparent">
                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-domain</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Company Name</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      currentCompany.name
                    }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" />

                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-email</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Email</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      currentCompany.email
                    }}</v-list-item-subtitle>
                  </v-list-item>
                </v-list>
              </v-col>

              <!-- Right Column -->
              <v-col cols="12" md="6">
                <v-list class="bg-transparent">
                  <v-list-item>
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-map-marker</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Address</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      currentCompany.address
                    }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" />

                  <v-list-item v-if="currentCompany.phone">
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-phone</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >Phone</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      currentCompany.phone
                    }}</v-list-item-subtitle>
                  </v-list-item>

                  <v-divider class="my-2" v-if="currentCompany.phone" />

                  <v-list-item v-if="currentCompany.cbu">
                    <template v-slot:prepend>
                      <v-icon color="primary">mdi-bank</v-icon>
                    </template>
                    <v-list-item-title class="font-weight-medium"
                      >CBU</v-list-item-title
                    >
                    <v-list-item-subtitle>{{
                      currentCompany.cbu
                    }}</v-list-item-subtitle>
                  </v-list-item>
                </v-list>
              </v-col>
            </v-row>

            <v-card-actions class="pa-0 mt-4">
              <v-btn
                v-if="!currentCompany"
                color="primary"
                variant="elevated"
                size="large"
                block
                to="/add-company"
                prepend-icon="mdi-plus-circle"
                class="text-none"
              >
                Add Company Information
              </v-btn>
              <v-btn
                v-else
                color="primary"
                variant="elevated"
                size="large"
                block
                to="/add-company"
                prepend-icon="mdi-pencil"
                class="text-none"
              >
                Edit Company Information
              </v-btn>
            </v-card-actions>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<style scoped>
.profile-header {
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-primary)) 0%,
    rgb(var(--v-theme-secondary)) 100%
  );
  position: relative;
  overflow: hidden;
}

.profile-header::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(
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

.profile-avatar {
  position: relative;
  z-index: 2;
}

.v-list-item {
  min-height: 60px;
}

.v-theme--dark .v-card {
  background: #1e1e1e !important;
}

.company-header {
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-primary)) 0%,
    rgb(var(--v-theme-secondary)) 100%
  );
  position: relative;
  overflow: hidden;
}

.company-header.info {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
}

.company-header.warning {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
}

.company-header.success {
  background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
}

.company-header::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(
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

.company-avatar {
  position: relative;
  z-index: 2;
}

.company-status-card {
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

<script setup lang="ts">
import { computed } from "vue";
import { useUserStore } from "@/stores/user";
import { useAuthStore } from "@/stores/auth";
import { useCompanyStore } from "@/stores/company";
import type { User } from "@/models";

const userStore = useUserStore();
const authStore = useAuthStore();
const companyStore = useCompanyStore();

const user = computed(() => userStore.currentUser);
const isLoading = computed(() => userStore.isLoading);
const currentCompany = computed(() => companyStore.currentCompany);

const isCurrentUser = computed(() => true);
const isCompanyUser = computed(() => authStore.isCompany);

// Company status computed properties
const companyStatusColor = computed(() => {
  if (!currentCompany.value) {
    return "info"; // Company info not yet added
  }
  if (!currentCompany.value.validated) {
    return "warning"; // Company not validated
  }
  return "success"; // Company validated
});

const companyStatusIcon = computed(() => {
  if (!currentCompany.value) {
    return "mdi-information";
  }
  if (!currentCompany.value.validated) {
    return "mdi-clock-alert";
  }
  return "mdi-check-circle";
});

const companyStatusMessage = computed(() => {
  if (!currentCompany.value) {
    return "Company information has not been added yet. Please complete your company profile to start using company features.";
  }
  if (!currentCompany.value.validated) {
    return "Your company information is pending admin verification. Once verified, you'll have access to all company features.";
  }
  return "Your company has been verified and is active. You have access to all company features.";
});

const companyStatusChip = computed(() => {
  if (!currentCompany.value) {
    return "Info Pending";
  }
  if (!currentCompany.value.validated) {
    return "Pending Verification";
  }
  return "Verified";
});

const companyImageUrl = computed(() => {
  if (!currentCompany.value?.documentId) {
    return null;
  }
  const baseURL = import.meta.env.VITE_API_BASE_URL || "/api";
  return `${baseURL}/documents/${currentCompany.value.documentId}`;
});

const getInitials = (user: User): string => {
  if (user.firstName && user.lastName) {
    return `${user.firstName[0]}${user.lastName[0]}`.toUpperCase();
  }
  if (user.firstName || user.name) {
    const name = user.firstName || user.name || "";
    return name.substring(0, 2).toUpperCase();
  }
  if (user.email) {
    return user.email.substring(0, 2).toUpperCase();
  }
  return "U";
};
</script>

<template>
  <v-container class="py-8">
    <v-row justify="center">
      <v-col cols="12" md="8" lg="6">
        <v-btn variant="text" color="primary" class="mb-4" to="/profile" prepend-icon="mdi-chevron-left">
          {{ $t('back_to_profile') }}
        </v-btn>
        <v-card class="elevation-8 rounded-xl overflow-hidden">
          <v-card-title class="profile-form-header pa-6 text-center">
            <div class="d-flex align-center justify-center">
              <v-avatar color="primary" size="64" class="mr-4 elevation-4">
                <v-icon size="36" color="white">mdi-account</v-icon>
              </v-avatar>
              <div>
                <h1 class="text-h4 font-weight-bold text-white mb-1">{{ $t('edit_profile') }}</h1>
                <p class="text-subtitle-2 text-white opacity-90">{{ $t('update_personal_information') }}</p>
              </div>
            </div>
          </v-card-title>
          <v-divider />
          <v-expand-transition>
            <v-alert v-if="error" type="error" variant="tonal" class="ma-6 mb-0" closable prominent @click:close="error = null">
              <template #prepend>
                <v-icon size="32">mdi-alert-circle</v-icon>
              </template>
              {{ error }}
            </v-alert>
          </v-expand-transition>
          <v-card-text class="pa-6">
            <v-form @submit.prevent="handleSubmit" ref="profileForm">
              <v-row>
                <!-- Email (read-only) -->
                <v-col cols="12">
                  <v-text-field v-model="form.email" :label="$t('email')" variant="outlined" prepend-inner-icon="mdi-email" density="comfortable" disabled />
                </v-col>
                <!-- First Name -->
                <v-col cols="12" sm="6">
                  <v-text-field v-model="form.firstName" :label="$t('first_name')" variant="outlined" prepend-inner-icon="mdi-account" density="comfortable" :rules="[rules.required]" required />
                </v-col>
                <!-- Last Name -->
                <v-col cols="12" sm="6">
                  <v-text-field v-model="form.lastName" :label="$t('last_name')" variant="outlined" prepend-inner-icon="mdi-account" density="comfortable" :rules="[rules.required]" required />
                </v-col>
                <!-- Preferred Location -->
                <v-col cols="12">
                  <v-select
                    v-model="form.locationId"
                    :label="$t('preferred_location')"
                    :items="locations"
                    item-title="name"
                    item-value="id"
                    variant="outlined"
                    prepend-inner-icon="mdi-map-marker"
                    density="comfortable"
                    :rules="[rules.required]"
                    required
                  />
                </v-col>
              </v-row>
              <v-card-actions class="pa-0 mt-4">
                <v-spacer />
                <v-btn variant="text" color="grey" @click="$router.push('/profile')">{{ $t('cancel') }}</v-btn>
                <v-btn type="submit" color="primary" variant="elevated" size="large" :loading="submitting" :disabled="!isFormValid" prepend-icon="mdi-check" class="px-6">
                  {{ submitting ? $t('saving') : $t('save_changes') }}
                </v-btn>
              </v-card-actions>
            </v-form>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { useAuthStore } from '@/stores/auth';
import { useLocationsStore } from '@/stores/locations';
import { useNotifications } from '@/composables/useNotifications';
import { userService } from '@/services';
const { t } = useI18n();

const router = useRouter();
const authStore = useAuthStore();
const locationsStore = useLocationsStore();
const { showSuccess, showError } = useNotifications();

const profileForm = ref();
const submitting = ref(false);
const error = ref<string | null>(null);

const form = ref({
  email: '',
  firstName: '',
  lastName: '',
  locationId: null as number | null,
});

const rules = {
  required: (v: string) => !!v || t('field_required'),
};

const locations = computed(() => locationsStore.items);

const isFormValid = computed(() => {
  return form.value.firstName && form.value.lastName && form.value.locationId;
});

onMounted(async () => {
  await locationsStore.fetchAll();
  const user = authStore.currentUser;
  if (user) {
    form.value.email = user.email;
    form.value.firstName = user.firstName;
    form.value.lastName = user.lastName;
    form.value.locationId = authStore.preferredLocation?.id || null;
  }
});

const handleSubmit = async () => {
  if (!profileForm.value) return;
  const { valid } = await profileForm.value.validate();
  if (!valid) {
    error.value = t('please_fill_all_fields_correctly');
    return;
  }
  submitting.value = true;
  error.value = null;
  try {
    await userService.update(authStore.currentUser!.id, {
      firstName: form.value.firstName,
      lastName: form.value.lastName,
      locationId: form.value.locationId!,
    });
    await authStore.fetchUserCompanyAndLocation(authStore.userId!, authStore.role!);
    showSuccess(t('profile_updated_successfully'));
    router.push('/profile');
  } catch (err) {
    error.value = err instanceof Error ? err.message : t('failed_to_update_profile');
    showError(t('failed_to_update_profile'));
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.profile-form-header {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  position: relative;
  overflow: hidden;
}
.profile-form-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(255, 255, 255, 0.1) 0%, transparent 50%), radial-gradient(circle at 70% 30%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
}
.v-card {
  border-radius: 16px;
  transition: all 0.3s ease;
}
.v-text-field {
  transition: all 0.3s ease;
}
:deep(.v-field--focused) {
  transform: scale(1.01);
}
</style>

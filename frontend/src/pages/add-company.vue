<template>
  <v-container class="py-8">
    <v-row justify="center">
      <v-col cols="12" md="10" lg="8">
        <!-- Back Button -->
        <v-btn variant="text" color="primary" class="mb-4" to="/profile" prepend-icon="mdi-chevron-left">{{ $t('back_to_profile') }}</v-btn>

        <!-- Company Form Card -->
        <v-card class="elevation-8 rounded-xl overflow-hidden">
          <!-- Header -->
          <v-card-title class="company-form-header pa-6 text-center">
            <div class="d-flex align-center justify-center">
              <v-avatar color="white" size="64" class="mr-4 elevation-4">
                <v-icon size="36" color="primary">mdi-office-building</v-icon>
              </v-avatar>
              <div>
                <h1 class="text-h4 font-weight-bold text-white mb-1">
                  {{ isEditing ? $t('edit_company_information') : $t('add_company_information') }}
                </h1>
                <p class="text-subtitle-2 text-white opacity-90">
                  {{ isEditing ? $t('update_company_details') : $t('fill_company_details') }}
                </p>
              </div>
            </div>
          </v-card-title>

          <v-divider />

          <!-- Error Alert -->
          <v-expand-transition>
            <v-alert v-if="error" type="error" variant="tonal" class="ma-6 mb-0" closable prominent @click:close="error = null">
              <template #prepend>
                <v-icon size="32">mdi-alert-circle</v-icon>
              </template>
              {{ error }}
            </v-alert>
          </v-expand-transition>

          <v-card-text class="pa-6">
            <v-form @submit.prevent="handleSubmit" ref="companyForm">
              <v-row>
                <!-- Company Name -->
                <v-col cols="12" md="6">
                  <v-text-field
                    v-model="form.name"
                    :label="$t('company_name')"
                    :placeholder="$t('company_name_placeholder')"
                    variant="outlined"
                    :rules="[rules.required, rules.nameLength]"
                    prepend-inner-icon="mdi-domain"
                    density="comfortable"
                    :disabled="submitting || isEditing"
                    :hint="isEditing ? $t('company_name_cannot_change') : undefined"
                    persistent-hint
                  />
                </v-col>

                <!-- Email -->
                <v-col cols="12" md="6">
                  <v-text-field
                    v-model="form.email"
                    :label="$t('company_email')"
                    :placeholder="$t('company_email_placeholder')"
                    type="email"
                    variant="outlined"
                    :rules="[rules.required, rules.email, rules.emailLength]"
                    prepend-inner-icon="mdi-email"
                    density="comfortable"
                    :disabled="submitting"
                  />
                </v-col>

                <!-- Address -->
                <v-col cols="12">
                  <v-text-field
                    v-model="form.address"
                    :label="$t('address')"
                    :placeholder="$t('company_address_placeholder')"
                    variant="outlined"
                    :rules="[rules.required, rules.addressLength]"
                    prepend-inner-icon="mdi-map-marker"
                    density="comfortable"
                    :disabled="submitting"
                  />
                </v-col>

                <!-- Phone -->
                <v-col cols="12" md="6">
                  <v-text-field
                    v-model="form.phone"
                    :label="$t('phone_number')"
                    :placeholder="$t('phone_placeholder')"
                    variant="outlined"
                    :rules="[rules.required, rules.phone]"
                    prepend-inner-icon="mdi-phone"
                    density="comfortable"
                    :disabled="submitting"
                  />
                </v-col>

                <!-- CBU -->
                <v-col cols="12" md="6">
                  <v-text-field v-model="form.cbu" :label="$t('cbu')" :placeholder="$t('cbu_placeholder')" variant="outlined" :rules="[rules.required, rules.cbu]" prepend-inner-icon="mdi-bank" density="comfortable" :disabled="submitting" />
                </v-col>

                <!-- Company Image -->
                <v-col cols="12">
                  <v-card variant="outlined" class="pa-4">
                    <div class="d-flex align-center mb-3">
                      <v-icon color="primary" class="mr-2">mdi-image</v-icon>
                      <div class="text-subtitle-1 font-weight-medium">{{ $t('company_logo_image') }}</div>
                    </div>
                    <v-file-input
                      v-model="imageFile"
                      :label="isEditing ? $t('select_new_image_optional') : $t('select_image')"
                      accept="image/*"
                      variant="outlined"
                      prepend-icon="mdi-camera"
                      :rules="isEditing ? [] : [rules.imageRequired]"
                      :disabled="submitting || uploadingImage"
                      density="comfortable"
                      :multiple="false"
                      show-size
                      @update:model-value="handleImageSelect"
                    />
                    <v-progress-linear v-if="uploadingImage" indeterminate color="primary" class="mt-2" />
                    <v-alert v-if="imageId" type="success" variant="tonal" class="mt-3" density="compact">
                      <template #prepend>
                        <v-icon>mdi-check-circle</v-icon>
                      </template>
                      {{ $t('image_uploaded_success') }}
                    </v-alert>
                    <p class="text-caption text-medium-emphasis mt-2">
                      {{ isEditing ? $t('upload_new_logo_optional') : $t('upload_logo_required') }}
                    </p>
                  </v-card>
                </v-col>
              </v-row>

              <!-- Form Actions -->
              <v-card-actions class="pa-0 mt-4">
                <v-spacer />
                <v-btn variant="text" color="grey" @click="$router.push('/profile')" :disabled="submitting">{{ $t('cancel') }}</v-btn>
                <v-btn type="submit" color="primary" variant="elevated" size="large" :loading="submitting" :disabled="!isFormValid || uploadingImage" prepend-icon="mdi-check" class="px-6">
                  {{ submitting ? (isEditing ? $t('updating') : $t('submitting')) : isEditing ? $t('update') : $t('submit') }}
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
import { companyService, documentService } from '@/services';
import { useAuthStore } from '@/stores/auth';
import { useNotifications } from '@/composables/useNotifications';
import type { CreateCompanyData } from '@/services/CompanyService';

const { t } = useI18n();

const router = useRouter();
const authStore = useAuthStore();
const { showSuccess, showError } = useNotifications();

const companyForm = ref();
const submitting = ref(false);
const uploadingImage = ref(false);
const error = ref<string | null>(null);
const imageFile = ref<File | null>(null);
const imageId = ref<number | null>(null);
const isEditing = ref(false);
const companyId = ref<number | null>(null);

const form = ref<CreateCompanyData>({
  name: '',
  address: '',
  email: '',
  phone: '',
  cbu: '',
  imageId: 0,
});

// Check if we're editing an existing company
onMounted(() => {
  if (authStore.currentCompany) {
    isEditing.value = true;
    companyId.value = authStore.currentCompany.id;
    form.value = {
      name: authStore.currentCompany.name,
      address: authStore.currentCompany.address,
      email: authStore.currentCompany.email,
      phone: authStore.currentCompany.phone,
      cbu: authStore.currentCompany.cbu,
      imageId: 0,
    };
    // Note: We can't pre-fill imageId without fetching the document
    // The user will need to upload a new image if they want to change it
  }
});

const rules = {
  required: (value: string) => !!value || t('field_required'),
  nameLength: (value: string) => (value && value.length >= 1 && value.length <= 30) || t('company_name_length'),
  email: (value: string) => {
    const pattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return pattern.test(value) || t('invalid_email_format');
  },
  emailLength: (value: string) => (value && value.length >= 1 && value.length <= 30) || t('company_email_length'),
  addressLength: (value: string) => (value && value.length >= 1 && value.length <= 100) || t('company_address_length'),
  phone: (value: string) => {
    const pattern = /^\+?\d{1,15}$/;
    return pattern.test(value) || t('invalid_phone_format');
  },
  cbu: (value: string) => {
    const pattern = /^\d{1,22}$/;
    return pattern.test(value) || t('cbu_length');
  },
  imageRequired: () => imageId.value !== null || t('company_image_required'),
};

const isFormValid = computed(() => {
  const baseValid = form.value.name && form.value.email && form.value.address && form.value.phone && form.value.cbu;

  if (isEditing.value) {
    return baseValid; // Image is optional when editing
  }
  return baseValid && imageId.value !== null; // Image is required when creating
});

const handleImageSelect = async (files: File | File[] | null) => {
  let file: File | null = null;

  if (Array.isArray(files)) {
    file = files.length > 0 ? files[0] : null;
  } else {
    file = files;
  }

  if (!file) {
    imageId.value = null;
    return;
  }

  // Validate it's actually a File object
  if (!(file instanceof File)) {
    error.value = t('selected_item_not_file');
    imageId.value = null;
    return;
  }

  // Validate file size (e.g., max 10MB)
  const maxSize = 10 * 1024 * 1024; // 10MB
  if (file.size > maxSize) {
    error.value = t('file_size_exceeds_limit');
    imageId.value = null;
    return;
  }

  uploadingImage.value = true;
  error.value = null;

  try {
    const document = await documentService.upload(file);
    imageId.value = document.id;
  } catch (err) {
    error.value = err instanceof Error ? err.message : t('failed_to_upload_image');
    imageFile.value = null;
    imageId.value = null;
    showError(t('failed_to_upload_image'));
  } finally {
    uploadingImage.value = false;
  }
};

const handleSubmit = async () => {
  if (!companyForm.value) return;

  const { valid } = await companyForm.value.validate();
  if (!valid) {
    error.value = t('please_fill_all_fields_correctly');
    return;
  }

  if (!isEditing.value && !imageId.value) {
    error.value = t('please_upload_company_image');
    return;
  }

  submitting.value = true;
  error.value = null;

  try {
    if (isEditing.value && companyId.value) {
      // Update existing company
      const editData = {
        address: form.value.address,
        email: form.value.email,
        phone: form.value.phone,
        cbu: form.value.cbu,
      };

      await companyService.update(companyId.value, editData);

      // Refresh user and company data
      await authStore.fetchUserCompanyAndLocation(authStore.userId!, authStore.role!);

      showSuccess(t('company_info_updated_success'));
    } else {
      // Create new company
      if (!imageId.value) {
        error.value = t('please_upload_company_image');
        submitting.value = false;
        return;
      }

      const companyData: CreateCompanyData = {
        ...form.value,
        imageId: imageId.value,
      };

      await companyService.create(companyData);

      // Refresh user and company data
      await authStore.fetchUserCompanyAndLocation(authStore.userId!, authStore.role!);

      showSuccess(t('company_info_added_success'));
    }

    router.push('/profile');
  } catch (err) {
    error.value = err instanceof Error ? err.message : isEditing.value ? t('failed_to_update_company') : t('failed_to_create_company');
    showError(isEditing.value ? t('failed_to_update_company') : t('failed_to_create_company'));
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.company-form-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

.company-form-header::before {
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

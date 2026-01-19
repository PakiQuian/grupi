<template>
  <div class="pool-create-page">
    <v-container fluid class="d-flex justify-center align-center min-vh-100 pa-4">
      <v-row justify="center" class="w-100 ma-0">
        <v-col cols="12" sm="10" md="8" lg="6" xl="5">
          <v-card class="pool-card elevation-12 rounded-xl overflow-hidden">
            <v-card-title class="pool-header pa-6 text-center">
              <div class="header-section">
                <v-icon size="64" color="white" class="mb-3">mdi-account-group-outline</v-icon>
                <h1 class="text-h4 font-weight-bold text-white mb-1">
                  {{ $t('create_pool') }}
                </h1>
                <p class="text-subtitle-2 text-white opacity-90">
                  {{ $t('create_pool_subtitle') }}
                </p>
              </div>
            </v-card-title>

            <v-card-text class="pa-6">
              <v-form @submit.prevent="handleCreate" ref="poolForm">
                <v-select
                  v-model="form.productUri"
                  :label="$t('pool_product')"
                  :items="companyProducts"
                  item-title="name"
                  item-value="selfUri"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-package-variant"
                  color="primary"
                  class="mb-2"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.productUri"
                  :loading="isLoadingProducts"
                  required
                >
                  <template #item="{ props, item }">
                    <v-list-item v-bind="props">
                      <template #prepend>
                        <v-avatar size="40">
                          <v-img :src="item.raw.imageUrl" />
                        </v-avatar>
                      </template>
                      <template #subtitle>
                        {{ formatCurrency(item.raw.price) }}
                      </template>
                    </v-list-item>
                  </template>
                </v-select>

                <v-select
                  v-model="form.locationUri"
                  :label="$t('pool_location')"
                  :items="locations"
                  item-title="name"
                  item-value="selfUri"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-map-marker"
                  color="primary"
                  class="mb-2"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.locationUri"
                  required
                />

                <v-row>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model.number="form.minQuantity"
                      :label="$t('pool_min_quantity')"
                      type="number"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-counter"
                      color="primary"
                      class="mb-2"
                      :rules="minQuantityRules"
                      :error-messages="fieldErrors.minQuantity"
                      min="1"
                      required
                    />
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-text-field
                      v-model.number="form.downPayment"
                      :label="$t('pool_down_payment')"
                      type="number"
                      variant="outlined"
                      density="comfortable"
                      prepend-inner-icon="mdi-percent"
                      color="primary"
                      class="mb-2"
                      :rules="downPaymentRules"
                      :error-messages="fieldErrors.downPayment"
                      suffix="%"
                      min="0"
                      max="100"
                      required
                    />
                  </v-col>
                </v-row>

                <v-alert type="info" variant="tonal" density="compact" class="mb-4" icon="mdi-information">
                  {{ $t('pool_info_message') }}
                </v-alert>

                <v-btn type="submit" color="primary" size="x-large" block :loading="isLoading" :disabled="!isFormValid" class="pool-btn mb-4" elevation="2">
                  <template #prepend v-if="!isLoading">
                    <v-icon>mdi-plus-circle</v-icon>
                  </template>
                  {{ $t('create_pool') }}
                </v-btn>

                <v-btn variant="outlined" color="grey" size="large" block @click="handleCancel" :disabled="isLoading">
                  <template #prepend>
                    <v-icon>mdi-close</v-icon>
                  </template>
                  {{ $t('cancel') }}
                </v-btn>
              </v-form>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { useNotifications } from '@/composables/useNotifications';
import { poolService, productService } from '@/services';
import { useAuthStore } from '@/stores/auth';
import { useLocationsStore } from '@/stores/locations';
import type { Product } from '@/models';
import { UserRole } from '@/models/UserRole';
import { formatCurrency } from '@/utils/currency';

definePage({
  meta: {
    requiresAuth: true,
    allowedRoles: [UserRole.COMPANY_VERIFIED],
  },
});

const router = useRouter();
const { t } = useI18n();
const { showSuccess, handleApiError } = useNotifications();
const authStore = useAuthStore();
const locationsStore = useLocationsStore();

const poolForm = ref();
const isLoading = ref(false);
const isLoadingProducts = ref(false);
const companyProducts = ref<Array<Product & { imageUrl: string }>>([]);

const form = ref({
  productUri: null as string | null,
  locationUri: null as string | null,
  minQuantity: null as number | null,
  downPayment: 0,
});

const fieldErrors = ref({
  productUri: '',
  locationUri: '',
  minQuantity: '',
  downPayment: '',
});

const locations = computed(() => locationsStore.items);

const isFormValid = computed(() => {
  return form.value.productUri !== null && form.value.locationUri !== null && form.value.minQuantity !== null && form.value.minQuantity >= 1 && form.value.downPayment !== null && form.value.downPayment >= 0 && form.value.downPayment <= 100;
});

const rules = {
  required: (v: any) => !!v || t('field_required'),
};

const minQuantityRules = [(v: number) => (v !== null && v !== undefined) || t('field_required'), (v: number) => v >= 1 || t('pool_min_quantity_min')];

const downPaymentRules = [(v: number) => (v !== null && v !== undefined) || t('field_required'), (v: number) => v >= 0 || t('pool_down_payment_min'), (v: number) => v <= 100 || t('pool_down_payment_max')];

const loadCompanyProducts = async () => {
  try {
    isLoadingProducts.value = true;

    const company = authStore.currentCompany;
    if (!company) {
      throw new Error('No company found');
    }

    const response = await productService.list({ company_id: company.id, active: true });

    companyProducts.value = response.data.map((product: Product) => ({
      ...product,
      imageUrl: product.imageUri,
    }));
  } catch (error) {
    console.error('Failed to load company products:', error);
    handleApiError(error);
  } finally {
    isLoadingProducts.value = false;
  }
};

const loadLocations = async () => {
  try {
    await locationsStore.fetchAll();
  } catch (error) {
    console.error('Failed to load locations:', error);
    handleApiError(error);
  }
};

const handleCreate = async () => {
  if (!poolForm.value) return;

  const { valid } = await poolForm.value.validate();
  if (!valid) return;

  try {
    isLoading.value = true;

    fieldErrors.value = {
      productUri: '',
      locationUri: '',
      minQuantity: '',
      downPayment: '',
    };

    const createData = {
      productUri: form.value.productUri!,
      locationUri: form.value.locationUri!,
      minQuantity: form.value.minQuantity!,
      downPayment: form.value.downPayment,
    };

    await poolService.create(createData);
    showSuccess('pool_created_success');
    router.push('/pools');
  } catch (err) {
    console.error('Pool creation failed:', err);
    const { validationErrors } = handleApiError(err);
    if (validationErrors && Object.keys(validationErrors).length > 0) {
      fieldErrors.value = {
        ...fieldErrors.value,
        ...validationErrors,
      };
    }
  } finally {
    isLoading.value = false;
  }
};

const handleCancel = () => {
  router.back();
};

onMounted(async () => {
  try {
    await Promise.all([loadCompanyProducts(), loadLocations()]);
  } catch (error) {
    console.error('Failed to initialize pool creation:', error);
    handleApiError(error);
  }
});
</script>

<style scoped>
.pool-create-page {
  min-height: 100vh;
  background: #ffffff;
}

.pool-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  max-width: 700px;
  margin: 0 auto;
}

.pool-header {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  position: relative;
  overflow: hidden;
}

.pool-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(255, 255, 255, 0.1) 0%, transparent 50%), radial-gradient(circle at 70% 30%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
}

.header-section {
  position: relative;
  z-index: 2;
}

.pool-btn {
  height: 56px !important;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%) !important;
  transition: all 0.3s ease;
}

.pool-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(var(--v-theme-primary), 0.4) !important;
}

.v-text-field :deep(.v-field),
.v-select :deep(.v-field) {
  border-radius: 12px;
  background: #f8f9fa;
}

.v-text-field :deep(.v-field:hover),
.v-select :deep(.v-field:hover) {
  background: #f1f3f4;
}

.v-text-field :deep(.v-field--focused .v-field__outline),
.v-select :deep(.v-field--focused .v-field__outline) {
  border-color: rgb(var(--v-theme-primary)) !important;
}

.v-text-field :deep(.v-field--focused .v-label),
.v-select :deep(.v-field--focused .v-label) {
  color: rgb(var(--v-theme-primary)) !important;
}

.v-text-field :deep(.v-field__prepend-inner .v-icon),
.v-select :deep(.v-field__prepend-inner .v-icon) {
  color: rgb(var(--v-theme-primary));
}

.v-theme--dark .pool-create-page {
  background: #121212 !important;
}

.v-theme--dark .pool-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

.v-theme--dark .v-text-field :deep(.v-field),
.v-theme--dark .v-select :deep(.v-field) {
  background: #2a2a2a !important;
  color: white !important;
}

.v-theme--dark .v-text-field :deep(.v-field:hover),
.v-theme--dark .v-select :deep(.v-field:hover) {
  background: #333333 !important;
}

@media (max-width: 600px) {
  .pool-card {
    margin: 16px;
  }

  .pool-header {
    padding: 20px 16px !important;
  }

  .v-card-text {
    padding: 20px 16px !important;
  }
}
</style>

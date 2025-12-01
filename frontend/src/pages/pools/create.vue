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
                <!-- Product Selection -->
                <v-select
                  v-model="form.productId"
                  :label="$t('pool_product')"
                  :items="companyProducts"
                  item-title="name"
                  item-value="id"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-package-variant"
                  color="primary"
                  class="mb-2"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.productId"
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

                <!-- Location Selection -->
                <v-select
                  v-model="form.locationId"
                  :label="$t('pool_location')"
                  :items="locations"
                  item-title="name"
                  item-value="id"
                  variant="outlined"
                  density="comfortable"
                  prepend-inner-icon="mdi-map-marker"
                  color="primary"
                  class="mb-2"
                  :rules="[rules.required]"
                  :error-messages="fieldErrors.locationId"
                  required
                />

                <!-- Min Quantity and Down Payment Row -->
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

                <!-- Info Alert -->
                <v-alert type="info" variant="tonal" density="compact" class="mb-4" icon="mdi-information">
                  {{ $t('pool_info_message') }}
                </v-alert>

                <!-- Submit Button -->
                <v-btn
                  type="submit"
                  color="primary"
                  size="x-large"
                  block
                  :loading="isLoading"
                  :disabled="!isFormValid"
                  class="pool-btn mb-4"
                  elevation="2"
                >
                  <template #prepend v-if="!isLoading">
                    <v-icon>mdi-plus-circle</v-icon>
                  </template>
                  {{ $t('create_pool') }}
                </v-btn>

                <!-- Cancel Button -->
                <v-btn
                  variant="outlined"
                  color="grey"
                  size="large"
                  block
                  @click="handleCancel"
                  :disabled="isLoading"
                >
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

// Composables
const router = useRouter();
const { t } = useI18n();
const { showSuccess, handleApiError } = useNotifications();
const authStore = useAuthStore();
const locationsStore = useLocationsStore();

// Refs
const poolForm = ref();
const isLoading = ref(false);
const isLoadingProducts = ref(false);
const companyProducts = ref<Array<Product & { imageUrl: string }>>([]);

// Form data
const form = ref({
  productId: null as number | null,
  locationId: null as number | null,
  minQuantity: null as number | null,
  downPayment: 0,
});

// Field-specific errors
const fieldErrors = ref({
  productId: '',
  locationId: '',
  minQuantity: '',
  downPayment: '',
});

// Computed
const locations = computed(() => locationsStore.items);

const isFormValid = computed(() => {
  return (
    form.value.productId !== null &&
    form.value.locationId !== null &&
    form.value.minQuantity !== null &&
    form.value.minQuantity >= 1 &&
    form.value.downPayment !== null &&
    form.value.downPayment >= 0 &&
    form.value.downPayment <= 100
  );
});

// Validation rules
const rules = {
  required: (v: any) => !!v || t('field_required'),
};

const minQuantityRules = [
  (v: number) => v !== null && v !== undefined || t('field_required'),
  (v: number) => v >= 1 || t('pool_min_quantity_min'),
];

const downPaymentRules = [
  (v: number) => v !== null && v !== undefined || t('field_required'),
  (v: number) => v >= 0 || t('pool_down_payment_min'),
  (v: number) => v <= 100 || t('pool_down_payment_max'),
];

// Methods
const formatCurrency = (price: number): string => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(price);
};

const loadCompanyProducts = async () => {
  try {
    isLoadingProducts.value = true;
    
    // Get current user's company
    const company = authStore.currentCompany;
    if (!company) {
      throw new Error('No company found');
    }

    // Fetch products for this company
    const response = await productService.list({ company_id: company.id });
    
    // Enrich products with image URLs
    companyProducts.value = response.data.map((product: Product) => ({
      ...product,
      imageUrl: product.image,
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
    // Clear previous errors
    fieldErrors.value = {
      productId: '',
      locationId: '',
      minQuantity: '',
      downPayment: '',
    };

    const createData = {
      productId: form.value.productId!,
      locationId: form.value.locationId!,
      minQuantity: form.value.minQuantity!,
      downPayment: form.value.downPayment,
    };

    await poolService.create(createData);

    showSuccess(t('pool_created_success'));

    // Redirect to pools page
    router.push('/pools');
  } catch (err) {
    console.error('Pool creation failed:', err);

    const error = err as any;
    if (error?.response?.data?.fieldErrors) {
      fieldErrors.value = { ...fieldErrors.value, ...error.response.data.fieldErrors };
    }

    handleApiError(err);
  } finally {
    isLoading.value = false;
  }
};

const handleCancel = () => {
  router.back();
};

// Lifecycle
onMounted(async () => {
  try {
    await Promise.all([
      loadCompanyProducts(),
      loadLocations(),
    ]);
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

/* Form field improvements */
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

/* Dark theme adjustments */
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

/* Responsive adjustments */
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


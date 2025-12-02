<template>
  <v-container class="py-8 pool-detail-page" fluid>
    <v-btn variant="text" color="primary" class="mb-4" @click="goBack">
      <v-icon start>mdi-arrow-left</v-icon>
      {{ t("pool_detail.back_to_pools") }}
    </v-btn>

    <div class="page-wrap">
      <v-card class="pool-hero elevation-3 rounded-xl">
        <v-row class="ma-0" no-gutters align="start">
          <v-col cols="12" md="6" class="image-col d-flex align-center justify-center">
            <v-skeleton-loader v-if="isLoading" type="image" class="h-100" />
            <v-img
              v-else
              :src="productImage"
              :alt="product?.name"
              max-height="420"
              contain
              class="product-image"
            >
              <template #placeholder>
                <div class="d-flex align-center justify-center fill-height">
                  <v-progress-circular indeterminate color="grey"></v-progress-circular>
                </div>
              </template>
            </v-img>
          </v-col>

          <v-col cols="12" md="6" class="pa-8 d-flex flex-column ga-4">
            <div v-if="isLoading">
              <v-skeleton-loader type="heading, text@3, actions"></v-skeleton-loader>
            </div>
            <template v-else>
              <div class="d-flex align-center ga-2 flex-wrap">
                <v-chip color="primary" variant="tonal" size="small" prepend-icon="mdi-tag">
                  {{ categoryName }}
                </v-chip>
                <v-chip color="secondary" variant="tonal" size="small" prepend-icon="mdi-domain">
                  {{ companyName }}
                </v-chip>
                <v-chip color="info" variant="tonal" size="small" prepend-icon="mdi-map-marker">
                  {{ locationName }}
                </v-chip>
              </div>

              <h1 class="text-h4 font-weight-bold mb-0">{{ product?.name || t("pool_detail.pool_fallback") }}</h1>
              <div class="text-body-1 text-medium-emphasis mb-2">{{ product?.description }}</div>

              <div class="d-flex align-center ga-4 flex-wrap">
                <div class="text-h4 font-weight-bold text-success">{{ formatCurrency(pool?.price || 0) }}</div>
                <v-chip size="small" variant="flat" color="primary" prepend-icon="mdi-account-group">
                  {{ t("pool_detail.min_quantity", { count: pool?.minQuantity || 0 }) }}
                </v-chip>
                <v-chip size="small" variant="flat" color="warning" prepend-icon="mdi-currency-usd-off">
                  {{ t("pool_detail.down_payment", { percent: pool?.downPayment || 0 }) }}
                </v-chip>
                <v-chip size="small" variant="flat" color="secondary" prepend-icon="mdi-check">
                  {{ t("pool_detail.status_label", { status: poolStatus }) }}
                </v-chip>
              </div>

              <div class="text-body-2 text-medium-emphasis">
                {{ t("pool_detail.created_on", { date: createdDate || t("pool_detail.unknown_date") }) }}
              </div>

              <div v-if="estimatedFinishDate" class="text-body-2 text-medium-emphasis">
                {{ t("pool_detail.estimated_finish", { date: estimatedFinishDate }) }}
              </div>

              <div class="d-flex align-center ga-3 flex-wrap">
                <v-progress-linear
                  :model-value="progressPercent"
                  height="12"
                  color="success"
                  bg-color="grey-lighten-3"
                  class="flex-grow-1"
                  rounded
                />
                <div class="text-caption text-medium-emphasis">
                  {{ filledUnits }} / {{ totalUnits }} / {{ pool?.minQuantity || 0 }}
                </div>
              </div>

              <!-- Status-based actions -->
              <template v-if="isPoolAvailable">
                <!-- Down payment warning -->
                <v-alert
                  v-if="pool?.downPayment && pool.downPayment > 0"
                  type="warning"
                  variant="tonal"
                  density="comfortable"
                  class="mt-4"
                  icon="mdi-alert"
                >
                  <div class="text-body-2">
                    <strong>{{ t("pool_detail.down_payment_warning_title") }}</strong><br>
                    {{ t("pool_detail.down_payment_warning_message", { percent: pool.downPayment }) }}
                  </div>
                </v-alert>

                <v-btn color="primary" class="mt-4" size="large" block @click="openJoinDialog" :disabled="!pool">
                  <v-icon start>mdi-hand-back-right</v-icon>
                  {{ t("pool_detail.join_pool") }}
                </v-btn>
              </template>
              <template v-else>
                <v-alert
                  :type="poolStatusAlertType"
                  variant="tonal"
                  density="comfortable"
                  class="mt-4"
                  :icon="poolStatusIcon"
                >
                  <div class="text-body-2 font-weight-medium">
                    {{ poolStatusMessage }}
                  </div>
                </v-alert>
              </template>
            </template>
          </v-col>
        </v-row>
      </v-card>
    </div>

    <!-- Join Pool Dialog -->
    <v-dialog v-model="showJoinDialog" max-width="550" persistent>
      <v-card class="join-dialog-card elevation-12 rounded-xl overflow-hidden">
        <v-card-title class="join-dialog-header pa-6 text-center">
          <div class="header-section">
            <v-icon size="56" color="white" class="mb-2">mdi-hand-back-right</v-icon>
            <h2 class="text-h5 font-weight-bold text-white mb-1">
              {{ t("pool_detail.join_dialog_title") }}
            </h2>
            <p class="text-body-2 text-white opacity-90">
              {{ t("pool_detail.join_dialog_description") }}
            </p>
          </div>
        </v-card-title>

        <v-card-text class="pa-6">
          <v-form ref="joinForm" @submit.prevent="handleJoinPool">
            <v-text-field
              v-model.number="joinQuantity"
              :label="t('pool_detail.quantity_label')"
              type="number"
              :rules="quantityRules"
              variant="outlined"
              density="comfortable"
              prepend-inner-icon="mdi-counter"
              color="primary"
              class="mb-4"
              min="1"
              required
            />

            <!-- Real-time Price Calculation -->
            <v-card class="price-summary-card mb-4" variant="outlined">
              <v-card-text class="pa-4">
                <div class="d-flex justify-space-between align-center mb-3">
                  <span class="text-body-1 font-weight-medium">{{ t("pool_detail.unit_price") }}:</span>
                  <span class="text-body-1">{{ formatCurrency(pool?.price || 0) }}</span>
                </div>
                <div class="d-flex justify-space-between align-center mb-3">
                  <span class="text-body-1 font-weight-medium">{{ t("pool_detail.quantity_label") }}:</span>
                  <span class="text-body-1">{{ joinQuantity || 0 }}</span>
                </div>
                <v-divider class="my-3" />
                <div class="d-flex justify-space-between align-center mb-2">
                  <span class="text-h6 font-weight-bold text-primary">{{ t("pool_detail.total_price") }}:</span>
                  <span class="text-h6 font-weight-bold text-primary">{{ formatCurrency(totalPrice) }}</span>
                </div>
                <template v-if="pool?.downPayment && pool.downPayment > 0">
                  <v-divider class="my-3" />
                  <div class="d-flex justify-space-between align-center mb-2">
                    <span class="text-body-2 text-medium-emphasis">{{ t("pool_detail.down_payment_amount") }} ({{ pool.downPayment }}%):</span>
                    <span class="text-body-2 font-weight-medium text-warning">{{ formatCurrency(downPaymentAmount) }}</span>
                  </div>
                  <div class="d-flex justify-space-between align-center">
                    <span class="text-body-2 text-medium-emphasis">{{ t("pool_detail.final_payment_amount") }}:</span>
                    <span class="text-body-2 font-weight-medium">{{ formatCurrency(finalPaymentAmount) }}</span>
                  </div>
                </template>
              </v-card-text>
            </v-card>

            <!-- Pool Status Info -->
            <v-alert
              type="info"
              variant="tonal"
              density="compact"
              class="mb-4"
              icon="mdi-information"
            >
              <div class="text-body-2">
                <div class="mb-1">
                  <strong>{{ t("pool_detail.pool_progress") }}:</strong> {{ filledUnits }} / {{ pool?.minQuantity || 0 }} {{ t("pool_detail.units") }}
                </div>
                <div :class="remainingUnitsNeeded > 0 ? 'text-warning font-weight-medium' : 'text-success font-weight-medium'">
                  <v-icon size="small" :color="remainingUnitsNeeded > 0 ? 'warning' : 'success'" class="mr-1">
                    {{ remainingUnitsNeeded > 0 ? 'mdi-alert-circle' : 'mdi-check-circle' }}
                  </v-icon>
                  {{ remainingUnitsNeeded > 0
                    ? t("pool_detail.units_needed", { count: remainingUnitsNeeded })
                    : t("pool_detail.minimum_reached")
                  }}
                </div>
              </div>
            </v-alert>

            <!-- Submit Button -->
            <v-btn
              type="submit"
              color="primary"
              size="large"
              block
              :loading="isSubmitting"
              class="join-btn mb-3"
              elevation="2"
            >
              <template #prepend v-if="!isSubmitting">
                <v-icon>mdi-check-circle</v-icon>
              </template>
              {{ t("pool_detail.confirm_join") }}
            </v-btn>

            <!-- Cancel Button -->
            <v-btn
              variant="outlined"
              color="grey"
              size="large"
              block
              @click="closeJoinDialog"
              :disabled="isSubmitting"
            >
              <template #prepend>
                <v-icon>mdi-close</v-icon>
              </template>
              {{ t("pool_detail.cancel") }}
            </v-btn>
          </v-form>
        </v-card-text>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useDisplay } from "vuetify";
import { useI18n } from "vue-i18n";
import type { Pool } from "@/models/Pool";
import { PoolStatus } from "@/models/Pool";
import type { Product } from "@/models/Product";
import type { Company, Category, Location } from "@/models";
import { poolService, requestService } from "@/services";
import { useProductsStore } from "@/stores/products";
import { useCompaniesStore } from "@/stores/companies";
import { useCategoriesStore } from "@/stores/categories";
import { useLocationsStore } from "@/stores/locations";
import { useNotifications } from "@/composables/useNotifications";

const route = useRoute();
const router = useRouter();
const productsStore = useProductsStore();
const companiesStore = useCompaniesStore();
const categoriesStore = useCategoriesStore();
const locationsStore = useLocationsStore();
const { smAndUp } = useDisplay();
const { t } = useI18n();
const { showSuccess, showError, handleApiError } = useNotifications();

const pool = ref<Pool | null>(null);
const product = ref<Product | null>(null);
const company = ref<Company | null>(null);
const category = ref<Category | null>(null);
const location = ref<Location | null>(null);
const isLoading = ref(true);
const baseURL = import.meta.env.VITE_API_BASE_URL || "/api";

// Join dialog state
const showJoinDialog = ref(false);
const joinQuantity = ref<number>(1);
const isSubmitting = ref(false);
const joinForm = ref<any>(null);

const showArrows = computed(() => smAndUp.value);

const productImage = computed(() => {
  if (product.value?.documentId) {
    return `${baseURL}/documents/${product.value.documentId}`;
  }
  if (product.value?.image) return product.value.image as string;
  return product.value?.imageUrl || "";
});

const companyName = computed(() => company.value?.name || t("pool_detail.unknown_company"));
const categoryName = computed(() => category.value?.name || t("pool_detail.uncategorized"));
const locationName = computed(() => location.value?.name || t("pool_detail.no_location"));
const poolStatus = computed(() => pool.value?.status ?? "");

const createdDate = computed(() => {
  if (!pool.value?.createdAt) return "";
  const d = new Date(pool.value.createdAt);
  return isNaN(d.getTime()) ? "" : d.toLocaleDateString();
});

const filledUnits = computed(() => {
  if (!pool.value) return 0;
  return (pool.value.acceptedRequestsSum || 0) + (pool.value.deliveredRequestsSum || 0);
});

const pendingUnits = computed(() => {
  if (!pool.value) return 0;
  return pool.value.pendingRequestsSum || 0;
});

const totalUnits = computed(() => filledUnits.value + pendingUnits.value);

const progressPercent = computed(() => {
  if (!pool.value) return 0;
  const total = Math.max(totalUnits.value, pool.value.minQuantity || 1);
  return Math.min(100, (filledUnits.value * 100) / total);
});

const estimatedFinishDate = computed(() => {
  if (!pool.value?.createdAt || progressPercent.value <= 0) return "";
  const created = new Date(pool.value.createdAt).getTime();
  const now = Date.now();
  const elapsedMs = now - created;
  if (elapsedMs <= 0) return "";

  const progressFraction = progressPercent.value / 100;
  if (progressFraction >= 1) return new Date(now).toLocaleDateString();

  const estimatedTotalMs = elapsedMs / progressFraction;
  const estimatedFinish = new Date(created + estimatedTotalMs);
  return estimatedFinish.toLocaleDateString();
});

const formatCurrency = (price: number): string => {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
  }).format(price);
};

const loadPool = async () => {
  const id = Number(route.params.id);
  if (Number.isNaN(id)) {
    router.replace("/pools");
    return;
  }
  try {
    isLoading.value = true;
    const fetched = await poolService.getById(id);
    pool.value = fetched;

    const fetchedProduct = fetched.product ? await productsStore.fetch(fetched.product) : null;
    product.value = fetchedProduct;

    if (fetchedProduct?.company) company.value = await companiesStore.fetch(fetchedProduct.company);
    if (fetchedProduct?.category) category.value = await categoriesStore.fetch(fetchedProduct.category);
    if (fetched.location) location.value = await locationsStore.fetch(fetched.location);
  } finally {
    isLoading.value = false;
  }
};

const quantityRules = computed(() => [
  (v: any) => !!v || t("pool_detail.quantity_required"),
  (v: any) => (v && v >= 1) || t("pool_detail.quantity_min"),
]);

// Real-time calculations for join dialog
const totalPrice = computed(() => {
  const quantity = joinQuantity.value || 0;
  const price = pool.value?.price || 0;
  return quantity * price;
});

const downPaymentAmount = computed(() => {
  const downPaymentPercent = pool.value?.downPayment || 0;
  return (totalPrice.value * downPaymentPercent) / 100;
});

const finalPaymentAmount = computed(() => {
  return totalPrice.value - downPaymentAmount.value;
});

const remainingUnitsNeeded = computed(() => {
  if (!pool.value) return 0;
  const minQuantity = pool.value.minQuantity || 0;
  const currentFilled = filledUnits.value;
  const remaining = minQuantity - currentFilled;
  return Math.max(0, remaining);
});

// Pool availability check
const isPoolAvailable = computed(() => {
  return pool.value?.status === PoolStatus.AVAILABLE;
});

const poolStatusAlertType = computed(() => {
  if (!pool.value) return 'info';
  switch (pool.value.status) {
    case PoolStatus.FINISHED:
      return 'success';
    case PoolStatus.CANCELLED:
      return 'error';
    case PoolStatus.PAUSED:
      return 'warning';
    case PoolStatus.DELIVERING:
      return 'info';
    default:
      return 'info';
  }
});

const poolStatusIcon = computed(() => {
  if (!pool.value) return 'mdi-information';
  switch (pool.value.status) {
    case PoolStatus.FINISHED:
      return 'mdi-check-circle';
    case PoolStatus.CANCELLED:
      return 'mdi-close-circle';
    case PoolStatus.PAUSED:
      return 'mdi-pause-circle';
    case PoolStatus.DELIVERING:
      return 'mdi-truck-delivery';
    default:
      return 'mdi-information';
  }
});

const poolStatusMessage = computed(() => {
  if (!pool.value) return '';
  switch (pool.value.status) {
    case PoolStatus.FINISHED:
      return t('pool_detail.status_finished');
    case PoolStatus.CANCELLED:
      return t('pool_detail.status_cancelled');
    case PoolStatus.PAUSED:
      return t('pool_detail.status_paused');
    case PoolStatus.DELIVERING:
      return t('pool_detail.status_delivering');
    default:
      return t('pool_detail.status_unavailable');
  }
});

const goBack = () => {
  router.push("/pools");
};

const openJoinDialog = () => {
  if (!isPoolAvailable.value) {
    showError(t("pool_detail.pool_not_available"));
    return;
  }
  joinQuantity.value = 1;
  showJoinDialog.value = true;
};

const closeJoinDialog = () => {
  showJoinDialog.value = false;
  joinQuantity.value = 1;
};

const handleJoinPool = async () => {
  if (!joinForm.value) return;

  const { valid } = await joinForm.value.validate();
  if (!valid) return;

  if (!pool.value?.id) return;

  // Double-check pool is available
  if (!isPoolAvailable.value) {
    showError(t("pool_detail.pool_not_available"));
    closeJoinDialog();
    return;
  }

  try {
    isSubmitting.value = true;
    await requestService.create(pool.value.id, joinQuantity.value);
    showSuccess(t("pool_detail.join_success"));
    closeJoinDialog();
    // Optionally reload the pool to update the progress
    await loadPool();
  } catch (error) {
    handleApiError(error);
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  loadPool();
});
</script>

<style scoped>
.pool-detail-page {
  background: rgb(var(--v-theme-background));
  min-height: 100vh;
}

.page-wrap {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.pool-hero {
  border-radius: 18px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
  overflow: hidden;
}

.product-image {
  min-height: 0;
  max-height: 420px;
  object-fit: contain;
  background-color: rgba(var(--v-theme-primary), 0.03);
}

.image-col {
  min-height: 420px;
  background: linear-gradient(135deg, rgba(var(--v-theme-primary), 0.06), rgba(var(--v-theme-primary), 0.02));
}

/* Join Dialog Styles */
.join-dialog-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.join-dialog-header {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  position: relative;
  overflow: hidden;
}

.join-dialog-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 70% 30%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
}

.header-section {
  position: relative;
  z-index: 2;
}

.join-btn {
  height: 48px !important;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%) !important;
  transition: all 0.3s ease;
}

.join-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(var(--v-theme-primary), 0.4) !important;
}

/* Form field improvements */
.join-dialog-card :deep(.v-text-field .v-field) {
  border-radius: 12px;
  background: #f8f9fa;
}

.join-dialog-card :deep(.v-text-field .v-field:hover) {
  background: #f1f3f4;
}

.join-dialog-card :deep(.v-text-field .v-field--focused .v-field__outline) {
  border-color: rgb(var(--v-theme-primary)) !important;
}

.join-dialog-card :deep(.v-text-field .v-field--focused .v-label) {
  color: rgb(var(--v-theme-primary)) !important;
}

.join-dialog-card :deep(.v-text-field .v-field__prepend-inner .v-icon) {
  color: rgb(var(--v-theme-primary));
}

/* Price Summary Card */
.price-summary-card {
  border: 2px solid rgba(var(--v-theme-primary), 0.2) !important;
  background: linear-gradient(135deg, rgba(var(--v-theme-primary), 0.03), rgba(var(--v-theme-secondary), 0.03));
  border-radius: 12px !important;
  transition: all 0.3s ease;
}

.price-summary-card:hover {
  border-color: rgba(var(--v-theme-primary), 0.4) !important;
  box-shadow: 0 4px 12px rgba(var(--v-theme-primary), 0.1);
}

/* Dark theme adjustments */
.v-theme--dark .join-dialog-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

.v-theme--dark .join-dialog-card :deep(.v-text-field .v-field) {
  background: #2a2a2a !important;
  color: white !important;
}

.v-theme--dark .join-dialog-card :deep(.v-text-field .v-field:hover) {
  background: #333333 !important;
}

.v-theme--dark .price-summary-card {
  background: linear-gradient(135deg, rgba(var(--v-theme-primary), 0.08), rgba(var(--v-theme-secondary), 0.08)) !important;
  border-color: rgba(var(--v-theme-primary), 0.3) !important;
}
</style>

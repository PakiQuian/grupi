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

              <v-btn color="primary" class="mt-2" @click="goToJoin" :disabled="!pool">
                <v-icon start>mdi-hand-back-right</v-icon>
                {{ t("pool_detail.join_pool") }}
              </v-btn>
            </template>
          </v-col>
        </v-row>
      </v-card>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useDisplay } from "vuetify";
import { useI18n } from "vue-i18n";
import type { Pool } from "@/models/Pool";
import type { Product } from "@/models/Product";
import type { Company, Category, Location } from "@/models";
import { poolService } from "@/services";
import { useProductsStore } from "@/stores/products";
import { useCompaniesStore } from "@/stores/companies";
import { useCategoriesStore } from "@/stores/categories";
import { useLocationsStore } from "@/stores/locations";

const route = useRoute();
const router = useRouter();
const productsStore = useProductsStore();
const companiesStore = useCompaniesStore();
const categoriesStore = useCategoriesStore();
const locationsStore = useLocationsStore();
const { smAndUp } = useDisplay();
const { t } = useI18n();

const pool = ref<Pool | null>(null);
const product = ref<Product | null>(null);
const company = ref<Company | null>(null);
const category = ref<Category | null>(null);
const location = ref<Location | null>(null);
const isLoading = ref(true);
const baseURL = import.meta.env.VITE_API_BASE_URL || "/api";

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

const goBack = () => {
  router.push("/pools");
};

const goToJoin = () => {
  if (pool.value?.id) {
    router.push(`/pools/${pool.value.id}/join`);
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
</style>

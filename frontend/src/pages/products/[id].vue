<template>
<v-container class="py-8 product-detail-page" fluid>
  <v-btn variant="text" color="primary" class="mb-4" @click="goBack">
    <v-icon start>mdi-arrow-left</v-icon>
    Back to products
  </v-btn>

  <v-row justify="center">
    <v-col cols="12" md="10" lg="9" xl="8">
      <v-card class="elevation-3 rounded-xl">
        <v-row class="ma-0" no-gutters>
          <!-- Image -->
          <v-col cols="12" md="5" class="image-col">
            <v-skeleton-loader v-if="isLoading" type="image" class="h-100" />
            <v-img
              v-else
              :src="productImage"
              :alt="product?.name"
              max-height="300"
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

          <!-- Details -->
          <v-col cols="12" md="7" class="pa-6">
            <div v-if="isLoading">
              <v-skeleton-loader type="heading, text@3, actions"></v-skeleton-loader>
            </div>
            <div v-else-if="product">
              <div class="d-flex align-center mb-2">
                <v-chip color="primary" variant="tonal" size="small" prepend-icon="mdi-tag" class="mr-2">
                  {{ product.categoryData?.name ?? "Uncategorized" }}
                </v-chip>
                <v-chip color="secondary" variant="tonal" size="small" prepend-icon="mdi-domain">
                  {{ product.companyData?.name ?? "Unknown Company" }}
                </v-chip>
              </div>

              <h1 class="text-h5 font-weight-bold mb-2">{{ product.name }}</h1>

              <div class="d-flex align-center mb-3">
                <div class="text-h5 font-weight-bold text-success mr-3">
                  {{ formatCurrency(product.price) }}
                </div>
                <div class="d-flex align-center">
                  <v-rating
                    :model-value="product.rating"
                    color="warning"
                    density="compact"
                    half-increments
                    readonly
                    size="small"
                    empty-icon="mdi-star-outline"
                    full-icon="mdi-star"
                    half-icon="mdi-star-half-full"
                    class="mr-1"
                  />
                  <span class="text-body-2 text-medium-emphasis">
                    {{ ratingLabel }}
                  </span>
                </div>
              </div>

              <p class="text-body-1 text-medium-emphasis mb-6">
                {{ product.description }}
              </p>

              <v-divider class="mb-4"></v-divider>

              <div class="d-flex align-center ga-3 flex-wrap">
                <div class="d-flex align-center">
                  <v-icon color="primary" class="mr-2">mdi-office-building</v-icon>
                  <span class="text-body-2 text-medium-emphasis">
                    {{ product.companyData?.name ?? "Unknown company" }}
                  </span>
                </div>
                <div class="d-flex align-center">
                  <v-icon color="primary" class="mr-2">mdi-tag-multiple</v-icon>
                  <span class="text-body-2 text-medium-emphasis">
                    {{ product.categoryData?.name ?? "No category" }}
                  </span>
                </div>
              </div>
            </div>
            <div v-else class="text-center py-8 text-medium-emphasis">
              Could not load product.
            </div>
          </v-col>
        </v-row>
      </v-card>
    </v-col>
  </v-row>

  <!-- Active pools -->
  <section v-if="activePools.length" class="mt-8">
    <div class="section-header">
      <h2 class="text-h6 font-weight-bold mb-2">Active pools for this product</h2>
    </div>
    <v-slide-group show-arrows>
      <v-slide-group-item v-for="pool in activePools" :key="pool.pool.id">
        <div class="mr-4" style="width: 360px">
          <PoolCard :enriched-pool="pool" />
        </div>
      </v-slide-group-item>
    </v-slide-group>
  </section>

  <!-- Similar products -->
  <section v-if="similarProducts.length" class="mt-10">
    <div class="section-header">
      <h2 class="text-h6 font-weight-bold mb-2">Similar products</h2>
    </div>
    <v-slide-group show-arrows>
      <v-slide-group-item v-for="item in similarProducts" :key="item.product.id">
        <div class="mr-4" style="width: 300px">
          <ProductCard :product="item.product" :company="item.company" :category="item.category" />
        </div>
      </v-slide-group-item>
    </v-slide-group>
  </section>

  <!-- Other pools -->
  <section v-if="otherPools.length" class="mt-10">
    <div class="section-header">
      <h2 class="text-h6 font-weight-bold mb-2">Other pools</h2>
    </div>
    <v-slide-group show-arrows>
      <v-slide-group-item v-for="pool in otherPools" :key="pool.pool.id">
        <div class="mr-4" style="width: 360px">
          <PoolCard :enriched-pool="pool" />
        </div>
      </v-slide-group-item>
    </v-slide-group>
  </section>

  <!-- Reviews -->
  <section class="mt-10">
    <div class="section-header">
      <h2 class="text-h6 font-weight-bold mb-2">Reviews</h2>
    </div>
    <div v-if="reviews.length">
      <v-card
        v-for="review in reviews"
        :key="review.id"
        class="mb-3 rounded-lg elevation-1"
      >
        <v-card-text>
          <div class="d-flex align-center mb-1">
            <v-rating
              :model-value="review.rating"
              color="warning"
              density="compact"
              half-increments
              readonly
              size="small"
              empty-icon="mdi-star-outline"
              full-icon="mdi-star"
              half-icon="mdi-star-half-full"
              class="mr-2"
            />
            <span class="text-caption text-medium-emphasis">
              {{ review.rating.toFixed(1) }} / 5
            </span>
          </div>
          <div class="d-flex align-center text-caption text-medium-emphasis mb-1">
            <v-icon size="small" color="primary" class="mr-1">mdi-calendar</v-icon>
            <span>{{ formatDate(review.createdAt) || "Unknown date" }}</span>
          </div>
          <p class="text-body-2 text-medium-emphasis mb-0">
            {{ review.description || "No comment provided." }}
          </p>
        </v-card-text>
      </v-card>
    </div>
    <div v-else class="text-medium-emphasis">No reviews yet.</div>
  </section>
</v-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import type { Product } from "@/models/Product";
import type { EnrichedPool, Pool } from "@/models";
import type { Company, Category } from "@/models";
import ProductCard from "@/components/ProductCard.vue";
import PoolCard from "@/components/PoolCard.vue";
import { productService, poolService } from "@/services";
import api from "@/services/api";
import { useCompaniesStore } from "@/stores/companies";
import { useCategoriesStore } from "@/stores/categories";
import { useLocationsStore } from "@/stores/locations";
import { useProductsStore } from "@/stores/products";

const route = useRoute();
const router = useRouter();
const companiesStore = useCompaniesStore();
const categoriesStore = useCategoriesStore();
const locationsStore = useLocationsStore();
const productsStore = useProductsStore();

const product = ref<Product | null>(null);
const isLoading = ref(true);
const baseURL = import.meta.env.VITE_API_BASE_URL || "/api";
const activePools = ref<EnrichedPool[]>([]);
const otherPools = ref<EnrichedPool[]>([]);
const similarProducts = ref<{ product: Product; company?: Company; category?: Category }[]>([]);
const reviews = ref<{ id: number; rating: number; description?: string; createdAt?: string }[]>([]);

const productImage = computed(() => {
  if (product.value?.documentId) {
    return `${baseURL}/documents/${product.value.documentId}`;
  }
  if (product.value?.image) {
    return product.value.image as string;
  }
  return product.value?.imageUrl || "";
});

const ratingLabel = computed(() => {
  if (!product.value) return "";
  const r = product.value.rating;
  return r > 0 ? `${r.toFixed(1)} / 5` : "No reviews yet";
});

const formatCurrency = (price: number): string => {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
  }).format(price);
};

const loadProduct = async () => {
  const id = Number(route.params.id);
  if (Number.isNaN(id)) {
    router.replace("/products");
    return;
  }
  try {
    isLoading.value = true;
    const fetched = await productService.getById(id);

    // hydrate company/category
    const company = fetched.company ? await companiesStore.fetch(fetched.company) : undefined;
    const category = fetched.category ? await categoriesStore.fetch(fetched.category) : undefined;

    product.value = {
      ...fetched,
      companyData: company,
      categoryData: category,
    };

    await Promise.all([
      loadActivePools(fetched.id, fetched),
      loadSimilarProducts(category, company, fetched.id),
      loadOtherPools(category, fetched.id),
      loadReviews(fetched.id),
    ]);
  } finally {
    isLoading.value = false;
  }
};

const goBack = () => {
  router.push("/products");
};

onMounted(() => {
  loadProduct();
});

const idFromUri = (uri?: string | null): number | null => {
  if (!uri) return null;
  const match = uri.match(/\/(\d+)(\/)?$/);
  return match ? Number(match[1]) : null;
};

const enrichPool = async (pool: Pool, productOverride?: Product): Promise<EnrichedPool | null> => {
  try {
    const poolProduct = productOverride ?? (await productsStore.fetch(pool.product));
    const location = await locationsStore.fetch(pool.location);
    const company = poolProduct ? await companiesStore.fetch(poolProduct.company) : null;
    const category = poolProduct ? await categoriesStore.fetch(poolProduct.category) : null;
    if (!poolProduct || !location || !company || !category) return null;
    return {
      pool,
      product: poolProduct,
      location,
      company,
      category,
    };
  } catch (e) {
    console.error("Failed to enrich pool", e);
    return null;
  }
};

const loadActivePools = async (productId: number, productData: Product) => {
  try {
    const response = await poolService.list({ product_id: productId, order_by: "p.createdAt", desc: true });
    const pools = response.data.filter((p) => (p as any).status === "AVAILABLE" || (p as any).status?.name === "AVAILABLE");
    const enriched = await Promise.all(pools.map((p) => enrichPool(p, productData)));
    activePools.value = enriched.filter((p): p is EnrichedPool => Boolean(p));
  } catch (e) {
    console.error("Failed to load active pools", e);
  }
};

const loadOtherPools = async (category?: Category, productId?: number) => {
  try {
    const catId = idFromUri(category?.self) ?? category?.id;
    const response = await poolService.list({ category_id: catId || undefined, order_by: "p.createdAt", desc: true });
    const pools = response.data.filter((p) => idFromUri(p.product) !== productId);
    const enriched = await Promise.all(pools.map((p) => enrichPool(p)));
    otherPools.value = enriched.filter((p): p is EnrichedPool => Boolean(p));
  } catch (e) {
    console.error("Failed to load other pools", e);
  }
};

const loadSimilarProducts = async (category?: Category, company?: Company, currentId?: number) => {
  try {
    const catId = category?.id ?? idFromUri(category?.self);
    const companyId = company?.id ?? idFromUri(company?.self);
    const params: Record<string, any> = {};
    if (catId) params.category_id = catId;
    else if (companyId) params.company_id = companyId;
    const response = await productService.list(params);
    const items = response.data
      .filter((p) => p.id !== currentId)
      .slice(0, 10);

    const enriched = await Promise.all(
      items.map(async (p) => {
        const comp = p.company ? await companiesStore.fetch(p.company) : undefined;
        const cat = p.category ? await categoriesStore.fetch(p.category) : undefined;
        return { product: { ...p, companyData: comp, categoryData: cat }, company: comp, category: cat };
      })
    );
    similarProducts.value = enriched;
  } catch (e) {
    console.error("Failed to load similar products", e);
  }
};

const loadReviews = async (productId: number) => {
  try {
    const response = await api.get(`/products/${productId}/reviews`);
    reviews.value = (response.data || []).map((r: any) => ({
      id: r.id,
      rating: Number(r.rating) || 0,
      description: r.description,
      createdAt: r.createdAt,
    }));
  } catch {
    reviews.value = [];
  }
};

const formatDate = (value?: string) => {
  if (!value) return "";
  const d = new Date(value);
  return isNaN(d.getTime()) ? "" : d.toLocaleDateString();
};
</script>

<style scoped>
.product-detail-page {
  background: rgb(var(--v-theme-background));
  min-height: 100vh;
}

.product-image {
  min-height: 0;
  max-height: 300px;
  object-fit: contain;
  background-color: rgba(var(--v-theme-primary), 0.05);
}

.image-col {
  min-height: 340px;
}
</style>

<template>
  <div class="my-products-page">
    <v-container fluid>
      <!-- Header Section -->
      <v-row justify="center" class="mb-4">
        <v-col cols="12" md="10" lg="8">
          <v-row align="center">
            <v-col cols="12" md="3"> </v-col>

            <!-- Search Bar -->
            <v-col cols="12" md="6">
              <div class="search-container d-flex align-center ga-3">
                <v-form @submit.prevent="handleSearch" ref="searchForm" class="flex-grow-1">
                  <v-text-field
                    v-model="filters.search"
                    :placeholder="$t('my_products_search_placeholder')"
                    variant="solo"
                    density="compact"
                    prepend-inner-icon="mdi-magnify"
                    color="primary"
                    base-color="grey-lighten-1"
                    class="search-input elevation-6 rounded-xl"
                    hide-details
                    clearable
                    flat
                  />
                </v-form>

                <v-btn type="submit" color="primary" size="x-large" class="search-btn elevation-6 rounded-xl" :loading="isSearching" @click="handleSearch" icon>
                  <v-icon size="large">mdi-magnify</v-icon>
                </v-btn>

                <v-btn v-if="hasActiveFilters" color="error" variant="elevated" size="x-large" class="clear-btn elevation-6 rounded-xl" @click="clearFilters" :title="$t('clear_filters')" icon>
                  <v-icon size="large">mdi-filter-remove</v-icon>
                </v-btn>
              </div>
            </v-col>

            <!-- Create Product Button -->
            <v-col cols="12" md="3" class="text-center text-md-right">
              <v-btn color="primary" size="large" class="create-btn elevation-6 rounded-xl" to="/products/create" prepend-icon="mdi-plus-circle"> {{ $t('create_product') }} </v-btn>
            </v-col>
          </v-row>
        </v-col>
      </v-row>

      <!-- Content Section -->
      <v-row justify="center">
        <v-col cols="12" md="10" lg="8">
          <!-- Sort Controls -->
          <div class="d-flex justify-end mb-4">
            <v-menu>
              <template #activator="{ props }">
                <v-btn v-bind="props" variant="outlined" color="primary" class="text-none" prepend-icon="mdi-sort">
                  {{ $t('sort') }}: {{ $t(currentSortText) }}
                  <v-icon end>mdi-chevron-down</v-icon>
                </v-btn>
              </template>
              <v-list>
                <v-list-item
                  v-for="option in sortOptions"
                  :key="option.value"
                  :class="{
                    'bg-primary-lighten-4': currentSort === option.value,
                  }"
                  @click="setSortOrder(option.orderBy, option.desc)"
                >
                  <template #prepend>
                    <v-icon :icon="option.icon" size="small" class="mr-2" />
                  </template>
                  <v-list-item-title>{{ $t(option.text) }}</v-list-item-title>
                </v-list-item>
              </v-list>
            </v-menu>
          </div>

          <!-- Empty State -->
          <div v-if="products.length === 0 && !isLoading" class="text-center py-8">
            <v-img src="@/assets/empty.svg" alt="No products found" max-width="250" class="mx-auto mb-4" />
            <h3 class="text-h6 text-medium-emphasis mb-4">
              {{ hasActiveFilters ? $t('no_products_found') : $t('no_products_created_yet') }}
            </h3>
            <v-btn v-if="hasActiveFilters" color="error" variant="outlined" @click="clearFilters" prepend-icon="mdi-filter-remove" class="mb-2"> {{ $t('clear_filters') }} </v-btn>
            <v-btn v-else color="primary" variant="elevated" to="/products/create" prepend-icon="mdi-plus-circle"> {{ $t('create_your_first_product') }} </v-btn>
          </div>

          <!-- Products Grid -->
          <v-row v-else>
            <!-- Loading Skeletons -->
            <template v-if="isLoading">
              <v-col v-for="n in 6" :key="`skeleton-${n}`" cols="12" sm="6">
                <v-skeleton-loader type="card" />
              </v-col>
            </template>

            <!-- Products -->
            <template v-else>
              <v-col v-for="data in products" :key="data.product.id" cols="12" sm="6">
                <ProductCard :product="data.product" :company="data.company" :category="data.category" :my-product="true" @delete="handleDeleteProduct" />
              </v-col>
            </template>
          </v-row>

          <!-- Pagination -->
          <div v-if="totalPages > 1" class="d-flex justify-center mt-6">
            <v-pagination v-model="currentPage" :length="totalPages" :total-visible="7" color="primary" @update:model-value="handlePageChange" />
          </div>
        </v-col>
      </v-row>
    </v-container>

    <!-- Delete Confirmation Dialog -->
    <v-dialog v-model="deleteDialog" max-width="500">
      <v-card>
        <v-card-title class="text-h5">
          <v-icon color="warning" size="large" class="mr-2">mdi-alert</v-icon>
          {{ $t('delete_product') }}
        </v-card-title>
        <v-card-text>
          <v-alert color="warning" variant="tonal" class="mb-0">
            <p class="mb-0">{{ $t('delete_product_confirmation') }}</p>
          </v-alert>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn color="secondary" variant="text" @click="deleteDialog = false">
            <v-icon start>mdi-close</v-icon>
            {{ $t('cancel') }}
          </v-btn>
          <v-btn color="error" variant="elevated" :loading="isDeleting" @click="confirmDelete">
            <v-icon start>mdi-delete</v-icon>
            {{ $t('delete') }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import ProductCard from '@/components/ProductCard.vue';
import { useMyProductsPage } from '@/composables/useMyProductsPage';
import { productService } from '@/services';
import { useNotifications } from '@/composables/useNotifications';
import { UserRole } from '@/models/UserRole';

definePage({
  meta: {
    requiresAuth: true,
    allowedRoles: [UserRole.COMPANY_PENDING, UserRole.COMPANY_UNVERIFIED, UserRole.COMPANY_VERIFIED],
  },
});

// Composables
const myProductsPage = useMyProductsPage();
const { showSuccess, showError } = useNotifications();
const { t } = useI18n();

// Template refs
const searchForm = ref();

// Destructure for template usage
const {
  // Data
  products,
  sortOptions,

  // State
  isLoading,
  isSearching,
  filters,
  pagination,

  // Computed
  hasActiveFilters,
  currentSort,
  currentSortText,

  // Methods
  handleSearch,
  applyFilters,
  clearFilters,
  handlePageChange,
  setSortOrder,
  initialize,
} = myProductsPage;

// Delete functionality
const deleteDialog = ref(false);
const isDeleting = ref(false);
const productToDelete = ref<number | null>(null);

const handleDeleteProduct = (productId: number) => {
  productToDelete.value = productId;
  deleteDialog.value = true;
};

const confirmDelete = async () => {
  if (!productToDelete.value) return;

  isDeleting.value = true;
  try {
    await productService.delete(productToDelete.value);
    showSuccess(t('product_deleted_success'));
    deleteDialog.value = false;
    productToDelete.value = null;

    // Reload products
    await applyFilters();
  } catch (error) {
    showError(t('product_delete_failed'));
    console.error(error);
  } finally {
    isDeleting.value = false;
  }
};

// Computed for template compatibility
const totalProducts = computed(() => pagination.totalItems);
const currentPage = computed(() => pagination.currentPage);
const totalPages = computed(() => pagination.totalPages);

// Lifecycle
onMounted(() => {
  initialize();
});
</script>

<style scoped>
.my-products-page {
  min-height: 100vh;
  background: rgb(var(--v-theme-background));
  padding-top: 2rem;
}

.search-container {
  align-items: stretch;
}

.search-input :deep(.v-field) {
  height: 56px !important;
  background: rgb(var(--v-theme-surface)) !important;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  border: 2px solid rgba(var(--v-theme-primary), 0.2) !important;
  border-radius: 12px !important;
}

.search-input :deep(.v-field--focused) {
  border: 2px solid rgb(var(--v-theme-primary)) !important;
  box-shadow: 0 8px 25px rgba(127, 0, 255, 0.3) !important;
}

.search-input :deep(.v-field__outline) {
  display: none !important;
}

.search-input :deep(.v-field__input) {
  min-height: 54px !important;
  padding-top: 0 !important;
  padding-bottom: 0 !important;
}

.search-input :deep(.v-field__prepend-inner) {
  padding-top: 0 !important;
  align-items: center !important;
}

.search-input :deep(.v-field__append-inner) {
  padding-top: 0 !important;
  align-items: center !important;
}

.search-input :deep(.v-field__prepend-inner .v-icon) {
  color: rgb(var(--v-theme-primary)) !important;
}

.search-btn,
.create-btn {
  background: linear-gradient(135deg, #7f00ff 0%, #a855f7 100%) !important;
  color: white !important;
  transition: all 0.3s ease;
}

.search-btn {
  width: 56px;
  height: 56px;
}

.search-btn:hover,
.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(127, 0, 255, 0.4) !important;
}

.clear-btn {
  width: 56px;
  height: 56px;
  transition: all 0.3s ease;
}

.clear-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(244, 67, 54, 0.4) !important;
}

.bg-primary-lighten-4 {
  background-color: rgba(var(--v-theme-primary), 0.15) !important;
}

/* Mobile responsiveness */
@media (max-width: 960px) {
  .my-products-page {
    padding-top: 1rem;
  }
}
</style>

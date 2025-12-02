<template>
  <div class="my-pools-page">
    <v-container fluid>
      <!-- Filters Row -->
      <v-row justify="center" class="mb-4">
        <v-col cols="12" md="10" lg="8">
          <v-row align="center">
            <v-col cols="12" md="3"> </v-col>

            <!-- Search Bar -->
            <v-col cols="12" md="6">
              <div class="search-container d-flex align-center ga-3">
                <!-- Search Input -->
                <v-form @submit.prevent="handleSearch" ref="searchForm" class="flex-grow-1">
                  <v-text-field
                    v-model="filters.search"
                    :placeholder="$t('pools_search_placeholder')"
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

                <!-- Action Buttons -->
                <v-btn type="submit" color="primary" size="x-large" class="search-btn elevation-6 rounded-xl" :loading="isSearching" @click="handleSearch" icon>
                  <v-icon size="large">mdi-magnify</v-icon>
                </v-btn>

                <v-btn v-if="hasActiveFilters" color="error" variant="elevated" size="x-large" class="clear-btn elevation-6 rounded-xl" @click="clearFilters" :title="$t('clear_filters')" icon>
                  <v-icon size="large">mdi-filter-remove</v-icon>
                </v-btn>
              </div>
            </v-col>

            <!-- Create Pool Button -->
            <v-col cols="12" md="3" class="text-center text-md-right">
              <v-tooltip v-if="!hasCbu" :text="$t('cbu_required_create_pool')">
                <template v-slot:activator="{ props: tooltipProps }">
                  <v-btn
                    v-bind="tooltipProps"
                    color="primary"
                    size="large"
                    :disabled="true"
                    prepend-icon="mdi-plus-circle"
                    class="create-btn elevation-6 rounded-xl"
                  >
                    {{ $t('create_pool') }}
                  </v-btn>
                </template>
              </v-tooltip>
              <v-btn
                v-else
                color="primary"
                size="large"
                class="create-btn elevation-6 rounded-xl"
                to="/pools/create"
                prepend-icon="mdi-plus-circle"
              >
                {{ $t('create_pool') }}
              </v-btn>
            </v-col>
          </v-row>
        </v-col>
      </v-row>

      <!-- Filter and Sort Row -->
      <v-row justify="center" class="mb-4">
        <v-col cols="12" md="10" lg="8" class="d-flex justify-center ga-3">
          <!-- Status Filter Menu -->
          <v-menu>
            <template #activator="{ props: menuProps }">
              <v-btn v-bind="menuProps" variant="outlined" color="primary" size="large" class="text-none elevation-2" prepend-icon="mdi-chart-box-outline">
                {{ $t('status') }}: {{ $t(currentStatusText) }}
                <v-icon end>mdi-chevron-down</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item v-for="option in statusOptions" :key="option.value" :class="{ 'bg-primary-lighten-4': status === option.value }" @click="setStatus(option.value)">
                <v-list-item-title>{{ $t(option.text) }}</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>

          <!-- Product Filter Menu -->
          <v-menu>
            <template #activator="{ props: menuProps }">
              <v-btn v-bind="menuProps" variant="outlined" color="primary" size="large" class="text-none elevation-2" prepend-icon="mdi-package-variant" :loading="isLoadingProducts">
                {{ $t('product') }}: {{ $t(currentProductText) }}
                <v-icon end>mdi-chevron-down</v-icon>
              </v-btn>
            </template>
            <v-list max-height="400" class="overflow-y-auto">
              <v-list-item v-for="option in productOptions" :key="option.value" :class="{ 'bg-primary-lighten-4': (productId || 0) === option.value }" @click="setProductId(option.value)">
                <v-list-item-title>{{ $t(option.text) }}</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>

          <!-- Sort Dropdown -->
          <v-menu>
            <template #activator="{ props: menuProps }">
              <v-btn v-bind="menuProps" variant="outlined" color="primary" size="large" class="text-none elevation-2" prepend-icon="mdi-sort">
                {{ $t('sort') }}: {{ $t(currentSortText) }}
                <v-icon end>mdi-chevron-down</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item v-for="option in sortOptions" :key="option.value" :class="{ 'bg-primary-lighten-4': currentSort === option.value }" @click="setSortOrder(option.orderBy, option.desc)">
                <template #prepend>
                  <v-icon :icon="option.icon" size="small" class="mr-2" />
                </template>
                <v-list-item-title>{{ $t(option.text) }}</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>
        </v-col>
      </v-row>

      <!-- Results Count -->
      <v-row v-if="!isLoading" justify="center" class="mb-2">
        <v-col cols="12" md="10" lg="8">
          <p class="text-body-2 text-medium-emphasis">{{ $t('showing') }} {{ enrichedPools.length }} {{ $t('of') }} {{ pagination.totalItems }} {{ $t('pools') }}</p>
        </v-col>
      </v-row>

      <!-- Empty State -->
      <div v-if="enrichedPools.length === 0 && !isLoading" class="text-center py-12">
        <v-img src="@/assets/empty.svg" alt="No pools found" max-width="300" class="mx-auto mb-4" />
        <h3 class="text-h6 text-medium-emphasis mb-4">{{ $t('no_pools_found') }}</h3>
        <p v-if="hasActiveFilters" class="text-body-1 text-medium-emphasis mb-4">{{ $t('try_adjusting_filters') }}</p>
        <p v-else class="text-body-1 text-medium-emphasis mb-4">{{ $t('no_pools_created_yet') }}</p>
        <v-btn v-if="hasActiveFilters" color="error" variant="outlined" @click="clearFilters" prepend-icon="mdi-filter-remove"> {{ $t('clear_filters') }} </v-btn>
        <v-btn v-else-if="hasCbu" color="primary" variant="elevated" @click="createPool" prepend-icon="mdi-plus-circle"> {{ $t('create_your_first_pool') }} </v-btn>
      </div>

      <!-- Pools Grid -->
      <v-row v-else justify="center">
        <v-col cols="12" md="10" lg="8">
        <!-- Loading Skeletons -->
        <template v-if="isLoading">
          <v-row>
            <v-col v-for="n in 6" :key="`skeleton-${n}`" cols="12" sm="6" md="6" lg="4" xl="4">
              <v-skeleton-loader type="card" />
            </v-col>
          </v-row>
        </template>

        <!-- Pool Cards -->
        <template v-else>
          <v-row>
            <v-col v-for="enrichedPool in enrichedPools" :key="enrichedPool.pool.id" cols="12" sm="6" md="6" lg="4" xl="4">
              <MyPoolCard :enrichedPool="enrichedPool" />
            </v-col>
          </v-row>
        </template>
        </v-col>
      </v-row>

      <!-- Pagination -->
      <v-row v-if="pagination.totalPages > 1" justify="center" class="mt-6">
        <v-col cols="12" md="10" lg="8" class="d-flex justify-center">
          <v-pagination v-model="pagination.currentPage" :length="pagination.totalPages" :total-visible="7" color="primary" @update:model-value="handlePageChange" />
        </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import MyPoolCard from '@/components/MyPoolCard.vue';
import { useMyPoolsPage } from '@/composables/useMyPoolsPage';
import { useAuthStore } from '@/stores/auth';
import { useRouter } from 'vue-router';

// Composables
const myPoolsPage = useMyPoolsPage();
const authStore = useAuthStore();
const router = useRouter();

// Template refs
const searchForm = ref();

// Destructure for template usage
const {
  // Data
  enrichedPools,
  sortOptions,
  statusOptions,
  productOptions,

  // State
  isLoading,
  isSearching,
  filters,
  pagination,
  status,
  productId,
  isLoadingProducts,

  // Computed
  hasActiveFilters,
  currentSort,
  currentSortText,

  // Methods
  handleSearch,
  clearFilters,
  handlePageChange,
  setStatus,
  setProductId,
  setSortOrder,
  initialize,
} = myPoolsPage;

// Check if company has CBU
const hasCbu = computed(() => {
  return authStore.currentCompany?.cbu !== null && authStore.currentCompany?.cbu !== undefined && authStore.currentCompany?.cbu !== '';
});

// Get current status text for display
const currentStatusText = computed(() => {
  const option = statusOptions.find((opt: { value: any; text: string }) => opt.value === status.value);
  return option ? option.text : 'all_status';
});

// Get current product text for display
const currentProductText = computed(() => {
  const option = productOptions.value.find((opt: { value: number; text: string }) => opt.value === (productId.value || 0));
  return option ? option.text : 'all_products';
});

// Actions
const createPool = () => {
  router.push('/pools/create');
};

// Lifecycle
onMounted(() => {
  initialize();
});
</script>

<style scoped>
.my-pools-page {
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

.search-btn,
.create-btn {
  background: linear-gradient(135deg, #7f00ff 0%, #a855f7 100%) !important;
  color: white !important;
  transition: all 0.3s ease;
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

.search-btn {
  background: linear-gradient(135deg, #7f00ff 0%, #a855f7 100%) !important;
  color: white !important;
  width: 56px;
  height: 56px;
  transition: all 0.3s ease;
}

.search-btn:hover {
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

.text-medium-emphasis {
  color: rgba(var(--v-theme-on-surface), 0.6) !important;
}

.bg-primary-lighten-4 {
  background-color: rgba(var(--v-theme-primary), 0.15) !important;
}

/* Responsive adjustments */
@media (max-width: 960px) {
  .my-pools-page {
    padding-top: 1rem;
  }
}
</style>

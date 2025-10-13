<template>
  <div class="landing-page">
    <v-container fluid class="pa-6">
      <!-- Search Section -->
      <v-row justify="center" class="mb-6">
        <v-col cols="12" md="8" lg="6" xl="5">
          <div class="search-container d-flex align-center ga-3">
            <!-- Search Input -->
            <v-form @submit.prevent="onSearchSubmit" ref="searchForm" class="flex-grow-1">
              <v-text-field
                v-model="searchQuery"
                placeholder="Search pools and products..."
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
            
            <!-- Search Button -->
            <v-btn
              type="submit"
              color="primary"
              size="x-large"
              class="search-btn elevation-6 rounded-xl"
              @click="onSearchSubmit"
              icon
            >
              <v-icon size="large">mdi-magnify</v-icon>
            </v-btn>
          </div>
        </v-col>
      </v-row>

      <!-- Categories -->
      <CategoryList 
        :categories="categories || []"
        :selected-category-id="selectedCategoryId"
      />

      <!-- Loading State -->
      <div v-if="isLoading" class="text-center py-8">
        <v-progress-circular indeterminate color="primary" size="64" />
        <p class="mt-4 text-body-1">Loading...</p>
      </div>

      <!-- Hottest Pools Section -->
      <div v-if="hasHotPools" class="mb-8">
        <div class="d-flex align-center mb-4">
          <h2 class="text-h4 font-weight-bold text-primary">
            {{ $t('hottest_pools') }}
          </h2>
          <router-link 
            to="/pools" 
            class="ml-2 text-decoration-none text-primary"
          >
            <v-icon color="primary">mdi-chevron-right</v-icon>
          </router-link>
        </div>
        <v-divider class="mb-4" />
        
        <v-row v-if="hotPools && hotPools.length">
          <v-col
            v-for="pool in hotPools"
            :key="pool.id"
            cols="12" md="6" lg="4"
            class="pb-3 pt-2"
          >
            <PoolCard 
              :pool="pool" 
              :category="getCategoryById(pool.categoryId)"
            />
          </v-col>
        </v-row>
          
        <!-- Empty state for hot pools -->
        <div v-else class="text-center py-8">
          <v-img
            src="@/assets/empty.svg"
            alt="Empty list"
            max-width="400"
            class="mx-auto mb-4"
          />
          <p class="text-body-1 text-grey-darken-1">No hot pools available</p>
        </div>
      </div>

      <!-- Pools Near You Section -->
      <div v-if="hasNearPools" class="mb-8">
        <div class="d-flex align-center mb-4">
          <h2 class="text-h4 font-weight-bold text-primary">
            {{ $t('pools_near_you') }}
          </h2>
          <router-link 
            :to="nearYouLink" 
            class="ml-2 text-decoration-none text-primary"
          >
            <v-icon color="primary">mdi-chevron-right</v-icon>
          </router-link>
        </div>
        <v-divider class="mb-4" />
        
        <v-row v-if="nearPools && nearPools.length">
          <v-col
            v-for="pool in nearPools"
            :key="pool.id"
            cols="12" md="6" lg="4"
            class="pb-3 pt-2"
          >
            <PoolCard 
              :pool="pool" 
              :category="getCategoryById(pool.categoryId)"
            />
          </v-col>
        </v-row>
      </div>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import CategoryList from '@/components/CategoryList.vue'
import PoolCard from '@/components/PoolCard.vue'
import { useLandingPage } from '@/composables/useLandingPage'
import { useUserStore } from '@/stores/user'
import type { Category } from '@/models'

// Composables
const router = useRouter()
const userStore = useUserStore()
const landingData = useLandingPage()

// Template refs
const searchForm = ref()

// Destructure from composable
const {
  isLoading,
  categories,
  hotPools,
  nearPools,
  searchQuery,
  hasHotPools,
  hasNearPools,
  handleSearch,
  loadAll
} = landingData

// State
const selectedCategoryId = ref<number | undefined>()

// Computed
const nearYouLink = computed(() => {
  return userStore.currentUser?.location 
    ? `/pools?location_id=${userStore.currentUser.location.id}`
    : '/pools'
})

// Methods
const onSearchSubmit = () => {
  handleSearch(searchQuery.value)
}

const getCategoryById = (categoryId: number): Category | undefined => {
  return categories.value?.find(cat => cat.id === categoryId)
}

// Simple translation fallback
const $t = (key: string) => {
  const translations: Record<string, string> = {
    'hottest_pools': 'Hottest Pools',
    'pools_near_you': 'Pools Near You',
  }
  return translations[key] || key
}

// Lifecycle
onMounted(async () => {
  // Load user data first
  if (userStore.isAuthenticated) {
    await userStore.fetchCurrentUser()
  }
  
  // Load landing page data
  const userId = userStore.getUserId
  await loadAll(userId)
})
</script>

<style scoped>
.landing-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8f9fa 0%, #ffffff 100%);
}



.text-primary {
  color: rgb(var(--v-theme-primary)) !important;
}

.text-primary:hover {
  color: rgb(var(--v-theme-secondary)) !important;
  transition: color 0.2s ease;
}

/* Section headers */
h2.text-primary {
  position: relative;
  display: inline-block;
}

h2.text-primary::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  width: 50px;
  height: 3px;
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  border-radius: 2px;
}

/* Enhance dividers */
.v-divider {
  opacity: 0.3;
  margin: 16px 0;
}

/* Card hover effects */
.v-col:hover {
  transform: translateY(-2px);
  transition: transform 0.3s ease;
}

/* Loading states */
.v-progress-circular {
  margin: 20px auto;
}

/* Alert improvements */
.v-alert {
  border-radius: 12px;
  font-weight: 500;
}

/* Link improvements */
router-link {
  transition: all 0.2s ease;
}

router-link:hover {
  text-decoration: none !important;
}

/* Empty state styling */
.text-grey-darken-1 {
  font-size: 16px;
  font-weight: 500;
}

/* Search container styling */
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

</style>

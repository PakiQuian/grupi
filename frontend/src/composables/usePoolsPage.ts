import { ref, computed, onMounted } from 'vue'
import { useNotifications } from '@/composables/useNotifications'
import { useBaseSearch } from '@/composables/useBaseSearch'
import { mockPools, mockCompanies, mockCategories, mockLocations } from '@/mocks'
import type { Pool, Company, CategoryWithCount, Location } from '@/models'

interface PoolFilters {
  search: string
  companyId: number | null
  categoryId: number | null
  locationId: number | null
  priceMin: number | null
  priceMax: number | null
  orderBy: string
  desc: boolean
}

const initialFilters: PoolFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  locationId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'p.productsRequestedCount',
  desc: true
}

// Sort options
const sortOptions = [
  {
    value: 'product.name-asc',
    orderBy: 'product.name',
    desc: false,
    text: 'Name (A-Z)',
    icon: 'mdi-sort-alphabetical-ascending'
  },
  {
    value: 'product.name-desc',
    orderBy: 'product.name',
    desc: true,
    text: 'Name (Z-A)',
    icon: 'mdi-sort-alphabetical-descending'
  },
  {
    value: 'p.price-asc',
    orderBy: 'p.price',
    desc: false,
    text: 'Price (Low to High)',
    icon: 'mdi-sort-numeric-ascending'
  },
  {
    value: 'p.price-desc',
    orderBy: 'p.price',
    desc: true,
    text: 'Price (High to Low)',
    icon: 'mdi-sort-numeric-descending'
  },
  {
    value: 'product.rating-asc',
    orderBy: 'product.rating',
    desc: false,
    text: 'Rating (Low to High)',
    icon: 'mdi-sort-ascending'
  },
  {
    value: 'product.rating-desc',
    orderBy: 'product.rating',
    desc: true,
    text: 'Rating (High to Low)',
    icon: 'mdi-sort-descending'
  },
  {
    value: 'p.productsRequestedCount-asc',
    orderBy: 'p.productsRequestedCount',
    desc: false,
    text: 'Requests Made (Low to High)',
    icon: 'mdi-sort-ascending'
  },
  {
    value: 'p.productsRequestedCount-desc',
    orderBy: 'p.productsRequestedCount',
    desc: true,
    text: 'Requests Made (High to Low)',
    icon: 'mdi-sort-descending'
  }
]

export function usePoolsPage() {
  const { showError } = useNotifications()

  // Data state
  const pools = ref<Pool[]>([])
  const companies = ref<Company[]>([])
  const categories = ref<CategoryWithCount[]>([])
  const locations = ref<(Location & { poolsCount: number })[]>([])

  // Load data function
  const loadPools = async () => {
    baseSearch.isLoading.value = true
    try {
      // TODO: Replace with actual API call
      const params = new URLSearchParams()
      
      if (baseSearch.filters.search) params.append('search', baseSearch.filters.search)
      if (baseSearch.filters.companyId) params.append('companyId', baseSearch.filters.companyId.toString())
      if (baseSearch.filters.categoryId) params.append('categoryId', baseSearch.filters.categoryId.toString())
      if (baseSearch.filters.locationId) params.append('locationId', baseSearch.filters.locationId.toString())
      if (baseSearch.filters.priceMin) params.append('priceMin', baseSearch.filters.priceMin.toString())
      if (baseSearch.filters.priceMax) params.append('priceMax', baseSearch.filters.priceMax.toString())
      params.append('orderBy', baseSearch.filters.orderBy)
      params.append('desc', baseSearch.filters.desc.toString())
      params.append('page', baseSearch.pagination.currentPage.toString())
      
      // Mock API call
      await new Promise(resolve => setTimeout(resolve, 500))
      
      // Mock data - replace with actual API call
      pools.value = mockPools
      
      baseSearch.pagination.totalItems = mockPools.length
      baseSearch.pagination.totalPages = 1
      
    } catch (error) {
      showError('Failed to load pools')
      console.error('Error loading pools:', error)
    } finally {
      baseSearch.isLoading.value = false
    }
  }

  // Use base search composable
  const baseSearch = useBaseSearch(initialFilters, loadPools)

  // Load supporting data
  const loadCompanies = async () => {
    try {
      // TODO: Replace with actual API call
      companies.value = mockCompanies
    } catch (error) {
      console.error('Error loading companies:', error)
    }
  }

  const loadCategories = async () => {
    try {
      // TODO: Replace with actual API call
      categories.value = mockCategories
    } catch (error) {
      console.error('Error loading categories:', error)
    }
  }

  const loadLocations = async () => {
    try {
      // TODO: Replace with actual API call
      locations.value = mockLocations
    } catch (error) {
      console.error('Error loading locations:', error)
    }
  }

  // Pool-specific methods
  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId = baseSearch.filters.categoryId === categoryId ? null : categoryId
    baseSearch.applyFilters()
  }

  const toggleLocation = (locationId: number) => {
    baseSearch.filters.locationId = baseSearch.filters.locationId === locationId ? null : locationId
    baseSearch.applyFilters()
  }

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.filters.orderBy = orderBy
    baseSearch.filters.desc = desc
    baseSearch.applyFilters()
  }

  // Computed properties
  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${baseSearch.filters.desc ? 'desc' : 'asc'}`
  })

  const currentSortText = computed(() => {
    const option = sortOptions.find(opt => opt.value === currentSort.value)
    return option ? option.text : 'Requests Made (High to Low)'
  })

  // Initialize
  const initialize = async () => {
    baseSearch.initializeFromURL()
    await Promise.all([
      loadCompanies(),
      loadCategories(),
      loadLocations(),
      loadPools()
    ])
  }

  return {
    // Data
    pools,
    companies,
    categories,
    locations,
    sortOptions,
    
    // From base search
    ...baseSearch,
    
    // Computed
    currentSort,
    currentSortText,
    
    // Methods
    toggleCategory,
    toggleLocation,
    setSortOrder,
    initialize
  }
}
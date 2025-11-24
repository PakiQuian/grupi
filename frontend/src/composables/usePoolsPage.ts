import { ref, computed, onMounted } from 'vue'
import { useNotifications } from '@/composables/useNotifications'
import { useBaseSearch } from '@/composables/useBaseSearch'
import { poolService, companyService, categoryService, locationService } from '@/services'
import { enrichPools } from '@/utils/poolEnricher'
import type { Pool, PoolApiResponse, Company, CategoryWithCount, Location } from '@/models'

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
      const params: any = {
        page: baseSearch.pagination.currentPage,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc
      }
      
      if (baseSearch.filters.search) params.search = baseSearch.filters.search
      if (baseSearch.filters.companyId) params.company_id = baseSearch.filters.companyId
      if (baseSearch.filters.categoryId) params.category_id = baseSearch.filters.categoryId
      if (baseSearch.filters.locationId) params.location_id = baseSearch.filters.locationId
      if (baseSearch.filters.priceMin) params.price_min = baseSearch.filters.priceMin
      if (baseSearch.filters.priceMax) params.price_max = baseSearch.filters.priceMax
      
      const response = await poolService.list(params)
      
      // Enrich pools by fetching product and location data from URIs
      const enrichedPools = await enrichPools(response.data as PoolApiResponse[])
      pools.value = enrichedPools
      
      // Calculate total pages from total count (assuming page size, adjust if needed)
      const pageSize = response.data.length || 10 // Default page size
      baseSearch.pagination.totalItems = response.totalCount
      baseSearch.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1
      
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
      const response = await companyService.list()
      companies.value = response.data
    } catch (error) {
      console.error('Error loading companies:', error)
      showError('Failed to load companies')
    }
  }

  const loadCategories = async () => {
    try {
      const categoryList = await categoryService.getAll()
      // Transform to CategoryWithCount (assuming count is 0 for now, adjust if API provides it)
      categories.value = categoryList.map(cat => ({
        id: cat.id,
        name: cat.name,
        poolsCount: 0 // API doesn't provide count, set to 0 or fetch separately
      }))
    } catch (error) {
      console.error('Error loading categories:', error)
      showError('Failed to load categories')
    }
  }

  const loadLocations = async () => {
    try {
      const locationList = await locationService.getAll()
      // Transform to Location with poolsCount (assuming count is 0 for now, adjust if API provides it)
      locations.value = locationList.map(loc => ({
        ...loc,
        poolsCount: 0 // API doesn't provide count, set to 0 or fetch separately
      }))
    } catch (error) {
      console.error('Error loading locations:', error)
      showError('Failed to load locations')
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
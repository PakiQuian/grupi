import { ref, computed, onMounted } from 'vue'
import { useNotifications } from '@/composables/useNotifications'
import { useBaseSearch } from '@/composables/useBaseSearch'
import { mockProducts, mockCompanies, mockCategories } from '@/mocks'
import type { Product, Company, CategoryWithCount } from '@/models'

interface ProductFilters {
  search: string
  companyId: number | null
  categoryId: number | null
  priceMin: number | null
  priceMax: number | null
  orderBy: string
  desc: boolean
}

const initialFilters: ProductFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'price',
  desc: false
}

// Sort options
const sortOptions = [
  {
    value: 'name-asc',
    orderBy: 'name',
    desc: false,
    text: 'Name (A-Z)',
    icon: 'mdi-sort-alphabetical-ascending'
  },
  {
    value: 'name-desc',
    orderBy: 'name',
    desc: true,
    text: 'Name (Z-A)',
    icon: 'mdi-sort-alphabetical-descending'
  },
  {
    value: 'price-asc',
    orderBy: 'price',
    desc: false,
    text: 'Price (Low to High)',
    icon: 'mdi-sort-numeric-ascending'
  },
  {
    value: 'price-desc',
    orderBy: 'price',
    desc: true,
    text: 'Price (High to Low)',
    icon: 'mdi-sort-numeric-descending'
  },
  {
    value: 'rating-asc',
    orderBy: 'rating',
    desc: false,
    text: 'Rating (Low to High)',
    icon: 'mdi-sort-ascending'
  },
  {
    value: 'rating-desc',
    orderBy: 'rating',
    desc: true,
    text: 'Rating (High to Low)',
    icon: 'mdi-sort-descending'
  }
]

export function useProductsPage() {
  const { showError } = useNotifications()

  // Data state
  const products = ref<Product[]>([])
  const companies = ref<Company[]>([])
  const categories = ref<CategoryWithCount[]>([])

  // Load data function
  const loadProducts = async () => {
    baseSearch.isLoading.value = true
    try {
      // TODO: Replace with actual API call
      const params = new URLSearchParams()
      
      if (baseSearch.filters.search) params.append('search', baseSearch.filters.search)
      if (baseSearch.filters.companyId) params.append('companyId', baseSearch.filters.companyId.toString())
      if (baseSearch.filters.categoryId) params.append('categoryId', baseSearch.filters.categoryId.toString())
      if (baseSearch.filters.priceMin) params.append('priceMin', baseSearch.filters.priceMin.toString())
      if (baseSearch.filters.priceMax) params.append('priceMax', baseSearch.filters.priceMax.toString())
      params.append('orderBy', baseSearch.filters.orderBy)
      params.append('desc', baseSearch.filters.desc.toString())
      params.append('page', baseSearch.pagination.currentPage.toString())
      
      // Mock API call
      await new Promise(resolve => setTimeout(resolve, 500))
      
      // Mock data - replace with actual API call
      products.value = mockProducts
      
      baseSearch.pagination.totalItems = mockProducts.length
      baseSearch.pagination.totalPages = 1
      
    } catch (error) {
      showError('Failed to load products')
      console.error('Error loading products:', error)
    } finally {
      baseSearch.isLoading.value = false
    }
  }

  // Use base search composable
  const baseSearch = useBaseSearch(initialFilters, loadProducts)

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

  // Product-specific methods
  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId = baseSearch.filters.categoryId === categoryId ? null : categoryId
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
    return option ? option.text : 'Price (Low to High)'
  })

  // Initialize
  const initialize = async () => {
    baseSearch.initializeFromURL()
    await Promise.all([
      loadCompanies(),
      loadCategories(),
      loadProducts()
    ])
  }

  return {
    // Data
    products,
    companies,
    categories,
    sortOptions,
    
    // From base search
    ...baseSearch,
    
    // Computed
    currentSort,
    currentSortText,
    
    // Methods
    toggleCategory,
    setSortOrder,
    initialize
  }
}
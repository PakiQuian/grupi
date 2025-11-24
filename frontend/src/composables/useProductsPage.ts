import { ref, computed, onMounted } from 'vue'
import { useNotifications } from '@/composables/useNotifications'
import { useBaseSearch } from '@/composables/useBaseSearch'
import { productService, companyService, categoryService } from '@/services'
import { enrichProducts } from '@/utils/productEnricher'
import type { Product, ProductApiResponse, Company, CategoryWithCount } from '@/models'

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
      const params: any = {
        // Convert from 1-based (frontend) to 0-based (API)
        page: baseSearch.pagination.currentPage - 1,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc
      }
      
      // Apply filters
      if (baseSearch.filters.search) params.search = baseSearch.filters.search
      if (baseSearch.filters.companyId) params.company_id = baseSearch.filters.companyId
      if (baseSearch.filters.categoryId) params.category_id = baseSearch.filters.categoryId
      if (baseSearch.filters.priceMin) params.price_min = baseSearch.filters.priceMin
      if (baseSearch.filters.priceMax) params.price_max = baseSearch.filters.priceMax
      
      const response = await productService.list(params)
      const productApis = response.data as ProductApiResponse[]
      
      // Enrich products by fetching company and category data from URIs
      products.value = await enrichProducts(productApis)
      
      // Calculate total pages from total count
      const pageSize = response.data.length || 10 // Default page size
      baseSearch.pagination.totalItems = response.totalCount
      baseSearch.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1
      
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
        productsCount: 0 // API doesn't provide count, set to 0 or fetch separately
      }))
    } catch (error) {
      console.error('Error loading categories:', error)
      showError('Failed to load categories')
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
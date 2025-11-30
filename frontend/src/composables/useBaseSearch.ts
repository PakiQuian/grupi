import { ref, reactive, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export interface BaseFilters {
  search: string
  companyId: number | null
  categoryId: number | null
  priceMin: number | null
  priceMax: number | null
  orderBy: string
  desc: boolean
}

export interface PaginationState {
  currentPage: number
  totalPages: number
  totalItems: number
}

export function useBaseSearch<T extends BaseFilters>(
  initialFilters: T,
  loadDataFn: () => Promise<void>
) {
  const route = useRoute()
  const router = useRouter()

  // State
  const isLoading = ref(false)
  const isSearching = ref(false)
  const filters = reactive<T>({ ...initialFilters })
  const pagination = reactive<PaginationState>({
    currentPage: 1,
    totalPages: 1,
    totalItems: 0
  })

  // Computed
  const hasActiveFilters = computed(() => {
    return filters.search ||
           filters.companyId ||
           filters.categoryId ||
           filters.priceMin ||
           filters.priceMax ||
           filters.orderBy !== initialFilters.orderBy ||
           filters.desc !== initialFilters.desc
  })

  // Methods
  // All handlers only update URL; the watcher handles data loading
  const handleSearch = () => {
    isSearching.value = true
    pagination.currentPage = 1
    updateURL()
  }

  const applyFilters = () => {
    pagination.currentPage = 1
    updateURL()
  }

  const clearFilters = () => {
    Object.assign(filters, initialFilters)
    pagination.currentPage = 1
    updateURL()
  }

  const handlePageChange = (page: number) => {
    pagination.currentPage = page
    updateURL()
  }

  const updateURL = () => {
    const query: Record<string, string> = {}
    
    if (filters.search) query.search = filters.search
    if (filters.companyId) query.companyId = filters.companyId.toString()
    if (filters.categoryId) query.categoryId = filters.categoryId.toString()
    if (filters.priceMin) query.priceMin = filters.priceMin.toString()
    if (filters.priceMax) query.priceMax = filters.priceMax.toString()
    if (filters.orderBy !== initialFilters.orderBy) query.orderBy = filters.orderBy
    if (filters.desc !== initialFilters.desc) query.desc = filters.desc.toString()
    if (pagination.currentPage > 1) query.page = pagination.currentPage.toString()
    
    router.replace({ query })
  }

  const initializeFromURL = () => {
    const query = route.query
    
    filters.search = (query.search as string) || ''
    filters.companyId = query.companyId ? parseInt(query.companyId as string) : null
    filters.categoryId = query.categoryId ? parseInt(query.categoryId as string) : null
    filters.priceMin = query.priceMin ? parseFloat(query.priceMin as string) : null
    filters.priceMax = query.priceMax ? parseFloat(query.priceMax as string) : null
    filters.orderBy = (query.orderBy as string) || initialFilters.orderBy
    filters.desc = query.desc ? query.desc === 'true' : initialFilters.desc
    pagination.currentPage = query.page ? parseInt(query.page as string) : 1
  }

  // Watch route changes - URL is the single source of truth
  // This handles: filter changes, pagination, browser back/forward, and deep linking
  watch(() => route.query, async () => {
    initializeFromURL()
    await loadDataFn()
    // Reset searching flag after load completes
    isSearching.value = false
  })

  return {
    // State
    isLoading,
    isSearching,
    filters,
    pagination,
    
    // Computed
    hasActiveFilters,
    
    // Methods
    handleSearch,
    applyFilters,
    clearFilters,
    handlePageChange,
    updateURL,
    initializeFromURL
  }
}
// TODO: revisar si no queremos sacar este archivo y listo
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

export interface BaseSearchOptions<T extends BaseFilters> {
  customURLBuilder?: (filters: T, initialFilters: T, query: Record<string, string>) => void
  customURLParser?: (filters: T, query: Record<string, any>) => void
}

export function useBaseSearch<T extends BaseFilters>(
  initialFilters: T,
  loadDataFn: () => Promise<void>,
  options?: BaseSearchOptions<T>
) {
  const route = useRoute()
  const router = useRouter()

  const isLoading = ref(false)
  const isSearching = ref(false)
  const filters = reactive<T>({ ...initialFilters })
  const pagination = reactive<PaginationState>({
    currentPage: 1,
    totalPages: 1,
    totalItems: 0
  })

  const hasActiveFilters = computed(() => {
    const baseHasFilters = filters.search ||
           filters.companyId ||
           filters.categoryId ||
           filters.priceMin ||
           filters.priceMax ||
           filters.orderBy !== initialFilters.orderBy ||
           filters.desc !== initialFilters.desc
    
    // Check additional filters for extended types
    const extraKeys = Object.keys(filters).filter(
      key => !['search', 'companyId', 'categoryId', 'priceMin', 'priceMax', 'orderBy', 'desc'].includes(key)
    ) as (keyof T)[]
    
    // Cast reactive and initial filters to indexable records for runtime key checks
    const _filters = filters as unknown as Record<string, any>
    const _initial = initialFilters as unknown as Record<string, any>
    
    const hasExtraFilters = extraKeys.some(key => {
      const value = _filters[key as string]
      const initialValue = _initial[key as string]
      return value !== initialValue && value !== null && value !== undefined && value !== ''
    })
    
    return baseHasFilters || hasExtraFilters
  })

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
    
    if (options?.customURLBuilder) {
      options.customURLBuilder(filters, initialFilters, query)
    }
    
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
    
    if (options?.customURLParser) {
      options.customURLParser(filters, query)
    }
  }

  watch(() => route.query, async () => {
    initializeFromURL()
    await loadDataFn()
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
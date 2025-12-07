import { ref, reactive, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

export interface BaseFilters {
  search: string;
  companyId: number | null;
  categoryId: number | null;
  priceMin: number | null;
  priceMax: number | null;
  orderBy: string;
  desc: boolean;
  status: number | null;
}

export interface PaginationState {
  currentPage: number;
  totalPages: number;
  totalItems: number;
}

export interface BaseSearchOptions<T extends BaseFilters> {
  customURLBuilder?: (filters: T, initialFilters: T, query: Record<string, string>) => void;
  customURLParser?: (filters: T, query: Record<string, any>) => void;
}

export function useBaseSearch<T extends BaseFilters>(initialFilters: T, loadDataFn: () => Promise<void>, options?: BaseSearchOptions<T>) {
  const route = useRoute();
  const router = useRouter();

  // Create a local copy of initialFilters to prevent external mutations from affecting logic
  const _initialFilters = { ...initialFilters };

  const isSearching = ref(false);
  const filters = reactive<T>({ ..._initialFilters });
  const pagination = reactive<PaginationState>({
    currentPage: 1,
    totalPages: 1,
    totalItems: 0,
  });

  const hasActiveFilters = computed(() => {
    const keys = Object.keys(_initialFilters) as (keyof T)[];
    return keys.some((key) => {
      const value = filters[key];
      const initialValue = _initialFilters[key];

      // Treat null, undefined, and empty string as equivalent "empty" states
      const isEmpty = (v: any) => v === null || v === undefined || v === '';

      if (isEmpty(value) && isEmpty(initialValue)) {
        return false;
      }

      return value !== initialValue;
    });
  });

  const handleSearch = () => {
    isSearching.value = true;
    pagination.currentPage = 1;
    updateURL();
  };

  const applyFilters = () => {
    pagination.currentPage = 1;
    updateURL();
  };

  const clearFilters = () => {
    Object.assign(filters, _initialFilters);
    pagination.currentPage = 1;
    updateURL();
  };

  const handlePageChange = (page: number) => {
    pagination.currentPage = page;
    updateURL();
  };

  const updateURL = () => {
    const query: Record<string, string> = {};

    if (filters.search) query.search = filters.search;
    if (filters.companyId) query.companyId = filters.companyId.toString();
    if (filters.categoryId) query.categoryId = filters.categoryId.toString();
    if (filters.priceMin) query.priceMin = filters.priceMin.toString();
    if (filters.priceMax) query.priceMax = filters.priceMax.toString();
    if (filters.orderBy !== _initialFilters.orderBy) query.orderBy = filters.orderBy;
    if (filters.desc !== _initialFilters.desc) query.desc = filters.desc.toString();
    if (pagination.currentPage > 1) query.page = pagination.currentPage.toString();

    if (options?.customURLBuilder) {
      options.customURLBuilder(filters as T, _initialFilters, query);
    }

    router.replace({ query });
  };

  const initializeFromURL = () => {
    const query = route.query;

    filters.search = (query.search as string) || '';
    filters.companyId = query.companyId ? parseInt(query.companyId as string) : null;
    filters.categoryId = query.categoryId ? parseInt(query.categoryId as string) : null;
    filters.priceMin = query.priceMin ? parseFloat(query.priceMin as string) : null;
    filters.priceMax = query.priceMax ? parseFloat(query.priceMax as string) : null;
    filters.orderBy = (query.orderBy as string) || initialFilters.orderBy;
    filters.desc = query.desc ? query.desc === 'true' : initialFilters.desc;
    pagination.currentPage = query.page ? parseInt(query.page as string) : 1;

    if (options?.customURLParser) {
      options.customURLParser(filters as T, query);
    }
  };

  // Este watcher detecta cambios en la URL (causados por updateURL o Back button)
  // y dispara la función de carga.
  watch(
    () => route.query,
    async () => {
      initializeFromURL();
      await loadDataFn();
      isSearching.value = false; // Apagamos el spinner del botón buscar al terminar
    }
  );

  return {
    // State
    isSearching, // Solo devolvemos isSearching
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
    initializeFromURL,
  };
}

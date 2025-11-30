import { ref, computed, watch } from 'vue';
import { useNotifications } from '@/composables/useNotifications';
import { useBaseSearch } from '@/composables/useBaseSearch';
import { poolService } from '@/services';
import { useCompaniesStore } from '@/stores/companies';
import { useCategoriesStore } from '@/stores/categories';
import { useLocationsStore } from '@/stores/locations';
import { useProductsStore } from '@/stores/products';
import type { Pool } from '@/models';

interface PoolFilters {
  search: string;
  companyId: number | null;
  categoryId: number | null;
  locationId: number | null;
  priceMin: number | null;
  priceMax: number | null;
  orderBy: string;
  desc: boolean;
}

const initialFilters: PoolFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  locationId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'p.productsRequestedCount',
  desc: true,
};

// Sort options
const sortOptions = [
  {
    value: 'product.name-asc',
    orderBy: 'product.name',
    desc: false,
    text: 'Name (A-Z)',
    icon: 'mdi-sort-alphabetical-ascending',
  },
  {
    value: 'product.name-desc',
    orderBy: 'product.name',
    desc: true,
    text: 'Name (Z-A)',
    icon: 'mdi-sort-alphabetical-descending',
  },
  {
    value: 'p.price-asc',
    orderBy: 'p.price',
    desc: false,
    text: 'Price (Low to High)',
    icon: 'mdi-sort-numeric-ascending',
  },
  {
    value: 'p.price-desc',
    orderBy: 'p.price',
    desc: true,
    text: 'Price (High to Low)',
    icon: 'mdi-sort-numeric-descending',
  },
  {
    value: 'product.rating-asc',
    orderBy: 'product.rating',
    desc: false,
    text: 'Rating (Low to High)',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'product.rating-desc',
    orderBy: 'product.rating',
    desc: true,
    text: 'Rating (High to Low)',
    icon: 'mdi-sort-descending',
  },
  {
    value: 'p.productsRequestedCount-asc',
    orderBy: 'p.productsRequestedCount',
    desc: false,
    text: 'Requests Made (Low to High)',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'p.productsRequestedCount-desc',
    orderBy: 'p.productsRequestedCount',
    desc: true,
    text: 'Requests Made (High to Low)',
    icon: 'mdi-sort-descending',
  },
];

export function usePoolsPage() {
  const { showError } = useNotifications();

  const companiesStore = useCompaniesStore();
  const categoriesStore = useCategoriesStore();
  const locationsStore = useLocationsStore();
  const productsStore = useProductsStore();

  const rawPools = ref<Pool[]>([]);
  const poolsEtag = ref<string | null>(null);
  const data = ref<any[]>([]);

  // TODO: esto no tendría que estar así. es un provisiempre nomas
  let baseSearch: any = null;

  watch(
    rawPools,
    async (newPools) => {
      if (newPools.length === 0) {
        data.value = [];
        if (baseSearch) baseSearch.isLoading.value = false;
        return;
      }

      const resolvedData = await Promise.all(
        newPools.map(async (pool: Pool) => {
          const product = await productsStore.fetch(pool.product);
          const location = await locationsStore.fetch(pool.location);
          const company = product ? await companiesStore.fetch(product.company) : undefined;
          const category = product ? await categoriesStore.fetch(product.category) : undefined;

          return {
            pool,
            product,
            location,
            company,
            category,
          };
        })
      );

      data.value = resolvedData;
      baseSearch.isLoading.value = false;
    },
    { deep: true, immediate: true }
  );

  const loadPools = async () => {
    baseSearch.isLoading.value = true;
    try {
      const params = {
        page: baseSearch.pagination.currentPage - 1,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc,
        search: baseSearch.filters.search || undefined,
        company_id: baseSearch.filters.companyId || undefined,
        category_id: baseSearch.filters.categoryId || undefined,
        location_id: baseSearch.filters.locationId || undefined,
        price_min: baseSearch.filters.priceMin || undefined,
        price_max: baseSearch.filters.priceMax || undefined,
      };

      const response = await poolService.list(params, poolsEtag.value);

      if (response.notModified) {
        return;
      }

      rawPools.value = response.data;
      poolsEtag.value = response.etag;

      const pageSize = 12;
      baseSearch.pagination.totalItems = response.totalCount;
      baseSearch.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError('Failed to load pools');
      console.error(error);
    }
  };

  baseSearch = useBaseSearch(initialFilters, loadPools, {
    customURLBuilder: (filters, initialFilters, query) => {
      if (filters.locationId) query.locationId = filters.locationId.toString();
    },
    customURLParser: (filters, query) => {
      filters.locationId = query.locationId ? parseInt(query.locationId as string) : null;
    },
  });

  const resetCacheAndApply = () => {
    poolsEtag.value = null;
    baseSearch.applyFilters();
  };

  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId = baseSearch.filters.categoryId === categoryId ? null : categoryId;
    resetCacheAndApply();
  };

  const toggleLocation = (locationId: number) => {
    baseSearch.filters.locationId = baseSearch.filters.locationId === locationId ? null : locationId;
    resetCacheAndApply();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.filters.orderBy = orderBy;
    baseSearch.filters.desc = desc;
    resetCacheAndApply();
  };

  const handleSearch = () => {
    poolsEtag.value = null;
    baseSearch.handleSearch();
  };

  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${baseSearch.filters.desc ? 'desc' : 'asc'}`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : 'Requests Made (High to Low)';
  });

  const initialize = async () => {
    baseSearch.initializeFromURL();

    await Promise.all([companiesStore.fetchAll(), categoriesStore.fetchAll(), locationsStore.fetchAll()]);

    await loadPools();
  };

  return {
    pools: data,

    companies: computed(() => companiesStore.items),
    categories: computed(() => categoriesStore.items),
    locations: computed(() => locationsStore.items),

    sortOptions,

    ...baseSearch,
    handleSearch,
    isSearching: baseSearch.isLoading,

    currentSort,
    currentSortText,

    toggleCategory,
    toggleLocation,
    setSortOrder,
    initialize,

    applyFilters: resetCacheAndApply,
  };
}

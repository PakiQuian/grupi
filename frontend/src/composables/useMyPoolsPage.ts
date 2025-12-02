import { ref, computed, watch } from 'vue';
import { useNotifications } from '@/composables/useNotifications';
import { useBaseSearch, type BaseFilters } from '@/composables/useBaseSearch';
import { poolService } from '@/services';
import { useCompaniesStore } from '@/stores/companies';
import { useCategoriesStore } from '@/stores/categories';
import { useLocationsStore } from '@/stores/locations';
import { useProductsStore } from '@/stores/products';
import { ProductService } from '@/services/ProductService';
import { useAuthStore } from '@/stores/auth';
import type { EnrichedPool, Pool } from '@/models';
import { PoolStatus } from '@/models';

const initialFilters: BaseFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'p.status',
  desc: false,
  status: null,
};

interface ProductOption {
  value: number;
  text: string;
}

// Sort options
const sortOptions = [
  {
    value: 'product.name-asc',
    orderBy: 'product.name',
    desc: false,
    text: 'sort_name_az',
    icon: 'mdi-sort-alphabetical-ascending',
  },
  {
    value: 'product.name-desc',
    orderBy: 'product.name',
    desc: true,
    text: 'sort_name_za',
    icon: 'mdi-sort-alphabetical-descending',
  },
  {
    value: 'p.price-asc',
    orderBy: 'p.price',
    desc: false,
    text: 'sort_price_low_high',
    icon: 'mdi-sort-numeric-ascending',
  },
  {
    value: 'p.price-desc',
    orderBy: 'p.price',
    desc: true,
    text: 'sort_price_high_low',
    icon: 'mdi-sort-numeric-descending',
  },
  {
    value: 'product.rating-asc',
    orderBy: 'product.rating',
    desc: false,
    text: 'sort_rating_low_high',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'product.rating-desc',
    orderBy: 'product.rating',
    desc: true,
    text: 'sort_rating_high_low',
    icon: 'mdi-sort-descending',
  },
  {
    value: 'p.productsRequestedCount-asc',
    orderBy: 'p.productsRequestedCount',
    desc: false,
    text: 'sort_requests_low_high',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'p.productsRequestedCount-desc',
    orderBy: 'p.productsRequestedCount',
    desc: true,
    text: 'sort_requests_high_low',
    icon: 'mdi-sort-descending',
  },
  {
    value: 'p.status-asc',
    orderBy: 'p.status',
    desc: false,
    text: 'sort_status_asc',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'p.status-desc',
    orderBy: 'p.status',
    desc: true,
    text: 'sort_status_desc',
    icon: 'mdi-sort-descending',
  },
];

// Status options for filter
const statusOptions = [
  { value: null, text: 'all_status' },
  { value: PoolStatus.AVAILABLE, text: 'pool_status.AVAILABLE' },
  { value: PoolStatus.DELIVERING, text: 'pool_status.DELIVERING' },
  { value: PoolStatus.PAUSED, text: 'pool_status.PAUSED' },
  { value: PoolStatus.CANCELLED, text: 'pool_status.CANCELLED' },
  { value: PoolStatus.FINISHED, text: 'pool_status.FINISHED' },
];

export function useMyPoolsPage() {
  const { showError } = useNotifications();
  const authStore = useAuthStore();

  const companiesStore = useCompaniesStore();
  const categoriesStore = useCategoriesStore();
  const locationsStore = useLocationsStore();
  const productsStore = useProductsStore();

  const productsService = new ProductService();

  const rawPools = ref<Pool[]>([]);
  const poolsEtag = ref<string | null>(null);

  const enrichedPools = ref<EnrichedPool[]>([]);

  const baseSearch = ref<any>(null);
  const isLoading = ref(true);
  const status = ref<PoolStatus | null>(null);
  const productId = ref<number | null>(null);
  const productOptions = ref<ProductOption[]>([{ value: 0, text: 'all_products' }]);
  const isLoadingProducts = ref(false);

  // Watch status changes to reload pools
  watch(status, () => {
    if (baseSearch.value) {
      poolsEtag.value = null;
      loadPools();
    }
  });

  // Watch productId changes to reload pools
  watch(productId, () => {
    if (baseSearch.value) {
      poolsEtag.value = null;
      loadPools();
    }
  });

  watch(
    rawPools,
    async (newPools) => {
      if (newPools.length === 0) {
        enrichedPools.value = [];
        isLoading.value = false;
        return;
      }

      try {
        const resolvedData: EnrichedPool[] = await Promise.all(
          newPools.map(async (pool: Pool) => {
            const product = await productsStore.fetch(pool.product);
            const location = await locationsStore.fetch(pool.location);
            const company = product ? await companiesStore.fetch(product.company) : null;
            const category = product ? await categoriesStore.fetch(product.category) : null;

            if (!product || !location || !company || !category) {
              throw new Error('Failed to fetch required data for EnrichedPool');
            }

            return {
              pool,
              product,
              location,
              company,
              category,
            };
          })
        );

        enrichedPools.value = resolvedData;
      } catch (e) {
        console.error('Error enriching pools', e);
      } finally {
        isLoading.value = false;
      }
    },
    { deep: true, immediate: true }
  );

  const loadPools = async () => {
    isLoading.value = true;
    try {
      const companyId = authStore.getCompanyId;
      if (!companyId) {
        showError('Company not found');
        isLoading.value = false;
        return;
      }

      const params = {
        page: baseSearch.value.pagination.currentPage - 1,
        order_by: baseSearch.value.filters.orderBy,
        desc: baseSearch.value.filters.desc,
        search: baseSearch.value.filters.search || undefined,
        company_id: companyId,
        status: status.value || undefined,
        product_id: productId.value || undefined,
      };

      const response = await poolService.list(params, poolsEtag.value);

      if (response.notModified) {
        isLoading.value = false;
        return;
      }

      rawPools.value = response.data;
      poolsEtag.value = response.etag;

      const pageSize = 12;
      baseSearch.value.pagination.totalItems = response.totalCount;
      baseSearch.value.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError('Failed to load pools');
      console.error(error);
      isLoading.value = false;
    }
  };

  baseSearch.value = useBaseSearch(initialFilters, loadPools);

  const resetCacheAndApply = () => {
    poolsEtag.value = null;
    baseSearch.value.applyFilters();
  };

  const loadProducts = async () => {
    isLoadingProducts.value = true;
    try {
      console.log('Loading products for company');
      const companyId = authStore.getCompanyId;
      if (!companyId) {
        showError('Company not found');
        isLoadingProducts.value = false;
        return;
      }

      console.log('Fetching products for company ID:', companyId);
      const companyProducts = await productsService.list({
        company_id: companyId,
      });

      productOptions.value = [{ value: 0, text: 'All Products' }, ...companyProducts.data.map((p) => ({ value: p.id, text: p.name }))];
    } catch (error) {
      showError('Failed to load products');
      console.error(error);
    } finally {
      isLoadingProducts.value = false;
    }
  };

  const setProductId = (newProductId: number | null) => {
    productId.value = newProductId === 0 ? null : newProductId;
    resetCacheAndApply();
  };

  const setStatus = (newStatus: PoolStatus | null) => {
    status.value = newStatus;
    resetCacheAndApply();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.value.filters.orderBy = orderBy;
    baseSearch.value.filters.desc = desc;
    resetCacheAndApply();
  };

  const handleSearch = () => {
    poolsEtag.value = null;
    baseSearch.value.handleSearch();
  };

  const currentSort = computed(() => {
    return `${baseSearch.value.filters.orderBy}-${baseSearch.value.filters.desc ? 'desc' : 'asc'}`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : 'sort_status_asc';
  });

  const initialize = async () => {
    baseSearch.value.initializeFromURL();

    isLoading.value = true;
    await Promise.all([companiesStore.fetchAll(), categoriesStore.fetchAll(), locationsStore.fetchAll(), loadProducts()]);
    await loadPools();
  };

  // Custom hasActiveFilters that includes status and productId
  const hasActiveFilters = computed(() => {
    return baseSearch.value.hasActiveFilters || status.value !== null || productId.value !== null;
  });

  // Custom clearFilters that also resets status and productId
  const clearFilters = () => {
    status.value = null;
    productId.value = null;
    baseSearch.value.clearFilters();
  };

  return {
    enrichedPools,

    sortOptions,
    statusOptions,
    productOptions,

    ...baseSearch.value,
    hasActiveFilters,
    clearFilters,
    handleSearch,

    isLoading,
    isLoadingProducts,

    currentSort,
    currentSortText,

    status,
    productId,
    setStatus,
    setProductId,
    setSortOrder,
    initialize,

    applyFilters: resetCacheAndApply,
  };
}

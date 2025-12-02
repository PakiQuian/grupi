import { ref, computed, watch } from 'vue';
import { useNotifications } from '@/composables/useNotifications';
import { useBaseSearch, type BaseFilters } from '@/composables/useBaseSearch';
import { requestService, poolService } from '@/services';
import { useCompaniesStore } from '@/stores/companies';
import { useCategoriesStore } from '@/stores/categories';
import { useLocationsStore } from '@/stores/locations';
import { useProductsStore } from '@/stores/products';
import { ProductService } from '@/services/ProductService';
import { useAuthStore } from '@/stores/auth';
import type { Request, EnrichedRequest } from '@/models';
import { PoolStatus, RequestStatus } from '@/models';

const initialFilters: BaseFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'r.status',
  desc: false,
  status: null,
};

interface ProductOption {
  value: number;
  text: string;
}

interface CompanyOption {
  value: number;
  text: string;
}

// Sort options
const sortOptions = [
  {
    value: 'r.total-asc',
    orderBy: 'r.total',
    desc: false,
    text: 'Price (Low to High)',
    icon: 'mdi-sort-numeric-ascending',
  },
  {
    value: 'r.total-desc',
    orderBy: 'r.total',
    desc: true,
    text: 'Price (High to Low)',
    icon: 'mdi-sort-numeric-descending',
  },
  {
    value: 'pool.status-asc',
    orderBy: 'pool.status',
    desc: false,
    text: 'Pool Status (Asc)',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'pool.status-desc',
    orderBy: 'pool.status',
    desc: true,
    text: 'Pool Status (Desc)',
    icon: 'mdi-sort-descending',
  },
  {
    value: 'r.status-asc',
    orderBy: 'r.status',
    desc: false,
    text: 'Request Status (Asc)',
    icon: 'mdi-sort-ascending',
  },
  {
    value: 'r.status-desc',
    orderBy: 'r.status',
    desc: true,
    text: 'Request Status (Desc)',
    icon: 'mdi-sort-descending',
  },
];

// Pool status options for filter
const poolStatusOptions = [
  { value: null, text: 'All Pool Status' },
  { value: PoolStatus.AVAILABLE, text: 'Available' },
  { value: PoolStatus.DELIVERING, text: 'Delivering' },
  { value: PoolStatus.PAUSED, text: 'Paused' },
  { value: PoolStatus.CANCELLED, text: 'Cancelled' },
  { value: PoolStatus.FINISHED, text: 'Finished' },
];

// Request status options for filter
const requestStatusOptions = [
  { value: null, text: 'All Request Status' },
  { value: RequestStatus.PENDING, text: 'Pending' },
  { value: RequestStatus.ACCEPTED, text: 'Accepted' },
  { value: RequestStatus.REJECTED, text: 'Rejected' },
  { value: RequestStatus.DELIVERED, text: 'Delivered' },
];

export function useMyRequestsPage() {
  const { showError } = useNotifications();
  const authStore = useAuthStore();

  const companiesStore = useCompaniesStore();
  const categoriesStore = useCategoriesStore();
  const locationsStore = useLocationsStore();
  const productsStore = useProductsStore();

  const productsService = new ProductService();

  const rawRequests = ref<Request[]>([]);
  const requestsEtag = ref<string | null>(null);

  const enrichedRequests = ref<EnrichedRequest[]>([]);

  const baseSearch = ref<any>(null);
  const isLoading = ref(true);
  const poolStatus = ref<PoolStatus | null>(null);
  const requestStatus = ref<RequestStatus | null>(null);
  const productId = ref<number | null>(null);
  const companyId = ref<number | null>(null);
  const productOptions = ref<ProductOption[]>([{ value: 0, text: 'All Products' }]);
  const companyOptions = ref<CompanyOption[]>([{ value: 0, text: 'All Companies' }]);
  const isLoadingProducts = ref(false);
  const isLoadingCompanies = ref(false);

  // Watch pool status changes to reload requests
  watch(poolStatus, () => {
    if (baseSearch.value) {
      requestsEtag.value = null;
      loadRequests();
    }
  });

  // Watch request status changes to reload requests
  watch(requestStatus, () => {
    if (baseSearch.value) {
      requestsEtag.value = null;
      loadRequests();
    }
  });

  // Watch productId changes to reload requests
  watch(productId, () => {
    if (baseSearch.value) {
      requestsEtag.value = null;
      loadRequests();
    }
  });

  // Watch companyId changes to reload requests
  watch(companyId, () => {
    if (baseSearch.value) {
      requestsEtag.value = null;
      loadRequests();
    }
  });

  watch(
    rawRequests,
    async (newRequests) => {
      if (newRequests.length === 0) {
        enrichedRequests.value = [];
        isLoading.value = false;
        return;
      }

      try {
        const resolvedData: EnrichedRequest[] = await Promise.all(
          newRequests.map(async (request: Request) => {
            // Fetch pool first
            const poolUrl = request.pool;
            const poolId = parseInt(poolUrl.split('/').pop() || '0');
            const poolResponse = await poolService.getById(poolId);
            const pool = poolResponse;

            // Then fetch related data
            const product = await productsStore.fetch(pool.product);
            const location = await locationsStore.fetch(pool.location);
            const company = product ? await companiesStore.fetch(product.company) : null;
            const category = product ? await categoriesStore.fetch(product.category) : null;

            if (!product || !location || !company || !category) {
              throw new Error('Failed to fetch required data for EnrichedRequest');
            }

            return {
              request,
              pool,
              product,
              location,
              company,
              category,
            };
          })
        );

        enrichedRequests.value = resolvedData;
      } catch (e) {
        console.error('Error enriching requests', e);
      } finally {
        isLoading.value = false;
      }
    },
    { deep: true, immediate: true }
  );

  const loadRequests = async () => {
    isLoading.value = true;
    try {
      const userId = authStore.getUserId;
      if (!userId) {
        showError('User not found');
        isLoading.value = false;
        return;
      }

      const params: any = {
        page: baseSearch.value.pagination.currentPage - 1,
        order_by: baseSearch.value.filters.orderBy,
        desc: baseSearch.value.filters.desc,
        user_id: userId,
      };

      // Add optional filters
      if (baseSearch.value.filters.search) {
        params.search = baseSearch.value.filters.search;
      }
      if (poolStatus.value) {
        params.pool_status = poolStatus.value;
      }
      if (requestStatus.value) {
        params.status = requestStatus.value;
      }
      if (productId.value) {
        params.product_id = productId.value;
      }
      if (companyId.value) {
        params.company_id = companyId.value;
      }

      console.log('Loading requests with params:', params);
      const response = await requestService.list(params, requestsEtag.value);

      if (response.notModified) {
        isLoading.value = false;
        return;
      }

      rawRequests.value = response.data;
      requestsEtag.value = response.etag;

      const pageSize = 12;
      baseSearch.value.pagination.totalItems = response.totalCount;
      baseSearch.value.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError('Failed to load requests');
      console.error(error);
      isLoading.value = false;
    }
  };

  baseSearch.value = useBaseSearch(initialFilters, loadRequests);

  const resetCacheAndApply = () => {
    requestsEtag.value = null;
    baseSearch.value.applyFilters();
  };

  const loadProducts = async () => {
    isLoadingProducts.value = true;
    try {
      console.log('Loading products for filter');

      const allProducts = await productsService.list({});

      productOptions.value = [{ value: 0, text: 'All Products' }, ...allProducts.data.map((p) => ({ value: p.id, text: p.name }))];
    } catch (error) {
      showError('Failed to load products');
      console.error(error);
    } finally {
      isLoadingProducts.value = false;
    }
  };

  const loadCompanies = async () => {
    isLoadingCompanies.value = true;
    try {
      console.log('Loading companies for filter');
      await companiesStore.fetchAll();

      const companies = companiesStore.items;
      companyOptions.value = [{ value: 0, text: 'All Companies' }, ...companies.map((c: any) => ({ value: c.id, text: c.name }))];
    } catch (error) {
      showError('Failed to load companies');
      console.error(error);
    } finally {
      isLoadingCompanies.value = false;
    }
  };

  const setProductId = (newProductId: number | null) => {
    productId.value = newProductId === 0 ? null : newProductId;
    resetCacheAndApply();
  };

  const setCompanyId = (newCompanyId: number | null) => {
    companyId.value = newCompanyId === 0 ? null : newCompanyId;
    resetCacheAndApply();
  };

  const setPoolStatus = (newStatus: PoolStatus | null) => {
    poolStatus.value = newStatus;
    resetCacheAndApply();
  };

  const setRequestStatus = (newStatus: RequestStatus | null) => {
    requestStatus.value = newStatus;
    resetCacheAndApply();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.value.filters.orderBy = orderBy;
    baseSearch.value.filters.desc = desc;
    resetCacheAndApply();
  };

  const handleSearch = () => {
    requestsEtag.value = null;
    baseSearch.value.handleSearch();
  };

  const currentSort = computed(() => {
    return `${baseSearch.value.filters.orderBy}-${baseSearch.value.filters.desc ? 'desc' : 'asc'}`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : 'Request Status (Asc)';
  });

  const initialize = async () => {
    baseSearch.value.initializeFromURL();

    isLoading.value = true;
    await Promise.all([companiesStore.fetchAll(), categoriesStore.fetchAll(), locationsStore.fetchAll(), loadProducts(), loadCompanies()]);
    await loadRequests();
  };

  // Custom hasActiveFilters that includes pool status, request status, productId, and companyId
  const hasActiveFilters = computed(() => {
    return baseSearch.value.hasActiveFilters || poolStatus.value !== null || requestStatus.value !== null || productId.value !== null || companyId.value !== null;
  });

  // Custom clearFilters that also resets pool status, request status, productId, and companyId
  const clearFilters = () => {
    poolStatus.value = null;
    requestStatus.value = null;
    productId.value = null;
    companyId.value = null;
    baseSearch.value.clearFilters();
  };

  return {
    enrichedRequests,

    sortOptions,
    poolStatusOptions,
    requestStatusOptions,
    productOptions,
    companyOptions,

    ...baseSearch.value,
    hasActiveFilters,
    clearFilters,
    handleSearch,

    isLoading,
    isLoadingProducts,
    isLoadingCompanies,

    currentSort,
    currentSortText,

    poolStatus,
    requestStatus,
    productId,
    companyId,
    setPoolStatus,
    setRequestStatus,
    setProductId,
    setCompanyId,
    setSortOrder,
    initialize,

    applyFilters: resetCacheAndApply,
  };
}

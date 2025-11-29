import { ref, computed, watch, nextTick } from 'vue';
import { useNotifications } from '@/composables/useNotifications';
import { useBaseSearch } from '@/composables/useBaseSearch';
import { productService } from '@/services';
import { useCompaniesStore } from '@/stores/companies';
import { useCategoriesStore } from '@/stores/categories';
import type { Product } from '@/models';

interface ProductFilters {
  search: string;
  companyId: number | null;
  categoryId: number | null;
  priceMin: number | null;
  priceMax: number | null;
  orderBy: string;
  desc: boolean;
}

const initialFilters: ProductFilters = {
  search: '',
  companyId: null,
  categoryId: null,
  priceMin: null,
  priceMax: null,
  orderBy: 'price',
  desc: false,
};

const sortOptions = [
  { value: 'name-asc', orderBy: 'name', desc: false, text: 'Name (A-Z)', icon: 'mdi-sort-alphabetical-ascending' },
  { value: 'name-desc', orderBy: 'name', desc: true, text: 'Name (Z-A)', icon: 'mdi-sort-alphabetical-descending' },
  { value: 'price-asc', orderBy: 'price', desc: false, text: 'Price (Low to High)', icon: 'mdi-sort-numeric-ascending' },
  { value: 'price-desc', orderBy: 'price', desc: true, text: 'Price (High to Low)', icon: 'mdi-sort-numeric-descending' },
  { value: 'rating-asc', orderBy: 'rating', desc: false, text: 'Rating (Low to High)', icon: 'mdi-sort-ascending' },
  { value: 'rating-desc', orderBy: 'rating', desc: true, text: 'Rating (High to Low)', icon: 'mdi-sort-descending' },
];

export function useProductsPage() {
  const { showError } = useNotifications();

  // --- 1. PINIA STORES ---
  const companiesStore = useCompaniesStore();
  const categoriesStore = useCategoriesStore();

  // --- 2. LOCAL STATE ---
  const rawProducts = ref<Product[]>([]);
  const productsEtag = ref<string | null>(null);

  // --- 3. HATEOAS & DATA ENRICHMENT ---

  // A. The View Model:
  // This computes the products list for the template.
  // It reads synchronously from Pinia. If data is missing, it returns undefined (handled gracefully by UI)
  // until the Watcher (Part B) fetches it.
  const products = computed(() => {
    return rawProducts.value.map((p) => ({
      ...p,
      // We use the synchronous getter from Pinia (O(1) access from the reactive Map)
      companyData: companiesStore.getEntry(p.company),
      categoryData: categoriesStore.getEntry(p.category),
    }));
  });

  // B. The Data Resolver (The N+1 Fix):
  // Whenever the raw list changes (pagination/filter), we scan the URIs
  // and tell Pinia to ensure they are cached.
  watch(
    rawProducts,
    async (newProducts) => {
      if (newProducts.length === 0) return;

      // Extract unique URIs to avoid processing duplicates locally
      const companyUris = new Set(newProducts.map((p) => p.company).filter(Boolean));
      const categoryUris = new Set(newProducts.map((p) => p.category).filter(Boolean));

      // Fire and forget (Parallel).
      // The Stores' ResourceCache handles deduplication and 304 checks.
      // We use Promise.allSettled to ensure one failure doesn't stop others.
      await Promise.allSettled([...Array.from(companyUris).map((uri) => companiesStore.fetch(uri)), ...Array.from(categoryUris).map((uri) => categoriesStore.fetch(uri))]);

      // Once resolved, Pinia state updates, and the 'products' computed property above
      // automatically re-evaluates to show the names/images.
    },
    { deep: true }
  );

  // --- 4. MAIN LOADER ---

  const loadProducts = async () => {
    baseSearch.isLoading.value = true;
    try {
      // Prepare Params
      const params = {
        page: baseSearch.pagination.currentPage - 1,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc,
        search: baseSearch.filters.search || undefined,
        company_id: baseSearch.filters.companyId || undefined,
        category_id: baseSearch.filters.categoryId || undefined,
        price_min: baseSearch.filters.priceMin || undefined,
        price_max: baseSearch.filters.priceMax || undefined,
      };

      // Fetch with ETag support
      const response = await productService.list(params, productsEtag.value);

      // Handle 304 Not Modified
      if (response.notModified) {
        // console.log('Products List: 304 Not Modified');
        // We keep rawProducts as is. The view remains unchanged.
        return;
      }

      // Handle 200 OK
      rawProducts.value = response.data;
      productsEtag.value = response.etag;

      // Update Pagination
      const pageSize = 10; // Ideally comes from API 'X-Per-Page' header
      baseSearch.pagination.totalItems = response.totalCount;
      baseSearch.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError('Failed to load products');
      console.error(error);
    } finally {
      baseSearch.isLoading.value = false;
    }
  };

  // Initialize Base Search Composable
  const baseSearch = useBaseSearch(initialFilters, loadProducts);

  // --- 5. INTERACTION HANDLERS ---

  // When changing filters, we must reset the ETag because the URL/Query Params changed,
  // making the old ETag invalid for the new request.
  const resetCacheAndApply = () => {
    productsEtag.value = null;
    baseSearch.applyFilters();
  };

  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId = baseSearch.filters.categoryId === categoryId ? null : categoryId;
    resetCacheAndApply();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.filters.orderBy = orderBy;
    baseSearch.filters.desc = desc;
    resetCacheAndApply();
  };

  // Custom search handler to reset ETag
  const handleSearch = () => {
    productsEtag.value = null;
    baseSearch.handleSearch();
  };

  // Computed for UI logic
  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${baseSearch.filters.desc ? 'desc' : 'asc'}`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : 'Price (Low to High)';
  });

  // --- 6. INITIALIZATION ---

  const initialize = async () => {
    baseSearch.initializeFromURL();

    // 1. Load Sidebar Data (Companies/Categories)
    // We call fetchAll() on stores. The stores manage their own ETags/Cache.
    // We use Promise.all to load them in parallel.
    const sidebarPromises = [companiesStore.fetchAll(), categoriesStore.fetchAll()];

    // 2. Load Products (Current Page)
    const productPromise = loadProducts();

    // Wait for everything (Optional: you could await products only if sidebar isn't critical)
    await Promise.all([...sidebarPromises, productPromise]);
  };

  return {
    // Data (Enriched)
    products,

    // Sidebar Lists (Directly from Store State)
    companies: computed(() => companiesStore.items),
    categories: computed(() => categoriesStore.items),

    // Options
    sortOptions,

    // State & Search
    ...baseSearch, // exports isLoading, filters, pagination, etc.
    handleSearch, // Override base handleSearch to clear ETag
    isSearching: baseSearch.isLoading, // Alias for template compatibility if needed

    // Computed
    currentSort,
    currentSortText,

    // Methods
    toggleCategory,
    setSortOrder,
    initialize,

    // Expose explicit filter apply for the sidebar inputs (min/max price)
    applyFilters: resetCacheAndApply,
  };
}

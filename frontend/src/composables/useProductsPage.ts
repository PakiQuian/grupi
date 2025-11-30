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

  const companiesStore = useCompaniesStore();
  const categoriesStore = useCategoriesStore();

  const rawProducts = ref<Product[]>([]);
  const productsEtag = ref<string | null>(null);

  const data = computed(() => {
    return rawProducts.value.map((product: Product) => ({
      product,
      company: companiesStore.getEntry(product.company),
      category: categoriesStore.getEntry(product.category),
    }));
  });

  watch(
    rawProducts,
    async (newProducts) => {
      if (newProducts.length === 0) return;

      const companyUris = new Set(newProducts.map((p) => p.company).filter(Boolean));
      const categoryUris = new Set(newProducts.map((p) => p.category).filter(Boolean));

      await Promise.allSettled([...Array.from(companyUris).map((uri) => companiesStore.fetch(uri)), ...Array.from(categoryUris).map((uri) => categoriesStore.fetch(uri))]);
    },
    { deep: true }
  );

  const loadProducts = async () => {
    baseSearch.isLoading.value = true;
    try {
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

      const response = await productService.list(params, productsEtag.value);

      if (response.notModified) {
        return;
      }

      rawProducts.value = response.data;
      productsEtag.value = response.etag;

      const pageSize = 12;
      baseSearch.pagination.totalItems = response.totalCount;
      baseSearch.pagination.totalPages = Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError('Failed to load products');
      console.error(error);
    } finally {
      baseSearch.isLoading.value = false;
    }
  };

  const baseSearch = useBaseSearch(initialFilters, loadProducts);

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

  const handleSearch = () => {
    productsEtag.value = null;
    baseSearch.handleSearch();
  };

  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${baseSearch.filters.desc ? 'desc' : 'asc'}`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : 'Price (Low to High)';
  });

  const initialize = async () => {
    baseSearch.initializeFromURL();

    await Promise.all([companiesStore.fetchAll(), categoriesStore.fetchAll()]);

    await loadProducts();
  };

  return {
    products: data,

    companies: computed(() => companiesStore.items),
    categories: computed(() => categoriesStore.items),

    sortOptions,

    ...baseSearch,
    handleSearch,
    isSearching: baseSearch.isLoading,

    currentSort,
    currentSortText,

    toggleCategory,
    setSortOrder,
    initialize,

    applyFilters: resetCacheAndApply,
  };
}

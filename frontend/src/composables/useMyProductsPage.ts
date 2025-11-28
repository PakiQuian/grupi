import { ref, computed, watch, onMounted } from "vue";

import { useCompanyStore } from "@/stores/company";
import { useAuthStore } from "@/stores/auth";
import { productService } from "@/services/ProductService";
import { categoryService } from "@/services/CategoryService";
import type { Product } from "@/models/Product";
import type { CategoryWithCount } from "@/models/CategoryWithCount";

export function useMyProductsPage() {
  const companyStore = useCompanyStore?.() ?? null;
  const authStore = useAuthStore?.() ?? null;
  const currentCompanyId = computed(() => {
    if (companyStore && companyStore.currentCompany?.id)
      return companyStore.currentCompany.id;
    if (authStore && typeof authStore.userId === "number")
      return authStore.userId;
    return null;
  });

  // Filters
  const filters = ref({
    search: "",
    priceMin: null,
    priceMax: null,
    categoryId: null,
    orderBy: "createdAt",
    desc: true,
  });

  // State
  const products = ref<Product[]>([]);
  const totalProducts = ref(0);
  const totalPages = ref(1);
  const currentPage = ref(1);
  const isLoading = ref(false);
  const isSearching = ref(false);
  const categories = ref<CategoryWithCount[]>([]);

  // Sorting
  const sortOptions = [
    {
      value: "createdAt_desc",
      text: "Newest",
      orderBy: "createdAt",
      desc: true,
      icon: "mdi-calendar",
    },
    {
      value: "createdAt_asc",
      text: "Oldest",
      orderBy: "createdAt",
      desc: false,
      icon: "mdi-calendar-outline",
    },
    {
      value: "price_desc",
      text: "Price: High to Low",
      orderBy: "price",
      desc: true,
      icon: "mdi-currency-usd",
    },
    {
      value: "price_asc",
      text: "Price: Low to High",
      orderBy: "price",
      desc: false,
      icon: "mdi-currency-usd",
    },
    {
      value: "name_asc",
      text: "Name: A-Z",
      orderBy: "name",
      desc: false,
      icon: "mdi-sort-alphabetical-variant",
    },
    {
      value: "name_desc",
      text: "Name: Z-A",
      orderBy: "name",
      desc: true,
      icon: "mdi-sort-alphabetical-variant",
    },
  ];
  const currentSort = computed(() => {
    const { orderBy, desc } = filters.value;
    return `${orderBy}_${desc ? "desc" : "asc"}`;
  });
  const currentSortText = computed(() => {
    const found = sortOptions.find((opt) => opt.value === currentSort.value);
    return found ? found.text : "Sort";
  });

  // Filters active?
  const hasActiveFilters = computed(() => {
    return (
      !!filters.value.search ||
      !!filters.value.priceMin ||
      !!filters.value.priceMax ||
      !!filters.value.categoryId
    );
  });

  // Fetch categories
  async function fetchCategories() {
    try {
      // Fallback: just get all categories, no count
      categories.value =
        (await categoryService.list()) as unknown as CategoryWithCount[];
    } catch (e) {
      categories.value = [];
    }
  }

  // Fetch products
  async function fetchProducts() {
    if (!currentCompanyId.value) return;
    isLoading.value = true;
    try {
      const params = {
        company_id: currentCompanyId.value,
        search: filters.value.search || undefined,
        page: currentPage.value,
        order_by: filters.value.orderBy,
        desc: filters.value.desc,
      };
      if (filters.value.priceMin != null)
        (params as any)["price_min"] = filters.value.priceMin;
      if (filters.value.priceMax != null)
        (params as any)["price_max"] = filters.value.priceMax;
      if (filters.value.categoryId != null)
        (params as any)["category_id"] = filters.value.categoryId;
      const res = await productService.list(params as any);
      products.value = res.data || [];
      totalProducts.value = res.totalCount || 0;
      totalPages.value = Math.ceil((res.totalCount || 0) / 10) || 1;
    } catch (e) {
      products.value = [];
      totalProducts.value = 0;
      totalPages.value = 1;
    } finally {
      isLoading.value = false;
    }
  }

  // Search
  async function handleSearch() {
    isSearching.value = true;
    currentPage.value = 1;
    await fetchProducts();
    isSearching.value = false;
  }

  // Clear filters
  function clearFilters() {
    filters.value = {
      search: "",
      priceMin: null,
      priceMax: null,
      categoryId: null,
      orderBy: "price",
      desc: true,
    };
    currentPage.value = 1;
    fetchProducts();
  }

  // Apply filters
  function applyFilters() {
    currentPage.value = 1;
    fetchProducts();
  }

  // Toggle category
  function toggleCategory(categoryId: number) {
    filters.value.categoryId =
      filters.value.categoryId === categoryId ? null : (categoryId as any);
    currentPage.value = 1;
    fetchProducts();
  }

  // Set sort order
  function setSortOrder(orderBy: string, desc: boolean) {
    filters.value.orderBy = orderBy;
    filters.value.desc = desc;
    currentPage.value = 1;
    fetchProducts();
  }

  // Page change
  function handlePageChange(page: number) {
    currentPage.value = page;
    fetchProducts();
  }

  // Watchers
  watch(
    currentCompanyId,
    (val) => {
      if (val) {
        fetchCategories();
        fetchProducts();
      }
    },
    { immediate: true }
  );

  // On mount
  onMounted(() => {
    if (currentCompanyId.value) {
      fetchCategories();
      fetchProducts();
    }
  });

  return {
    filters,
    categories,
    products,
    totalProducts,
    totalPages,
    currentPage,
    isLoading,
    isSearching,
    hasActiveFilters,
    sortOptions,
    currentSort,
    currentSortText,
    handleSearch,
    clearFilters,
    applyFilters,
    toggleCategory,
    setSortOrder,
    handlePageChange,
    currentCompanyId,
  };
}

import { ref, computed, onMounted } from "vue";
import { useNotifications } from "@/composables/useNotifications";
import { useBaseSearch } from "@/composables/useBaseSearch";
import { productService, companyService, categoryService } from "@/services";
import type { Product, Company, Category } from "@/models";
import { extractIdFromUrl } from "@/utils/utils";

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
  search: "",
  companyId: null,
  categoryId: null,
  priceMin: null,
  priceMax: null,
  orderBy: "price",
  desc: false,
};

// Sort options
const sortOptions = [
  {
    value: "name-asc",
    orderBy: "name",
    desc: false,
    text: "Name (A-Z)",
    icon: "mdi-sort-alphabetical-ascending",
  },
  {
    value: "name-desc",
    orderBy: "name",
    desc: true,
    text: "Name (Z-A)",
    icon: "mdi-sort-alphabetical-descending",
  },
  {
    value: "price-asc",
    orderBy: "price",
    desc: false,
    text: "Price (Low to High)",
    icon: "mdi-sort-numeric-ascending",
  },
  {
    value: "price-desc",
    orderBy: "price",
    desc: true,
    text: "Price (High to Low)",
    icon: "mdi-sort-numeric-descending",
  },
  {
    value: "rating-asc",
    orderBy: "rating",
    desc: false,
    text: "Rating (Low to High)",
    icon: "mdi-sort-ascending",
  },
  {
    value: "rating-desc",
    orderBy: "rating",
    desc: true,
    text: "Rating (High to Low)",
    icon: "mdi-sort-descending",
  },
];

export function useProductsPage() {
  const { showError } = useNotifications();

  const products = ref<Product[]>([]);
  const companies = ref<Company[]>([]);
  const categories = ref<Category[]>([]);

  const companyMap = ref<Record<number, Company>>({});
  const categoryMap = ref<Record<number, Category>>({});

  const loadCompanies = async () => {
    try {
      const response = await companyService.list();
      companies.value = response.data;
      companyMap.value = {};
      for (const c of companies.value) {
        companyMap.value[c.id] = c;
      }
    } catch (error) {
      console.error("Error loading companies:", error);
      showError("Failed to load companies");
    }
  };

  const loadCategories = async () => {
    try {
      categories.value = await categoryService.list();
      categoryMap.value = {};
      for (const c of categories.value) {
        categoryMap.value[c.id] = c;
      }
    } catch (error) {
      console.error("Error loading categories:", error);
      showError("Failed to load categories");
    }
  };

  const loadProducts = async () => {
    baseSearch.isLoading.value = true;
    try {
      if (companies.value.length === 0) await loadCompanies();
      if (categories.value.length === 0) await loadCategories();

      const params: any = {
        page: baseSearch.pagination.currentPage - 1,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc,
      };

      if (baseSearch.filters.search) params.search = baseSearch.filters.search;
      if (baseSearch.filters.companyId)
        params.company_id = baseSearch.filters.companyId;
      if (baseSearch.filters.categoryId)
        params.category_id = baseSearch.filters.categoryId;
      if (baseSearch.filters.priceMin)
        params.price_min = baseSearch.filters.priceMin;
      if (baseSearch.filters.priceMax)
        params.price_max = baseSearch.filters.priceMax;

      const response = await productService.list(params);
      const productApis = response.data as Product[];

      products.value = productApis.map((p) => {
        const companyId = extractIdFromUrl(p.company);
        const categoryId = extractIdFromUrl(p.category);
        return {
          ...p,
          companyData: companyId ? companyMap.value[companyId] : undefined,
          categoryData: categoryId ? categoryMap.value[categoryId] : undefined,
        };
      });

      const pageSize = response.data.length || 10;
      baseSearch.pagination.totalItems = response.totalCount;
      baseSearch.pagination.totalPages =
        Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError("Failed to load products");
      console.error("Error loading products:", error);
    } finally {
      baseSearch.isLoading.value = false;
    }
  };

  const baseSearch = useBaseSearch(initialFilters, loadProducts);

  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId =
      baseSearch.filters.categoryId === categoryId ? null : categoryId;
    baseSearch.applyFilters();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.filters.orderBy = orderBy;
    baseSearch.filters.desc = desc;
    baseSearch.applyFilters();
  };

  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${
      baseSearch.filters.desc ? "desc" : "asc"
    }`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : "Price (Low to High)";
  });

  const initialize = async () => {
    baseSearch.initializeFromURL();
    await loadCompanies();
    await loadCategories();
    await loadProducts();
  };

  return {
    products,
    companies,
    categories,
    sortOptions,
    companyMap,
    categoryMap,

    ...baseSearch,

    currentSort,
    currentSortText,

    toggleCategory,
    setSortOrder,
    initialize,
  };
}

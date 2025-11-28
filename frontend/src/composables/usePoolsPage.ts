import { ref, computed, onMounted } from "vue";
import { useNotifications } from "@/composables/useNotifications";
import { useBaseSearch } from "@/composables/useBaseSearch";
import {
  poolService,
  companyService,
  categoryService,
  locationService,
} from "@/services";
import type { Pool, Company, Location, Category, Product } from "@/models";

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
  search: "",
  companyId: null,
  categoryId: null,
  locationId: null,
  priceMin: null,
  priceMax: null,
  orderBy: "p.productsRequestedCount",
  desc: true,
};

// Sort options
const sortOptions = [
  {
    value: "product.name-asc",
    orderBy: "product.name",
    desc: false,
    text: "Name (A-Z)",
    icon: "mdi-sort-alphabetical-ascending",
  },
  {
    value: "product.name-desc",
    orderBy: "product.name",
    desc: true,
    text: "Name (Z-A)",
    icon: "mdi-sort-alphabetical-descending",
  },
  {
    value: "p.price-asc",
    orderBy: "p.price",
    desc: false,
    text: "Price (Low to High)",
    icon: "mdi-sort-numeric-ascending",
  },
  {
    value: "p.price-desc",
    orderBy: "p.price",
    desc: true,
    text: "Price (High to Low)",
    icon: "mdi-sort-numeric-descending",
  },
  {
    value: "product.rating-asc",
    orderBy: "product.rating",
    desc: false,
    text: "Rating (Low to High)",
    icon: "mdi-sort-ascending",
  },
  {
    value: "product.rating-desc",
    orderBy: "product.rating",
    desc: true,
    text: "Rating (High to Low)",
    icon: "mdi-sort-descending",
  },
  {
    value: "p.productsRequestedCount-asc",
    orderBy: "p.productsRequestedCount",
    desc: false,
    text: "Requests Made (Low to High)",
    icon: "mdi-sort-ascending",
  },
  {
    value: "p.productsRequestedCount-desc",
    orderBy: "p.productsRequestedCount",
    desc: true,
    text: "Requests Made (High to Low)",
    icon: "mdi-sort-descending",
  },
];

export function usePoolsPage() {
  const { showError } = useNotifications();

  // Data state
  const pools = ref<Pool[]>([]);
  const companies = ref<Company[]>([]);
  const categories = ref<Category[]>([]);
  const locations = ref<Location[]>([]);
  const products = ref<Product[]>([]);

  // Hash maps for quick lookup
  const companyMap = ref<Record<number, Company>>({});
  const categoryMap = ref<Record<number, Category>>({});
  const locationMap = ref<Record<number, Location>>({});
  const productMap = ref<Record<number, Product>>({});

  // Utility to extract ID from URL
  function extractIdFromUrl(url: string | undefined): number | null {
    if (!url) return null;
    const match = url.match(/\/(\d+)(?:\/?$)/);
    return match ? parseInt(match[1], 10) : null;
  }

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

  const loadLocations = async () => {
    try {
      const locationList = await locationService.getAll();
      locations.value = locationList;
      locationMap.value = {};
      for (const l of locations.value) {
        locationMap.value[l.id] = l;
      }
    } catch (error) {
      console.error("Error loading locations:", error);
      showError("Failed to load locations");
    }
  };

  // const loadProducts = async () => {
  //   try {
  //     const response = await productService.list();
  //     products.value = response.data;
  //     productMap.value = {};
  //     for (const p of products.value) {
  //       productMap.value[p.id] = p;
  //     }
  //   } catch (error) {
  //     console.error("Error loading products:", error);
  //     showError("Failed to load products");
  //   }
  // };

  // Load data function
  const loadPools = async () => {
    baseSearch.isLoading.value = true;
    try {
      if (companies.value.length === 0) await loadCompanies();
      if (categories.value.length === 0) await loadCategories();
      if (locations.value.length === 0) await loadLocations();
      // if (products.value.length === 0) await loadProducts();

      const params: any = {
        page: baseSearch.pagination.currentPage,
        order_by: baseSearch.filters.orderBy,
        desc: baseSearch.filters.desc,
      };

      if (baseSearch.filters.search) params.search = baseSearch.filters.search;
      if (baseSearch.filters.companyId)
        params.company_id = baseSearch.filters.companyId;
      if (baseSearch.filters.categoryId)
        params.category_id = baseSearch.filters.categoryId;
      if (baseSearch.filters.locationId)
        params.location_id = baseSearch.filters.locationId;
      if (baseSearch.filters.priceMin)
        params.price_min = baseSearch.filters.priceMin;
      if (baseSearch.filters.priceMax)
        params.price_max = baseSearch.filters.priceMax;

      const response = await poolService.list(params);
      const poolApis = response.data as Pool[];

      // Attach company, category, product, and location objects to each pool
      pools.value = poolApis.map((p) => {
        const productId = extractIdFromUrl(p.product);
        const locationId = extractIdFromUrl(p.location);
        const productObj = productId ? productMap.value[productId] : undefined;
        const companyId =
          productObj && productObj.company
            ? extractIdFromUrl(productObj.company as unknown as string)
            : null;
        const categoryId =
          productObj && productObj.category
            ? extractIdFromUrl(productObj.category as unknown as string)
            : null;
        return {
          ...p,
          productData: productObj,
          locationData: locationId ? locationMap.value[locationId] : undefined,
          companyData: companyId ? companyMap.value[companyId] : undefined,
          categoryData: categoryId ? categoryMap.value[categoryId] : undefined,
        };
      });

      // Calculate total pages from total count
      const pageSize = response.data.length || 10;
      baseSearch.pagination.totalItems = response.totalCount;
      baseSearch.pagination.totalPages =
        Math.ceil(response.totalCount / pageSize) || 1;
    } catch (error) {
      showError("Failed to load pools");
      console.error("Error loading pools:", error);
    } finally {
      baseSearch.isLoading.value = false;
    }
  };

  // Use base search composable
  const baseSearch = useBaseSearch(initialFilters, loadPools);

  // ...existing code...

  // Pool-specific methods
  const toggleCategory = (categoryId: number) => {
    baseSearch.filters.categoryId =
      baseSearch.filters.categoryId === categoryId ? null : categoryId;
    baseSearch.applyFilters();
  };

  const toggleLocation = (locationId: number) => {
    baseSearch.filters.locationId =
      baseSearch.filters.locationId === locationId ? null : locationId;
    baseSearch.applyFilters();
  };

  const setSortOrder = (orderBy: string, desc: boolean) => {
    baseSearch.filters.orderBy = orderBy;
    baseSearch.filters.desc = desc;
    baseSearch.applyFilters();
  };

  // Computed properties
  const currentSort = computed(() => {
    return `${baseSearch.filters.orderBy}-${
      baseSearch.filters.desc ? "desc" : "asc"
    }`;
  });

  const currentSortText = computed(() => {
    const option = sortOptions.find((opt) => opt.value === currentSort.value);
    return option ? option.text : "Requests Made (High to Low)";
  });

  // Initialize
  const initialize = async () => {
    baseSearch.initializeFromURL();
    await loadCompanies();
    await loadCategories();
    await loadLocations();
    // await loadProducts();
    await loadPools();
  };

  return {
    // Data
    pools,
    companies,
    categories,
    locations,
    products,
    companyMap,
    categoryMap,
    locationMap,
    productMap,
    sortOptions,

    // From base search
    ...baseSearch,

    // Computed
    currentSort,
    currentSortText,

    // Methods
    toggleCategory,
    toggleLocation,
    setSortOrder,
    initialize,
  };
}

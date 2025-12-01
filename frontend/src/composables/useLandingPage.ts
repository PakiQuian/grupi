import { ref, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useNotifications } from '@/composables/useNotifications';
import { poolService } from '@/services';
import { useCategoriesStore } from '@/stores/categories';
import { useAuthStore, UserRole } from '@/stores/auth';
import { useProductsStore } from '@/stores/products';
import { useLocationsStore } from '@/stores/locations';
import { useCompaniesStore } from '@/stores/companies';
import type { Pool, EnrichedPool } from '@/models';

export function useLandingPage() {
  const router = useRouter();

  const { showError } = useNotifications();

  const categoriesStore = useCategoriesStore();
  const authStore = useAuthStore();
  const productsStore = useProductsStore();
  const locationsStore = useLocationsStore();
  const companiesStore = useCompaniesStore();

  const isLoading = ref(false);
  const searchQuery = ref('');

  const rawHotPools = ref<Pool[]>([]);
  const hotPoolsEtag = ref<string | null>(null);
  const enrichedHotPools = ref<EnrichedPool[]>([]);

  const rawNearPools = ref<Pool[]>([]);
  const nearPoolsEtag = ref<string | null>(null);
  const enrichedNearPools = ref<EnrichedPool[]>([]);

  const hasHotPools = computed(() => enrichedHotPools.value.length > 0);
  const hasNearPools = computed(() => enrichedNearPools.value.length > 0);

  const loadCategories = async () => {
    try {
      await categoriesStore.fetchAll();
    } catch (error) {
      showError('Failed to load categories');
    }
  };

  const enrichPool = async (pool: Pool): Promise<EnrichedPool | null> => {
    const product = await productsStore.fetch(pool.product);
    const location = await locationsStore.fetch(pool.location);
    const company = product ? await companiesStore.fetch(product.company) : null;
    const category = product ? await categoriesStore.fetch(product.category) : null;
    if (!product || !location || !company || !category) return null;
    return { pool, product, location, company, category };
  };

  watch(
    rawHotPools,
    async (newPools) => {
      if (newPools.length === 0) {
        enrichedHotPools.value = [];
        return;
      }
      const enriched = (await Promise.all(newPools.map(enrichPool))).filter(Boolean) as EnrichedPool[];
      enrichedHotPools.value = enriched;
    },
    { deep: true, immediate: true }
  );

  watch(
    rawNearPools,
    async (newPools) => {
      if (newPools.length === 0) {
        enrichedNearPools.value = [];
        return;
      }
      const enriched = (await Promise.all(newPools.map(enrichPool))).filter(Boolean) as EnrichedPool[];
      enrichedNearPools.value = enriched;
    },
    { deep: true, immediate: true }
  );

  const loadHotPools = async (limit: number = 6) => {
    try {
      const response = await poolService.list(
        {
          page: 0,
          order_by: 'p.productsRequestedCount',
          desc: true,
        },
        hotPoolsEtag.value
      );
      if (!response.notModified) {
        rawHotPools.value = response.data.slice(0, limit);
        hotPoolsEtag.value = response.etag;
      }
    } catch (error) {
      showError('Failed to load hot pools');
    }
  };

  const loadNearPools = async (limit: number = 6) => {
    if (!authStore.hasRole(UserRole.CLIENT)) {
      rawNearPools.value = [];
      return;
    }
    try {
      const response = await poolService.list(
        {
          page: 0,
          order_by: 'p.productsRequestedCount',
          desc: true,
        },
        nearPoolsEtag.value
      );
      if (!response.notModified) {
        const filtered = response.data.filter((pool) => !rawHotPools.value.find((hp) => hp.id === pool.id));
        rawNearPools.value = filtered.slice(0, limit);
        nearPoolsEtag.value = response.etag;
      }
    } catch (error) {
      showError('Failed to load pools near you');
    }
  };

  const handleSearch = (query: string) => {
    searchQuery.value = query;
    if (query.trim()) {
      router.push(`/pools?search=${encodeURIComponent(query.trim())}`);
    }
  };

  const loadAll = async (userId?: number) => {
    isLoading.value = true;
    try {
      await loadCategories();
      await loadHotPools();
      if (userId && authStore.hasRole(UserRole.CLIENT)) {
        await loadNearPools(userId);
      } else {
        rawNearPools.value = [];
      }
    } finally {
      isLoading.value = false;
    }
  };

  return {
    isLoading: computed(() => isLoading.value),
    categories: computed(() => categoriesStore.items),
    hotPools: computed(() => enrichedHotPools.value),
    nearPools: computed(() => enrichedNearPools.value),
    searchQuery,
    hasHotPools,
    hasNearPools,
    loadAll,
    loadCategories,
    loadHotPools,
    loadNearPools,
    handleSearch,
  };
}

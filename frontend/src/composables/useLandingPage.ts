import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useNotifications } from '@/composables/useNotifications'
import { categoryService, poolService } from '@/services'
import { enrichPools } from '@/utils/poolEnricher'
import type { Category, Pool, PoolApiResponse } from '@/models'

export function useLandingPage() {
  const router = useRouter()
  const { showError } = useNotifications()
  const isLoading = ref(false)
  const categories = ref<Category[]>([])
  const hotPools = ref<Pool[]>([])
  const nearPools = ref<Pool[]>([])
  const searchQuery = ref('')

  const hasHotPools = computed(() => {
    return hotPools.value && hotPools.value.length > 0
  })

  const hasNearPools = computed(() => {
    return nearPools.value && nearPools.value.length > 0
  })

  const loadCategories = async () => {
    try {
      const categoryList = await categoryService.getAll()
      // Transform to Category by adding iconName
      categories.value = categoryList.map(cat => ({
        id: cat.id,
        name: cat.name,
        iconName: getCategoryIcon(cat.name)
      }))
    } catch (error) {
      console.error('Error loading categories:', error)
      showError('Failed to load categories')
    }
  }

  const getCategoryIcon = (categoryName: string): string => {
    const iconMap: Record<string, string> = {
      'Electronics': 'mdi-laptop',
      'Home & Kitchen': 'mdi-home',
      'Clothing': 'mdi-tshirt-crew',
      'Home & Office': 'mdi-office-building',
      'Bags & Luggage': 'mdi-bag-suitcase',
      'Sports & Fitness': 'mdi-dumbbell',
      'Fashion': 'mdi-shopping',
      'Home & Garden': 'mdi-flower'
    }
    return iconMap[categoryName] || 'mdi-tag'
  }

  const loadHotPools = async (limit: number = 6) => {
    try {
      // Get pools sorted by request count (hottest) - using order_by for productsRequestedCount
      const response = await poolService.list({
        page: 0,
        order_by: 'p.productsRequestedCount',
        desc: true
      })
      // Enrich pools by fetching product and location data from URIs
      const enrichedPools = await enrichPools(response.data as PoolApiResponse[])
      hotPools.value = enrichedPools.slice(0, limit)
    } catch (error) {
      console.error('Error loading hot pools:', error)
      showError('Failed to load hot pools')
    }
  }

  const loadNearPools = async (userId: number, limit: number = 6) => {
    try {
      // For now, just get different pools than hot pools
      // In the future, this could filter by user location
      const response = await poolService.list({
        page: 0,
        order_by: 'p.productsRequestedCount',
        desc: true
      })
      // Enrich pools by fetching product and location data from URIs
      const enrichedPools = await enrichPools(response.data as PoolApiResponse[])
      // Get pools that are not in hotPools
      const otherPools = enrichedPools.filter(pool => !hotPools.value.find(hp => hp.id === pool.id))
      nearPools.value = otherPools.slice(0, limit)
    } catch (error) {
      console.error('Error loading near pools:', error)
      showError('Failed to load pools near you')
    }
  }

  const handleSearch = (query: string) => {
    searchQuery.value = query
    if (query.trim()) {
      // Navigate to pools page with search query
      router.push(`/pools?search=${encodeURIComponent(query.trim())}`)
    }
  }

  const loadAll = async (userId?: number) => {
    isLoading.value = true

    try {
      await Promise.all([
        loadCategories(),
        loadHotPools(),
        userId ? loadNearPools(userId) : Promise.resolve()
      ])
    } finally {
      isLoading.value = false
    }
  }

  return {
    // State
    isLoading: computed(() => isLoading.value),
    categories: computed(() => categories.value),
    hotPools: computed(() => hotPools.value),
    nearPools: computed(() => nearPools.value),
    searchQuery,
    hasHotPools,
    hasNearPools,

    // Actions
    loadAll,
    loadCategories,
    loadHotPools,
    loadNearPools,
    handleSearch
  }
}
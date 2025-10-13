import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useNotifications } from '@/composables/useNotifications'
import { mockCategories } from '@/mocks/categories'
import { mockPools } from '@/mocks/pools'
import type { Category, Pool } from '@/models'

export function useLandingPage() {
  const router = useRouter()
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
    // Simulate loading delay
    await new Promise(resolve => setTimeout(resolve, 300))
    // Transform CategoryWithCount to Category by adding iconName
    categories.value = mockCategories.map(cat => ({
      id: cat.id,
      name: cat.name,
      iconName: getCategoryIcon(cat.name)
    }))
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
    // Simulate loading delay
    await new Promise(resolve => setTimeout(resolve, 500))
    // Get pools sorted by request count (hottest)
    const sortedPools = [...mockPools].sort((a, b) => 
      (b.acceptedRequestsSum + b.pendingRequestsSum) - (a.acceptedRequestsSum + a.pendingRequestsSum)
    )
    hotPools.value = sortedPools.slice(0, limit)
  }

  const loadNearPools = async (userId: number, limit: number = 6) => {
    // Simulate loading delay
    await new Promise(resolve => setTimeout(resolve, 400))
    // For mock data, just get different pools than hot pools
    const otherPools = mockPools.filter(pool => !hotPools.value.find(hp => hp.id === pool.id))
    nearPools.value = otherPools.slice(0, limit)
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
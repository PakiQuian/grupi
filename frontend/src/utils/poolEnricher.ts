import { productService, companyService, categoryService, locationService } from '@/services'
import type { Pool, PoolApiResponse, PoolProduct, Location, Company, Category, ProductApiResponse } from '@/models'
import type { Location as LocationType } from '@/models/Location'

/**
 * Extracts the ID from a URI
 */
function extractIdFromUri(uri: string): number | null {
  const match = uri.match(/\/(\d+)(?:\?|$)/)
  return match ? parseInt(match[1], 10) : null
}

/**
 * Fetches product data from URI and enriches it with company and category
 */
async function fetchProductFromUri(productUri: string): Promise<PoolProduct | null> {
  try {
    const productId = extractIdFromUri(productUri)
    if (!productId) {
      console.error('Could not extract product ID from URI:', productUri)
      return null
    }

    const product = await productService.getById(productId) as any

    // Fetch company and category from their URIs
    let company: Company | null = null
    let category: Category | null = null

    if (product.company && typeof product.company === 'string') {
      const companyId = extractIdFromUri(product.company)
      if (companyId) {
        try {
          company = await companyService.getById(companyId)
        } catch (error) {
          console.error('Failed to fetch company:', error)
        }
      }
    }

    if (product.category && typeof product.category === 'string') {
      const categoryId = extractIdFromUri(product.category)
      if (categoryId) {
        try {
          const categories = await categoryService.getAll()
          category = categories.find(c => c.id === categoryId) || null
        } catch (error) {
          console.error('Failed to fetch category:', error)
        }
      }
    }

    return {
      id: product.id,
      name: product.name,
      description: product.description || '',
      price: product.price,
      imageUrl: product.imageUrl || product.image || '',
      rating: product.rating || 0,
      company: company ? {
        id: company.id,
        name: company.name
      } : {
        id: 0,
        name: 'Unknown'
      },
      category: category || {
        id: 0,
        name: 'Unknown',
        iconName: 'mdi-tag'
      },
      reviews: []
    }
  } catch (error) {
    console.error('Failed to fetch product from URI:', productUri, error)
    return null
  }
}

/**
 * Fetches location data from URI
 */
async function fetchLocationFromUri(locationUri: string): Promise<LocationType | null> {
  try {
    const locationId = extractIdFromUri(locationUri)
    if (!locationId) {
      console.error('Could not extract location ID from URI:', locationUri)
      return null
    }

    const location = await locationService.getById(locationId)
    return {
      id: location.id,
      name: location.name
    }
  } catch (error) {
    console.error('Failed to fetch location from URI:', locationUri, error)
    return null
  }
}

/**
 * Enriches a single pool by fetching product and location data from URIs
 */
export async function enrichPool(poolApi: PoolApiResponse): Promise<Pool | null> {
  try {
    // Fetch product and location in parallel
    const [product, location] = await Promise.all([
      poolApi.product ? fetchProductFromUri(poolApi.product) : null,
      poolApi.location ? fetchLocationFromUri(poolApi.location) : null
    ])

    if (!product) {
      console.error('Failed to fetch product for pool:', poolApi.id)
      return null
    }

    if (!location) {
      console.error('Failed to fetch location for pool:', poolApi.id)
      return null
    }

    // Determine status
    let status: any
    if (typeof poolApi.status === 'string') {
      status = {
        id: 0,
        name: poolApi.status,
        label: poolApi.status
      }
    } else {
      status = poolApi.status
    }

    return {
      id: poolApi.id,
      price: poolApi.price,
      locationId: poolApi.locationId,
      location: location,
      product: product,
      status: status,
      downPayment: poolApi.downPayment,
      minQuantity: poolApi.minQuantity,
      pendingRequestsSum: poolApi.pendingRequestsSum,
      acceptedRequestsSum: poolApi.acceptedRequestsSum,
      acceptedRequestsCount: poolApi.acceptedRequestsCount,
      deliveredRequestsSum: poolApi.deliveredRequestsSum,
      createdAt: typeof poolApi.createdAt === 'string' ? poolApi.createdAt : (poolApi.createdAt as Date).toISOString(),
      categoryId: product.category.id
    }
  } catch (error) {
    console.error('Failed to enrich pool:', poolApi.id, error)
    return null
  }
}

/**
 * Enriches multiple pools by fetching product and location data from URIs
 * Uses batching to minimize API calls
 */
export async function enrichPools(poolApis: PoolApiResponse[]): Promise<Pool[]> {
  // Extract unique product and location URIs
  const productUris = new Set<string>()
  const locationUris = new Set<string>()

  poolApis.forEach(pool => {
    if (pool.product) productUris.add(pool.product)
    if (pool.location) locationUris.add(pool.location)
  })

  // Fetch all unique products and locations
  const productMap = new Map<string, PoolProduct | null>()
  const locationMap = new Map<string, LocationType | null>()

  await Promise.all([
    ...Array.from(productUris).map(async (uri) => {
      const product = await fetchProductFromUri(uri)
      productMap.set(uri, product)
    }),
    ...Array.from(locationUris).map(async (uri) => {
      const location = await fetchLocationFromUri(uri)
      locationMap.set(uri, location)
    })
  ])

  // Enrich pools with fetched data
  const enrichedPools: Pool[] = []

  for (const poolApi of poolApis) {
    const product = poolApi.product ? productMap.get(poolApi.product) : null
    const location = poolApi.location ? locationMap.get(poolApi.location) : null

    if (!product || !location) {
      console.warn('Skipping pool due to missing product or location:', poolApi.id)
      continue
    }

    let status: any
    if (typeof poolApi.status === 'string') {
      status = {
        id: 0,
        name: poolApi.status,
        label: poolApi.status
      }
    } else {
      status = poolApi.status
    }

    enrichedPools.push({
      id: poolApi.id,
      price: poolApi.price,
      locationId: poolApi.locationId,
      location: location,
      product: product,
      status: status,
      downPayment: poolApi.downPayment,
      minQuantity: poolApi.minQuantity,
      pendingRequestsSum: poolApi.pendingRequestsSum,
      acceptedRequestsSum: poolApi.acceptedRequestsSum,
      acceptedRequestsCount: poolApi.acceptedRequestsCount,
      deliveredRequestsSum: poolApi.deliveredRequestsSum,
      createdAt: typeof poolApi.createdAt === 'string' ? poolApi.createdAt : (poolApi.createdAt as Date).toISOString(),
      categoryId: product.category.id
    })
  }

  return enrichedPools
}


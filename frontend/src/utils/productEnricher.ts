import { productService, companyService, categoryService } from '@/services'
import type { Product, ProductApiResponse, Company, Category } from '@/models'

/**
 * Extracts the ID from a URI
 */
function extractIdFromUri(uri: string): number | null {
  const match = uri.match(/\/(\d+)(?:\?|$)/)
  return match ? parseInt(match[1], 10) : null
}

/**
 * Fetches company data from URI
 */
async function fetchCompanyFromUri(companyUri: string): Promise<Company | null> {
  try {
    const companyId = extractIdFromUri(companyUri)
    if (!companyId) {
      console.error('Could not extract company ID from URI:', companyUri)
      return null
    }

    const company = await companyService.getById(companyId)
    // Extract id from self URI if company object doesn't have id field
    // (CompanyDto doesn't expose id, but we can get it from the URI we already extracted)
    const id = (company as any).id || companyId
    
    return {
      id: id,
      name: company.name,
      validated: company.validated
    }
  } catch (error) {
    console.error('Failed to fetch company from URI:', companyUri, error)
    return null
  }
}

/**
 * Fetches category data from URI
 */
async function fetchCategoryFromUri(categoryUri: string): Promise<Category | null> {
  try {
    const categoryId = extractIdFromUri(categoryUri)
    if (!categoryId) {
      console.error('Could not extract category ID from URI:', categoryUri)
      return null
    }

    const category = await categoryService.getById(categoryId)
    return {
      id: category.id,
      name: category.name,
      iconName: category.iconName
    }
  } catch (error) {
    console.error('Failed to fetch category from URI:', categoryUri, error)
    return null
  }
}

/**
 * Enriches a single product by fetching company and category data from URIs
 */
export async function enrichProduct(productApi: ProductApiResponse): Promise<Product | null> {
  try {
    // Fetch company and category in parallel
    const [company, category] = await Promise.all([
      productApi.company ? fetchCompanyFromUri(productApi.company) : null,
      productApi.category ? fetchCategoryFromUri(productApi.category) : null
    ])

    if (!company) {
      console.error('Failed to fetch company for product:', productApi.id)
      return null
    }

    if (!category) {
      console.error('Failed to fetch category for product:', productApi.id)
      return null
    }

    return {
      id: productApi.id,
      name: productApi.name,
      description: productApi.description || '',
      price: productApi.price,
      imageUrl: productApi.imageUrl || productApi.image || '',
      rating: productApi.rating || 0,
      companyName: company.name,
      category: category.name
    }
  } catch (error) {
    console.error('Failed to enrich product:', productApi.id, error)
    return null
  }
}

/**
 * Enriches multiple products by fetching company and category data from URIs
 * Uses batching to minimize API calls
 */
export async function enrichProducts(productApis: ProductApiResponse[]): Promise<Product[]> {
  // Extract unique company and category URIs
  const companyUris = new Set<string>()
  const categoryUris = new Set<string>()

  productApis.forEach(product => {
    if (product.company) companyUris.add(product.company)
    if (product.category) categoryUris.add(product.category)
  })

  // Fetch all unique companies and categories
  const companyMap = new Map<string, Company | null>()
  const categoryMap = new Map<string, Category | null>()

  await Promise.all([
    ...Array.from(companyUris).map(async (uri) => {
      const company = await fetchCompanyFromUri(uri)
      companyMap.set(uri, company)
    }),
    ...Array.from(categoryUris).map(async (uri) => {
      const category = await fetchCategoryFromUri(uri)
      categoryMap.set(uri, category)
    })
  ])

  // Enrich products with fetched data
  const enrichedProducts: Product[] = []

  for (const productApi of productApis) {
    const company = productApi.company ? companyMap.get(productApi.company) : null
    const category = productApi.category ? categoryMap.get(productApi.category) : null

    if (!company) {
      console.warn('Skipping product due to missing company:', productApi.id)
      continue
    }

    if (!category) {
      console.warn('Skipping product due to missing category:', productApi.id)
      continue
    }

    enrichedProducts.push({
      id: productApi.id,
      name: productApi.name,
      description: productApi.description || '',
      price: productApi.price,
      imageUrl: productApi.imageUrl || productApi.image || '',
      rating: productApi.rating || 0,
      companyName: company.name,
      category: category.name
    })
  }

  return enrichedProducts
}


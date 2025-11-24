import type { User } from './User'
import type { Category } from './Category'
import type { Location } from './Location'

export interface PoolStatus {
  id: number
  name: string
  label: string
}

export interface PoolProduct {
  id: number
  name: string
  description: string
  price: number
  imageUrl: string
  rating: number
  company: {
    id: number
    name: string
  }
  category: Category
  reviews: any[]
}

// Raw Pool from API (with URIs)
export interface PoolApiResponse {
  id: number
  price: number
  productId: number
  locationId: number
  status: PoolStatus | string
  downPayment: number
  minQuantity: number
  pendingRequestsSum: number
  acceptedRequestsSum: number
  acceptedRequestsCount: number
  deliveredRequestsSum: number
  createdAt: string | Date
  product: string // URI
  location: string // URI
  self?: string // URI
  requests?: string // URI
}

// Enriched Pool (with fetched data)
export interface Pool {
  id: number
  title?: string
  description?: string
  imageUrl?: string
  price: number
  owner?: User
  categoryId: number
  locationId?: number
  location: Location
  product: PoolProduct
  status: PoolStatus
  downPayment: number
  minQuantity: number
  pendingRequestsSum: number
  acceptedRequestsSum: number
  acceptedRequestsCount: number
  deliveredRequestsSum: number
  createdAt: string
}

export interface PaginatedPools {
  list: Pool[]
  totalPages: number
  currentPage: number
  totalItems: number
}
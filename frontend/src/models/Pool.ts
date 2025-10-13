import type { User } from './User'
import type { Category } from './Category'

export interface Location {
  id: number
  name: string
}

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

export interface Pool {
  id: number
  title?: string
  description?: string
  imageUrl?: string
  price: number
  owner: User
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
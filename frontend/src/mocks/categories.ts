import type { CategoryWithCount } from '@/models'

export const mockCategories: CategoryWithCount[] = [
  { id: 1, name: 'Electronics', productsCount: 5, poolsCount: 0 },
  { id: 2, name: 'Home & Kitchen', productsCount: 2, poolsCount: 2 },
  { id: 3, name: 'Clothing', productsCount: 2, poolsCount: 5 },
  { id: 4, name: 'Home & Office', productsCount: 2, poolsCount: 3 },
  { id: 5, name: 'Bags & Luggage', productsCount: 1, poolsCount: 2 },
  { id: 6, name: 'Sports & Fitness', productsCount: 2, poolsCount: 1 },
  { id: 7, name: 'Fashion', productsCount: 1, poolsCount: 7 },
  { id: 8, name: 'Home & Garden', productsCount: 1, poolsCount: 0 }
]
import api from './api'
import type { Pool, PaginatedPools } from '@/models'

export interface PoolSearchParams {
  search?: string
  category_id?: number
  location_id?: number
  page?: number
  size?: number
  sort?: string
  price_min?: number
  price_max?: number
}

export class PoolService {
  async search(params?: PoolSearchParams): Promise<PaginatedPools> {
    const response = await api.get('/pools', { params })
    return response.data
  }

  async getById(id: number): Promise<Pool> {
    const response = await api.get(`/pools/${id}`)
    return response.data
  }

  async getHottest(limit: number = 6): Promise<PaginatedPools> {
    const response = await api.get('/pools', { 
      params: {
        size: limit,
        sort: 'hottest'
      }
    })
    return response.data
  }

  async getNearUser(userId: number, limit: number = 6): Promise<PaginatedPools> {
    const response = await api.get('/pools', {
      params: {
        size: limit,
        near_user: userId
      }
    })
    return response.data
  }

  async create(pool: Omit<Pool, 'id' | 'createdAt'>): Promise<Pool> {
    const response = await api.post('/pools', pool)
    return response.data
  }

  async update(id: number, pool: Partial<Pool>): Promise<Pool> {
    const response = await api.put(`/pools/${id}`, pool)
    return response.data
  }

  async delete(id: number): Promise<void> {
    await api.delete(`/pools/${id}`)
  }

  async joinPool(poolId: number): Promise<void> {
    await api.post(`/pools/${poolId}/join`)
  }

  async leavePool(poolId: number): Promise<void> {
    await api.post(`/pools/${poolId}/leave`)
  }
}

export const poolService = new PoolService()
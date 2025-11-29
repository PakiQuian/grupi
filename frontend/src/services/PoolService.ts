import type { CachedListResponse } from '@/models/Http';
import api from './api';
import type { Pool } from '@/models';

export interface PoolListParams {
  product_id?: number;
  search?: string;
  company_id?: number;
  price_min?: number;
  price_max?: number;
  location_id?: number;
  category_id?: number;
  page?: number;
  order_by?: string;
  desc?: boolean;
}

export interface CreatePoolData {
  minQuantity: number;
  downPayment: number;
  productId: number;
  locationId: number;
}

export interface EditPoolData {
  minQuantity: number;
}

export class PoolService {
  async list(params?: PoolListParams, currentEtag?: string | null): Promise<CachedListResponse<Pool[]>> {
    const headers: Record<string, string> = {};
    if (currentEtag) {
      headers['If-None-Match'] = currentEtag;
    }
    const response = await api.get('/pools', { params, headers });
    if (response.status === 304) {
      return {
        data: [],
        notModified: true,
        etag: currentEtag || null,
        totalCount: 0,
      };
    }
    const rawEtag = response.headers['etag'];
    const cleanEtag = rawEtag ? rawEtag.replace(/"/g, '') : null;
    return {
      data: response.data,
      notModified: false,
      etag: cleanEtag,
      totalCount: parseInt(response.headers['x-total-count'] || '0', 10),
    };
  }

  async getById(id: number): Promise<Pool> {
    const response = await api.get(`/pools/${id}`);
    return response.data;
  }

  async create(data: CreatePoolData): Promise<Pool> {
    const response = await api.post('/pools', data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.pool.v1+json',
      },
    });
    return response.data;
  }

  async update(id: number, data: EditPoolData): Promise<void> {
    await api.patch(`/pools/${id}`, data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.pool.v1+json',
      },
    });
  }

  async copy(id: number): Promise<Pool> {
    const response = await api.post(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.copy.v1+json',
        },
      }
    );
    return response.data;
  }

  async await(id: number): Promise<void> {
    await api.patch(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.await.v1+json',
        },
      }
    );
  }

  async pause(id: number): Promise<void> {
    await api.patch(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.pause.v1+json',
        },
      }
    );
  }

  async cancel(id: number): Promise<void> {
    await api.patch(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.cancel.v1+json',
        },
      }
    );
  }

  async deliver(id: number): Promise<void> {
    await api.patch(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.deliver.v1+json',
        },
      }
    );
  }

  async finish(id: number): Promise<void> {
    await api.patch(
      `/pools/${id}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.pool.finish.v1+json',
        },
      }
    );
  }
}

export const poolService = new PoolService();

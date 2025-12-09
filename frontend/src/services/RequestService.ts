import type { CachedListResponse } from '@/models/Http';
import api from './api';
import { parseLinkHeader } from '@/utils/pagination';
import type { Request } from '@/models';

export interface RequestListParams {
  pool_id?: number;
  user_id?: number;
  status?: string;
  pool_status?: string;
  company_id?: number;
  product_id?: number;
  search?: string;
  page?: number;
  order_by?: string;
  desc?: boolean;
}

export interface EditRequestData {
  quantity: number;
}

export interface UploadDocumentData {
  documentId: number;
}

export class RequestService {
  async list(params?: RequestListParams, currentEtag?: string | null): Promise<CachedListResponse<Request[]>> {
    const headers: Record<string, string> = {};
    if (currentEtag) {
      headers['If-None-Match'] = `"${currentEtag}"`;
    }
    const response = await api.get('/requests', { params, headers });
    if (response.status === 304) {
      return {
        data: [],
        notModified: true,
        etag: currentEtag || null,
        totalCount: 0,
      };
    }
    const etag = response.headers['etag'] || null;
    const linkHeader = response.headers['link'] || '';
    const links = parseLinkHeader(linkHeader);
    return {
      data: response.data,
      notModified: false,
      etag: etag,
      totalCount: parseInt(response.headers['x-total-count'] || '0', 10),
      links: links,
    };
  }

  async getById(id: number): Promise<Request> {
    const response = await api.get(`/requests/${id}`, {
      headers: {
        Accept: 'application/vnd.grupi.request.v1+json',
      },
    });
    return response.data;
  }

  async create(poolId: number, quantity: number): Promise<void> {
    await api.post(
      '/requests',
      { poolId, quantity },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.v1+json',
        },
      },
    );
  }

  async edit(id: number, data: EditRequestData): Promise<void> {
    await api.patch(`/requests/${id}`, data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.request.edit.v1+json',
      },
    });
  }

  async uploadDownPayment(id: number, documentId: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      { documentId },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.upload.down_payment.v1+json',
        },
      },
    );
  }

  async uploadFinalPayment(id: number, documentId: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      { documentId },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.upload.final_payment.v1+json',
        },
      },
    );
  }

  async delete(id: number): Promise<void> {
    await api.delete(`/requests/${id}`);
  }

  async await(id: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      {
        status: 'PENDING',
      },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.status.v1+json',
        },
      },
    );
  }

  async accept(id: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      {
        status: 'ACCEPTED',
      },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.status.v1+json',
        },
      },
    );
  }

  async reject(id: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      {
        status: 'REJECTED',
      },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.status.v1+json',
        },
      },
    );
  }

  async deliver(id: number): Promise<void> {
    await api.patch(
      `/requests/${id}`,
      {
        status: 'DELIVERED',
      },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.request.status.v1+json',
        },
      },
    );
  }
}

export const requestService = new RequestService();

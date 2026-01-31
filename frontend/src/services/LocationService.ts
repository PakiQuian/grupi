import type { CachedListResponse } from '@/models/Http';
import api from './api';
import type { Location } from '@/models';

export class LocationService {
  async list(currentEtag?: string | null): Promise<CachedListResponse<Location[]>> {
    const headers: Record<string, string> = {
      Accept: 'application/vnd.grupi.location.v1+json',
    };
    if (currentEtag) {
      headers['If-None-Match'] = `"${currentEtag}"`;
    }
    const response = await api.get('/locations', { headers });
    if (response.status === 304) {
      return {
        data: [],
        notModified: true,
        etag: currentEtag || null,
        totalCount: 0,
      };
    }
    const etag = response.headers['etag'] || null;
    return {
      data: response.data,
      notModified: false,
      etag: etag,
      totalCount: parseInt(response.headers['x-total-count'] || '0', 10),
    };
  }

  async getAll(): Promise<Location[]> {
    const response = await this.list();
    return response.data;
  }

  async getById(id: number): Promise<Location> {
    const response = await api.get(`/locations/${id}`, {
      headers: {
        Accept: 'application/vnd.grupi.location.v1+json',
      },
    });
    return response.data;
  }

  async create(location: Omit<Location, 'id'>): Promise<Location> {
    const response = await api.post('/locations', location);
    return response.data;
  }

  async update(id: number, location: Partial<Location>): Promise<Location> {
    const response = await api.put(`/locations/${id}`, location);
    return response.data;
  }

  async delete(id: number): Promise<void> {
    await api.delete(`/locations/${id}`);
  }
}

export const locationService = new LocationService();

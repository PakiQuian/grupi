import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Request } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useRequestsStore = defineStore('requests', () => {
  const cache = new ResourceCache<Request>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<Request[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Request> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/requests', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const request of response.data) {
        if (request.self) {
          cache['updateCache'](request.self, request, null);
        }
      }
    }
  }

  function getEntry(uri: string): Request | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

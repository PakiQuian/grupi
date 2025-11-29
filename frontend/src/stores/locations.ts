import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Location } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useLocationsStore = defineStore('locations', () => {
  const cache = new ResourceCache<Location>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<Location[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Location> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/locations', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const location of response.data) {
        if (location.self) {
          cache['updateCache'](location.self, location, null);
        }
      }
    }
  }

  function getEntry(uri: string): Location | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Pool } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const usePoolsStore = defineStore('pools', () => {
  const cache = new ResourceCache<Pool>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<Pool[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Pool> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/pools', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const pool of response.data) {
        if (pool.self) {
          cache['updateCache'](pool.self, pool, null);
        }
      }
    }
  }

  function getEntry(uri: string): Pool | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

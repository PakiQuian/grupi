import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Category } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useCategoriesStore = defineStore('categories', () => {
  const cache = new ResourceCache<Category>(300);
  const listEtag = ref<string | null>(null);

  const list = ref<Category[]>([]);

  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Category> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }

    const response = await api.get('/categories', { headers });

    if (response.status === 304) {
      return;
    }

    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;

    if (Array.isArray(response.data)) {
      for (const category of response.data) {
        if (category.self) {
          cache['updateCache'](category.self, category, null);
        }
      }
    }
  }

  function getEntry(uri: string): Category | undefined {
    return cache.getEntry(uri);
  }

  return {
    // State
    items,

    // Methods
    fetch,
    fetchAll,
    getEntry,
  };
});

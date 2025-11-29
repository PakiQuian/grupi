import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Product } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useProductsStore = defineStore('products', () => {
  const cache = new ResourceCache<Product>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<Product[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Product> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/products', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const product of response.data) {
        if (product.self) {
          cache['updateCache'](product.self, product, null);
        }
      }
    }
  }

  function getEntry(uri: string): Product | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

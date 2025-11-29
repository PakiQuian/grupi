import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Company } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useCompaniesStore = defineStore('companies', () => {
  const cache = new ResourceCache<Company>(300);

  const listEtag = ref<string | null>(null);

  const list = ref<Company[]>([]);

  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Company> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }

    const response = await api.get('/companies', { headers });

    if (response.status === 304) {
      return;
    }

    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;

    if (Array.isArray(response.data)) {
      for (const company of response.data) {
        if (company.self) {
          cache['updateCache'](company.self, company, null);
        }
      }
    }
  }

  function getEntry(uri: string): Company | undefined {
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

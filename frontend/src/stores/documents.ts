import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { Document } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useDocumentsStore = defineStore('documents', () => {
  const cache = new ResourceCache<Document>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<Document[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<Document> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/documents', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const document of response.data) {
        if (document.self) {
          cache['updateCache'](document.self, document, null);
        }
      }
    }
  }

  function getEntry(uri: string): Document | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

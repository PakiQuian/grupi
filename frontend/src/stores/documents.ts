import { defineStore } from 'pinia';
import { computed, reactive } from 'vue';
import type { Document } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useDocumentsStore = defineStore('documents', () => {
  const itemsMap = reactive(new Map<string, Document>());

  const cache = new ResourceCache<Document>(
    300,
    (uri, data) => itemsMap.set(uri, data),
    (uri) => itemsMap.get(uri),
  );

  const items = computed(() => Array.from(itemsMap.values()));

  function getEntry(uri: string): Document | undefined {
    return itemsMap.get(uri);
  }

  async function fetch(uri: string): Promise<Document> {
    return cache.get(uri);
  }

  return {
    items,
    fetch,
    getEntry,
  };
});

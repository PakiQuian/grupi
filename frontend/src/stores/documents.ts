import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { Document } from '@/models';

export const useDocumentsStore = defineStore('documents', {
  state: () => ({
    cacheManager: new ResourceCache<Document>(300) as ResourceCache<Document>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<Document | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading document ${uri}`, error);
        return undefined;
      }
    },

    getByUriSync(uri: string): Document | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

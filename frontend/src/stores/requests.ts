import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { Request } from '@/models';

export const useRequestsStore = defineStore('requests', {
  state: () => ({
    cacheManager: new ResourceCache<Request>(300) as ResourceCache<Request>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<Request | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading request ${uri}`, error);
        return undefined;
      }
    },

    getByUriSync(uri: string): Request | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { Pool } from '@/models';

export const usePoolsStore = defineStore('pools', {
  state: () => ({
    cacheManager: new ResourceCache<Pool>(300) as ResourceCache<Pool>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<Pool | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading pool ${uri}`, error);
        return undefined;
      }
    },

    async fetchAll(): Promise<Pool[] | undefined> {
      try {
        return await this.cacheManager.getAll();
      } catch (error) {
        console.error('Error loading all pools', error);
        return undefined;
      }
    },

    getByUriSync(uri: string): Pool | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

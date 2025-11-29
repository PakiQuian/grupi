import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { Location } from '@/models';

export const useLocationsStore = defineStore('locations', {
  state: () => ({
    cacheManager: new ResourceCache<Location>(300) as ResourceCache<Location>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<Location | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading location ${uri}`, error);
        return undefined;
      }
    },

    async fetchAll(): Promise<Location[] | undefined> {
      try {
        return await this.cacheManager.getAll();
      } catch (error) {
        console.error('Error loading all locations', error);
        return undefined;
      }
    },

    getByUriSync(uri: string): Location | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

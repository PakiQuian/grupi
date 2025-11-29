import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { Product } from '@/models';

export const useProductsStore = defineStore('products', {
  state: () => ({
    cacheManager: new ResourceCache<Product>(300) as ResourceCache<Product>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<Product | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading product ${uri}`, error);
        return undefined;
      }
    },

    async fetchAll(): Promise<Product[] | undefined> {
      try {
        return await this.cacheManager.getAll();
      } catch (error) {
        console.error('Error loading all products', error);
        return undefined;
      }
    },

    getByUriSync(uri: string): Product | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

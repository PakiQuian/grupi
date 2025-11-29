import { defineStore } from 'pinia';
import { ResourceCache } from '@/utils/ResourceCache';
import type { User } from '@/models';

export const useUsersStore = defineStore('users', {
  state: () => ({
    cacheManager: new ResourceCache<User>(300) as ResourceCache<User>,
  }),

  actions: {
    async fetchByUri(uri: string): Promise<User | undefined> {
      try {
        return await this.cacheManager.get(uri);
      } catch (error) {
        console.error(`Error loading user ${uri}`, error);
        return undefined;
      }
    },

    async fetchAll(): Promise<User[] | undefined> {
      try {
        return await this.cacheManager.getAll();
      } catch (error) {
        console.error('Error loading all users', error);
        return undefined;
      }
    },

    getByUriSync(uri: string): User | undefined {
      return this.cacheManager.getEntry(uri);
    },
  },
});

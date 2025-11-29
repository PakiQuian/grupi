import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/services/api';
import type { User } from '@/models';
import { ResourceCache } from '@/utils/ResourceCache';

export const useUsersStore = defineStore('users', () => {
  const cache = new ResourceCache<User>(300);
  const listEtag = ref<string | null>(null);
  const list = ref<User[]>([]);
  const items = computed(() => list.value);

  async function fetch(uri: string): Promise<User> {
    return cache.get(uri);
  }

  async function fetchAll(): Promise<void> {
    const headers: Record<string, string> = {};
    if (listEtag.value) {
      headers['If-None-Match'] = listEtag.value;
    }
    const response = await api.get('/users', { headers });
    if (response.status === 304) {
      return;
    }
    list.value = response.data;
    listEtag.value = (response.headers['etag'] || '').replace(/"/g, '') || null;
    if (Array.isArray(response.data)) {
      for (const user of response.data) {
        if (user.self) {
          cache['updateCache'](user.self, user, null);
        }
      }
    }
  }

  function getEntry(uri: string): User | undefined {
    return cache.getEntry(uri);
  }

  return {
    items,
    fetch,
    fetchAll,
    getEntry,
  };
});

import api from '@/services/api';

interface CacheMetadata {
  etag: string | null;
  timestamp: number;
}

export class ResourceCache<T> {
  // Guardamos SOLO metadata internamente (no necesitamos que el ETag sea reactivo en la UI)
  private metadata = new Map<string, CacheMetadata>();

  // Promesas en vuelo (Request Coalescing)
  private inflight = new Map<string, Promise<T>>();

  private readonly ttl: number;

  // Hooks para acceder al almacenamiento externo (Pinia)
  private setData: (uri: string, data: T) => void;
  private getData: (uri: string) => T | undefined;

  constructor(ttlSeconds: number, setData: (uri: string, data: T) => void, getData: (uri: string) => T | undefined) {
    this.ttl = ttlSeconds * 1000;
    this.setData = setData;
    this.getData = getData;
  }

  async get(uri: string, customHeaders?: Record<string, string> | null): Promise<T> {
    // 1. Request Coalescing
    if (this.inflight.has(uri)) {
      return this.inflight.get(uri)!;
    }

    // 2. Verificar Datos (Externo) y Metadata (Interno)
    const data = this.getData(uri);
    const meta = this.metadata.get(uri);

    const now = Date.now();
    const isExpired = meta ? now - meta.timestamp > this.ttl : true;

    // Si tenemos datos y no han expirado, devolvemos directo (Hit)
    if (data && !isExpired) {
      return data;
    }

    // 3. Fetch (Miss o Expired)
    const promise = this.fetchResource(uri, meta?.etag, data, customHeaders);
    this.inflight.set(uri, promise);

    try {
      return await promise;
    } finally {
      this.inflight.delete(uri);
    }
  }

  private async fetchResource(uri: string, etag?: string | null, oldData?: T, customHeaders?: Record<string, string> | null): Promise<T> {
    try {
      const headers: Record<string, string> = {};
      if (etag) headers['If-None-Match'] = `"${etag}"`;
      if (customHeaders) Object.assign(headers, customHeaders);

      const response = await api.get(uri, { headers });

      if (response.status === 304 && oldData) {
        this.metadata.set(uri, { etag: etag || null, timestamp: Date.now() });
        return oldData;
      }

      const newEtag = response.headers['etag'] || '';

      this.setData(uri, response.data);

      this.metadata.set(uri, { etag: newEtag, timestamp: Date.now() });

      return response.data;
    } catch (error) {
      console.error(`[Cache] Error fetching ${uri}`, error);
      throw error;
    }
  }

  seed(uri: string, data: T, etag: string | null) {
    this.setData(uri, data);
    this.metadata.set(uri, { etag, timestamp: Date.now() });
  }
}

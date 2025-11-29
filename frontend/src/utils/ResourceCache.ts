import api from '@/services/api';

interface CacheEntry<T> {
  data: T;
  etag: string | null;
  timestamp: number; // Momento en que se guardó (Date.now())
}

export class ResourceCache<T> {
  // Identity Map: URI -> Datos + Metadata
  private cache = new Map<string, CacheEntry<T>>();

  // Request Coalescing: URI -> Promesa en vuelo
  private inflight = new Map<string, Promise<T>>();

  private readonly ttl: number;

  constructor(ttlSeconds: number = 300) {
    // Default 5 minutos
    this.ttl = ttlSeconds * 1000;
  }

  /**
   * Método principal: Obtiene el recurso intentando usar caché primero.
   */
  async get(uri: string): Promise<T> {
    // 1. Request Coalescing: Si ya hay una petición en curso para esta URI, únete a ella.
    if (this.inflight.has(uri)) {
      // console.log(`[Cache] Coalescing request for: ${uri}`);
      return this.inflight.get(uri)!;
    }

    // 2. Verificar Caché y TTL
    const entry = this.cache.get(uri);
    const now = Date.now();
    const isExpired = entry ? now - entry.timestamp > this.ttl : true;

    if (entry && !isExpired) {
      // console.log(`[Cache] Hit (Valid TTL) for: ${uri}`);
      return entry.data;
    }

    // 3. Si no existe o expiró, iniciamos la petición (con ETag si existe)
    const promise = this.fetchResource(uri, entry?.etag, entry?.data);

    // Guardamos la promesa en vuelo para que otros componentes se unan
    this.inflight.set(uri, promise);

    try {
      const result = await promise;
      return result;
    } finally {
      // Importante: Al terminar (éxito o error), liberamos la "petición en vuelo"
      this.inflight.delete(uri);
    }
  }

  /**
   * Lógica interna de fetch con manejo de 304
   */
  private async fetchResource(uri: string, etag?: string | null, oldData?: T): Promise<T> {
    try {
      const headers: Record<string, string> = {};
      if (etag) {
        headers['If-None-Match'] = etag;
      }

      // NOTA: Asumimos que la URI es absoluta o relativa a la API base.
      // Si tus URIs HATEOAS son completas (http...), axios las maneja bien.
      const response = await api.get(uri, { headers });

      // Caso 304: Not Modified (Axios configurado para no lanzar error en 304)
      if (response.status === 304 && oldData) {
        // console.log(`[Cache] 304 Not Modified. Renewing TTL for: ${uri}`);
        this.updateCache(uri, oldData, etag || null); // Renovamos timestamp
        return oldData;
      }

      // Caso 200: New Data
      const newEtag = (response.headers['etag'] || '').replace(/"/g, '') || null;
      this.updateCache(uri, response.data, newEtag);
      return response.data;
    } catch (error) {
      // Si falla y teníamos datos viejos (stale), ¿queremos devolverlos?
      // Por ahora lanzamos error, pero podrías implementar estrategia "stale-on-error".
      console.error(`[Cache] Error fetching ${uri}`, error);
      throw error;
    }
  }

  private updateCache(uri: string, data: T, etag: string | null) {
    this.cache.set(uri, {
      data,
      etag,
      timestamp: Date.now(), // Reiniciamos el reloj del TTL
    });
  }

  /**
   * Permite obtener el mapa completo si necesitamos iterarlo en la UI (Reactividad)
   * Nota: Para reactividad en Vue, es mejor exponer getters específicos en el Store.
   */
  getAll(): T[] {
    return Array.from(this.cache.values()).map((e) => e.data);
  }

  getEntry(uri: string): T | undefined {
    return this.cache.get(uri)?.data;
  }
}

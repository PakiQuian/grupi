import type { Company } from './Company';
import type { Category } from './Category';
import type { Location } from './Location';
import type { Product } from './Product';

export enum PoolStatus {
  AVAILABLE = 'AVAILABLE',
  DELIVERING = 'DELIVERING',
  PAUSED = 'PAUSED',
  CANCELLED = 'CANCELLED',
  FINISHED = 'FINISHED',
}

export interface Pool {
  id: number;
  minQuantity: number;
  status: PoolStatus;
  createdAt: string;
  downPayment: number;
  price: number;
  acceptedOrDeliveredRequestsSum: number;
  productsRequestedCount: number;
  pendingRequestsCount: number;
  pendingRequestsSum: number;
  acceptedRequestsCount: number;
  acceptedRequestsSum: number;
  rejectedRequestsCount: number;
  deliveredRequestsCount: number;
  deliveredRequestsSum: number;

  selfUri: string;
  productUri: string;
  locationUri: string;
  requestsUri: string;
}

export interface EnrichedPool {
  pool: Pool;
  location: Location;
  product: Product;
  company: Company;
  category: Category;
}

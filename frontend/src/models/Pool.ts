import type { Product } from "./Product";
import type { Location } from "./Location";

export enum PoolStatus {
  AVAILABLE = "AVAILABLE",
  DELIVERING = "DELIVERING",
  PAUSED = "PAUSED",
  CANCELLED = "CANCELLED",
  FINISHED = "FINISHED",
}

export interface Pool {
  id: number;
  price: number;
  productId: number;
  locationId: number;
  status: PoolStatus | string;
  downPayment: number;
  minQuantity: number;

  pendingRequestsSum: number;
  acceptedRequestsSum: number;
  acceptedRequestsCount: number;
  acceptedOrDeliveredRequestsSum?: number;
  deliveredRequestsSum?: number;
  deliveredRequestsCount?: number;
  pendingRequestsCount?: number;
  productsRequestedCount?: number;
  rejectedRequestsCount?: number;

  createdAt: string;
  product: string;
  productData?: Product;
  location: string;
  locationData?: Location;
  self?: string;
  requests?: string;
}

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

  self: string;
  product: string;
  location: string;
  requests: string;
}
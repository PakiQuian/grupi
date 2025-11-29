export enum RequestStatus {
  PENDING = 'PENDING',
  ACCEPTED = 'ACCEPTED',
  REJECTED = 'REJECTED',
  DELIVERED = 'DELIVERED',
}

export interface Request {
  id: number;

  status: RequestStatus;
  quantity: number;
  downPaymentDocumentId?: number;
  finalPaymentDocumentId?: number;
  total: number;

  self: string;
  user: string;
  pool: string;
}

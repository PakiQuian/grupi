import type { Product } from './Product';
import type { User } from './User';

export interface Company {
  id: number;

  name: string;
  address: string;
  cbu: string;

  email: string;
  phone: string;

  ownerId: number;
  documentId?: number;
  imageId?: string;

  validated: boolean;

  owner: string;
  products: string;
  self: string;
}

export interface EnrichedCompany {
  company: Company;
  owner?: User;
  products?: Product[];
}

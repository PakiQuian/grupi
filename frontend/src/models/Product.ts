import type { Company } from './Company';
import type { Category } from './Category';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  rating: number;
  fiveStars: number;
  fourStars: number;
  threeStars: number;
  twoStars: number;
  oneStar: number;

  selfUri: string;
  imageUri: string;
  companyUri: string;
  categoryUri: string;
  poolsUri: string;
  reviewsUri: string;
}

export interface EnrichedProduct extends Product {
  companyData?: Company;
  categoryData?: Category;
}

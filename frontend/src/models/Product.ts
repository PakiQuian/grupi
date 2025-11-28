import type { Category } from "./Category";
import type { Company } from "./Company";

export interface Product {
  id: number;

  name: string;
  description: string;
  price: number;

  documentId: number;
  imageUrl: string;
  image?: string;

  rating: number;
  oneStar: number;
  twoStars: number;
  threeStars: number;
  fourStars: number;
  fiveStars: number;

  self: string;
  reviews: string;
  pools: string;

  category: string;
  company: string;
  categoryData?: Category;
  companyData?: Company;
}

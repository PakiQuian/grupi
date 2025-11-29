export interface Product {
  id: number;

  name: string;
  description: string;
  price: number;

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
  image: string;
}

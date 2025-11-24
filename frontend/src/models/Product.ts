// Raw Product from API (with URIs)
export interface ProductApiResponse {
  id: number
  name: string
  description: string
  price: number
  imageUrl: string
  rating: number
  documentId: number
  company: string // URI
  category: string // URI
  self?: string // URI
  pools?: string // URI
  reviews?: string // URI
  image?: string // URI
}

// Enriched Product (with fetched data)
export interface Product {
  id: number
  name: string
  description: string
  price: number
  imageUrl: string
  rating: number
  companyName: string
  category: string
}
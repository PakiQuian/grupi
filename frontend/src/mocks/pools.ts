import type { Pool } from '@/models'

export const mockPools: Pool[] = [
  {
    id: 1,
    price: 99.99,
    owner: {
      id: 1,
      username: 'john_doe',
      email: 'john@example.com',
      firstName: 'John',
      lastName: 'Doe'
    },
    categoryId: 1,
    locationId: 1,
    location: {
      id: 1,
      name: 'Downtown'
    },
    product: {
      id: 1,
      name: 'Wireless Headphones Premium',
      description: 'High-quality wireless headphones with active noise cancellation',
      price: 199.99,
      imageUrl: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=300&h=200&fit=crop',
      rating: 4.5,
      company: {
        id: 1,
        name: 'Tech Corp'
      },
      category: {
        id: 1,
        name: 'Electronics',
        iconName: 'mdi-headphones'
      },
      reviews: [
        { id: 1, rating: 5, comment: 'Great product!' },
        { id: 2, rating: 4, comment: 'Good value for money' },
        { id: 3, rating: 4, comment: 'Satisfied with purchase' }
      ]
    },
    status: {
      id: 0,
      name: 'AVAILABLE',
      label: 'Available'
    },
    downPayment: 50.0,
    minQuantity: 10,
    pendingRequestsSum: 3,
    acceptedRequestsSum: 5,
    acceptedRequestsCount: 5,
    deliveredRequestsSum: 2,
    createdAt: '2024-01-15T10:30:00Z'
  },
  {
    id: 2,
    price: 45.99,
    owner: {
      id: 2,
      username: 'jane_smith',
      email: 'jane@example.com',
      firstName: 'Jane',
      lastName: 'Smith'
    },
    categoryId: 2,
    locationId: 2,
    location: {
      id: 2,
      name: 'Westside'
    },
    product: {
      id: 2,
      name: 'Organic Coffee Blend',
      description: 'Premium organic coffee beans from sustainable farms',
      price: 24.99,
      imageUrl: 'https://images.unsplash.com/photo-1447933601403-0c6688de566e?w=300&h=200&fit=crop',
      rating: 4.8,
      company: {
        id: 2,
        name: 'Coffee Masters'
      },
      category: {
        id: 2,
        name: 'Food & Beverages',
        iconName: 'mdi-coffee'
      },
      reviews: [
        { id: 1, rating: 5, comment: 'Best coffee ever!' },
        { id: 2, rating: 5, comment: 'Amazing taste' },
        { id: 3, rating: 4, comment: 'Good quality' },
        { id: 4, rating: 5, comment: 'Highly recommended' }
      ]
    },
    status: {
      id: 1,
      name: 'DELIVERING',
      label: 'Delivering'
    },
    downPayment: 0,
    minQuantity: 20,
    pendingRequestsSum: 8,
    acceptedRequestsSum: 12,
    acceptedRequestsCount: 12,
    deliveredRequestsSum: 5,
    createdAt: '2024-01-10T14:20:00Z'
  },
  {
    id: 3,
    price: 75.50,
    owner: {
      id: 3,
      username: 'mike_jones',
      email: 'mike@example.com',
      firstName: 'Mike',
      lastName: 'Jones'
    },
    categoryId: 3,
    locationId: 3,
    location: {
      id: 3,
      name: 'Uptown'
    },
    product: {
      id: 3,
      name: 'Fitness Tracker Band',
      description: 'Advanced fitness tracking with heart rate monitor and GPS',
      price: 149.99,
      imageUrl: 'https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=300&h=200&fit=crop',
      rating: 0,
      company: {
        id: 3,
        name: 'FitTech'
      },
      category: {
        id: 3,
        name: 'Sports & Fitness',
        iconName: 'mdi-run'
      },
      reviews: []
    },
    status: {
      id: 2,
      name: 'PAUSED',
      label: 'Paused'
    },
    downPayment: 25.0,
    minQuantity: 15,
    pendingRequestsSum: 4,
    acceptedRequestsSum: 8,
    acceptedRequestsCount: 8,
    deliveredRequestsSum: 1,
    createdAt: '2024-01-20T09:15:00Z'
  }
]
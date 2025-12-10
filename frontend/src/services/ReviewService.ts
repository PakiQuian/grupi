import api from './api';

export interface CreateReviewPayload {
  rating: number | undefined;
  description: string;
}

export class ReviewService {
  async create(productId: number, payload: CreateReviewPayload) {
    return api.post(`/products/${productId}/reviews`, payload, {
      headers: {
        'Content-Type': 'application/vnd.grupi.review.v1+json',
        Accept: 'application/json',
      },
    });
  }

  async update(productId: number, reviewId: number, payload: CreateReviewPayload) {
    return api.patch(`/products/${productId}/reviews/${reviewId}`, payload, {
      headers: {
        'Content-Type': 'application/vnd.grupi.review.update.v1+json',
        Accept: 'application/json',
      },
    });
  }

  async remove(productId: number, reviewId: number) {
    return api.delete(`/products/${productId}/reviews/${reviewId}`);
  }

  async list(productId: number, params?: Record<string, any>) {
    return api.get(`/products/${productId}/reviews`, { params });
  }
}

export const reviewService = new ReviewService();

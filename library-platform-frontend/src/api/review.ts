import apiClient from './client.ts';
import type { ReviewDTO, ReviewRequest } from '../types/index.ts';

export const reviewApi = {
  createReview: async (payload: ReviewRequest): Promise<ReviewDTO> => {
    const response = await apiClient.post<ReviewDTO>('/reviews', payload);
    return response.data;
  },

  updateReview: async (reviewId: number, payload: ReviewRequest): Promise<ReviewDTO> => {
    const response = await apiClient.put<ReviewDTO>(`/reviews/${reviewId}`, payload);
    return response.data;
  },

  deleteReview: async (reviewId: number): Promise<void> => {
    await apiClient.delete(`/reviews/${reviewId}`);
  },

  getBookReviews: async (bookId: number): Promise<ReviewDTO[]> => {
    const response = await apiClient.get<ReviewDTO[]>(`/reviews/book/${bookId}`);
    return response.data;
  },

  getMovieReviews: async (movieId: number): Promise<ReviewDTO[]> => {
    const response = await apiClient.get<ReviewDTO[]>(`/reviews/movie/${movieId}`);
    return response.data;
  },

  getReviewById: async (reviewId: number): Promise<ReviewDTO> => {
    const response = await apiClient.get<ReviewDTO>(`/reviews/${reviewId}`);
    return response.data;
  },
};


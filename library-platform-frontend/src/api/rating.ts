import apiClient from './client.ts';
import type { RatingRequest, RatingResponse } from '../types/index.ts';

export const ratingApi = {
  upsertRating: async (payload: RatingRequest): Promise<RatingResponse> => {
    const response = await apiClient.post<RatingResponse>('/ratings', payload);
    return response.data;
  },

  deleteBookRating: async (bookId: number): Promise<void> => {
    await apiClient.delete(`/ratings/book/${bookId}`);
  },

  deleteMovieRating: async (movieId: number): Promise<void> => {
    await apiClient.delete(`/ratings/movie/${movieId}`);
  },

  getBookRating: async (bookId: number): Promise<RatingResponse> => {
    const response = await apiClient.get<RatingResponse>(`/ratings/book/${bookId}`);
    return response.data;
  },

  getMovieRating: async (movieId: number): Promise<RatingResponse> => {
    const response = await apiClient.get<RatingResponse>(`/ratings/movie/${movieId}`);
    return response.data;
  },
};


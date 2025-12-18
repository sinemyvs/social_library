import apiClient from './client.ts';
import type { SearchResponse, ContentDetail } from '../types/index.ts';

export const contentApi = {
  search: async (query: string, type?: string, page = 0, size = 20) => {
    const response = await apiClient.get<SearchResponse>('/content/search', {
      params: { query, type, page, size },
    });
    return response.data;
  },

  getBookDetails: async (bookId: number): Promise<ContentDetail> => {
    const response = await apiClient.get(`/content/book/${bookId}`);
    return response.data;
  },

  getMovieDetails: async (movieId: number): Promise<ContentDetail> => {
    const response = await apiClient.get(`/content/movie/${movieId}`);
    return response.data;
  },

  getTopRated: async (type?: string, page = 0, size = 20) => {
    const response = await apiClient.get<SearchResponse>('/content/discover/top-rated', {
      params: { type, page, size },
    });
    return response.data;
  },

  getPopular: async (type?: string, page = 0, size = 20) => {
    const response = await apiClient.get<SearchResponse>('/content/discover/popular', {
      params: { type, page, size },
    });
    return response.data;
  },

  filterContent: async (filters: {
    type?: string;
    genre?: string;
    year?: number;
    minYear?: number;
    maxYear?: number;
    minRating?: number;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<SearchResponse>('/content/discover/filter', {
      params: filters,
    });
    return response.data;
  },
};
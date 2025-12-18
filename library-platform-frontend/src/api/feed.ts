import apiClient from './client.ts';
import type { FeedResponse } from '../types/index.ts';

export const feedApi = {
  getFeed: async (page = 0, size = 15): Promise<FeedResponse> => {
    const response = await apiClient.get<FeedResponse>('/feed', {
      params: { page, size },
    });
    return response.data;
  },
};


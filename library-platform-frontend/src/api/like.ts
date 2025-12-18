import apiClient from './client.ts';

export const likeApi = {
  likeReview: async (reviewId: number): Promise<void> => {
    await apiClient.post(`/likes/review/${reviewId}`);
  },

  unlikeReview: async (reviewId: number): Promise<void> => {
    await apiClient.delete(`/likes/review/${reviewId}`);
  },

  likeRating: async (ratingId: number): Promise<void> => {
    await apiClient.post(`/likes/rating/${ratingId}`);
  },

  unlikeRating: async (ratingId: number): Promise<void> => {
    await apiClient.delete(`/likes/rating/${ratingId}`);
  },

  isReviewLiked: async (reviewId: number): Promise<boolean> => {
    const response = await apiClient.get<boolean>(`/likes/review/${reviewId}/is-liked`);
    return response.data;
  },

  isRatingLiked: async (ratingId: number): Promise<boolean> => {
    const response = await apiClient.get<boolean>(`/likes/rating/${ratingId}/is-liked`);
    return response.data;
  },
};


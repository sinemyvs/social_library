import apiClient from './client.ts';
import type { ActivityCommentDTO } from '../types/index.ts';

export const activityApi = {
  getComments: async (activityId: number): Promise<ActivityCommentDTO[]> => {
    const response = await apiClient.get<ActivityCommentDTO[]>(`/activities/${activityId}/comments`);
    return response.data;
  },

  createComment: async (activityId: number, content: string): Promise<ActivityCommentDTO> => {
    const response = await apiClient.post<ActivityCommentDTO>(`/activities/${activityId}/comments`, {
      content,
    });
    return response.data;
  },

  updateComment: async (commentId: number, content: string): Promise<ActivityCommentDTO> => {
    const response = await apiClient.put<ActivityCommentDTO>(`/activities/comments/${commentId}`, {
      content,
    });
    return response.data;
  },

  deleteComment: async (commentId: number): Promise<void> => {
    await apiClient.delete(`/activities/comments/${commentId}`);
  },
};



import apiClient from './client.ts';
import type { NotificationDTO } from '../types/index.ts';

export const notificationApi = {
  getNotifications: async (): Promise<NotificationDTO[]> => {
    const response = await apiClient.get<NotificationDTO[]>('/notifications');
    return response.data;
  },

  getUnreadCount: async (): Promise<number> => {
    const response = await apiClient.get<number>('/notifications/unread-count');
    return response.data;
  },

  markAsRead: async (notificationId: number): Promise<void> => {
    await apiClient.put(`/notifications/${notificationId}/read`);
  },

  markAllAsRead: async (): Promise<void> => {
    await apiClient.put('/notifications/read-all');
  },
};



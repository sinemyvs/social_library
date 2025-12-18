import apiClient from './client.ts';
import type { UpdateProfileRequest, UserProfileDTO } from '../types/index.ts';

export const userApi = {
  getCurrentProfile: async (): Promise<UserProfileDTO> => {
    const response = await apiClient.get<UserProfileDTO>('/users/me');
    return response.data;
  },

  getProfileById: async (userId: number): Promise<UserProfileDTO> => {
    const response = await apiClient.get<UserProfileDTO>(`/users/${userId}`);
    return response.data;
  },

  getProfileByUsername: async (username: string): Promise<UserProfileDTO> => {
    const response = await apiClient.get<UserProfileDTO>(`/users/username/${username}`);
    return response.data;
  },

  updateProfile: async (payload: UpdateProfileRequest): Promise<UserProfileDTO> => {
    const response = await apiClient.put<UserProfileDTO>('/users/me', payload);
    return response.data;
  },

  followUser: async (userId: number): Promise<void> => {
    await apiClient.post(`/users/${userId}/follow`);
  },

  unfollowUser: async (userId: number): Promise<void> => {
    await apiClient.delete(`/users/${userId}/follow`);
  },

  isFollowing: async (userId: number): Promise<boolean> => {
    const response = await apiClient.get<boolean>(`/users/${userId}/is-following`);
    return response.data;
  },

  searchUsers: async (query: string, page = 0, size = 20): Promise<UserProfileDTO[]> => {
    const response = await apiClient.get<UserProfileDTO[]>('/users/search', {
      params: { query, page, size },
    });
    return response.data;
  },

  getFollowers: async (userId: number): Promise<UserProfileDTO[]> => {
    const response = await apiClient.get<UserProfileDTO[]>(`/users/${userId}/followers`);
    return response.data;
  },

  getFollowing: async (userId: number): Promise<UserProfileDTO[]> => {
    const response = await apiClient.get<UserProfileDTO[]>(`/users/${userId}/following`);
    return response.data;
  },
};


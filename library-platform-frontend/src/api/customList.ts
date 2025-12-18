import apiClient from './client.ts';
import type { CustomListDTO, CustomListItemRequest, CustomListRequest } from '../types/index.ts';

export const customListApi = {
  createList: async (payload: CustomListRequest): Promise<CustomListDTO> => {
    const response = await apiClient.post<CustomListDTO>('/custom-lists', payload);
    return response.data;
  },

  getMyLists: async (): Promise<CustomListDTO[]> => {
    const response = await apiClient.get<CustomListDTO[]>('/custom-lists/me');
    return response.data;
  },

  getListById: async (listId: number): Promise<CustomListDTO> => {
    const response = await apiClient.get<CustomListDTO>(`/custom-lists/${listId}`);
    return response.data;
  },

  updateList: async (listId: number, payload: CustomListRequest): Promise<CustomListDTO> => {
    const response = await apiClient.put<CustomListDTO>(`/custom-lists/${listId}`, payload);
    return response.data;
  },

  deleteList: async (listId: number): Promise<void> => {
    await apiClient.delete(`/custom-lists/${listId}`);
  },

  addItem: async (listId: number, payload: CustomListItemRequest): Promise<void> => {
    await apiClient.post(`/custom-lists/${listId}/items`, payload);
  },

  removeItem: async (listId: number, itemId: number): Promise<void> => {
    await apiClient.delete(`/custom-lists/${listId}/items/${itemId}`);
  },
};


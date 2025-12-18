import apiClient from './client.ts';
import type { LibraryEntryDTO, LibraryEntryRequest } from '../types/index.ts';

export const libraryApi = {
  addToLibrary: async (payload: LibraryEntryRequest): Promise<LibraryEntryDTO> => {
    const response = await apiClient.post<LibraryEntryDTO>('/library', payload);
    return response.data;
  },

  removeBookFromLibrary: async (bookId: number, status: string): Promise<void> => {
    await apiClient.delete('/library/book/' + bookId, { params: { status } });
  },

  removeMovieFromLibrary: async (movieId: number, status: string): Promise<void> => {
    await apiClient.delete('/library/movie/' + movieId, { params: { status } });
  },

  getMyReadItems: async (): Promise<LibraryEntryDTO[]> => {
    const response = await apiClient.get<LibraryEntryDTO[]>('/library/me/read');
    return response.data;
  },

  getMyToReadItems: async (): Promise<LibraryEntryDTO[]> => {
    const response = await apiClient.get<LibraryEntryDTO[]>('/library/me/to-read');
    return response.data;
  },

  getUserReadItems: async (userId: number): Promise<LibraryEntryDTO[]> => {
    const response = await apiClient.get<LibraryEntryDTO[]>(`/library/${userId}/read`);
    return response.data;
  },

  getUserToReadItems: async (userId: number): Promise<LibraryEntryDTO[]> => {
    const response = await apiClient.get<LibraryEntryDTO[]>(`/library/${userId}/to-read`);
    return response.data;
  },
};


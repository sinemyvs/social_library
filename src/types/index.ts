// Bu dosyayı frontend projenizde src/types/index.ts olarak oluşturun

export interface User {
  id: number;
  username: string;
  avatarUrl?: string;
}

export interface UserInfo {
  id: number;
  username: string;
  avatarUrl?: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  passwordConfirm: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  user: UserInfo;
  message: string;
}

export interface ContentInfo {
  id: number;
  title: string;
  coverUrl?: string;
  type: 'BOOK' | 'MOVIE';
  year?: number;
}

export interface ActivityDTO {
  id: number;
  user: UserInfo;
  activityType: 'RATING' | 'REVIEW';
  actionText: string;
  createdAt: string;
  timeAgo: string;
  score?: number;
  content?: ContentInfo;
  reviewExcerpt?: string;
  reviewId?: number;
  reviewContent?: ContentInfo;
  likeCount: number;
  isLikedByCurrentUser: boolean;
}

export interface FeedResponse {
  activities: ActivityDTO[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface SearchResponse {
  results: ContentInfo[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface ContentDetail {
  id: number;
  title: string;
  type: 'BOOK' | 'MOVIE';
  description?: string;
  coverUrl?: string;
  backdropUrl?: string;
  year?: number;
  releaseDate?: string;
  pageCount?: number;
  runtime?: number;
  publisher?: string;
  isbn?: string;
  authors?: string[];
  directors?: string[];
  cast?: string[];
  genres?: string[];
  averageRating?: number;
  ratingCount: number;
  userRating?: number;
  userLibraryStatus?: 'READ' | 'TO_READ';
  reviews: ReviewDTO[];
  isInAnyCustomList: boolean;
}

export interface ReviewDTO {
  id: number;
  user: UserInfo;
  content: string;
  createdAt: string;
  updatedAt: string;
  likeCount: number;
  isLikedByCurrentUser: boolean;
  isOwnReview: boolean;
}

export interface RatingRequest {
  contentType: 'BOOK' | 'MOVIE';
  contentId: number;
  score: number;
}

export interface ReviewRequest {
  contentType: 'BOOK' | 'MOVIE';
  contentId: number;
  content: string;
}

export interface LibraryEntryRequest {
  contentType: 'BOOK' | 'MOVIE';
  contentId: number;
  status: 'READ' | 'TO_READ';
}

export interface UserProfile {
  id: number;
  username: string;
  email: string;
  bio?: string;
  avatarUrl?: string;
  followerCount: number;
  followingCount: number;
  isFollowing: boolean;
  isOwnProfile: boolean;
  libraryEntries: LibraryEntryDTO[];
  customLists: CustomListDTO[];
  recentActivities: ActivityDTO[];
}

export interface LibraryEntryDTO {
  id: number;
  content: ContentInfo;
  status: 'READ' | 'TO_READ';
  createdAt: string;
}

export interface CustomListDTO {
  id: number;
  name: string;
  description?: string;
  itemCount: number;
  items: ContentInfo[];
  createdAt: string;
}







export type ContentType = 'BOOK' | 'MOVIE';
export type ActivityType = 'RATING' | 'REVIEW';
export type LibraryStatus = 'READ' | 'TO_READ';

export interface UserInfo {
  id: number;
  username: string;
  avatarUrl?: string;
}

export interface AuthResponse {
  token: string;
  user: UserInfo;
  message: string;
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

export interface ContentInfo {
  id: number;
  title: string;
  coverUrl?: string;
  type: ContentType;
  year?: number;
}

export interface ActivityDTO {
  id: number;
  user: UserInfo;
  activityType: ActivityType;
  actionText: string;
  createdAt: string;
  timeAgo: string;
  score?: number;
  ratingId?: number;
  content?: ContentInfo;
  reviewExcerpt?: string;
  reviewId?: number;
  reviewContent?: ContentInfo;
  likeCount: number;
  isLikedByCurrentUser: boolean;
  commentCount?: number;
}

export interface ActivityCommentDTO {
  id: number;
  activityId: number;
  userId: number;
  username: string;
  avatarUrl?: string;
  content: string;
  createdAt: string;
  updatedAt?: string;
  isOwnComment: boolean;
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

export interface ContentDetail {
  id: number;
  title: string;
  type: ContentType;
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
  userLibraryStatus?: LibraryStatus;
  reviews: ReviewDTO[];
  isInAnyCustomList: boolean;
}

export interface RatingRequest {
  contentType: ContentType;
  contentId: number;
  score: number;
}

export interface RatingResponse {
  id: number;
  score: number;
  content: ContentInfo;
  user: UserInfo;
  createdAt: string;
  updatedAt: string;
}

export interface ReviewRequest {
  contentType: ContentType;
  contentId: number;
  content: string;
}

export interface LibraryEntryDTO {
  id: number;
  content: ContentInfo;
  status: LibraryStatus;
  createdAt: string;
}

export interface LibraryEntryRequest {
  contentType: ContentType;
  contentId: number;
  status: LibraryStatus;
}

export interface CustomListDTO {
  id: number;
  name: string;
  description?: string;
  itemCount: number;
  items: ContentInfo[];
  createdAt: string;
}

/**
 * Bildirim verilerini temsil eden interface.
 * Backend'den gelen bildirim bilgilerini frontend'de kullanmak için kullanılır.
 */
export interface NotificationDTO {
  /** Bildirim ID'si */
  id: number;
  /** Bildirimi oluşturan kullanıcı ID'si */
  actorId?: number;
  /** Bildirimi oluşturan kullanıcının kullanıcı adı */
  actorUsername?: string;
  /** Bildirimi oluşturan kullanıcının avatar URL'si */
  actorAvatarUrl?: string;
  /** Bildirim tipi (FOLLOW, LIKE_REVIEW, COMMENT, NEW_ACTIVITY) */
  type: 'FOLLOW' | 'LIKE_REVIEW' | 'COMMENT' | 'NEW_ACTIVITY';
  /** Bildirimin okunup okunmadığı */
  isRead: boolean;
  /** İlgili kullanıcı ID'si (takip bildirimleri için) */
  relatedUserId?: number;
  /** İlgili yorum ID'si (beğeni bildirimleri için) */
  relatedReviewId?: number;
  /** İlgili aktivite ID'si (yorum bildirimleri için) */
  relatedActivityId?: number;
  /** Yapılan yorum ID'si (yorum bildirimleri için) */
  relatedCommentId?: number;
  /** Bildirim mesajı */
  message?: string;
  /** Bildirimin oluşturulma tarihi */
  createdAt: string;
}

export interface CustomListRequest {
  name: string;
  description?: string;
}

export interface CustomListItemRequest {
  contentType: ContentType;
  contentId: number;
}

export interface UserProfileDTO {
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

export interface UpdateProfileRequest {
  bio?: string;
  avatarUrl?: string;
}




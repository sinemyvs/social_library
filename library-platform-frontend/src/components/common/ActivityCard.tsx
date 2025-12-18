import { useMemo, useState } from 'react';
import { formatDistanceToNow } from 'date-fns';
import { tr } from 'date-fns/locale';
import { Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { likeApi } from '../../api/like.ts';
import { activityApi } from '../../api/activity.ts';
import type { ActivityDTO, ActivityCommentDTO } from '../../types/index.ts';
import toast from 'react-hot-toast';

interface Props {
  activity: ActivityDTO;
}

const FALLBACK_IMAGE = '/placeholder.png';

export default function ActivityCard({ activity }: Props) {
  const queryClient = useQueryClient();
  const [likeCount, setLikeCount] = useState(activity.likeCount ?? 0);
  const [isLiked, setIsLiked] = useState(activity.isLikedByCurrentUser ?? false);
  const [isProcessingLike, setIsProcessingLike] = useState(false);
  const [showCommentForm, setShowCommentForm] = useState(false);
  const [showComments, setShowComments] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [isSubmittingComment, setIsSubmittingComment] = useState(false);

  const isRatingActivity = activity.activityType === 'RATING';
  const content = isRatingActivity ? activity.content : activity.reviewContent;
  const contentLink =
    content != null ? `/${content.type.toLowerCase()}/${content.id}` : undefined;

  const timeLabel = activity.timeAgo
    ? activity.timeAgo
    : formatDistanceToNow(new Date(activity.createdAt), { addSuffix: true, locale: tr });

  // Fetch comments
  const { data: comments = [], refetch: refetchComments } = useQuery<ActivityCommentDTO[]>({
    queryKey: ['activity-comments', activity.id],
    queryFn: () => activityApi.getComments(activity.id),
    enabled: showComments,
  });

  // Create comment mutation
  const createCommentMutation = useMutation({
    mutationFn: (content: string) => activityApi.createComment(activity.id, content),
    onSuccess: () => {
      toast.success('Yorumunuz eklendi!');
      setCommentText('');
      setShowCommentForm(false);
      void refetchComments();
      // Invalidate feed to update comment count
      queryClient.invalidateQueries({ queryKey: ['feed'] });
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Yorum eklenemedi');
    },
  });

  // Delete comment mutation
  const deleteCommentMutation = useMutation({
    mutationFn: (commentId: number) => activityApi.deleteComment(commentId),
    onSuccess: () => {
      toast.success('Yorum silindi');
      void refetchComments();
      queryClient.invalidateQueries({ queryKey: ['feed'] });
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Yorum silinemedi');
    },
  });

  const ratingStars = useMemo(() => {
    if (!activity.score) return null;
    const normalized = Math.round(activity.score / 2); // convert 10-point to 5 stars
    return Array.from({ length: 5 }).map((_, index) => (
      <span key={index} className={index < normalized ? 'text-yellow-400' : 'text-gray-300'}>
        ★
      </span>
    ));
  }, [activity.score]);

  const handleToggleLike = async () => {
    if (isProcessingLike) return;
    const targetId = isRatingActivity ? activity.ratingId : activity.reviewId;
    if (!targetId) return;

    setIsProcessingLike(true);
    try {
      if (isRatingActivity) {
        if (isLiked) {
          await likeApi.unlikeRating(targetId);
          setLikeCount((prev) => Math.max(0, prev - 1));
        } else {
          await likeApi.likeRating(targetId);
          setLikeCount((prev) => prev + 1);
        }
      } else {
        if (isLiked) {
          await likeApi.unlikeReview(targetId);
          setLikeCount((prev) => Math.max(0, prev - 1));
        } else {
          await likeApi.likeReview(targetId);
          setLikeCount((prev) => prev + 1);
        }
      }
      setIsLiked((prev) => !prev);
    } catch (error) {
      console.error('Like işlemi başarısız oldu', error);
    } finally {
      setIsProcessingLike(false);
    }
  };

  const handleCommentSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!commentText.trim()) return;
    createCommentMutation.mutate(commentText.trim());
  };

  const handleShowComments = () => {
    setShowComments(!showComments);
    if (!showComments) {
      void refetchComments();
    }
  };

  const handleDeleteComment = (commentId: number) => {
    if (window.confirm('Bu yorumu silmek istediğinize emin misiniz?')) {
      deleteCommentMutation.mutate(commentId);
    }
  };

  return (
    <article className="bg-white rounded-2xl shadow-sm border border-gray-100 p-5">
      <header className="flex items-start gap-4">
        <img
          src={activity.user.avatarUrl || '/default-avatar.png'}
          alt={activity.user.username}
          className="w-12 h-12 rounded-full object-cover border border-gray-200"
        />
        <div className="flex-1">
          <div className="flex flex-wrap items-center gap-2 text-sm text-gray-600">
            <Link
              to={`/profile/${activity.user.id}`}
              className="font-semibold text-primary-600 hover:text-primary-700"
            >
              {activity.user.username}
            </Link>
            <span>{activity.actionText}</span>
            <span className="text-gray-400">· {timeLabel}</span>
          </div>

          {content && (
            <div className="mt-4 flex flex-col sm:flex-row gap-4">
              <img
                src={content.coverUrl || FALLBACK_IMAGE}
                alt={content.title}
                className="w-full sm:w-32 sm:h-44 object-cover rounded-xl shadow-inner"
              />
              <div className="flex-1 space-y-3">
                <Link
                  to={contentLink ?? '#'}
                  className="text-xl font-semibold text-gray-900 hover:text-primary-600"
                >
                  {content.title}
                </Link>

                {isRatingActivity && (
                  <div className="flex flex-col gap-1">
                    <div className="flex items-center gap-2 text-lg font-semibold text-primary-600">
                      <span>{activity.score}</span>
                      <span className="text-sm text-gray-500">/10</span>
                    </div>
                    <div className="text-xl">{ratingStars}</div>
                  </div>
                )}

                {!isRatingActivity && activity.reviewExcerpt && (
                  <div className="text-gray-700 leading-relaxed">
                    <p className="mb-2">{activity.reviewExcerpt}</p>
                    {contentLink && (
                      <Link
                        to={`${contentLink}#comments`}
                        className="text-primary-600 hover:text-primary-700 text-sm font-medium inline-flex items-center gap-1"
                      >
                        ...daha fazlasını oku
                        <span>→</span>
                      </Link>
                    )}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </header>

      <footer className="mt-5 flex flex-wrap items-center gap-4 border-t border-gray-100 pt-4 text-sm">
        <button
          type="button"
          onClick={handleToggleLike}
          disabled={isProcessingLike}
          aria-pressed={isLiked}
          className={`inline-flex items-center gap-2 rounded-full px-3 py-1 border ${
            isLiked
              ? 'border-primary-200 bg-primary-50 text-primary-600'
              : 'border-gray-200 text-gray-600 hover:border-primary-200 hover:text-primary-600'
          } disabled:opacity-50`}
        >
          <span>{isLiked ? '❤️' : '🤍'}</span>
          <span>{likeCount}</span>
        </button>

        <button
          type="button"
          onClick={handleShowComments}
          className="inline-flex items-center gap-2 text-gray-600 hover:text-primary-600"
        >
          💬 Yorumlar ({activity.commentCount ?? 0})
        </button>
        <button
          type="button"
          onClick={() => {
            setShowCommentForm(!showCommentForm);
            if (!showComments) {
              setShowComments(true);
            }
          }}
          className="inline-flex items-center gap-2 text-gray-600 hover:text-primary-600"
        >
          ✏️ Yorum Yap
        </button>
      </footer>

      {showCommentForm && (
        <div className="mt-4 pt-4 border-t border-gray-100">
          <form onSubmit={handleCommentSubmit} className="space-y-3">
            <textarea
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
              placeholder="Yorumunuzu yazın..."
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-primary-500 focus:border-primary-500 resize-none"
              rows={3}
              disabled={createCommentMutation.isPending}
            />
            <div className="flex gap-2 justify-end">
              <button
                type="button"
                onClick={() => {
                  setShowCommentForm(false);
                  setCommentText('');
                }}
                className="px-4 py-2 text-sm text-gray-600 hover:text-gray-800"
                disabled={createCommentMutation.isPending}
              >
                İptal
              </button>
              <button
                type="submit"
                disabled={!commentText.trim() || createCommentMutation.isPending}
                className="px-4 py-2 text-sm bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {createCommentMutation.isPending ? 'Gönderiliyor...' : 'Yorum Yap'}
              </button>
            </div>
          </form>
        </div>
      )}

      {showComments && (
        <div className="mt-4 pt-4 border-t border-gray-100">
          <h4 className="text-sm font-semibold text-gray-700 mb-3">Yorumlar</h4>
          {comments.length === 0 ? (
            <p className="text-sm text-gray-500 text-center py-4">Henüz yorum yok.</p>
          ) : (
            <div className="space-y-3">
              {comments.map((comment) => (
                <div key={comment.id} className="flex gap-3">
                  <img
                    src={comment.avatarUrl || '/default-avatar.png'}
                    alt={comment.username}
                    className="w-8 h-8 rounded-full object-cover"
                  />
                  <div className="flex-1">
                    <div className="flex items-start justify-between">
                      <div>
                        <Link
                          to={`/profile/${comment.userId}`}
                          className="text-sm font-semibold text-primary-600 hover:text-primary-700"
                        >
                          {comment.username}
                        </Link>
                        <p className="text-sm text-gray-700 mt-1">{comment.content}</p>
                        <p className="text-xs text-gray-500 mt-1">
                          {formatDistanceToNow(new Date(comment.createdAt), {
                            addSuffix: true,
                            locale: tr,
                          })}
                        </p>
                      </div>
                      {comment.isOwnComment && (
                        <button
                          type="button"
                          onClick={() => handleDeleteComment(comment.id)}
                          className="text-xs text-red-600 hover:text-red-700"
                          disabled={deleteCommentMutation.isPending}
                        >
                          Sil
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </article>
  );
}
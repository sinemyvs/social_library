import { useEffect, useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { contentApi } from '../../api/content.ts';
import { ratingApi } from '../../api/rating.ts';
import { reviewApi } from '../../api/review.ts';
import { libraryApi } from '../../api/library.ts';
import { likeApi } from '../../api/like.ts';
import { customListApi } from '../../api/customList.ts';
import type {
  ContentDetail,
  ContentInfo,
  ContentType,
  CustomListDTO,
  CustomListRequest,
  LibraryStatus,
  RatingRequest,
  ReviewRequest,
  ReviewDTO,
} from '../../types/index.ts';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';

interface ContentDetailPageProps {
  type: 'book' | 'movie';
}

export default function ContentDetailPage({ type }: ContentDetailPageProps) {
  const { id } = useParams();
  const contentId = Number(id);
  const queryClient = useQueryClient();
  const [ratingScore, setRatingScore] = useState(8);
  const [reviewText, setReviewText] = useState('');
  const [editingReviewId, setEditingReviewId] = useState<number | null>(null);
  const [editingText, setEditingText] = useState('');
  const [isCustomListModalOpen, setIsCustomListModalOpen] = useState(false);
  const [customLists, setCustomLists] = useState<CustomListDTO[]>([]);
  const [customListsLoading, setCustomListsLoading] = useState(false);
  const [customListsError, setCustomListsError] = useState<string | null>(null);
  const [activeListActionId, setActiveListActionId] = useState<number | null>(null);
  const [newListName, setNewListName] = useState('');
  const [newListDescription, setNewListDescription] = useState('');

  const contentType: ContentType = type === 'book' ? 'BOOK' : 'MOVIE';
  const libraryActions = useMemo(
    () =>
      contentType === 'BOOK'
        ? [
            { label: 'Okudum', status: 'READ' as LibraryStatus },
            { label: 'Okunacak', status: 'TO_READ' as LibraryStatus },
          ]
        : [
            { label: 'İzledim', status: 'READ' as LibraryStatus },
            { label: 'İzlenecek', status: 'TO_READ' as LibraryStatus },
          ],
    [contentType]
  );

  const { data, isLoading } = useQuery({
    queryKey: ['content-detail', contentType, contentId],
    queryFn: () =>
      contentType === 'BOOK'
        ? contentApi.getBookDetails(contentId)
        : contentApi.getMovieDetails(contentId),
  });

  const ratingMutation = useMutation({
    mutationFn: (payload: RatingRequest) => ratingApi.upsertRating(payload),
    onSuccess: () => {
      toast.success('Puanınız kaydedildi');
      queryClient.invalidateQueries({ queryKey: ['content-detail', contentType, contentId] });
    },
    onError: () => toast.error('Puan kaydedilirken hata oluştu'),
  });

  const libraryMutation = useMutation({
    mutationFn: (status: LibraryStatus) =>
      libraryApi.addToLibrary({
        contentType,
        contentId,
        status,
      }),
    onSuccess: (_, status) => {
      toast.success(
        status === 'READ' ? 'Okudum/İzledim listesine eklendi' : 'Okunacak/İzlenecek listesine eklendi'
      );
      queryClient.invalidateQueries({ queryKey: ['content-detail', contentType, contentId] });
    },
    onError: () => toast.error('Listeye eklenirken hata oluştu'),
  });

  const reviewMutation = useMutation({
    mutationFn: (payload: ReviewRequest) => reviewApi.createReview(payload),
    onSuccess: () => {
      toast.success('Yorum paylaşıldı');
      setReviewText('');
      queryClient.invalidateQueries({ queryKey: ['content-detail', contentType, contentId] });
    },
    onError: () => toast.error('Yorum kaydedilirken hata oluştu'),
  });

  const updateReviewMutation = useMutation({
    mutationFn: (payload: { reviewId: number; content: string }) =>
      reviewApi.updateReview(payload.reviewId, {
        contentType,
        contentId,
        content: payload.content,
      }),
    onSuccess: () => {
      toast.success('Yorum güncellendi');
      setEditingReviewId(null);
      setEditingText('');
      queryClient.invalidateQueries({ queryKey: ['content-detail', contentType, contentId] });
    },
    onError: () => toast.error('Yorum güncellenirken hata oluştu'),
  });

  const deleteReviewMutation = useMutation({
    mutationFn: (reviewId: number) => reviewApi.deleteReview(reviewId),
    onSuccess: () => {
      toast.success('Yorum silindi');
      setEditingReviewId(null);
      setEditingText('');
      queryClient.invalidateQueries({ queryKey: ['content-detail', contentType, contentId] });
    },
    onError: () => toast.error('Yorum silinirken hata oluştu'),
  });

  const startEditReview = (review: ReviewDTO) => {
    setEditingReviewId(review.id);
    setEditingText(review.content);
  };

  const cancelEditReview = () => {
    setEditingReviewId(null);
    setEditingText('');
  };

  const handleUpdateReview = () => {
    if (editingReviewId == null) return;
    if (editingText.trim().length < 10) {
      toast.error('Lütfen en az 10 karakterlik bir yorum yazın');
      return;
    }

    updateReviewMutation.mutate({
      reviewId: editingReviewId,
      content: editingText.trim(),
    });
  };

  const handleDeleteReview = (reviewId: number) => {
    if (!window.confirm('Bu yorumu silmek istediğinize emin misiniz?')) {
      return;
    }
    deleteReviewMutation.mutate(reviewId);
  };

  const handleRating = () => {
    ratingMutation.mutate({
      contentType,
      contentId,
      score: ratingScore,
    });
  };

  const handleReview = () => {
    if (reviewText.trim().length < 10) {
      toast.error('Lütfen en az 10 karakterlik bir yorum yazın');
      return;
    }

    reviewMutation.mutate({
      contentType,
      contentId,
      content: reviewText,
    });
  };

  const createCustomListMutation = useMutation({
    mutationFn: (payload: CustomListRequest) => customListApi.createList(payload),
    onSuccess: (newList) => {
      toast.success('Özel liste oluşturuldu');
      setCustomLists((prev) => [newList, ...prev]);
      setNewListName('');
      setNewListDescription('');
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Özel liste oluşturulamadı');
    },
  });

  const handleCreateCustomList = () => {
    const trimmedName = newListName.trim();
    if (trimmedName.length < 3) {
      toast.error('Liste adı en az 3 karakter olmalıdır');
      return;
    }
    createCustomListMutation.mutate({
      name: trimmedName,
      description: newListDescription.trim() || undefined,
    });
  };

  const detail: ContentDetail | undefined = useMemo(() => data, [data]);

  const loadCustomLists = async () => {
    if (!detail) return;
    setCustomListsLoading(true);
    setCustomListsError(null);
    try {
      const lists = await customListApi.getMyLists();
      setCustomLists(lists);
    } catch (error: any) {
      setCustomListsError(error.response?.data?.message || 'Özel listeler yüklenemedi.');
    } finally {
      setCustomListsLoading(false);
    }
  };

  useEffect(() => {
    if (isCustomListModalOpen && detail && customLists.length === 0 && !customListsLoading) {
      void loadCustomLists();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isCustomListModalOpen]);

  const handleAddToCustomList = async (listId: number) => {
    if (!detail) return;
    setActiveListActionId(listId);
    try {
      await customListApi.addItem(listId, {
        contentType,
        contentId,
      });
      toast.success('İçerik listeye eklendi');
      setCustomLists((prev) =>
        prev.map((list) =>
          list.id === listId
            ? {
                ...list,
                itemCount: list.itemCount + 1,
                items: [
                  ...(list.items ?? []),
                  {
                    id: detail.id,
                    title: detail.title,
                    coverUrl: detail.coverUrl,
                    type: detail.type,
                    year: detail.year,
                  } as ContentInfo,
                ],
              }
            : list
        )
      );
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Listeye eklenemedi');
    } finally {
      setActiveListActionId(null);
    }
  };

  const handleOpenCustomListModal = () => {
    setCustomListsError(null);
    setIsCustomListModalOpen(true);
  };

  const handleCloseCustomListModal = () => {
    setIsCustomListModalOpen(false);
    setActiveListActionId(null);
  };

  if (isLoading || !detail) {
    return <LoadingSpinner />;
  }

  const reviews = detail.reviews ?? [];
  const isEditing = editingReviewId !== null;

  return (
    <>
      <div className="space-y-8">
      <div className="bg-white rounded-lg shadow p-6 flex flex-col lg:flex-row gap-6">
        <img
          src={detail.coverUrl || detail.backdropUrl || '/placeholder.png'}
          alt={detail.title}
          className="w-full lg:w-64 rounded-lg object-cover"
        />

        <div className="flex-1 space-y-4">
          <div>
            <p className="text-sm text-gray-500">{contentType === 'BOOK' ? 'Kitap' : 'Film'}</p>
            <h1 className="text-3xl font-bold text-gray-900">{detail.title}</h1>
            <p className="text-gray-600">{detail.description || 'Açıklama mevcut değil.'}</p>
          </div>

          <div className="grid grid-cols-2 md:grid-cols-3 gap-4 text-sm">
            {detail.year && (
              <div>
                <p className="text-gray-500">Yıl</p>
                <p className="font-semibold">{detail.year}</p>
              </div>
            )}
            {detail.runtime && (
              <div>
                <p className="text-gray-500">Süre</p>
                <p className="font-semibold">{detail.runtime} dk</p>
              </div>
            )}
            {detail.pageCount && (
              <div>
                <p className="text-gray-500">Sayfa Sayısı</p>
                <p className="font-semibold">{detail.pageCount}</p>
              </div>
            )}
            {detail.genres && detail.genres.length > 0 && (
              <div className="col-span-full">
                <p className="text-gray-500">Türler</p>
                <p className="font-semibold">{detail.genres.join(', ')}</p>
              </div>
            )}
            {detail.authors && detail.authors.length > 0 && (
              <div className="col-span-full">
                <p className="text-gray-500">Yazarlar</p>
                <p className="font-semibold">{detail.authors.join(', ')}</p>
              </div>
            )}
            {detail.directors && detail.directors.length > 0 && (
              <div className="col-span-full">
                <p className="text-gray-500">Yönetmenler</p>
                <p className="font-semibold">{detail.directors.join(', ')}</p>
              </div>
            )}
          </div>

          <div className="flex flex-wrap gap-6 bg-gray-50 rounded-lg p-4">
            <div>
              <p className="text-sm text-gray-500">Platform Puanı</p>
              <p className="text-3xl font-bold">
                {detail.averageRating ? detail.averageRating.toFixed(1) : '-'}
                <span className="text-base text-gray-500"> / 10</span>
              </p>
              <p className="text-xs text-gray-500">{detail.ratingCount} oy</p>
            </div>

            <div>
              <p className="text-sm text-gray-500 mb-2">Senin Puanın</p>
              <div className="flex items-center gap-2">
                <input
                  type="number"
                  min={1}
                  max={10}
                  value={ratingScore}
                  onChange={(e) => setRatingScore(Number(e.target.value))}
                  className="w-20 px-2 py-1 border rounded-md"
                />
                <button
                  onClick={handleRating}
                  className="px-4 py-1 bg-primary-600 text-white rounded-md hover:bg-primary-700"
                  disabled={ratingMutation.isPending}
                >
                  Kaydet
                </button>
              </div>
            </div>

            <div className="space-y-2">
              <div className="flex flex-wrap gap-2">
                {libraryActions.map((action) => (
                  <button
                    key={action.status}
                    onClick={() => libraryMutation.mutate(action.status)}
                    className="px-3 py-1 rounded border border-gray-300 text-sm hover:bg-gray-100"
                  >
                    {action.label}
                  </button>
                ))}
              </div>
              <button
                type="button"
                onClick={handleOpenCustomListModal}
                className="px-3 py-1 rounded border border-primary-200 text-sm text-primary-700 hover:bg-primary-50"
              >
                Özel Listeye Ekle
              </button>
            </div>
          </div>
        </div>
      </div>

      <section id="comments" className="bg-white rounded-lg shadow p-6 space-y-4">
        <h2 className="text-xl font-semibold">Yorumlar</h2>
        <div className="space-y-3">
          {reviews.length === 0 && (
            <p className="text-gray-500">Bu içerik için henüz yorum yapılmamış.</p>
          )}

          {reviews.map((review) => (
            <div key={review.id}>
              {editingReviewId === review.id ? (
                <div className="border rounded-md p-4 space-y-3">
                  <div className="flex items-center justify-between">
                    <p className="font-semibold">{review.user.username}</p>
                    <p className="text-xs text-gray-400">
                      {new Date(review.createdAt).toLocaleDateString('tr-TR')}
                    </p>
                  </div>
                  <textarea
                    value={editingText}
                    onChange={(e) => setEditingText(e.target.value)}
                    rows={4}
                    className="w-full border rounded-md p-3 focus:ring-primary-500 focus:border-primary-500"
                  />
                  <div className="flex justify-end gap-2">
                    <button
                      onClick={cancelEditReview}
                      className="px-3 py-1 text-sm rounded-md border border-gray-300 hover:bg-gray-100"
                      type="button"
                    >
                      Vazgeç
                    </button>
                    <button
                      onClick={handleUpdateReview}
                      disabled={updateReviewMutation.isPending}
                      className="px-4 py-1 text-sm bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
                      type="button"
                    >
                      Kaydet
                    </button>
                  </div>
                </div>
              ) : (
                <ReviewCard
                  review={review}
                  onEdit={startEditReview}
                  onDelete={handleDeleteReview}
                />
              )}
            </div>
          ))}
        </div>

        <div className="border-t pt-4">
          <h3 className="text-lg font-semibold mb-2">Yorum Yaz</h3>
          <textarea
            value={reviewText}
            onChange={(e) => setReviewText(e.target.value)}
            placeholder="Bu içerik hakkında düşüncelerini paylaş..."
            className="w-full border rounded-md p-3 focus:ring-primary-500 focus:border-primary-500 disabled:opacity-50"
            rows={4}
            disabled={isEditing}
          />
          {isEditing && (
            <p className="mt-1 text-xs text-orange-500">
              Lütfen mevcut düzenlemeyi tamamladıktan sonra yeni bir yorum ekleyin.
            </p>
          )}
          <button
            onClick={handleReview}
            disabled={reviewMutation.isPending || isEditing}
            className="mt-2 px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
          >
            Yorum Gönder
          </button>
        </div>
      </section>
      </div>

      {isCustomListModalOpen && (
        <div
          className="fixed inset-0 z-40 flex items-center justify-center bg-black/50 px-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="relative w-full max-w-lg rounded-lg bg-white p-6 shadow-xl">
            <button
              type="button"
              onClick={handleCloseCustomListModal}
              className="absolute right-4 top-4 text-gray-400 hover:text-gray-600"
              aria-label="Kapat"
            >
              ✕
            </button>
            <h3 className="text-lg font-semibold mb-4 text-gray-900">Özel Listeye Ekle</h3>

            {customListsLoading ? (
              <div className="py-10">
                <LoadingSpinner />
              </div>
            ) : (
              <div className="space-y-4">
                {customListsError ? (
                  <div className="space-y-3 text-sm text-red-600">
                    <p>{customListsError}</p>
                    <button
                      type="button"
                      onClick={() => {
                        if (!customListsLoading) {
                          void loadCustomLists();
                        }
                      }}
                      className="inline-flex items-center gap-2 rounded border border-red-200 px-3 py-1 text-red-600 hover:bg-red-50"
                    >
                      Tekrar dene
                    </button>
                  </div>
                ) : customLists.length === 0 ? (
                  <p className="text-sm text-gray-500">
                    Henüz özel listeniz yok. Aşağıdaki formdan yeni bir liste oluşturabilirsiniz.
                  </p>
                ) : (
                  <div className="space-y-3">
                    {customLists.map((list) => {
                      const alreadyInList = !!list.items?.some(
                        (item) => item.id === detail.id && item.type === detail.type
                      );

                      return (
                        <div
                          key={list.id}
                          className="flex items-center justify-between rounded border border-gray-200 p-3"
                        >
                          <div>
                            <p className="font-semibold text-gray-900">{list.name}</p>
                            <p className="text-xs text-gray-500">{list.itemCount} içerik</p>
                          </div>
                          <button
                            type="button"
                            disabled={alreadyInList || activeListActionId === list.id}
                            onClick={() => handleAddToCustomList(list.id)}
                            className={`px-3 py-1 text-sm rounded ${
                              alreadyInList
                                ? 'border border-gray-200 text-gray-400 cursor-not-allowed'
                                : 'border border-primary-200 text-primary-700 hover:bg-primary-50'
                            } disabled:opacity-60`}
                          >
                            {alreadyInList
                              ? 'Eklendi'
                              : activeListActionId === list.id
                              ? 'Ekleniyor...'
                              : 'Listeye Ekle'}
                          </button>
                        </div>
                      );
                    })}
                  </div>
                )}

                <div className="border-t pt-4 space-y-3">
                  <h4 className="text-sm font-semibold text-gray-900">Yeni Özel Liste Oluştur</h4>
                  <input
                    value={newListName}
                    onChange={(e) => setNewListName(e.target.value)}
                    placeholder="Liste adı"
                    className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:ring-primary-500"
                  />
                  <textarea
                    value={newListDescription}
                    onChange={(e) => setNewListDescription(e.target.value)}
                    placeholder="Açıklama (isteğe bağlı)"
                    rows={2}
                    className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:ring-primary-500"
                  />
                  <button
                    type="button"
                    onClick={handleCreateCustomList}
                    disabled={createCustomListMutation.isPending}
                    className="inline-flex items-center justify-center gap-2 rounded bg-primary-600 px-4 py-2 text-sm font-medium text-white hover:bg-primary-700 disabled:opacity-60"
                  >
                    {createCustomListMutation.isPending ? 'Oluşturuluyor...' : 'Liste Oluştur'}
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}
    </>
  );
}

interface ReviewCardProps {
  review: ReviewDTO;
  onEdit: (review: ReviewDTO) => void;
  onDelete: (reviewId: number) => void;
}

function ReviewCard({ review, onEdit, onDelete }: ReviewCardProps) {
  const [isLiked, setIsLiked] = useState(review.isLikedByCurrentUser);
  const [likeCount, setLikeCount] = useState(review.likeCount);
  const [isProcessingLike, setIsProcessingLike] = useState(false);

  const handleToggleLike = async () => {
    if (isProcessingLike) return;
    setIsProcessingLike(true);

    try {
      if (isLiked) {
        await likeApi.unlikeReview(review.id);
        setLikeCount((prev) => Math.max(0, prev - 1));
      } else {
        await likeApi.likeReview(review.id);
        setLikeCount((prev) => prev + 1);
      }
      setIsLiked((prev) => !prev);
    } catch (error) {
      console.error('Yorum beğeni işlemi başarısız oldu', error);
    } finally {
      setIsProcessingLike(false);
    }
  };

  return (
    <article className="border rounded-md p-4 space-y-3">
      <div className="flex items-start justify-between gap-4">
        <div className="flex items-center gap-3">
          <img
            src={review.user.avatarUrl || '/default-avatar.png'}
            alt={review.user.username}
            className="w-10 h-10 rounded-full object-cover border border-gray-200"
          />
          <div>
            <p className="font-semibold">{review.user.username}</p>
            <p className="text-xs text-gray-400">
              {new Date(review.createdAt).toLocaleDateString('tr-TR', {
                year: 'numeric',
                month: 'short',
                day: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
              })}
            </p>
          </div>
        </div>
        {review.isOwnReview && (
          <div className="flex items-center gap-2 text-sm">
            <button
              type="button"
              onClick={() => onEdit(review)}
              className="px-3 py-1 rounded-md border border-gray-300 hover:bg-gray-100"
            >
              Düzenle
            </button>
            <button
              type="button"
              onClick={() => onDelete(review.id)}
              className="px-3 py-1 rounded-md border border-red-200 text-red-600 hover:bg-red-50"
            >
              Sil
            </button>
          </div>
        )}
      </div>

      <p className="text-gray-800 whitespace-pre-line">{review.content}</p>

      <div className="flex flex-wrap items-center gap-4 text-sm text-gray-600">
        <button
          type="button"
          onClick={handleToggleLike}
          disabled={isProcessingLike}
          className={`inline-flex items-center gap-2 rounded-full px-3 py-1 border ${
            isLiked
              ? 'border-primary-200 bg-primary-50 text-primary-600'
              : 'border-gray-200 hover:border-primary-200 hover:text-primary-600'
          } disabled:opacity-50`}
        >
          <span>{isLiked ? '❤️' : '🤍'}</span>
          <span>{likeCount}</span>
        </button>

        {review.isOwnReview ? (
          <span className="text-xs text-gray-400">Bu yorum sana ait</span>
        ) : (
          review.isLikedByCurrentUser && <span className="text-xs text-gray-400">Beğendin</span>
        )}
      </div>
    </article>
  );
}


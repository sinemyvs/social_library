import { useEffect, useRef } from 'react';
import { useInfiniteQuery } from '@tanstack/react-query';
import { feedApi } from '../../api/feed.ts';
import ActivityCard from '../../components/common/ActivityCard.tsx';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';
import type { FeedResponse } from '../../types/index.ts';

export default function HomePage() {
  const {
    data,
    isLoading,
    fetchNextPage,
    hasNextPage,
    isFetchingNextPage,
    status,
  } = useInfiniteQuery({
    queryKey: ['feed'],
    initialPageParam: 0,
    queryFn: ({ pageParam }) =>
      feedApi.getFeed(typeof pageParam === 'number' ? pageParam : 0, 15),
    getNextPageParam: (lastPage) => (lastPage.hasNext ? lastPage.currentPage + 1 : undefined),
  });

  const pages = (data?.pages as FeedResponse[]) ?? [];
  const allActivities = pages.flatMap((page) => page.activities ?? []);
  const observerRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!hasNextPage || isFetchingNextPage) return;
    const target = observerRef.current;
    if (!target) return;

    const observer = new IntersectionObserver(
      (entries) => {
        const entry = entries[0];
        if (entry.isIntersecting && hasNextPage && !isFetchingNextPage) {
          fetchNextPage();
        }
      },
      { rootMargin: '200px' }
    );

    observer.observe(target);
    return () => observer.disconnect();
  }, [fetchNextPage, hasNextPage, isFetchingNextPage]);

  if (isLoading) return <LoadingSpinner />;

  const isEmpty = status === 'success' && allActivities.length === 0;

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold mb-8">Sosyal Akış</h1>

      {isEmpty ? (
        <div className="rounded-2xl border border-dashed border-gray-300 bg-white p-8 text-center text-gray-500">
          Henüz bir aktivite yok. Takip ettiğiniz kişilerin yeni puan ve yorumları burada görünecek.
        </div>
      ) : (
        <div className="space-y-6">
          {allActivities.map((activity) => (
            <ActivityCard key={`${activity.id}-${activity.activityType}`} activity={activity} />
          ))}
        </div>
      )}

      <div ref={observerRef} className="h-1" />

      {hasNextPage && (
        <button
          onClick={() => fetchNextPage()}
          disabled={isFetchingNextPage}
          className="mt-8 w-full py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
        >
          {isFetchingNextPage ? 'Yükleniyor...' : 'Daha Fazla Yükle'}
        </button>
      )}
    </div>
  );
}
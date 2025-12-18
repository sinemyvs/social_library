import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { notificationApi } from '../../api/notification.ts';
import { userApi } from '../../api/user.ts';
import type { NotificationDTO } from '../../types/index.ts';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';
import { Link } from 'react-router-dom';
import { formatDistanceToNow } from 'date-fns';
import { tr } from 'date-fns/locale';
import toast from 'react-hot-toast';

/**
 * Tek bir bildirim kartını gösteren component.
 * Bildirim türüne göre uygun sayfaya yönlendirme yapar ve okundu işaretleme işlemini gerçekleştirir.
 *
 * @param notification - Gösterilecek bildirim verisi
 */
function NotificationCard({ notification }: { notification: NotificationDTO }) {
  const queryClient = useQueryClient();
  
  /**
   * Bildirimi okundu olarak işaretleme mutation'ı.
   * Başarılı olduğunda bildirim listesi ve okunmamış sayısı güncellenir.
   */
  const markAsReadMutation = useMutation({
    mutationFn: () => notificationApi.markAsRead(notification.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notifications'] });
      queryClient.invalidateQueries({ queryKey: ['unread-count'] });
    },
  });

  /**
   * Bildirim kartına tıklandığında çağrılır.
   * Eğer bildirim okunmamışsa, okundu olarak işaretler.
   */
  const handleClick = () => {
    if (!notification.isRead) {
      markAsReadMutation.mutate();
    }
  };

  /**
   * Bildirim türüne göre uygun sayfa linkini döndürür.
   * FOLLOW: Profil sayfası
   * LIKE_REVIEW: Profil sayfası
   * COMMENT: Ana sayfa (feed)
   *
   * @returns Yönlendirilecek sayfa path'i
   */
  const getNotificationLink = () => {
    if (notification.type === 'FOLLOW' && notification.relatedUserId) {
      return `/profile/${notification.relatedUserId}`;
    }
    if (notification.type === 'LIKE_REVIEW' && notification.relatedReviewId) {
      return notification.actorId ? `/profile/${notification.actorId}` : '#';
    }
    if (notification.type === 'COMMENT' && notification.relatedActivityId) {
      return '/';
    }
    return '#';
  };

  return (
    <Link
      to={getNotificationLink()}
      onClick={handleClick}
      className={`block p-4 border-b hover:bg-gray-50 transition ${
        !notification.isRead ? 'bg-blue-50' : ''
      }`}
    >
      <div className="flex items-start gap-3">
        {notification.actorAvatarUrl && (
          <img
            src={notification.actorAvatarUrl || '/default-avatar.png'}
            alt={notification.actorUsername || 'User'}
            className="w-10 h-10 rounded-full object-cover"
          />
        )}
        <div className="flex-1">
          <p className="text-sm text-gray-900">
            {notification.message || `${notification.actorUsername} bildirim oluşturdu`}
          </p>
          <p className="text-xs text-gray-500 mt-1">
            {formatDistanceToNow(new Date(notification.createdAt), {
              addSuffix: true,
              locale: tr,
            })}
          </p>
        </div>
        {!notification.isRead && (
          <div className="w-2 h-2 bg-blue-600 rounded-full"></div>
        )}
      </div>
    </Link>
  );
}

/**
 * Bildirimler sayfası component'i.
 * Kullanıcının tüm bildirimlerini listeler, okundu işaretleme ve tümünü okundu işaretleme işlemlerini yönetir.
 */
export default function NotificationsPage() {
  const queryClient = useQueryClient();

  /**
   * Kullanıcının bildirimlerini getiren query.
   */
  const { data: notifications, isLoading } = useQuery({
    queryKey: ['notifications'],
    queryFn: () => notificationApi.getNotifications(),
  });

  /**
   * Tüm bildirimleri okundu olarak işaretleme mutation'ı.
   * Başarılı olduğunda bildirim listesi ve okunmamış sayısı güncellenir.
   */
  const markAllAsReadMutation = useMutation({
    mutationFn: () => notificationApi.markAllAsRead(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notifications'] });
      queryClient.invalidateQueries({ queryKey: ['unread-count'] });
      toast.success('Tüm bildirimler okundu olarak işaretlendi');
    },
  });

  /**
   * Okunmamış bildirim sayısını hesaplar.
   */
  const unreadCount = notifications?.filter((n) => !n.isRead).length || 0;

  return (
    <div className="max-w-2xl mx-auto">
      <div className="bg-white rounded-lg shadow">
        <div className="p-4 border-b flex items-center justify-between">
          <h1 className="text-2xl font-bold">Bildirimler</h1>
          {unreadCount > 0 && (
            <button
              onClick={() => markAllAsReadMutation.mutate()}
              className="text-sm text-primary-600 hover:text-primary-700"
              disabled={markAllAsReadMutation.isPending}
            >
              {markAllAsReadMutation.isPending ? 'İşleniyor...' : 'Tümünü okundu işaretle'}
            </button>
          )}
        </div>

        {isLoading ? (
          <div className="p-8">
            <LoadingSpinner />
          </div>
        ) : notifications && notifications.length > 0 ? (
          <div>
            {notifications.map((notification) => (
              <NotificationCard key={notification.id} notification={notification} />
            ))}
          </div>
        ) : (
          <div className="p-8 text-center text-gray-500">
            <p>Henüz bildiriminiz yok</p>
          </div>
        )}
      </div>
    </div>
  );
}


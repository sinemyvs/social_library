import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useParams, Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { userApi } from '../../api/user.ts';
import type { UserProfileDTO, UpdateProfileRequest, LibraryEntryDTO } from '../../types/index.ts';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';
import ActivityCard from '../../components/common/ActivityCard.tsx';

const tabs = [
  { label: 'Okudum / İzledim', status: 'READ' },
  { label: 'Okunacak / İzlenecek', status: 'TO_READ' },
];

export default function ProfilePage() {
  const { userId } = useParams();
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState<'READ' | 'TO_READ'>('READ');
  const [bio, setBio] = useState('');
  const [avatarUrl, setAvatarUrl] = useState('');

  const fetchProfile = () =>
    userId ? userApi.getProfileById(Number(userId)) : userApi.getCurrentProfile();

  const {
    data: profile,
    isLoading,
  } = useQuery<UserProfileDTO>({
    queryKey: ['user-profile', userId ?? 'me'] as const,
    queryFn: fetchProfile,
  });

  useEffect(() => {
    if (profile) {
      setBio(profile.bio || '');
      setAvatarUrl(profile.avatarUrl || '');
    }
  }, [profile]);

  const followMutation = useMutation({
    mutationFn: () => {
      if (!profile) return Promise.resolve();
      return profile.isFollowing ? userApi.unfollowUser(profile.id) : userApi.followUser(profile.id);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['user-profile', userId || 'me'] });
    },
  });

  const profileUpdateMutation = useMutation({
    mutationFn: (payload: UpdateProfileRequest) => userApi.updateProfile(payload),
    onSuccess: () => {
      toast.success('Profil güncellendi');
      queryClient.invalidateQueries({ queryKey: ['user-profile', userId || 'me'] });
    },
    onError: () => toast.error('Profil güncellenemedi'),
  });

  if (isLoading || !profile) {
    return <LoadingSpinner />;
  }

  const libraryEntries: Record<'READ' | 'TO_READ', LibraryEntryDTO[]> = {
    READ: profile.libraryEntries.filter((entry) => entry.status === 'READ'),
    TO_READ: profile.libraryEntries.filter((entry) => entry.status === 'TO_READ'),
  };

  const handleProfileUpdate = () => {
    profileUpdateMutation.mutate({ bio, avatarUrl });
  };

  return (
    <div className="space-y-8">
      <section className="bg-white rounded-lg shadow p-6 flex flex-col md:flex-row gap-6">
        <img
          src={profile.isOwnProfile ? (avatarUrl || profile.avatarUrl || '/default-avatar.png') : (profile.avatarUrl || '/default-avatar.png')}
          alt={profile.username}
          className="w-32 h-32 rounded-full object-cover border-2 border-gray-200"
          onError={(e) => {
            (e.target as HTMLImageElement).src = '/default-avatar.png';
          }}
        />

        <div className="flex-1 space-y-4">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div>
              <h1 className="text-3xl font-bold">{profile.username}</h1>
              <p className="text-gray-500">{profile.email}</p>
            </div>

            {!profile.isOwnProfile ? (
              <button
                onClick={() => followMutation.mutate()}
                className={`px-4 py-2 rounded-md ${
                  profile.isFollowing ? 'bg-gray-200 text-gray-700' : 'bg-primary-600 text-white'
                }`}
              >
                {profile.isFollowing ? 'Takipten Çık' : 'Takip Et'}
              </button>
            ) : null}
          </div>

          <div className="flex gap-4 text-sm">
            <Link
              to={`/followers/${profile.id}`}
              className="hover:text-primary-600 transition cursor-pointer"
            >
              <p className="text-gray-500">Takipçiler</p>
              <p className="font-semibold">{profile.followerCount}</p>
            </Link>
            <Link
              to={`/followers/${profile.id}?tab=following`}
              className="hover:text-primary-600 transition cursor-pointer"
            >
              <p className="text-gray-500">Takip Ettikleri</p>
              <p className="font-semibold">{profile.followingCount}</p>
            </Link>
          </div>

          {profile.isOwnProfile ? (
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Profil Fotoğrafı (Avatar URL)
                </label>
                <div className="bg-blue-50 border border-blue-200 rounded-md p-3 mb-3">
                  <p className="text-xs text-blue-800 font-medium mb-1">💡 Nasıl Avatar Eklerim?</p>
                  <ul className="text-xs text-blue-700 space-y-1 list-disc list-inside">
                    <li>İnternette bir görsel bulun (ör: Google'da "profil fotoğrafı" arayın)</li>
                    <li>Görsele sağ tıklayıp "Görsel adresini kopyala" seçin</li>
                    <li>Veya imgur.com, unsplash.com gibi sitelerden görsel yükleyip linkini alın</li>
                    <li>Linki aşağıdaki kutuya yapıştırın</li>
                  </ul>
                </div>
                <div className="flex gap-4 items-start">
                  <div className="flex-1">
                    <input
                      type="url"
                      value={avatarUrl}
                      onChange={(e) => setAvatarUrl(e.target.value)}
                      placeholder="https://example.com/avatar.jpg"
                      className="w-full border rounded-md px-3 py-2 focus:ring-primary-500 focus:border-primary-500"
                    />
                    <p className="mt-1 text-xs text-gray-400">
                      Örnek: https://i.imgur.com/abc123.jpg veya https://images.unsplash.com/photo-...
                    </p>
                  </div>
                  <div className="flex flex-col items-center">
                    <p className="text-xs text-gray-500 mb-1">Önizleme:</p>
                    <img
                      src={avatarUrl || '/default-avatar.png'}
                      alt="Avatar önizleme"
                      className="w-16 h-16 rounded-full object-cover border-2 border-gray-200"
                      onError={(e) => {
                        (e.target as HTMLImageElement).src = '/default-avatar.png';
                      }}
                    />
                  </div>
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Biyografi</label>
                <textarea
                  value={bio}
                  onChange={(e) => setBio(e.target.value)}
                  placeholder="Kendiniz hakkında kısa bir açıklama yazın..."
                  className="mt-1 w-full border rounded-md px-3 py-2 focus:ring-primary-500 focus:border-primary-500"
                  rows={3}
                />
              </div>
              <button
                onClick={handleProfileUpdate}
                className="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
                disabled={profileUpdateMutation.isPending}
              >
                {profileUpdateMutation.isPending ? 'Güncelleniyor...' : 'Profili Güncelle'}
              </button>
            </div>
          ) : (
            <p className="text-gray-700">{profile.bio || 'Henüz biyografi eklenmemiş.'}</p>
          )}
        </div>
      </section>

      <section className="bg-white rounded-lg shadow p-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-semibold">Kütüphane</h2>
          <div className="flex gap-2">
            {tabs.map((tab) => (
              <button
                key={tab.status}
                className={`px-3 py-1 rounded-md text-sm ${
                  activeTab === tab.status ? 'bg-primary-100 text-primary-700' : 'bg-gray-100 text-gray-600'
                }`}
                onClick={() => setActiveTab(tab.status as 'READ' | 'TO_READ')}
              >
                {tab.label}
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {libraryEntries[activeTab].length === 0 ? (
            <p className="text-gray-500">Bu listede içerik bulunmuyor.</p>
          ) : (
            libraryEntries[activeTab].map((entry) => (
              <div key={entry.id} className="border rounded-lg p-4 flex gap-3">
                <img
                  src={entry.content.coverUrl || '/placeholder.png'}
                  alt={entry.content.title}
                  className="w-16 h-24 object-cover rounded"
                />
                <div>
                  <p className="font-semibold">{entry.content.title}</p>
                  <p className="text-xs text-gray-500">{entry.content.year}</p>
                  <p className="text-xs text-gray-400 mt-1">
                    {new Date(entry.createdAt).toLocaleDateString('tr-TR')}
                  </p>
                </div>
              </div>
            ))
          )}
        </div>
      </section>

      <section className="bg-white rounded-lg shadow p-6">
        <h2 className="text-xl font-semibold mb-4">Özel Listeler</h2>
        {profile.customLists.length === 0 ? (
          <p className="text-gray-500">Henüz özel liste oluşturulmamış.</p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {profile.customLists.map((list) => (
              <div key={list.id} className="border rounded-lg p-4">
                <p className="font-semibold">{list.name}</p>
                <p className="text-sm text-gray-500">{list.description || 'Açıklama yok'}</p>
                <p className="text-xs text-gray-400 mt-2">{list.itemCount} içerik</p>
                <div className="mt-3 flex flex-wrap gap-2">
                  {list.items.slice(0, 4).map((item) => (
                    <span
                      key={`${list.id}-${item.id}`}
                      className="px-2 py-1 text-xs bg-gray-100 rounded-full"
                    >
                      {item.title}
                    </span>
                  ))}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="bg-white rounded-lg shadow p-6">
        <h2 className="text-xl font-semibold mb-4">Son Aktiviteler</h2>
        <div className="space-y-4">
          {profile.recentActivities.length === 0 ? (
            <p className="text-gray-500">Henüz aktivite bulunmuyor.</p>
          ) : (
            profile.recentActivities.map((activity) => (
              <ActivityCard key={activity.id} activity={activity} />
            ))
          )}
        </div>
      </section>
    </div>
  );
}


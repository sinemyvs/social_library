import React from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { userApi } from '../../api/user.ts';
import type { UserProfileDTO } from '../../types/index.ts';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';
import { Link } from 'react-router-dom';

function UserCard({ user }: { user: UserProfileDTO }) {
  return (
    <Link
      to={`/profile/${user.id}`}
      className="bg-white rounded-lg shadow hover:shadow-lg transition p-4 flex items-center gap-4"
    >
      <img
        src={user.avatarUrl || '/default-avatar.png'}
        alt={user.username}
        className="w-16 h-16 rounded-full object-cover"
      />
      <div className="flex-1">
        <h3 className="font-semibold text-gray-900">{user.username}</h3>
        {user.bio && <p className="text-sm text-gray-500 line-clamp-2">{user.bio}</p>}
        <div className="flex gap-4 mt-2 text-xs text-gray-500">
          <span>{user.followerCount || 0} takipçi</span>
          <span>{user.followingCount || 0} takip</span>
        </div>
      </div>
    </Link>
  );
}

export default function FollowersPage() {
  const { userId } = useParams<{ userId: string }>();
  const [activeTab, setActiveTab] = React.useState<'followers' | 'following'>('followers');
  
  // URL'den tab parametresini oku (opsiyonel)
  React.useEffect(() => {
    const urlParams = new URLSearchParams(window.location.search);
    const tab = urlParams.get('tab');
    if (tab === 'following') {
      setActiveTab('following');
    }
  }, []);

  const { data: followers, isLoading: followersLoading } = useQuery({
    queryKey: ['followers', userId],
    queryFn: () => userApi.getFollowers(Number(userId)),
    enabled: !!userId && activeTab === 'followers',
  });

  const { data: following, isLoading: followingLoading } = useQuery({
    queryKey: ['following', userId],
    queryFn: () => userApi.getFollowing(Number(userId)),
    enabled: !!userId && activeTab === 'following',
  });

  if (!userId) {
    return <div className="p-8 text-center text-gray-500">Kullanıcı bulunamadı</div>;
  }

  return (
    <div className="max-w-2xl mx-auto">
      <div className="bg-white rounded-lg shadow">
        <div className="p-4 border-b">
          <h1 className="text-2xl font-bold mb-4">Takipçiler & Takip Edilenler</h1>
          
          {/* Tabs */}
          <div className="flex gap-2">
            <button
              type="button"
              onClick={() => setActiveTab('followers')}
              className={`px-4 py-2 font-medium transition ${
                activeTab === 'followers'
                  ? 'text-primary-600 border-b-2 border-primary-600'
                  : 'text-gray-500 hover:text-gray-700'
              }`}
            >
              Takipçiler
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('following')}
              className={`px-4 py-2 font-medium transition ${
                activeTab === 'following'
                  ? 'text-primary-600 border-b-2 border-primary-600'
                  : 'text-gray-500 hover:text-gray-700'
              }`}
            >
              Takip Edilenler
            </button>
          </div>
        </div>

        <div className="p-4">
          {activeTab === 'followers' ? (
            <>
              {followersLoading ? (
                <LoadingSpinner />
              ) : followers && followers.length > 0 ? (
                <div className="space-y-3">
                  {followers.map((user) => (
                    <UserCard key={user.id} user={user} />
                  ))}
                </div>
              ) : (
                <div className="text-center text-gray-500 py-8">
                  <p>Henüz takipçiniz yok</p>
                </div>
              )}
            </>
          ) : (
            <>
              {followingLoading ? (
                <LoadingSpinner />
              ) : following && following.length > 0 ? (
                <div className="space-y-3">
                  {following.map((user) => (
                    <UserCard key={user.id} user={user} />
                  ))}
                </div>
              ) : (
                <div className="text-center text-gray-500 py-8">
                  <p>Henüz kimseyi takip etmiyorsunuz</p>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}


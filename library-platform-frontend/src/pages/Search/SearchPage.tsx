import { useMemo, useState } from 'react';
import type { FormEvent } from 'react';
import { useQuery } from '@tanstack/react-query';
import { contentApi } from '../../api/content.ts';
import { userApi } from '../../api/user.ts';
import type { ContentInfo, UserProfileDTO } from '../../types/index.ts';
import LoadingSpinner from '../../components/common/LoadingSpinner.tsx';
import { Link } from 'react-router-dom';

const contentTypes = [
  { label: 'Hepsi', value: undefined },
  { label: 'Kitaplar', value: 'BOOK' },
  { label: 'Filmler', value: 'MOVIE' },
];

function ContentCard({ item }: { item: ContentInfo }) {
  return (
    <Link
      to={`/${item.type.toLowerCase()}/${item.id}`}
      className="bg-white rounded-lg shadow hover:shadow-lg transition p-4 flex flex-col"
    >
      <img
        src={item.coverUrl || '/placeholder.png'}
        alt={item.title}
        className="w-full h-48 object-cover rounded mb-3"
      />
      <h3 className="font-semibold text-gray-900">{item.title}</h3>
      <p className="text-sm text-gray-500">{item.year || 'Bilinmiyor'}</p>
      <span className="mt-auto text-xs font-medium px-2 py-1 rounded bg-primary-50 text-primary-600 inline-block">
        {item.type === 'BOOK' ? 'Kitap' : 'Film'}
      </span>
    </Link>
  );
}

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

export default function SearchPage() {
  const [activeTab, setActiveTab] = useState<'content' | 'users'>('content');
  const [query, setQuery] = useState('');
  const [type, setType] = useState<string | undefined>(undefined);
  const [genre, setGenre] = useState('');
  const [year, setYear] = useState('');
  const [minRating, setMinRating] = useState('');

  const { data: searchResults, isFetching: searchLoading, refetch: refetchSearch } = useQuery({
    queryKey: ['search', query, type],
    queryFn: () => contentApi.search(query, type, 0, 24),
    enabled: false,
  });

  const { data: userSearchResults, isFetching: userSearchLoading, refetch: refetchUserSearch } = useQuery({
    queryKey: ['user-search', query],
    queryFn: () => userApi.searchUsers(query, 0, 24),
    enabled: false,
  });

  // Filmler için en yüksek puanlılar
  const { data: topRatedMovies, isLoading: topRatedMoviesLoading } = useQuery({
    queryKey: ['top-rated-movies'],
    queryFn: () => contentApi.getTopRated('MOVIE', 0, 10),
  });

  // Kitaplar için en yüksek puanlılar
  const { data: topRatedBooks, isLoading: topRatedBooksLoading } = useQuery({
    queryKey: ['top-rated-books'],
    queryFn: () => contentApi.getTopRated('BOOK', 0, 10),
  });

  // Filmler için popüler içerikler
  const { data: popularMovies, isLoading: popularMoviesLoading } = useQuery({
    queryKey: ['popular-movies'],
    queryFn: () => contentApi.getPopular('MOVIE', 0, 10),
  });

  // Kitaplar için popüler içerikler
  const { data: popularBooks, isLoading: popularBooksLoading } = useQuery({
    queryKey: ['popular-books'],
    queryFn: () => contentApi.getPopular('BOOK', 0, 10),
  });

  const { data: filtered, isFetching: filterLoading, refetch: refetchFilter } = useQuery({
    queryKey: ['filter', type, genre, year, minRating],
    queryFn: () =>
      contentApi.filterContent({
        type,
        genre: genre || undefined,
        year: year ? Number(year) : undefined,
        minRating: minRating ? Number(minRating) : undefined,
      }),
    enabled: false,
  });

  const handleSearch = (event: FormEvent) => {
    event.preventDefault();
    if (query.trim().length === 0) return;
    if (activeTab === 'content') {
      refetchSearch();
    } else {
      refetchUserSearch();
    }
  };

  const handleFilter = (event: FormEvent) => {
    event.preventDefault();
    refetchFilter();
  };

  const results = useMemo(() => searchResults?.results ?? [], [searchResults]);
  const userResults = useMemo(() => userSearchResults ?? [], [userSearchResults]);

  return (
    <div className="space-y-10">
      <section className="bg-white p-6 rounded-lg shadow">
        <h1 className="text-2xl font-bold mb-4">Arama & Keşfet</h1>
        
        {/* Tabs */}
        <div className="flex gap-2 mb-4 border-b">
          <button
            type="button"
            onClick={() => setActiveTab('content')}
            className={`px-4 py-2 font-medium transition ${
              activeTab === 'content'
                ? 'text-primary-600 border-b-2 border-primary-600'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            İçerik
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('users')}
            className={`px-4 py-2 font-medium transition ${
              activeTab === 'users'
                ? 'text-primary-600 border-b-2 border-primary-600'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            Kullanıcılar
          </button>
        </div>

        <form onSubmit={handleSearch} className="space-y-4">
          <div className="flex flex-col md:flex-row gap-4">
            <input
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder={activeTab === 'content' ? 'Kitap veya film adı girin...' : 'Kullanıcı adı girin...'}
              className="flex-1 px-4 py-2 border rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
            {activeTab === 'content' && (
              <select
                value={type || ''}
                onChange={(e) => setType(e.target.value || undefined)}
                className="px-4 py-2 border rounded-md focus:ring-primary-500 focus:border-primary-500"
              >
                {contentTypes.map((option) => (
                  <option key={option.label} value={option.value || ''}>
                    {option.label}
                  </option>
                ))}
              </select>
            )}
            <button
              type="submit"
              className="px-6 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
            >
              Ara
            </button>
          </div>
        </form>

        {activeTab === 'content' ? (
          <>
            {searchLoading ? (
              <LoadingSpinner />
            ) : results.length > 0 ? (
              <div className="mt-6 grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
                {results.map((item) => (
                  <ContentCard key={`${item.type}-${item.id}`} item={item} />
                ))}
              </div>
            ) : (
              query && <p className="mt-4 text-gray-500">Sonuç bulunamadı. Farklı bir arama deneyin.</p>
            )}
          </>
        ) : (
          <>
            {userSearchLoading ? (
              <LoadingSpinner />
            ) : userResults.length > 0 ? (
              <div className="mt-6 grid grid-cols-1 md:grid-cols-2 gap-4">
                {userResults.map((user) => (
                  <UserCard key={user.id} user={user} />
                ))}
              </div>
            ) : (
              query && <p className="mt-4 text-gray-500">Kullanıcı bulunamadı. Farklı bir arama deneyin.</p>
            )}
          </>
        )}
      </section>

      <section className="bg-white p-6 rounded-lg shadow">
        <h2 className="text-xl font-semibold mb-4">Gelişmiş Filtreleme</h2>
        <form onSubmit={handleFilter} className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <input
            value={genre}
            onChange={(e) => setGenre(e.target.value)}
            placeholder="Tür (örn: Drama)"
            className="px-4 py-2 border rounded-md"
          />
          <input
            value={year}
            onChange={(e) => setYear(e.target.value)}
            placeholder="Yıl"
            className="px-4 py-2 border rounded-md"
          />
          <input
            value={minRating}
            onChange={(e) => setMinRating(e.target.value)}
            placeholder="Min Puan (1-10)"
            className="px-4 py-2 border rounded-md"
          />
          <button
            type="submit"
            className="px-6 py-2 bg-gray-900 text-white rounded-md hover:bg-gray-800"
          >
            Filtrele
          </button>
        </form>

        {filterLoading ? (
          <LoadingSpinner />
        ) : filtered?.results && filtered.results.length > 0 ? (
          <div className="mt-6 grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
            {filtered.results.map((item) => (
              <ContentCard key={`filter-${item.type}-${item.id}`} item={item} />
            ))}
          </div>
        ) : (
          filtered && <p className="mt-4 text-gray-500">Filtre kriterlerine uygun içerik bulunamadı.</p>
        )}
      </section>

      <section className="bg-white p-6 rounded-lg shadow">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-semibold">En Yüksek Puanlı Filmler</h2>
          <span className="text-sm text-gray-500">Top 10</span>
        </div>
        {topRatedMoviesLoading ? (
          <LoadingSpinner />
        ) : topRatedMovies?.results && topRatedMovies.results.length > 0 ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-4">
            {topRatedMovies.results.map((item) => (
              <ContentCard key={`top-movie-${item.id}`} item={item} />
            ))}
          </div>
        ) : (
          <p className="text-gray-500">Henüz yüksek puanlı film bulunmuyor.</p>
        )}
      </section>

      <section className="bg-white p-6 rounded-lg shadow">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-semibold">En Yüksek Puanlı Kitaplar</h2>
          <span className="text-sm text-gray-500">Top 10</span>
        </div>
        {topRatedBooksLoading ? (
          <LoadingSpinner />
        ) : topRatedBooks?.results && topRatedBooks.results.length > 0 ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-4">
            {topRatedBooks.results.map((item) => (
              <ContentCard key={`top-book-${item.id}`} item={item} />
            ))}
          </div>
        ) : (
          <p className="text-gray-500">Henüz yüksek puanlı kitap bulunmuyor.</p>
        )}
      </section>

      <section className="bg-white p-6 rounded-lg shadow">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-semibold">En Popüler Filmler</h2>
          <span className="text-sm text-gray-500">Top 10</span>
        </div>
        {popularMoviesLoading ? (
          <LoadingSpinner />
        ) : popularMovies?.results && popularMovies.results.length > 0 ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-4">
            {popularMovies.results.map((item) => (
              <ContentCard key={`popular-movie-${item.id}`} item={item} />
            ))}
          </div>
        ) : (
          <p className="text-gray-500">Henüz popüler film bulunmuyor.</p>
        )}
      </section>

      <section className="bg-white p-6 rounded-lg shadow">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-semibold">En Popüler Kitaplar</h2>
          <span className="text-sm text-gray-500">Top 10</span>
        </div>
        {popularBooksLoading ? (
          <LoadingSpinner />
        ) : popularBooks?.results && popularBooks.results.length > 0 ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-4">
            {popularBooks.results.map((item) => (
              <ContentCard key={`popular-book-${item.id}`} item={item} />
            ))}
          </div>
        ) : (
          <p className="text-gray-500">Henüz popüler kitap bulunmuyor.</p>
        )}
      </section>
    </div>
  );
}


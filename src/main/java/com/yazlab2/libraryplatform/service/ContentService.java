package com.yazlab2.libraryplatform.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazlab2.libraryplatform.client.GoogleBooksApiClient;
import com.yazlab2.libraryplatform.client.TmdbApiClient;
import com.yazlab2.libraryplatform.dto.ContentDetailDTO;
import com.yazlab2.libraryplatform.dto.ContentInfoDTO;
import com.yazlab2.libraryplatform.dto.SearchResponseDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final BookRepository bookRepository;
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final ReviewRepository reviewRepository;
    private final LibraryEntryRepository libraryEntryRepository;
    private final CustomListItemRepository customListItemRepository;
    private final TmdbApiClient tmdbApiClient;
    private final GoogleBooksApiClient googleBooksApiClient;
    private final UserService userService;
    private final ReviewService reviewService;

    public SearchResponseDTO search(String query, String type, int page, int size) {
        List<ContentInfoDTO> results = new ArrayList<>();
        
        // Tip parametresini normalize et (boş string veya whitespace'i null yap)
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }

        if (type == null || "BOOK".equals(type)) {
            // Önce veritabanında ara
            List<Book> books = bookRepository.searchByTitle(query);
            for (Book book : books) {
                results.add(convertBookToContentInfo(book));
            }

            // Yeterli sonuç yoksa, harici API'lerde ara
            if (results.size() < size) {
                try {
                    JsonNode googleResults = googleBooksApiClient.searchBooks(query);
                    if (googleResults != null && googleResults.has("items")) {
                        for (JsonNode item : googleResults.get("items")) {
                            if (results.size() >= size * 2) break;
                            Book book = saveBookFromGoogleBooks(item);
                            if (book != null) {
                                results.add(convertBookToContentInfo(book));
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error searching Google Books: " + e.getMessage());
                }
            }
        }

        if (type == null || "MOVIE".equals(type)) {
            // Önce veritabanında ara
            List<Movie> movies = movieRepository.searchByTitle(query);
            for (Movie movie : movies) {
                results.add(convertMovieToContentInfo(movie));
            }

            // Yeterli sonuç yoksa, TMDb'de ara
            if (results.size() < size) {
                try {
                    JsonNode tmdbResults = tmdbApiClient.searchMovies(query);
                    if (tmdbResults != null && tmdbResults.has("results")) {
                        for (JsonNode result : tmdbResults.get("results")) {
                            if (results.size() >= size * 2) break;
                            Movie movie = saveMovieFromTmdb(result);
                            if (movie != null) {
                                results.add(convertMovieToContentInfo(movie));
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error searching TMDb: " + e.getMessage());
                }
            }
        }

        // Sonuçları sayfalara böl
        int start = page * size;
        int end = Math.min(start + size, results.size());
        List<ContentInfoDTO> paginatedResults = results.subList(start, end);

        SearchResponseDTO response = new SearchResponseDTO();
        response.setResults(paginatedResults);
        response.setCurrentPage(page);
        response.setTotalPages((int) Math.ceil((double) results.size() / size));
        response.setTotalElements(results.size());
        response.setHasNext(end < results.size());
        response.setHasPrevious(page > 0);

        return response;
    }

    @Transactional(readOnly = true)
    public ContentDetailDTO getBookDetails(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", bookId));

        Long currentUserId = userService.getCurrentUserId();
        
        ContentDetailDTO dto = new ContentDetailDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setType("BOOK");
        dto.setDescription(book.getDescription());
        dto.setCoverUrl(book.getCoverUrl());
        dto.setYear(book.getPublishedYear());
        dto.setPageCount(book.getPageCount());
        dto.setPublisher(book.getPublisher());
        dto.setIsbn(book.getIsbn());
        dto.setAuthors(book.getAuthors());
        dto.setGenres(book.getGenres());

        // Ortalama puanı hesapla
        Double avgRating = ratingRepository.getAverageRatingByBookId(bookId);
        Long ratingCount = ratingRepository.countByBookId(bookId);
        dto.setAverageRating(avgRating);
        dto.setRatingCount(ratingCount);

        // Kullanıcının puanını al
        ratingRepository.findByUserIdAndBookId(currentUserId, bookId)
                .ifPresent(rating -> dto.setUserRating(rating.getScore()));

        // Kullanıcının kütüphane durumunu al
        libraryEntryRepository.findByUserIdAndBookIdAndStatus(currentUserId, bookId, LibraryEntry.LibraryStatus.READ)
                .ifPresent(entry -> dto.setUserLibraryStatus("READ"));
        if (dto.getUserLibraryStatus() == null) {
            libraryEntryRepository.findByUserIdAndBookIdAndStatus(currentUserId, bookId, LibraryEntry.LibraryStatus.TO_READ)
                    .ifPresent(entry -> dto.setUserLibraryStatus("TO_READ"));
        }

        // Herhangi bir özel listede olup olmadığını kontrol et
        dto.setIsInAnyCustomList(!customListItemRepository.findAll().stream()
                .filter(item -> item.getBook() != null && item.getBook().getId().equals(bookId))
                .collect(Collectors.toList()).isEmpty());

        dto.setReviews(reviewService.getContentReviews("BOOK", bookId, currentUserId));

        return dto;
    }

    @Transactional(readOnly = true)
    public ContentDetailDTO getMovieDetails(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", movieId));

        Long currentUserId = userService.getCurrentUserId();

        ContentDetailDTO dto = new ContentDetailDTO();
        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setType("MOVIE");
        dto.setDescription(movie.getDescription());
        dto.setCoverUrl(movie.getPosterUrl());
        dto.setBackdropUrl(movie.getBackdropUrl());
        dto.setYear(movie.getReleaseYear());
        dto.setReleaseDate(movie.getReleaseDate());
        dto.setRuntime(movie.getRuntime());
        dto.setDirectors(movie.getDirectors());
        dto.setCast(movie.getCast());
        dto.setGenres(movie.getGenres());

        // Ortalama puanı hesapla
        Double avgRating = ratingRepository.getAverageRatingByMovieId(movieId);
        Long ratingCount = ratingRepository.countByMovieId(movieId);
        dto.setAverageRating(avgRating);
        dto.setRatingCount(ratingCount);

        // Kullanıcının puanını al
        ratingRepository.findByUserIdAndMovieId(currentUserId, movieId)
                .ifPresent(rating -> dto.setUserRating(rating.getScore()));

        // Kullanıcının kütüphane durumunu al
        libraryEntryRepository.findByUserIdAndMovieIdAndStatus(currentUserId, movieId, LibraryEntry.LibraryStatus.READ)
                .ifPresent(entry -> dto.setUserLibraryStatus("READ"));
        if (dto.getUserLibraryStatus() == null) {
            libraryEntryRepository.findByUserIdAndMovieIdAndStatus(currentUserId, movieId, LibraryEntry.LibraryStatus.TO_READ)
                    .ifPresent(entry -> dto.setUserLibraryStatus("TO_READ"));
        }

        // Herhangi bir özel listede olup olmadığını kontrol et
        dto.setIsInAnyCustomList(!customListItemRepository.findAll().stream()
                .filter(item -> item.getMovie() != null && item.getMovie().getId().equals(movieId))
                .collect(Collectors.toList()).isEmpty());

        dto.setReviews(reviewService.getContentReviews("MOVIE", movieId, currentUserId));

        return dto;
    }

    @Transactional(readOnly = true)
    public SearchResponseDTO getTopRated(String type, int page, int size) {
        List<ContentInfoDTO> results = new ArrayList<>();
        
        // Tip parametresini normalize et (boş string veya whitespace'i null yap)
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }

        if (type == null || "BOOK".equals(type)) {
            List<Book> books = bookRepository.findAll();
            for (Book book : books) {
                Double avgRating = ratingRepository.getAverageRatingByBookId(book.getId());
                // En az bir puanı olan tüm kitapları dahil et
                if (avgRating != null) {
                    results.add(convertBookToContentInfo(book));
                }
            }
        }

        if (type == null || "MOVIE".equals(type)) {
            List<Movie> movies = movieRepository.findAll();
            for (Movie movie : movies) {
                Double avgRating = ratingRepository.getAverageRatingByMovieId(movie.getId());
                // En az bir puanı olan tüm filmleri dahil et
                if (avgRating != null) {
                    results.add(convertMovieToContentInfo(movie));
                }
            }
        }

        // Ortalama puana göre azalan sırada sırala
        java.util.Map<Long, Double> ratingMap = new java.util.HashMap<>();
        for (ContentInfoDTO item : results) {
            Double avgRating = null;
            if ("BOOK".equals(item.getType())) {
                avgRating = ratingRepository.getAverageRatingByBookId(item.getId());
            } else if ("MOVIE".equals(item.getType())) {
                avgRating = ratingRepository.getAverageRatingByMovieId(item.getId());
            }
            ratingMap.put(item.getId(), avgRating != null ? avgRating : 0.0);
        }
        
        results.sort((a, b) -> {
            Double ratingA = ratingMap.getOrDefault(a.getId(), 0.0);
            Double ratingB = ratingMap.getOrDefault(b.getId(), 0.0);
            return Double.compare(ratingB, ratingA); // Azalan sıra
        });

        return paginateResults(results, page, size);
    }

    @Transactional(readOnly = true)
    public SearchResponseDTO getPopular(String type, int page, int size) {
        List<ContentInfoDTO> results = new ArrayList<>();
        
        // Tip parametresini normalize et (boş string veya whitespace'i null yap)
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }

        if (type == null || "BOOK".equals(type)) {
            List<Book> books = bookRepository.findAll();
            for (Book book : books) {
                // Popülerliği hesapla: yorum sayısı + kütüphane giriş sayısı
                long reviewCount = reviewRepository.countByBookId(book.getId());
                long libraryCount = libraryEntryRepository.countByBookId(book.getId());
                long popularityScore = reviewCount + libraryCount;
                
                if (popularityScore > 0) {
                    ContentInfoDTO contentInfo = convertBookToContentInfo(book);
                    results.add(contentInfo);
                }
            }
        }

        if (type == null || "MOVIE".equals(type)) {
            List<Movie> movies = movieRepository.findAll();
            for (Movie movie : movies) {
                // Popülerliği hesapla: yorum sayısı + kütüphane giriş sayısı
                long reviewCount = reviewRepository.countByMovieId(movie.getId());
                long libraryCount = libraryEntryRepository.countByMovieId(movie.getId());
                long popularityScore = reviewCount + libraryCount;
                
                if (popularityScore > 0) {
                    ContentInfoDTO contentInfo = convertMovieToContentInfo(movie);
                    results.add(contentInfo);
                }
            }
        }

        // Popülerlik skoruna göre (yorum sayısı + kütüphane giriş sayısı) azalan sırada sırala
        java.util.Map<Long, Long> popularityMap = new java.util.HashMap<>();
        for (ContentInfoDTO item : results) {
            long reviewCount = 0;
            long libraryCount = 0;
            if ("BOOK".equals(item.getType())) {
                reviewCount = reviewRepository.countByBookId(item.getId());
                libraryCount = libraryEntryRepository.countByBookId(item.getId());
            } else if ("MOVIE".equals(item.getType())) {
                reviewCount = reviewRepository.countByMovieId(item.getId());
                libraryCount = libraryEntryRepository.countByMovieId(item.getId());
            }
            popularityMap.put(item.getId(), reviewCount + libraryCount);
        }
        
        // Popülerlik skoruna göre sırala
        results.sort((a, b) -> {
            long scoreA = popularityMap.getOrDefault(a.getId(), 0L);
            long scoreB = popularityMap.getOrDefault(b.getId(), 0L);
            return Long.compare(scoreB, scoreA); // Azalan sıra
        });

        return paginateResults(results, page, size);
    }

    @Transactional(readOnly = true)
    public SearchResponseDTO filterContent(String type, String genre, Integer year, 
                                          Integer minYear, Integer maxYear, Double minRating, 
                                          int page, int size) {
        List<ContentInfoDTO> results = new ArrayList<>();
        
        // Tip parametresini normalize et (boş string veya whitespace'i null yap)
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        if (genre != null && genre.trim().isEmpty()) {
            genre = null;
        }

        if (type == null || "BOOK".equals(type)) {
            List<Book> books = new ArrayList<>();
            if (genre != null) {
                books = bookRepository.findByGenre(genre);
            } else {
                books = bookRepository.findAll();
            }

            for (Book book : books) {
                if (year != null && !year.equals(book.getPublishedYear())) continue;
                if (minYear != null && book.getPublishedYear() != null && book.getPublishedYear() < minYear) continue;
                if (maxYear != null && book.getPublishedYear() != null && book.getPublishedYear() > maxYear) continue;
                if (minRating != null) {
                    Double avgRating = ratingRepository.getAverageRatingByBookId(book.getId());
                    if (avgRating == null || avgRating < minRating) continue;
                }
                results.add(convertBookToContentInfo(book));
            }
        }

        if (type == null || "MOVIE".equals(type)) {
            List<Movie> movies = new ArrayList<>();
            if (genre != null) {
                movies = movieRepository.findByGenre(genre);
            } else {
                movies = movieRepository.findAll();
            }

            for (Movie movie : movies) {
                if (year != null && !year.equals(movie.getReleaseYear())) continue;
                if (minYear != null && movie.getReleaseYear() != null && movie.getReleaseYear() < minYear) continue;
                if (maxYear != null && movie.getReleaseYear() != null && movie.getReleaseYear() > maxYear) continue;
                if (minRating != null) {
                    Double avgRating = ratingRepository.getAverageRatingByMovieId(movie.getId());
                    if (avgRating == null || avgRating < minRating) continue;
                }
                results.add(convertMovieToContentInfo(movie));
            }
        }

        return paginateResults(results, page, size);
    }

    @Transactional(readOnly = false, propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    private Book saveBookFromGoogleBooks(JsonNode item) {
        try {
            if (!item.has("id")) return null;
            String externalId = item.get("id").asText();
            
            // Zaten var mı kontrol et
            if (bookRepository.findByExternalId(externalId).isPresent()) {
                return bookRepository.findByExternalId(externalId).get();
            }

            JsonNode volumeInfo = item.get("volumeInfo");
            if (volumeInfo == null) return null;

            Book book = new Book();
            book.setExternalId(externalId);
            book.setExternalSource(Book.ExternalSource.GOOGLE_BOOKS);
            book.setTitle(volumeInfo.has("title") ? volumeInfo.get("title").asText() : "Unknown");
            book.setDescription(volumeInfo.has("description") ? volumeInfo.get("description").asText() : null);
            book.setCoverUrl(volumeInfo.has("imageLinks") && volumeInfo.get("imageLinks").has("thumbnail") 
                    ? volumeInfo.get("imageLinks").get("thumbnail").asText() : null);
            book.setPageCount(volumeInfo.has("pageCount") ? volumeInfo.get("pageCount").asInt() : null);
            book.setPublishedYear(volumeInfo.has("publishedDate") 
                    ? extractYear(volumeInfo.get("publishedDate").asText()) : null);
            book.setPublisher(volumeInfo.has("publisher") ? volumeInfo.get("publisher").asText() : null);
            book.setIsbn(extractIsbn(volumeInfo));
            book.setAuthors(googleBooksApiClient.extractAuthors(volumeInfo));
            book.setGenres(googleBooksApiClient.extractCategories(volumeInfo));

            return bookRepository.save(book);
        } catch (Exception e) {
            System.err.println("Error saving book from Google Books: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Transactional(readOnly = false, propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    private Movie saveMovieFromTmdb(JsonNode result) {
        try {
            if (!result.has("id")) return null;
            String externalId = result.get("id").asText();
            
            // Zaten var mı kontrol et
            if (movieRepository.findByExternalId(externalId).isPresent()) {
                return movieRepository.findByExternalId(externalId).get();
            }

            Movie movie = new Movie();
            movie.setExternalId(externalId);
            movie.setTitle(result.has("title") ? result.get("title").asText() : "Unknown");
            movie.setDescription(result.has("overview") ? result.get("overview").asText() : null);
            movie.setPosterUrl(result.has("poster_path") 
                    ? "https://image.tmdb.org/t/p/w500" + result.get("poster_path").asText() : null);
            movie.setBackdropUrl(result.has("backdrop_path") 
                    ? "https://image.tmdb.org/t/p/w1280" + result.get("backdrop_path").asText() : null);
            movie.setReleaseDate(result.has("release_date") ? result.get("release_date").asText() : null);
            movie.setReleaseYear(extractYear(movie.getReleaseDate()));

            // Türler, yönetmenler, oyuncular için tam detayları getir
            JsonNode details = tmdbApiClient.getMovieDetails(externalId);
            if (details != null) {
                movie.setGenres(tmdbApiClient.extractGenres(details));
                movie.setDirectors(tmdbApiClient.extractDirectors(details));
                movie.setCast(tmdbApiClient.extractCast(details, 10));
                movie.setRuntime(details.has("runtime") ? details.get("runtime").asInt() : null);
            }

            return movieRepository.save(movie);
        } catch (Exception e) {
            System.err.println("Error saving movie from TMDb: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private ContentInfoDTO convertBookToContentInfo(Book book) {
        return new ContentInfoDTO(
                book.getId(),
                book.getTitle(),
                book.getCoverUrl(),
                "BOOK",
                book.getPublishedYear()
        );
    }

    private ContentInfoDTO convertMovieToContentInfo(Movie movie) {
        return new ContentInfoDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getPosterUrl(),
                "MOVIE",
                movie.getReleaseYear()
        );
    }

    private SearchResponseDTO paginateResults(List<ContentInfoDTO> results, int page, int size) {
        int start = page * size;
        int end = Math.min(start + size, results.size());
        List<ContentInfoDTO> paginatedResults = start < results.size() 
                ? results.subList(start, end) : new ArrayList<>();

        SearchResponseDTO response = new SearchResponseDTO();
        response.setResults(paginatedResults);
        response.setCurrentPage(page);
        response.setTotalPages((int) Math.ceil((double) results.size() / size));
        response.setTotalElements(results.size());
        response.setHasNext(end < results.size());
        response.setHasPrevious(page > 0);

        return response;
    }

    private Integer extractYear(String dateString) {
        if (dateString == null || dateString.isEmpty()) return null;
        try {
            String[] parts = dateString.split("-");
            if (parts.length > 0) {
                return Integer.parseInt(parts[0]);
            }
        } catch (Exception e) {
            // Yoksay
        }
        return null;
    }

    private String extractIsbn(JsonNode volumeInfo) {
        if (volumeInfo.has("industryIdentifiers")) {
            for (JsonNode identifier : volumeInfo.get("industryIdentifiers")) {
                if (identifier.has("type") && identifier.has("identifier")) {
                    String type = identifier.get("type").asText();
                    if ("ISBN_13".equals(type) || "ISBN_10".equals(type)) {
                        return identifier.get("identifier").asText();
                    }
                }
            }
        }
        return null;
    }
}


package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.LibraryEntry;
import com.yazlab2.libraryplatform.model.LibraryEntry.LibraryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {
    Optional<LibraryEntry> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, LibraryStatus status);
    Optional<LibraryEntry> findByUserIdAndMovieIdAndStatus(Long userId, Long movieId, LibraryStatus status);
    
    List<LibraryEntry> findByUserIdAndStatus(Long userId, LibraryStatus status);
    
    @Query("SELECT le FROM LibraryEntry le WHERE le.user.id = :userId AND le.status = :status")
    List<LibraryEntry> findByUserIdAndStatusWithContent(@Param("userId") Long userId, @Param("status") LibraryStatus status);
    
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, LibraryStatus status);
    boolean existsByUserIdAndMovieIdAndStatus(Long userId, Long movieId, LibraryStatus status);
    
    @Query("SELECT COUNT(le) FROM LibraryEntry le WHERE le.book.id = :bookId")
    Long countByBookId(@Param("bookId") Long bookId);
    
    @Query("SELECT COUNT(le) FROM LibraryEntry le WHERE le.movie.id = :movieId")
    Long countByMovieId(@Param("movieId") Long movieId);
}






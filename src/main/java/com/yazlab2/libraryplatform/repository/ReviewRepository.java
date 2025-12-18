package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByUserIdAndBookId(Long userId, Long bookId);
    Optional<Review> findByUserIdAndMovieId(Long userId, Long movieId);
    List<Review> findByBookIdOrderByCreatedAtDesc(Long bookId);
    List<Review> findByMovieIdOrderByCreatedAtDesc(Long movieId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.book.id = :bookId")
    Long countByBookId(@Param("bookId") Long bookId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.movie.id = :movieId")
    Long countByMovieId(@Param("movieId") Long movieId);
}


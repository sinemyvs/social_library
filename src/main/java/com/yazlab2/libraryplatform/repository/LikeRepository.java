package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserIdAndReviewId(Long userId, Long reviewId);
    Optional<Like> findByUserIdAndRatingId(Long userId, Long ratingId);
    boolean existsByUserIdAndReviewId(Long userId, Long reviewId);
    boolean existsByUserIdAndRatingId(Long userId, Long ratingId);
    
    Long countByReviewId(Long reviewId);
    Long countByRatingId(Long ratingId);
}


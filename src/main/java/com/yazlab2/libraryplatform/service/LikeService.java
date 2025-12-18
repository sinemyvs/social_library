package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.Like;
import com.yazlab2.libraryplatform.model.Rating;
import com.yazlab2.libraryplatform.model.Review;
import com.yazlab2.libraryplatform.model.User;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Beğeni işlemlerini yöneten servis sınıfı.
 * Yorum ve puanlamaların beğenilmesi/beğeninin kaldırılması işlemlerini gerçekleştirir.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LikeService {

    private final LikeRepository likeRepository;
    private final ReviewRepository reviewRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /**
     * Bir yorumu beğenir.
     * Yorum beğenildiğinde yorum sahibine bildirim gönderilir.
     *
     * @param userId Beğenen kullanıcı ID'si
     * @param reviewId Beğenilecek yorum ID'si
     * @throws IllegalArgumentException Yorum zaten beğenilmişse
     */
    public void likeReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));

        if (likeRepository.existsByUserIdAndReviewId(userId, reviewId)) {
            throw new IllegalArgumentException("Review is already liked");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Like like = new Like();
        like.setUser(user);
        like.setReview(review);
        likeRepository.save(like);
        
        Long reviewOwnerId = review.getUser().getId();
        notificationService.createLikeReviewNotification(reviewId, userId, reviewOwnerId);
    }

    /**
     * Bir yorumun beğenisini kaldırır.
     *
     * @param userId Beğeniyi kaldıran kullanıcı ID'si
     * @param reviewId Beğenisi kaldırılacak yorum ID'si
     */
    public void unlikeReview(Long userId, Long reviewId) {
        Optional<Like> like = likeRepository.findByUserIdAndReviewId(userId, reviewId);
        if (like.isPresent()) {
            likeRepository.delete(like.get());
        }
    }

    /**
     * Bir puanlamayı beğenir.
     * Puanlama beğenildiğinde puanlama sahibine bildirim gönderilir.
     *
     * @param userId Beğenen kullanıcı ID'si
     * @param ratingId Beğenilecek puanlama ID'si
     * @throws IllegalArgumentException Puanlama zaten beğenilmişse
     */
    public void likeRating(Long userId, Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", ratingId));

        if (likeRepository.existsByUserIdAndRatingId(userId, ratingId)) {
            throw new IllegalArgumentException("Rating is already liked");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Like like = new Like();
        like.setUser(user);
        like.setRating(rating);
        likeRepository.save(like);
        
        Long ratingOwnerId = rating.getUser().getId();
        notificationService.createLikeRatingNotification(ratingId, userId, ratingOwnerId);
    }

    /**
     * Bir puanlamanın beğenisini kaldırır.
     *
     * @param userId Beğeniyi kaldıran kullanıcı ID'si
     * @param ratingId Beğenisi kaldırılacak puanlama ID'si
     */
    public void unlikeRating(Long userId, Long ratingId) {
        Optional<Like> like = likeRepository.findByUserIdAndRatingId(userId, ratingId);
        if (like.isPresent()) {
            likeRepository.delete(like.get());
        }
    }

    /**
     * Bir kullanıcının belirli bir yorumu beğenip beğenmediğini kontrol eder.
     *
     * @param userId Kullanıcı ID'si
     * @param reviewId Yorum ID'si
     * @return Yorum beğenilmişse true, aksi halde false
     */
    public boolean isReviewLiked(Long userId, Long reviewId) {
        return likeRepository.existsByUserIdAndReviewId(userId, reviewId);
    }

    /**
     * Bir kullanıcının belirli bir puanlamayı beğenip beğenmediğini kontrol eder.
     *
     * @param userId Kullanıcı ID'si
     * @param ratingId Puanlama ID'si
     * @return Puanlama beğenilmişse true, aksi halde false
     */
    public boolean isRatingLiked(Long userId, Long ratingId) {
        return likeRepository.existsByUserIdAndRatingId(userId, ratingId);
    }
}


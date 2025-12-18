package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ReviewDTO;
import com.yazlab2.libraryplatform.dto.ReviewRequestDTO;
import com.yazlab2.libraryplatform.dto.UserInfoDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final LikeRepository likeRepository;

    public ReviewDTO createReview(Long userId, ReviewRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Review review = new Review();
        review.setUser(user);
        review.setContent(request.getContent());

        if ("BOOK".equals(request.getContentType())) {
            Book book = bookRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book", request.getContentId()));
            review.setBook(book);
        } else if ("MOVIE".equals(request.getContentType())) {
            Movie movie = movieRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Movie", request.getContentId()));
            review.setMovie(movie);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + request.getContentType());
        }

        review = reviewRepository.save(review);

        // Aktivite oluştur
        Activity activity = new Activity();
        activity.setUser(user);
        activity.setType(Activity.ActivityType.REVIEW);
        activity.setReview(review);
        activityRepository.save(activity);

        return convertToDTO(review, userId);
    }

    public ReviewDTO updateReview(Long userId, Long reviewId, ReviewRequestDTO request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own reviews");
        }

        review.setContent(request.getContent());
        review = reviewRepository.save(review);

        return convertToDTO(review, userId);
    }

    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own reviews");
        }

        // İlişkili aktiviteyi sil
        activityRepository.findAll().stream()
                .filter(a -> a.getType() == Activity.ActivityType.REVIEW && 
                            a.getReview() != null && a.getReview().getId().equals(reviewId))
                .forEach(activityRepository::delete);

        reviewRepository.delete(review);
    }

    public List<ReviewDTO> getContentReviews(String contentType, Long contentId, Long currentUserId) {
        List<Review> reviews;
        if ("BOOK".equals(contentType)) {
            reviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(contentId);
        } else if ("MOVIE".equals(contentType)) {
            reviews = reviewRepository.findByMovieIdOrderByCreatedAtDesc(contentId);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + contentType);
        }

        return reviews.stream()
                .map(review -> convertToDTO(review, currentUserId))
                .collect(Collectors.toList());
    }

    public ReviewDTO getReview(Long reviewId, Long currentUserId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));
        return convertToDTO(review, currentUserId);
    }

    private ReviewDTO convertToDTO(Review review, Long currentUserId) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setContent(review.getContent());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());

        UserInfoDTO userInfo = new UserInfoDTO(
                review.getUser().getId(),
                review.getUser().getUsername(),
                review.getUser().getAvatarUrl()
        );
        dto.setUser(userInfo);

        Long likeCount = likeRepository.countByReviewId(review.getId());
        dto.setLikeCount(likeCount);

        Boolean isLiked = currentUserId != null && likeRepository.existsByUserIdAndReviewId(currentUserId, review.getId());
        dto.setIsLikedByCurrentUser(isLiked);

        Boolean isOwnReview = currentUserId != null && review.getUser().getId().equals(currentUserId);
        dto.setIsOwnReview(isOwnReview);

        return dto;
    }
}


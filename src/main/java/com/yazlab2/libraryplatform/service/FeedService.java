package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ActivityDTO;
import com.yazlab2.libraryplatform.dto.ContentInfoDTO;
import com.yazlab2.libraryplatform.dto.FeedResponseDTO;
import com.yazlab2.libraryplatform.dto.UserInfoDTO;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.ActivityRepository;
import com.yazlab2.libraryplatform.repository.ActivityCommentRepository;
import com.yazlab2.libraryplatform.repository.FollowRepository;
import com.yazlab2.libraryplatform.repository.LikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {

    private final ActivityRepository activityRepository;
    private final FollowRepository followRepository;
    private final LikeRepository likeRepository;
    private final ActivityCommentRepository activityCommentRepository;

    public FeedResponseDTO getFeed(Long userId, int page, int size) {
        // Kullanıcının takip ettiklerinin ID'lerini al
        List<Long> followingIds = followRepository.findByFollowerId(userId)
                .stream()
                .map(follow -> follow.getFollowed().getId())
                .collect(Collectors.toList());

        // Kullanıcının kendi aktivitelerini de ekle
        followingIds.add(userId);

        if (CollectionUtils.isEmpty(followingIds)) {
            // Hiç kimseyi takip etmiyorsa, sadece kendi aktivitelerini göster
            followingIds = List.of(userId);
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Activity> activityPage = activityRepository.findByUserIdsOrderByCreatedAtDesc(
                followingIds, pageable);

        List<ActivityDTO> activityDTOs = activityPage.getContent().stream()
                .map(activity -> convertToActivityDTO(activity, userId))
                .collect(Collectors.toList());

        FeedResponseDTO response = new FeedResponseDTO();
        response.setActivities(activityDTOs);
        response.setCurrentPage(activityPage.getNumber());
        response.setTotalPages(activityPage.getTotalPages());
        response.setTotalElements(activityPage.getTotalElements());
        response.setHasNext(activityPage.hasNext());
        response.setHasPrevious(activityPage.hasPrevious());

        return response;
    }

    public ActivityDTO convertToActivityDTO(Activity activity, Long currentUserId) {
        User user = activity.getUser();
        UserInfoDTO userInfo = new UserInfoDTO(
                user.getId(),
                user.getUsername(),
                user.getAvatarUrl()
        );

        ActivityDTO.ActivityDTOBuilder builder = ActivityDTO.builder()
                .id(activity.getId())
                .user(userInfo)
                .activityType(activity.getType().name())
                .createdAt(activity.getCreatedAt())
                .timeAgo(calculateTimeAgo(activity.getCreatedAt()));

        if (activity.getType() == Activity.ActivityType.RATING) {
            Rating rating = activity.getRating();
            if (rating == null) {
                throw new IllegalStateException("Rating activity must have a rating");
            }

            ContentInfoDTO content = getContentInfoFromRating(rating);
            Long likeCount = likeRepository.countByRatingId(rating.getId());
            Boolean isLiked = likeRepository.existsByUserIdAndRatingId(currentUserId, rating.getId());

            Long commentCount = activityCommentRepository.countByActivityId(activity.getId());
            builder.actionText("bir " + (rating.getBook() != null ? "kitabı" : "filmi") + " oyladı")
                    .score(rating.getScore())
                    .ratingId(rating.getId())
                    .content(content)
                    .likeCount(likeCount)
                    .isLikedByCurrentUser(isLiked)
                    .commentCount(commentCount);

        } else if (activity.getType() == Activity.ActivityType.REVIEW) {
            Review review = activity.getReview();
            if (review == null) {
                throw new IllegalStateException("Review activity must have a review");
            }

            ContentInfoDTO content = getContentInfoFromReview(review);
            String excerpt = getReviewExcerpt(review.getContent());
            Long likeCount = likeRepository.countByReviewId(review.getId());
            Boolean isLiked = likeRepository.existsByUserIdAndReviewId(currentUserId, review.getId());

            Long commentCount = activityCommentRepository.countByActivityId(activity.getId());
            builder.actionText("bir " + (review.getBook() != null ? "kitap" : "film") + " hakkında yorum yaptı")
                    .reviewExcerpt(excerpt)
                    .reviewId(review.getId())
                    .reviewContent(content)
                    .likeCount(likeCount)
                    .isLikedByCurrentUser(isLiked)
                    .commentCount(commentCount);
        }

        return builder.build();
    }

    private ContentInfoDTO getContentInfoFromRating(Rating rating) {
        if (rating.getBook() != null) {
            Book book = rating.getBook();
            return new ContentInfoDTO(
                    book.getId(),
                    book.getTitle(),
                    book.getCoverUrl(),
                    "BOOK",
                    book.getPublishedYear()
            );
        } else if (rating.getMovie() != null) {
            Movie movie = rating.getMovie();
            return new ContentInfoDTO(
                    movie.getId(),
                    movie.getTitle(),
                    movie.getPosterUrl(),
                    "MOVIE",
                    movie.getReleaseYear()
            );
        }
        throw new IllegalStateException("Rating must have either book or movie");
    }

    private ContentInfoDTO getContentInfoFromReview(Review review) {
        if (review.getBook() != null) {
            Book book = review.getBook();
            return new ContentInfoDTO(
                    book.getId(),
                    book.getTitle(),
                    book.getCoverUrl(),
                    "BOOK",
                    book.getPublishedYear()
            );
        } else if (review.getMovie() != null) {
            Movie movie = review.getMovie();
            return new ContentInfoDTO(
                    movie.getId(),
                    movie.getTitle(),
                    movie.getPosterUrl(),
                    "MOVIE",
                    movie.getReleaseYear()
            );
        }
        throw new IllegalStateException("Review must have either book or movie");
    }

    private String getReviewExcerpt(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        int maxLength = 200;
        if (content.length() <= maxLength) {
            return content;
        }
        // Son kelimeyi kesmemek için son boşluğa kadar al
        String excerpt = content.substring(0, maxLength);
        int lastSpace = excerpt.lastIndexOf(' ');
        if (lastSpace > 150) { // En az 150 karakter al
            excerpt = excerpt.substring(0, lastSpace);
        }
        return excerpt + "...";
    }

    private String calculateTimeAgo(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(dateTime, now);

        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return seconds + " saniye önce";
        }

        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " dakika önce";
        }

        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " saat önce";
        }

        long days = hours / 24;
        if (days < 30) {
            return days + " gün önce";
        }

        long months = days / 30;
        if (months < 12) {
            return months + " ay önce";
        }

        long years = months / 12;
        return years + " yıl önce";
    }
}


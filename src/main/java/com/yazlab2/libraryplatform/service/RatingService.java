package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ContentInfoDTO;
import com.yazlab2.libraryplatform.dto.RatingRequestDTO;
import com.yazlab2.libraryplatform.dto.RatingResponseDTO;
import com.yazlab2.libraryplatform.dto.UserInfoDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RatingService {

    private final RatingRepository ratingRepository;
    private final BookRepository bookRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;

    public RatingResponseDTO createOrUpdateRating(Long userId, RatingRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Rating rating;
        if ("BOOK".equals(request.getContentType())) {
            Book book = bookRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book", request.getContentId()));

            Optional<Rating> existingRating = ratingRepository.findByUserIdAndBookId(userId, request.getContentId());
            if (existingRating.isPresent()) {
                rating = existingRating.get();
                rating.setScore(request.getScore());
            } else {
                Rating newRating = new Rating();
                newRating.setUser(user);
                newRating.setBook(book);
                newRating.setScore(request.getScore());
                rating = newRating;
            }
        } else if ("MOVIE".equals(request.getContentType())) {
            Movie movie = movieRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Movie", request.getContentId()));

            Optional<Rating> existingRating = ratingRepository.findByUserIdAndMovieId(userId, request.getContentId());
            if (existingRating.isPresent()) {
                rating = existingRating.get();
                rating.setScore(request.getScore());
            } else {
                Rating newRating = new Rating();
                newRating.setUser(user);
                newRating.setMovie(movie);
                newRating.setScore(request.getScore());
                rating = newRating;
            }
        } else {
            throw new IllegalArgumentException("Invalid content type: " + request.getContentType());
        }

        final Rating savedRating = ratingRepository.save(rating);

        // Aktivite oluştur veya güncelle
        Optional<Activity> existingActivity = activityRepository.findAll().stream()
                .filter(a -> a.getType() == Activity.ActivityType.RATING && 
                            a.getRating() != null && a.getRating().getId().equals(savedRating.getId()))
                .findFirst();

        if (existingActivity.isEmpty()) {
            Activity activity = new Activity();
            activity.setUser(user);
            activity.setType(Activity.ActivityType.RATING);
            activity.setRating(savedRating);
            activityRepository.save(activity);
        }

        return convertToDTO(savedRating);
    }

    public RatingResponseDTO getUserRating(Long userId, String contentType, Long contentId) {
        Optional<Rating> rating;
        if ("BOOK".equals(contentType)) {
            rating = ratingRepository.findByUserIdAndBookId(userId, contentId);
        } else if ("MOVIE".equals(contentType)) {
            rating = ratingRepository.findByUserIdAndMovieId(userId, contentId);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + contentType);
        }

        if (rating.isEmpty()) {
            return new RatingResponseDTO();
        }

        return convertToDTO(rating.get());
    }

    public void deleteRating(Long userId, String contentType, Long contentId) {
        Optional<Rating> rating;
        if ("BOOK".equals(contentType)) {
            rating = ratingRepository.findByUserIdAndBookId(userId, contentId);
        } else if ("MOVIE".equals(contentType)) {
            rating = ratingRepository.findByUserIdAndMovieId(userId, contentId);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + contentType);
        }

        if (rating.isPresent()) {
            // İlişkili aktiviteyi sil
            activityRepository.findAll().stream()
                    .filter(a -> a.getType() == Activity.ActivityType.RATING && 
                                a.getRating() != null && a.getRating().getId().equals(rating.get().getId()))
                    .forEach(activityRepository::delete);

            ratingRepository.delete(rating.get());
        }
    }

    private RatingResponseDTO convertToDTO(Rating rating) {
        RatingResponseDTO dto = new RatingResponseDTO();
        dto.setId(rating.getId());
        dto.setScore(rating.getScore());
        dto.setCreatedAt(rating.getCreatedAt() != null 
                ? rating.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        dto.setUpdatedAt(rating.getUpdatedAt() != null 
                ? rating.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);

        UserInfoDTO userInfo = new UserInfoDTO(
                rating.getUser().getId(),
                rating.getUser().getUsername(),
                rating.getUser().getAvatarUrl()
        );
        dto.setUser(userInfo);

        if (rating.getBook() != null) {
            ContentInfoDTO contentInfo = new ContentInfoDTO(
                    rating.getBook().getId(),
                    rating.getBook().getTitle(),
                    rating.getBook().getCoverUrl(),
                    "BOOK",
                    rating.getBook().getPublishedYear()
            );
            dto.setContent(contentInfo);
        } else if (rating.getMovie() != null) {
            ContentInfoDTO contentInfo = new ContentInfoDTO(
                    rating.getMovie().getId(),
                    rating.getMovie().getTitle(),
                    rating.getMovie().getPosterUrl(),
                    "MOVIE",
                    rating.getMovie().getReleaseYear()
            );
            dto.setContent(contentInfo);
        }

        return dto;
    }
}


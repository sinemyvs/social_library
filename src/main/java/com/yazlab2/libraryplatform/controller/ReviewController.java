package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.ReviewRequestDTO;
import com.yazlab2.libraryplatform.dto.ReviewDTO;
import com.yazlab2.libraryplatform.service.ReviewService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ReviewDTO> createReview(@Valid @RequestBody ReviewRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        ReviewDTO response = reviewService.createReview(userId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewDTO> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        ReviewDTO response = reviewService.updateReview(userId, reviewId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId) {
        Long userId = userService.getCurrentUserId();
        reviewService.deleteReview(userId, reviewId);
        return ResponseEntity.ok().body("Review deleted successfully");
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<ReviewDTO>> getBookReviews(@PathVariable Long bookId) {
        Long currentUserId = userService.getCurrentUserId();
        List<ReviewDTO> reviews = reviewService.getContentReviews("BOOK", bookId, currentUserId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ReviewDTO>> getMovieReviews(@PathVariable Long movieId) {
        Long currentUserId = userService.getCurrentUserId();
        List<ReviewDTO> reviews = reviewService.getContentReviews("MOVIE", movieId, currentUserId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewDTO> getReview(@PathVariable Long reviewId) {
        Long currentUserId = userService.getCurrentUserId();
        ReviewDTO review = reviewService.getReview(reviewId, currentUserId);
        return ResponseEntity.ok(review);
    }
}







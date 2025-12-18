package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.service.LikeService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LikeController {

    private final LikeService likeService;
    private final UserService userService;

    @PostMapping("/review/{reviewId}")
    public ResponseEntity<?> likeReview(@PathVariable Long reviewId) {
        Long userId = userService.getCurrentUserId();
        likeService.likeReview(userId, reviewId);
        return ResponseEntity.ok().body("Review liked successfully");
    }

    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<?> unlikeReview(@PathVariable Long reviewId) {
        Long userId = userService.getCurrentUserId();
        likeService.unlikeReview(userId, reviewId);
        return ResponseEntity.ok().body("Review unliked successfully");
    }

    @PostMapping("/rating/{ratingId}")
    public ResponseEntity<?> likeRating(@PathVariable Long ratingId) {
        Long userId = userService.getCurrentUserId();
        likeService.likeRating(userId, ratingId);
        return ResponseEntity.ok().body("Rating liked successfully");
    }

    @DeleteMapping("/rating/{ratingId}")
    public ResponseEntity<?> unlikeRating(@PathVariable Long ratingId) {
        Long userId = userService.getCurrentUserId();
        likeService.unlikeRating(userId, ratingId);
        return ResponseEntity.ok().body("Rating unliked successfully");
    }

    @GetMapping("/review/{reviewId}/is-liked")
    public ResponseEntity<Boolean> isReviewLiked(@PathVariable Long reviewId) {
        Long userId = userService.getCurrentUserId();
        boolean isLiked = likeService.isReviewLiked(userId, reviewId);
        return ResponseEntity.ok(isLiked);
    }

    @GetMapping("/rating/{ratingId}/is-liked")
    public ResponseEntity<Boolean> isRatingLiked(@PathVariable Long ratingId) {
        Long userId = userService.getCurrentUserId();
        boolean isLiked = likeService.isRatingLiked(userId, ratingId);
        return ResponseEntity.ok(isLiked);
    }
}







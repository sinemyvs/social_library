package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.RatingRequestDTO;
import com.yazlab2.libraryplatform.dto.RatingResponseDTO;
import com.yazlab2.libraryplatform.service.RatingService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RatingController {

    private final RatingService ratingService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<RatingResponseDTO> createOrUpdateRating(@Valid @RequestBody RatingRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        RatingResponseDTO response = ratingService.createOrUpdateRating(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<RatingResponseDTO> getUserRatingForBook(@PathVariable Long bookId) {
        Long userId = userService.getCurrentUserId();
        RatingResponseDTO response = ratingService.getUserRating(userId, "BOOK", bookId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<RatingResponseDTO> getUserRatingForMovie(@PathVariable Long movieId) {
        Long userId = userService.getCurrentUserId();
        RatingResponseDTO response = ratingService.getUserRating(userId, "MOVIE", movieId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/book/{bookId}")
    public ResponseEntity<?> deleteBookRating(@PathVariable Long bookId) {
        Long userId = userService.getCurrentUserId();
        ratingService.deleteRating(userId, "BOOK", bookId);
        return ResponseEntity.ok().body("Rating deleted successfully");
    }

    @DeleteMapping("/movie/{movieId}")
    public ResponseEntity<?> deleteMovieRating(@PathVariable Long movieId) {
        Long userId = userService.getCurrentUserId();
        ratingService.deleteRating(userId, "MOVIE", movieId);
        return ResponseEntity.ok().body("Rating deleted successfully");
    }
}







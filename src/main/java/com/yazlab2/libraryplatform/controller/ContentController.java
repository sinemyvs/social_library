package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.ContentDetailDTO;
import com.yazlab2.libraryplatform.dto.SearchResponseDTO;
import com.yazlab2.libraryplatform.service.ContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContentController {

    private final ContentService contentService;

    @GetMapping("/search")
    public ResponseEntity<SearchResponseDTO> search(
            @RequestParam String query,
            @RequestParam(required = false) String type, // "BOOK" veya "MOVIE" veya her ikisi için null
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Boş string'i null'a çevir
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        SearchResponseDTO results = contentService.search(query, type, page, size);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<ContentDetailDTO> getBookDetails(@PathVariable Long bookId) {
        ContentDetailDTO details = contentService.getBookDetails(bookId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<ContentDetailDTO> getMovieDetails(@PathVariable Long movieId) {
        ContentDetailDTO details = contentService.getMovieDetails(movieId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/discover/top-rated")
    public ResponseEntity<SearchResponseDTO> getTopRated(
            @RequestParam(required = false) String type, // "BOOK" veya "MOVIE"
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Boş string'i null'a çevir
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        SearchResponseDTO results = contentService.getTopRated(type, page, size);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/discover/popular")
    public ResponseEntity<SearchResponseDTO> getPopular(
            @RequestParam(required = false) String type, // "BOOK" veya "MOVIE"
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Boş string'i null'a çevir
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        SearchResponseDTO results = contentService.getPopular(type, page, size);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/discover/filter")
    public ResponseEntity<SearchResponseDTO> filterContent(
            @RequestParam(required = false) String type, // "BOOK" veya "MOVIE"
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer minYear,
            @RequestParam(required = false) Integer maxYear,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Boş string'i null'a çevir
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        if (genre != null && genre.trim().isEmpty()) {
            genre = null;
        }
        SearchResponseDTO results = contentService.filterContent(type, genre, year, minYear, maxYear, minRating, page, size);
        return ResponseEntity.ok(results);
    }
}




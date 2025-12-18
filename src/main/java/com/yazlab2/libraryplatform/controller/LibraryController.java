package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.LibraryEntryDTO;
import com.yazlab2.libraryplatform.dto.LibraryEntryRequestDTO;
import com.yazlab2.libraryplatform.service.LibraryService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LibraryController {

    private final LibraryService libraryService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<LibraryEntryDTO> addToLibrary(@Valid @RequestBody LibraryEntryRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        LibraryEntryDTO entry = libraryService.addToLibrary(userId, request);
        return ResponseEntity.ok(entry);
    }

    @DeleteMapping("/book/{bookId}")
    public ResponseEntity<?> removeBookFromLibrary(
            @PathVariable Long bookId,
            @RequestParam String status) { // "READ" or "TO_READ"
        Long userId = userService.getCurrentUserId();
        libraryService.removeFromLibrary(userId, "BOOK", bookId, status);
        return ResponseEntity.ok().body("Removed from library successfully");
    }

    @DeleteMapping("/movie/{movieId}")
    public ResponseEntity<?> removeMovieFromLibrary(
            @PathVariable Long movieId,
            @RequestParam String status) { // "READ" or "TO_READ"
        Long userId = userService.getCurrentUserId();
        libraryService.removeFromLibrary(userId, "MOVIE", movieId, status);
        return ResponseEntity.ok().body("Removed from library successfully");
    }

    @GetMapping("/me/read")
    public ResponseEntity<List<LibraryEntryDTO>> getReadItems() {
        Long userId = userService.getCurrentUserId();
        List<LibraryEntryDTO> entries = libraryService.getLibraryEntries(userId, "READ");
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/me/to-read")
    public ResponseEntity<List<LibraryEntryDTO>> getToReadItems() {
        Long userId = userService.getCurrentUserId();
        List<LibraryEntryDTO> entries = libraryService.getLibraryEntries(userId, "TO_READ");
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/{userId}/read")
    public ResponseEntity<List<LibraryEntryDTO>> getUserReadItems(@PathVariable Long userId) {
        List<LibraryEntryDTO> entries = libraryService.getLibraryEntries(userId, "READ");
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/{userId}/to-read")
    public ResponseEntity<List<LibraryEntryDTO>> getUserToReadItems(@PathVariable Long userId) {
        List<LibraryEntryDTO> entries = libraryService.getLibraryEntries(userId, "TO_READ");
        return ResponseEntity.ok(entries);
    }
}







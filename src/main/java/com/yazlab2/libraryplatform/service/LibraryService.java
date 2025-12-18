package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ContentInfoDTO;
import com.yazlab2.libraryplatform.dto.LibraryEntryDTO;
import com.yazlab2.libraryplatform.dto.LibraryEntryRequestDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LibraryService {

    private final LibraryEntryRepository libraryEntryRepository;
    private final BookRepository bookRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public LibraryEntryDTO addToLibrary(Long userId, LibraryEntryRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        LibraryEntry.LibraryStatus status = LibraryEntry.LibraryStatus.valueOf(request.getStatus());

        LibraryEntry entry;
        if ("BOOK".equals(request.getContentType())) {
            Book book = bookRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book", request.getContentId()));

            Optional<LibraryEntry> existing = libraryEntryRepository.findByUserIdAndBookIdAndStatus(userId, request.getContentId(), status);
            if (existing.isPresent()) {
                return convertToDTO(existing.get());
            }

            entry = new LibraryEntry();
            entry.setUser(user);
            entry.setBook(book);
            entry.setStatus(status);
        } else if ("MOVIE".equals(request.getContentType())) {
            Movie movie = movieRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Movie", request.getContentId()));

            Optional<LibraryEntry> existing = libraryEntryRepository.findByUserIdAndMovieIdAndStatus(userId, request.getContentId(), status);
            if (existing.isPresent()) {
                return convertToDTO(existing.get());
            }

            entry = new LibraryEntry();
            entry.setUser(user);
            entry.setMovie(movie);
            entry.setStatus(status);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + request.getContentType());
        }

        entry = libraryEntryRepository.save(entry);
        return convertToDTO(entry);
    }

    public void removeFromLibrary(Long userId, String contentType, Long contentId, String status) {
        LibraryEntry.LibraryStatus libraryStatus = LibraryEntry.LibraryStatus.valueOf(status);
        
        Optional<LibraryEntry> entry;
        if ("BOOK".equals(contentType)) {
            entry = libraryEntryRepository.findByUserIdAndBookIdAndStatus(userId, contentId, libraryStatus);
        } else if ("MOVIE".equals(contentType)) {
            entry = libraryEntryRepository.findByUserIdAndMovieIdAndStatus(userId, contentId, libraryStatus);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + contentType);
        }

        if (entry.isPresent()) {
            libraryEntryRepository.delete(entry.get());
        }
    }

    public List<LibraryEntryDTO> getLibraryEntries(Long userId, String status) {
        LibraryEntry.LibraryStatus libraryStatus = LibraryEntry.LibraryStatus.valueOf(status);
        List<LibraryEntry> entries = libraryEntryRepository.findByUserIdAndStatus(userId, libraryStatus);
        
        return entries.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private LibraryEntryDTO convertToDTO(LibraryEntry entry) {
        LibraryEntryDTO dto = new LibraryEntryDTO();
        dto.setId(entry.getId());
        dto.setStatus(entry.getStatus().name());
        dto.setCreatedAt(entry.getCreatedAt() != null 
                ? entry.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);

        if (entry.getBook() != null) {
            ContentInfoDTO contentInfo = new ContentInfoDTO(
                    entry.getBook().getId(),
                    entry.getBook().getTitle(),
                    entry.getBook().getCoverUrl(),
                    "BOOK",
                    entry.getBook().getPublishedYear()
            );
            dto.setContent(contentInfo);
        } else if (entry.getMovie() != null) {
            ContentInfoDTO contentInfo = new ContentInfoDTO(
                    entry.getMovie().getId(),
                    entry.getMovie().getTitle(),
                    entry.getMovie().getPosterUrl(),
                    "MOVIE",
                    entry.getMovie().getReleaseYear()
            );
            dto.setContent(contentInfo);
        }

        return dto;
    }
}


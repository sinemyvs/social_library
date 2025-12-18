package com.yazlab2.libraryplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryEntryRequestDTO {
    
    @NotNull(message = "Content type is required")
    private String contentType; // "BOOK" or "MOVIE"
    
    @NotNull(message = "Content ID is required")
    private Long contentId;
    
    @NotBlank(message = "Status is required")
    private String status; // "READ" or "TO_READ"
}







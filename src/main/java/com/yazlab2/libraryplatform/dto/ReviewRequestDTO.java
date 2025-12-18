package com.yazlab2.libraryplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequestDTO {
    
    @NotNull(message = "Content type is required")
    private String contentType; // "BOOK" or "MOVIE"
    
    @NotNull(message = "Content ID is required")
    private Long contentId;
    
    @NotBlank(message = "Review content is required")
    @Size(max = 5000, message = "Review content must be at most 5000 characters")
    private String content;
}







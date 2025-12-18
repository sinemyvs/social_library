package com.yazlab2.libraryplatform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomListItemRequestDTO {
    
    @NotNull(message = "Content type is required")
    private String contentType; // "BOOK" or "MOVIE"
    
    @NotNull(message = "Content ID is required")
    private Long contentId;
}







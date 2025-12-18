package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentInfoDTO {
    private Long id;
    private String title;
    private String coverUrl; // Filmler için posterUrl, kitaplar için coverUrl
    private String type; // "BOOK" veya "MOVIE"
    private Integer year; // Kitaplar için publishedYear, filmler için releaseYear
}


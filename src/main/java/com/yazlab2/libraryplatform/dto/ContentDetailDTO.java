package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentDetailDTO {
    private Long id;
    private String title;
    private String type; // "BOOK" veya "MOVIE"
    private String description;
    private String coverUrl; // Filmler için posterUrl, kitaplar için coverUrl
    private String backdropUrl; // Sadece filmler için
    private Integer year; // Kitaplar için publishedYear, filmler için releaseYear
    private String releaseDate; // Sadece filmler için
    private Integer pageCount; // Sadece kitaplar için
    private Integer runtime; // Sadece filmler için (dakika cinsinden)
    private String publisher; // Sadece kitaplar için
    private String isbn; // Sadece kitaplar için
    private Set<String> authors; // Sadece kitaplar için
    private Set<String> directors; // Sadece filmler için
    private Set<String> cast; // Sadece filmler için
    private Set<String> genres;
    private Double averageRating;
    private Long ratingCount;
    private Integer userRating; // Mevcut kullanıcının puanı (1-10) veya null
    private String userLibraryStatus; // "READ", "TO_READ" veya null
    private List<ReviewDTO> reviews;
    private Boolean isInAnyCustomList;
}







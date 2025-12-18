package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "custom_list_items",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"custom_list_id", "book_id"}),
           @UniqueConstraint(columnNames = {"custom_list_id", "movie_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "custom_list_id", nullable = false)
    private CustomList customList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Doğrulama: Ya kitap ya da film ayarlanmalı, ikisi birden değil
    @PrePersist
    @PreUpdate
    private void validate() {
        if ((book == null && movie == null) || (book != null && movie != null)) {
            throw new IllegalStateException("CustomListItem must have either a book or a movie, but not both");
        }
    }
}


package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ratings", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "book_id"}),
           @UniqueConstraint(columnNames = {"user_id", "movie_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @Column(name = "score", nullable = false)
    private Integer score; // 1-10 arası

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Doğrulama: Ya kitap ya da film ayarlanmalı, ikisi birden değil
    @PrePersist
    @PreUpdate
    private void validate() {
        if ((book == null && movie == null) || (book != null && movie != null)) {
            throw new IllegalStateException("Rating must have either a book or a movie, but not both");
        }
    }
}


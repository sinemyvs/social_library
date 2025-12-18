package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "library_entries",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "book_id", "status"}),
           @UniqueConstraint(columnNames = {"user_id", "movie_id", "status"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryEntry {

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LibraryStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum LibraryStatus {
        READ,           // Okudum / İzledim
        TO_READ,        // Okunacak / İzlenecek
    }

    // Doğrulama: Ya kitap ya da film ayarlanmalı, ikisi birden değil
    @PrePersist
    @PreUpdate
    private void validate() {
        if ((book == null && movie == null) || (book != null && movie != null)) {
            throw new IllegalStateException("LibraryEntry must have either a book or a movie, but not both");
        }
    }
}


package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "likes",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "review_id"}),
           @UniqueConstraint(columnNames = {"user_id", "rating_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id")
    private Review review;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rating_id")
    private Rating rating;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Doğrulama: Ya yorum ya da puanlama ayarlanmalı, ikisi birden değil
    @PrePersist
    @PreUpdate
    private void validate() {
        if ((review == null && rating == null) || (review != null && rating != null)) {
            throw new IllegalStateException("Like must have either a review or a rating, but not both");
        }
    }
}


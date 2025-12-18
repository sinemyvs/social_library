package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rating_id")
    private Rating rating;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id")
    private Review review;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // İlişkiler
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActivityComment> comments = new HashSet<>();

    public enum ActivityType {
        RATING,  // Kullanıcı bir içeriğe puan verdi
        REVIEW   // Kullanıcı bir içerik hakkında yorum yaptı
    }

    // Doğrulama: Aktivite tipine göre ya rating ya da review olmalı
    @PrePersist
    @PreUpdate
    private void validate() {
        if (type == ActivityType.RATING && rating == null) {
            throw new IllegalStateException("RATING activity must have a rating");
        }
        if (type == ActivityType.REVIEW && review == null) {
            throw new IllegalStateException("REVIEW activity must have a review");
        }
        if (type == ActivityType.RATING && review != null) {
            throw new IllegalStateException("RATING activity cannot have a review");
        }
        if (type == ActivityType.REVIEW && rating != null) {
            throw new IllegalStateException("REVIEW activity cannot have a rating");
        }
    }
}


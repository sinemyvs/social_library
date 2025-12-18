package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 500)
    private String bio;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "reset_token")
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // İlişkiler
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Rating> ratings = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Review> reviews = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<LibraryEntry> libraryEntries = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CustomList> customLists = new HashSet<>();

    @OneToMany(mappedBy = "follower", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Follow> following = new HashSet<>();

    @OneToMany(mappedBy = "followed", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Follow> followers = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Like> likes = new HashSet<>();

    // Takip edilen kullanıcılara ve takipçilere daha kolay erişim için yardımcı metodlar
    /**
     * Returns the set of users that this user is following
     * @return Set of User objects that this user follows
     */
    public Set<User> getFollowingUsers() {
        return following.stream()
                .map(Follow::getFollowed)
                .collect(Collectors.toSet());
    }

    /**
     * Returns the set of users that are following this user
     * @return Set of User objects that follow this user
     */
    public Set<User> getFollowerUsers() {
        return followers.stream()
                .map(Follow::getFollower)
                .collect(Collectors.toSet());
    }

    /**
     * Checks if this user is following another user
     * @param userId The ID of the user to check
     * @return true if this user is following the specified user
     */
    public boolean isFollowing(Long userId) {
        return following.stream()
                .anyMatch(follow -> follow.getFollowed().getId().equals(userId));
    }

    /**
     * Checks if this user is followed by another user
     * @param userId The ID of the user to check
     * @return true if the specified user is following this user
     */
    public boolean isFollowedBy(Long userId) {
        return followers.stream()
                .anyMatch(follow -> follow.getFollower().getId().equals(userId));
    }
}


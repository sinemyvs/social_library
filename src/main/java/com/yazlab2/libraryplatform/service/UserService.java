package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.*;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final ActivityRepository activityRepository;
    private final LibraryService libraryService;
    private final CustomListService customListService;
    private final FeedService feedService;
    private final NotificationService notificationService;

    /**
     * Security Context'ten mevcut kullanıcıyı getirir
     * JWT token'dan veya session'dan kullanıcı bilgisini alır
     * 
     * @return Mevcut kullanıcı (User)
     * @throws ResourceNotFoundException Kullanıcı bulunamazsa
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("User not authenticated");
        }

        String userIdentifier = authentication.getName();
        
        try {
            Long userId = Long.parseLong(userIdentifier);
            return userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        } catch (NumberFormatException e) {
            return userRepository.findByUsername(userIdentifier)
                    .orElseThrow(() -> new ResourceNotFoundException("User with username " + userIdentifier + " not found"));
        }
    }

    /**
     * Mevcut kullanıcının ID'sini getirir
     * 
     * @return Kullanıcı ID'si
     */
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * Kullanıcıyı ID'ye göre getirir
     * 
     * @param userId Kullanıcı ID'si
     * @return Kullanıcı
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    /**
     * Kullanıcıyı username'e göre getirir
     * 
     * @param username Kullanıcı adı
     * @return Kullanıcı
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User with username " + username + " not found"));
    }

    public UserProfileDTO getUserProfile(Long userId) {
        User user = getUserById(userId);
        Long currentUserId = getCurrentUserId();
        return buildUserProfileDTO(user, currentUserId);
    }

    public UserProfileDTO getUserProfileByUsername(String username) {
        User user = getUserByUsername(username);
        Long currentUserId = getCurrentUserId();
        return buildUserProfileDTO(user, currentUserId);
    }

    public List<UserProfileDTO> searchUsers(String query, int page, int size) {
        List<User> users = userRepository.searchByUsername(query);
        
        // Sonuçları sayfalara böl
        int start = page * size;
        int end = Math.min(start + size, users.size());
        List<User> paginatedUsers = users.subList(start, end);
        
        Long currentUserId = getCurrentUserId();
        return paginatedUsers.stream()
                .map(user -> buildUserProfileDTO(user, currentUserId))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserProfileDTO updateProfile(Long userId, UpdateProfileRequestDTO request) {
        User user = getUserById(userId);
        
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        user = userRepository.save(user);
        return buildUserProfileDTO(user, userId);
    }

    @Transactional
    public void followUser(Long followerId, Long followedId) {
        if (followerId.equals(followedId)) {
            throw new IllegalArgumentException("Cannot follow yourself");
        }

        if (followRepository.existsByFollowerIdAndFollowedId(followerId, followedId)) {
            throw new IllegalArgumentException("Already following this user");
        }

        User follower = getUserById(followerId);
        User followed = getUserById(followedId);

        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowed(followed);
        followRepository.save(follow);
        
        // Bildirim oluştur
        notificationService.createFollowNotification(followerId, followedId);
    }

    @Transactional
    public void unfollowUser(Long followerId, Long followedId) {
        Optional<Follow> follow = followRepository.findByFollowerIdAndFollowedId(followerId, followedId);
        if (follow.isPresent()) {
            followRepository.delete(follow.get());
        }
    }

    public boolean isFollowing(Long followerId, Long followedId) {
        return followRepository.existsByFollowerIdAndFollowedId(followerId, followedId);
    }

    public List<UserProfileDTO> getFollowers(Long userId) {
        List<Follow> follows = followRepository.findByFollowedId(userId);
        Long currentUserId = getCurrentUserId();
        return follows.stream()
                .map(Follow::getFollower)
                .map(user -> buildUserProfileDTO(user, currentUserId))
                .collect(Collectors.toList());
    }

    public List<UserProfileDTO> getFollowing(Long userId) {
        List<Follow> follows = followRepository.findByFollowerId(userId);
        Long currentUserId = getCurrentUserId();
        return follows.stream()
                .map(Follow::getFollowed)
                .map(user -> buildUserProfileDTO(user, currentUserId))
                .collect(Collectors.toList());
    }

    private UserProfileDTO buildUserProfileDTO(User user, Long currentUserId) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setBio(user.getBio());
        dto.setAvatarUrl(user.getAvatarUrl());

        // Takipçi/Takip edilen sayıları
        dto.setFollowerCount(followRepository.countByFollowedId(user.getId()));
        dto.setFollowingCount(followRepository.countByFollowerId(user.getId()));

        // Takip ediliyor mu
        if (currentUserId != null && !currentUserId.equals(user.getId())) {
            dto.setIsFollowing(followRepository.existsByFollowerIdAndFollowedId(currentUserId, user.getId()));
        } else {
            dto.setIsFollowing(false);
        }

        // Kendi profili mi
        dto.setIsOwnProfile(currentUserId != null && currentUserId.equals(user.getId()));

        // Kütüphane girişleri
        List<LibraryEntryDTO> libraryEntries = new ArrayList<>();
        libraryEntries.addAll(libraryService.getLibraryEntries(user.getId(), "READ"));
        libraryEntries.addAll(libraryService.getLibraryEntries(user.getId(), "TO_READ"));
        dto.setLibraryEntries(libraryEntries);

        // Özel listeler
        dto.setCustomLists(customListService.getUserCustomLists(user.getId()));

        // Son aktiviteler
        Pageable pageable = PageRequest.of(0, 10);
        List<Activity> activities = activityRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .getContent();
        List<ActivityDTO> activityDTOs = activities.stream()
                .map(activity -> feedService.convertToActivityDTO(activity, currentUserId))
                .collect(Collectors.toList());
        dto.setRecentActivities(activityDTOs);

        return dto;
    }
}


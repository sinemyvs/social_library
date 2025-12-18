package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    private Long id;
    private String username;
    private String email;
    private String bio;
    private String avatarUrl;
    private Long followerCount;
    private Long followingCount;
    private Boolean isFollowing; // Mevcut kullanıcı bu kullanıcıyı takip ediyor mu
    private Boolean isOwnProfile; // Bu mevcut kullanıcının profili mi
    private List<LibraryEntryDTO> libraryEntries; // Duruma göre gruplandırılmış
    private List<CustomListDTO> customLists;
    private List<ActivityDTO> recentActivities;
}







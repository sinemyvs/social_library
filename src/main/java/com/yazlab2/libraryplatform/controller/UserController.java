package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.UserProfileDTO;
import com.yazlab2.libraryplatform.dto.UpdateProfileRequestDTO;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileDTO> getCurrentUserProfile() {
        Long userId = userService.getCurrentUserId();
        UserProfileDTO profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable Long userId) {
        UserProfileDTO profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<UserProfileDTO> getUserProfileByUsername(@PathVariable String username) {
        UserProfileDTO profile = userService.getUserProfileByUsername(username);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileDTO> updateProfile(@Valid @RequestBody UpdateProfileRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        UserProfileDTO updatedProfile = userService.updateProfile(userId, request);
        return ResponseEntity.ok(updatedProfile);
    }

    @PostMapping("/{userId}/follow")
    public ResponseEntity<?> followUser(@PathVariable Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        userService.followUser(currentUserId, userId);
        return ResponseEntity.ok().body("User followed successfully");
    }

    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<?> unfollowUser(@PathVariable Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        userService.unfollowUser(currentUserId, userId);
        return ResponseEntity.ok().body("User unfollowed successfully");
    }

    @GetMapping("/{userId}/is-following")
    public ResponseEntity<Boolean> isFollowing(@PathVariable Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        boolean isFollowing = userService.isFollowing(currentUserId, userId);
        return ResponseEntity.ok(isFollowing);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserProfileDTO>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<UserProfileDTO> results = userService.searchUsers(query, page, size);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserProfileDTO>> getFollowers(@PathVariable Long userId) {
        List<UserProfileDTO> followers = userService.getFollowers(userId);
        return ResponseEntity.ok(followers);
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserProfileDTO>> getFollowing(@PathVariable Long userId) {
        List<UserProfileDTO> following = userService.getFollowing(userId);
        return ResponseEntity.ok(following);
    }
}






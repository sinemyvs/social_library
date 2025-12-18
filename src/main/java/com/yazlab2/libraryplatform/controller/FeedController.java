package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.FeedResponseDTO;
import com.yazlab2.libraryplatform.service.FeedService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FeedController {

    private final FeedService feedService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<FeedResponseDTO> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        
        Long userId = userService.getCurrentUserId();
        FeedResponseDTO feed = feedService.getFeed(userId, page, size);
        return ResponseEntity.ok(feed);
    }
}


package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.CustomListDTO;
import com.yazlab2.libraryplatform.dto.CustomListRequestDTO;
import com.yazlab2.libraryplatform.dto.CustomListItemRequestDTO;
import com.yazlab2.libraryplatform.service.CustomListService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/custom-lists")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomListController {

    private final CustomListService customListService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CustomListDTO> createCustomList(@Valid @RequestBody CustomListRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        CustomListDTO list = customListService.createCustomList(userId, request);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/me")
    public ResponseEntity<List<CustomListDTO>> getMyCustomLists() {
        Long userId = userService.getCurrentUserId();
        List<CustomListDTO> lists = customListService.getUserCustomLists(userId);
        return ResponseEntity.ok(lists);
    }

    @GetMapping("/{listId}")
    public ResponseEntity<CustomListDTO> getCustomList(@PathVariable Long listId) {
        Long currentUserId = userService.getCurrentUserId();
        CustomListDTO list = customListService.getCustomList(listId, currentUserId);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{listId}")
    public ResponseEntity<CustomListDTO> updateCustomList(
            @PathVariable Long listId,
            @Valid @RequestBody CustomListRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        CustomListDTO updatedList = customListService.updateCustomList(userId, listId, request);
        return ResponseEntity.ok(updatedList);
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<?> deleteCustomList(@PathVariable Long listId) {
        Long userId = userService.getCurrentUserId();
        customListService.deleteCustomList(userId, listId);
        return ResponseEntity.ok().body("Custom list deleted successfully");
    }

    @PostMapping("/{listId}/items")
    public ResponseEntity<?> addItemToCustomList(
            @PathVariable Long listId,
            @Valid @RequestBody CustomListItemRequestDTO request) {
        Long userId = userService.getCurrentUserId();
        customListService.addItemToCustomList(userId, listId, request);
        return ResponseEntity.ok().body("Item added to custom list successfully");
    }

    @DeleteMapping("/{listId}/items/{itemId}")
    public ResponseEntity<?> removeItemFromCustomList(
            @PathVariable Long listId,
            @PathVariable Long itemId) {
        Long userId = userService.getCurrentUserId();
        customListService.removeItemFromCustomList(userId, listId, itemId);
        return ResponseEntity.ok().body("Item removed from custom list successfully");
    }
}







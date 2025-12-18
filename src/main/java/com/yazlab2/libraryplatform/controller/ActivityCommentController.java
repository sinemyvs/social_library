package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.ActivityCommentDTO;
import com.yazlab2.libraryplatform.service.ActivityCommentService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Aktivite yorumları için REST API endpoint'lerini sağlayan controller sınıfı.
 * Postlar üzerindeki yorumların oluşturulması, güncellenmesi, silinmesi ve listelenmesi işlemlerini yönetir.
 */
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ActivityCommentController {

    private final ActivityCommentService activityCommentService;
    private final UserService userService;

    /**
     * Belirli bir aktiviteye ait tüm yorumları getirir.
     *
     * @param activityId Yorumları getirilecek aktivite ID'si
     * @return Aktivite yorumları listesi
     */
    @GetMapping("/{activityId}/comments")
    public ResponseEntity<List<ActivityCommentDTO>> getComments(@PathVariable Long activityId) {
        Long currentUserId = userService.getCurrentUserId();
        List<ActivityCommentDTO> comments = activityCommentService.getActivityComments(activityId, currentUserId);
        return ResponseEntity.ok(comments);
    }

    /**
     * Yeni bir aktivite yorumu oluşturur.
     *
     * @param activityId Yorum yapılacak aktivite ID'si
     * @param request Yorum içeriğini içeren request body
     * @return Oluşturulan yorum DTO'su
     */
    @PostMapping("/{activityId}/comments")
    public ResponseEntity<ActivityCommentDTO> createComment(
            @PathVariable Long activityId,
            @RequestBody CreateCommentRequest request) {
        Long userId = userService.getCurrentUserId();
        ActivityCommentDTO comment = activityCommentService.createComment(userId, activityId, request.getContent());
        return ResponseEntity.ok(comment);
    }

    /**
     * Mevcut bir yorumu günceller.
     * Sadece yorum sahibi bu işlemi yapabilir.
     *
     * @param commentId Güncellenecek yorum ID'si
     * @param request Yeni yorum içeriğini içeren request body
     * @return Güncellenmiş yorum DTO'su
     */
    @PutMapping("/comments/{commentId}")
    public ResponseEntity<ActivityCommentDTO> updateComment(
            @PathVariable Long commentId,
            @RequestBody UpdateCommentRequest request) {
        Long userId = userService.getCurrentUserId();
        ActivityCommentDTO comment = activityCommentService.updateComment(userId, commentId, request.getContent());
        return ResponseEntity.ok(comment);
    }

    /**
     * Belirli bir yorumu siler.
     * Sadece yorum sahibi bu işlemi yapabilir.
     *
     * @param commentId Silinecek yorum ID'si
     * @return Başarı mesajı
     */
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId) {
        Long userId = userService.getCurrentUserId();
        activityCommentService.deleteComment(userId, commentId);
        return ResponseEntity.ok().body("Yorum başarıyla silindi");
    }

    /**
     * Yorum oluşturma isteği için DTO sınıfı.
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateCommentRequest {
        private String content;
    }

    /**
     * Yorum güncelleme isteği için DTO sınıfı.
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateCommentRequest {
        private String content;
    }
}



package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.NotificationDTO;
import com.yazlab2.libraryplatform.service.NotificationService;
import com.yazlab2.libraryplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bildirim işlemleri için REST API endpoint'lerini sağlayan controller sınıfı.
 * Kullanıcıların bildirimlerini görüntüleme, okundu işaretleme gibi işlemleri yönetir.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    /**
     * Giriş yapmış kullanıcının tüm bildirimlerini getirir.
     *
     * @return Kullanıcının bildirim listesi
     */
    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications() {
        Long userId = userService.getCurrentUserId();
        List<NotificationDTO> notifications = notificationService.getUserNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Giriş yapmış kullanıcının okunmamış bildirim sayısını getirir.
     *
     * @return Okunmamış bildirim sayısı
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {
        Long userId = userService.getCurrentUserId();
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * Belirli bir bildirimi okundu olarak işaretler.
     *
     * @param notificationId İşaretlenecek bildirim ID'si
     * @return Başarı mesajı
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId) {
        Long userId = userService.getCurrentUserId();
        notificationService.markAsRead(notificationId, userId);
        return ResponseEntity.ok().body("Bildirim okundu olarak işaretlendi");
    }

    /**
     * Giriş yapmış kullanıcının tüm okunmamış bildirimlerini okundu olarak işaretler.
     *
     * @return Başarı mesajı
     */
    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead() {
        Long userId = userService.getCurrentUserId();
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().body("Tüm bildirimler okundu olarak işaretlendi");
    }
}



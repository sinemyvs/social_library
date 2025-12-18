package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.yazlab2.libraryplatform.model.Notification;

import java.time.LocalDateTime;

/**
 * Bildirim verilerini transfer etmek için kullanılan DTO sınıfı.
 * Frontend'e bildirim bilgilerini aktarmak için kullanılır.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private Long actorId;
    private String actorUsername;
    private String actorAvatarUrl;
    private Notification.NotificationType type;
    private Boolean isRead;
    private Long relatedUserId;
    private Long relatedReviewId;
    private Long relatedActivityId;
    private Long relatedCommentId;
    private String message;
    private LocalDateTime createdAt;
}


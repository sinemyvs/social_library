package com.yazlab2.libraryplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Kullanıcı bildirimlerini temsil eden entity sınıfı.
 * Kullanıcılara takip, beğeni, yorum gibi etkileşimler hakkında bildirimler gönderilir.
 */
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Bildirimi alan kullanıcı.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Bildirimi oluşturan kullanıcı (takip eden, beğenen, yorum yapan vb.).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    /**
     * Bildirim tipi (FOLLOW, LIKE_REVIEW, COMMENT, NEW_ACTIVITY).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    /**
     * Bildirimin okunup okunmadığını belirten flag.
     */
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    /**
     * İlgili kullanıcı ID'si (takip edilen kullanıcı için).
     */
    @Column(name = "related_user_id")
    private Long relatedUserId;

    /**
     * İlgili yorum ID'si (beğenilen yorum için).
     */
    @Column(name = "related_review_id")
    private Long relatedReviewId;

    /**
     * İlgili aktivite ID'si (yorum yapılan post için).
     */
    @Column(name = "related_activity_id")
    private Long relatedActivityId;

    /**
     * Yapılan yorum ID'si (post üzerindeki yorum için).
     */
    @Column(name = "related_comment_id")
    private Long relatedCommentId;

    /**
     * Bildirim mesajı (kullanıcıya gösterilecek metin).
     */
    @Column(length = 500)
    private String message;

    /**
     * Bildirimin oluşturulma tarihi.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Bildirim tipleri enum'u.
     */
    public enum NotificationType {
        /** Birisi kullanıcıyı takip etti. */
        FOLLOW,
        /** Birisi kullanıcının yorumunu veya puanlamasını beğendi. */
        LIKE_REVIEW,
        /** Birisi kullanıcının postuna yorum yaptı. */
        COMMENT,
        /** Takip edilen birinin yeni aktivitesi. */
        NEW_ACTIVITY
    }
}


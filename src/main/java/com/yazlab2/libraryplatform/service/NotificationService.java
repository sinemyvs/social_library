package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.NotificationDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.Notification;
import com.yazlab2.libraryplatform.model.User;
import com.yazlab2.libraryplatform.repository.NotificationRepository;
import com.yazlab2.libraryplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Bildirim işlemlerini yöneten servis sınıfı.
 * Kullanıcılara gönderilecek bildirimlerin oluşturulması, okunması ve listelenmesi işlemlerini gerçekleştirir.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /**
     * Belirli bir kullanıcının tüm bildirimlerini tarih sırasına göre (yeni -> eski) getirir.
     *
     * @param userId Bildirimleri getirilecek kullanıcı ID'si
     * @return Kullanıcının bildirim listesi
     */
    public List<NotificationDTO> getUserNotifications(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Belirli bir kullanıcının okunmamış bildirim sayısını getirir.
     *
     * @param userId Kullanıcı ID'si
     * @return Okunmamış bildirim sayısı
     */
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    /**
     * Belirli bir bildirimi okundu olarak işaretler.
     * Sadece bildirimin sahibi bu işlemi yapabilir.
     *
     * @param notificationId İşaretlenecek bildirim ID'si
     * @param userId İşlemi yapan kullanıcı ID'si
     * @throws RuntimeException Bildirim bulunamazsa veya yetkisiz erişim durumunda
     */
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    /**
     * Belirli bir kullanıcının tüm okunmamış bildirimlerini okundu olarak işaretler.
     *
     * @param userId Kullanıcı ID'si
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        notifications.stream()
                .filter(n -> !n.getIsRead())
                .forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(notifications);
    }

    /**
     * Takip etme bildirimi oluşturur.
     * Bir kullanıcı başka bir kullanıcıyı takip ettiğinde çağrılır.
     *
     * @param followerId Takip eden kullanıcı ID'si
     * @param followedId Takip edilen kullanıcı ID'si
     */
    @Transactional
    public void createFollowNotification(Long followerId, Long followedId) {
        User followed = userRepository.findById(followedId)
                .orElseThrow(() -> new ResourceNotFoundException("User", followedId));
        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", followerId));

        Notification notification = new Notification();
        notification.setUser(followed);
        notification.setActor(follower);
        notification.setType(Notification.NotificationType.FOLLOW);
        notification.setIsRead(false);
        notification.setRelatedUserId(followerId);
        notification.setMessage(follower.getUsername() + " sizi takip etmeye başladı");

        notificationRepository.save(notification);
    }

    /**
     * Yorum beğenme bildirimi oluşturur.
     * Bir kullanıcı başka bir kullanıcının yorumunu beğendiğinde çağrılır.
     * Kullanıcı kendi yorumunu beğenirse bildirim gönderilmez.
     *
     * @param reviewId Beğenilen yorum ID'si
     * @param likerId Beğenen kullanıcı ID'si
     * @param reviewOwnerId Yorum sahibi kullanıcı ID'si
     */
    @Transactional
    public void createLikeReviewNotification(Long reviewId, Long likerId, Long reviewOwnerId) {
        if (likerId.equals(reviewOwnerId)) {
            return;
        }

        User reviewOwner = userRepository.findById(reviewOwnerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", reviewOwnerId));
        User liker = userRepository.findById(likerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", likerId));

        Notification notification = new Notification();
        notification.setUser(reviewOwner);
        notification.setActor(liker);
        notification.setType(Notification.NotificationType.LIKE_REVIEW);
        notification.setIsRead(false);
        notification.setRelatedReviewId(reviewId);
        notification.setMessage(liker.getUsername() + " yorumunuzu beğendi");

        notificationRepository.save(notification);
    }

    /**
     * Post yorum bildirimi oluşturur.
     * Bir kullanıcı başka bir kullanıcının postuna yorum yaptığında çağrılır.
     * Kullanıcı kendi postuna yorum yaparsa bildirim gönderilmez.
     *
     * @param activityId Yorum yapılan aktivite/post ID'si
     * @param commentId Oluşturulan yorum ID'si
     * @param commenterId Yorum yapan kullanıcı ID'si
     * @param activityOwnerId Post sahibi kullanıcı ID'si
     */
    @Transactional
    public void createCommentNotification(Long activityId, Long commentId, Long commenterId, Long activityOwnerId) {
        if (commenterId.equals(activityOwnerId)) {
            return;
        }

        User activityOwner = userRepository.findById(activityOwnerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", activityOwnerId));
        User commenter = userRepository.findById(commenterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", commenterId));

        Notification notification = new Notification();
        notification.setUser(activityOwner);
        notification.setActor(commenter);
        notification.setType(Notification.NotificationType.COMMENT);
        notification.setIsRead(false);
        notification.setRelatedActivityId(activityId);
        notification.setRelatedCommentId(commentId);
        notification.setMessage(commenter.getUsername() + " postunuza yorum yaptı");

        notificationRepository.save(notification);
    }

    /**
     * Puanlama beğenme bildirimi oluşturur.
     * Bir kullanıcı başka bir kullanıcının puanlamasını beğendiğinde çağrılır.
     * Kullanıcı kendi puanlamasını beğenirse bildirim gönderilmez.
     *
     * @param ratingId Beğenilen puanlama ID'si
     * @param likerId Beğenen kullanıcı ID'si
     * @param ratingOwnerId Puanlama sahibi kullanıcı ID'si
     */
    @Transactional
    public void createLikeRatingNotification(Long ratingId, Long likerId, Long ratingOwnerId) {
        if (likerId.equals(ratingOwnerId)) {
            return;
        }

        User ratingOwner = userRepository.findById(ratingOwnerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", ratingOwnerId));
        User liker = userRepository.findById(likerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", likerId));

        Notification notification = new Notification();
        notification.setUser(ratingOwner);
        notification.setActor(liker);
        notification.setType(Notification.NotificationType.LIKE_REVIEW);
        notification.setIsRead(false);
        notification.setRelatedReviewId(ratingId);
        notification.setMessage(liker.getUsername() + " puanlamanızı beğendi");

        notificationRepository.save(notification);
    }

    /**
     * Notification entity'sini NotificationDTO'ya dönüştürür.
     *
     * @param notification Dönüştürülecek notification entity'si
     * @return NotificationDTO nesnesi
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        
        if (notification.getActor() != null) {
            dto.setActorId(notification.getActor().getId());
            dto.setActorUsername(notification.getActor().getUsername());
            dto.setActorAvatarUrl(notification.getActor().getAvatarUrl());
        }
        
        dto.setType(notification.getType());
        dto.setIsRead(notification.getIsRead());
        dto.setRelatedUserId(notification.getRelatedUserId());
        dto.setRelatedReviewId(notification.getRelatedReviewId());
        dto.setRelatedActivityId(notification.getRelatedActivityId());
        dto.setRelatedCommentId(notification.getRelatedCommentId());
        dto.setMessage(notification.getMessage());
        dto.setCreatedAt(notification.getCreatedAt());
        
        return dto;
    }
}


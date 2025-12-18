package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ActivityCommentDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.Activity;
import com.yazlab2.libraryplatform.model.ActivityComment;
import com.yazlab2.libraryplatform.model.User;
import com.yazlab2.libraryplatform.repository.ActivityCommentRepository;
import com.yazlab2.libraryplatform.repository.ActivityRepository;
import com.yazlab2.libraryplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Aktivite yorumlarını yöneten servis sınıfı.
 * Postlar üzerindeki yorumların oluşturulması, güncellenmesi, silinmesi ve listelenmesi işlemlerini gerçekleştirir.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActivityCommentService {

    private final ActivityCommentRepository activityCommentRepository;
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /**
     * Belirli bir aktiviteye ait tüm yorumları tarih sırasına göre (eski -> yeni) getirir.
     *
     * @param activityId Yorumları getirilecek aktivite ID'si
     * @param currentUserId İşlemi yapan kullanıcı ID'si (kendi yorumlarını belirlemek için)
     * @return Aktivite yorumları listesi
     */
    public List<ActivityCommentDTO> getActivityComments(Long activityId, Long currentUserId) {
        List<ActivityComment> comments = activityCommentRepository.findByActivityIdOrderByCreatedAtAsc(activityId);
        return comments.stream()
                .map(comment -> convertToDTO(comment, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Yeni bir aktivite yorumu oluşturur.
     * Yorum oluşturulduğunda post sahibine bildirim gönderilir.
     *
     * @param userId Yorum yapan kullanıcı ID'si
     * @param activityId Yorum yapılacak aktivite ID'si
     * @param content Yorum içeriği
     * @return Oluşturulan yorum DTO'su
     */
    @Transactional
    public ActivityCommentDTO createComment(Long userId, Long activityId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity", activityId));

        ActivityComment comment = new ActivityComment();
        comment.setActivity(activity);
        comment.setUser(user);
        comment.setContent(content);

        comment = activityCommentRepository.save(comment);
        
        Long activityOwnerId = activity.getUser().getId();
        notificationService.createCommentNotification(activityId, comment.getId(), userId, activityOwnerId);
        
        return convertToDTO(comment, userId);
    }

    /**
     * Mevcut bir yorumu günceller.
     * Sadece yorum sahibi bu işlemi yapabilir.
     *
     * @param userId İşlemi yapan kullanıcı ID'si
     * @param commentId Güncellenecek yorum ID'si
     * @param content Yeni yorum içeriği
     * @return Güncellenmiş yorum DTO'su
     * @throws IllegalArgumentException Kullanıcı yorum sahibi değilse
     */
    @Transactional
    public ActivityCommentDTO updateComment(Long userId, Long commentId, String content) {
        ActivityComment comment = activityCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("ActivityComment", commentId));

        if (!comment.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own comments");
        }

        comment.setContent(content);
        comment = activityCommentRepository.save(comment);
        return convertToDTO(comment, userId);
    }

    /**
     * Belirli bir yorumu siler.
     * Sadece yorum sahibi bu işlemi yapabilir.
     *
     * @param userId İşlemi yapan kullanıcı ID'si
     * @param commentId Silinecek yorum ID'si
     * @throws IllegalArgumentException Kullanıcı yorum sahibi değilse
     */
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        ActivityComment comment = activityCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("ActivityComment", commentId));

        if (!comment.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own comments");
        }

        activityCommentRepository.delete(comment);
    }

    /**
     * ActivityComment entity'sini ActivityCommentDTO'ya dönüştürür.
     *
     * @param comment Dönüştürülecek comment entity'si
     * @param currentUserId İşlemi yapan kullanıcı ID'si
     * @return ActivityCommentDTO nesnesi
     */
    private ActivityCommentDTO convertToDTO(ActivityComment comment, Long currentUserId) {
        ActivityCommentDTO dto = new ActivityCommentDTO();
        dto.setId(comment.getId());
        dto.setActivityId(comment.getActivity().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setUsername(comment.getUser().getUsername());
        dto.setAvatarUrl(comment.getUser().getAvatarUrl());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        dto.setIsOwnComment(currentUserId != null && currentUserId.equals(comment.getUser().getId()));
        return dto;
    }
}


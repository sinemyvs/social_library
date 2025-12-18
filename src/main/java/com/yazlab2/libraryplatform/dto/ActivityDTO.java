package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityDTO {
    private Long id;
    private UserInfoDTO user;
    private String activityType; // "RATING" veya "REVIEW"
    private String actionText; // Örn: "bir filmi oyladı", "bir kitap hakkında yorum yaptı"
    private LocalDateTime createdAt;
    private String timeAgo; // Örn: "3 saat önce"
    
    // PUANLAMA aktivitesi için
    private Integer score; // 1-10
    private Long ratingId;
    private ContentInfoDTO content;
    
    // YORUM aktivitesi için
    private String reviewExcerpt; // İlk 150-200 karakter
    private Long reviewId;
    private ContentInfoDTO reviewContent;
    
    // Etkileşim sayıları
    private Long likeCount;
    private Boolean isLikedByCurrentUser;
    private Long commentCount; // Bu aktivitedeki yorum sayısı
}


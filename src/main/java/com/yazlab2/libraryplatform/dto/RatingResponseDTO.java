package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingResponseDTO {
    private Long id;
    private Integer score;
    private ContentInfoDTO content;
    private UserInfoDTO user;
    private String createdAt;
    private String updatedAt;
}







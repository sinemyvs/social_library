package com.yazlab2.libraryplatform.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequestDTO {
    
    @Size(max = 500, message = "Bio must be at most 500 characters")
    private String bio;
    
    private String avatarUrl;
}







package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomListDTO {
    private Long id;
    private String name;
    private String description;
    private Integer itemCount;
    private List<ContentInfoDTO> items;
    private String createdAt;
}







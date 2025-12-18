package com.yazlab2.libraryplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryEntryDTO {
    private Long id;
    private ContentInfoDTO content;
    private String status; // "READ", "TO_READ"
    private String createdAt;
}







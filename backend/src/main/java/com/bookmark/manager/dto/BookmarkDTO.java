package com.bookmark.manager.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookmarkDTO {
    private Long id;
    private String title;
    private String url;
    private String description;
    private Long folderId;
    private Long userId;
    private String iconUrl;
    private Integer sortOrder;
    private Integer visitCount;
    private LocalDateTime lastVisitTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

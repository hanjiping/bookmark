package com.bookmark.manager.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookmarkFolderDTO {
    private Long id;
    private String name;
    private Long parentId;
    private Long userId;
    private Integer sortOrder;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private List<BookmarkDTO> bookmarks;
    private List<BookmarkFolderDTO> subFolders;
}

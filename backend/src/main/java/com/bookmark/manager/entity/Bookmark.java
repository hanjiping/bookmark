package com.bookmark.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("bookmark")
public class Bookmark {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String url;

    private String description;

    private Long folderId;

    private Long userId;

    private String iconUrl;

    private Integer sortOrder = 0;

    private Integer visitCount = 0;

    private LocalDateTime lastVisitTime;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}

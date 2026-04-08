package com.bookmark.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@TableName("bookmark_folder")
public class BookmarkFolder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long parentId;

    private Long userId;

    private Integer sortOrder = 0;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}

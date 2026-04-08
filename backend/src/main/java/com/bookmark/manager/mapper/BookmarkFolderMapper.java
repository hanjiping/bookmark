package com.bookmark.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmark.manager.entity.BookmarkFolder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookmarkFolderMapper extends BaseMapper<BookmarkFolder> {
    
    @Select("SELECT * FROM bookmark_folder WHERE user_id = #{userId} AND parent_id = #{parentId} ORDER BY sort_order ASC")
    List<BookmarkFolder> selectByUserIdAndParentId(@Param("userId") Long userId, @Param("parentId") Long parentId);
    
    @Select("SELECT * FROM bookmark_folder WHERE user_id = #{userId} ORDER BY sort_order ASC")
    List<BookmarkFolder> selectByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM bookmark_folder WHERE user_id = #{userId} AND parent_id IS NULL ORDER BY sort_order ASC")
    List<BookmarkFolder> selectRootFoldersByUserId(@Param("userId") Long userId);
}

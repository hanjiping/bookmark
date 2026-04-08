package com.bookmark.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmark.manager.entity.Bookmark;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookmarkMapper extends BaseMapper<Bookmark> {
    
    @Select("SELECT * FROM bookmark WHERE user_id = #{userId} AND folder_id = #{folderId} ORDER BY sort_order ASC")
    List<Bookmark> selectByUserIdAndFolderId(@Param("userId") Long userId, @Param("folderId") Long folderId);
    
    @Select("SELECT * FROM bookmark WHERE user_id = #{userId} ORDER BY created_time DESC")
    List<Bookmark> selectByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM bookmark WHERE user_id = #{userId} AND title LIKE CONCAT('%', #{keyword}, '%')")
    List<Bookmark> selectByUserIdAndTitleContaining(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    @Select("SELECT * FROM bookmark WHERE user_id = #{userId} AND url LIKE CONCAT('%', #{keyword}, '%')")
    List<Bookmark> selectByUserIdAndUrlContaining(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    @Select("SELECT * FROM bookmark WHERE folder_id = #{folderId} AND title LIKE CONCAT('%', #{keyword}, '%')")
    List<Bookmark> selectByFolderIdAndTitleContaining(@Param("folderId") Long folderId, @Param("keyword") String keyword);
    
    @Select("SELECT * FROM bookmark WHERE user_id = #{userId} AND folder_id IS NULL ORDER BY sort_order ASC")
    List<Bookmark> selectUncategorizedByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM bookmark WHERE folder_id = #{folderId} AND url LIKE CONCAT('%', #{keyword}, '%')")
    List<Bookmark> selectByFolderIdAndUrlContaining(@Param("folderId") Long folderId, @Param("keyword") String keyword);
}

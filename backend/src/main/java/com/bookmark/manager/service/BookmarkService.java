package com.bookmark.manager.service;

import com.bookmark.manager.dto.BookmarkDTO;
import com.bookmark.manager.entity.Bookmark;
import com.bookmark.manager.mapper.BookmarkMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookmarkService {

    @Resource
    private BookmarkMapper bookmarkMapper;

    public List<BookmarkDTO> getAllBookmarks(Long userId) {
        return bookmarkMapper.selectByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BookmarkDTO> getBookmarksByFolderId(Long userId, Long folderId) {
        return bookmarkMapper.selectByUserIdAndFolderId(userId, folderId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BookmarkDTO getBookmarkById(Long id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null) {
            throw new RuntimeException("Bookmark not found with id: " + id);
        }
        return convertToDTO(bookmark);
    }

    public BookmarkDTO createBookmark(Long userId, BookmarkDTO bookmarkDTO) {
        Bookmark bookmark = new Bookmark();
        BeanUtils.copyProperties(bookmarkDTO, bookmark);
        bookmark.setUserId(userId);
        bookmark.setVisitCount(0);
        bookmark.setCreatedTime(LocalDateTime.now());
        
        bookmarkMapper.insert(bookmark);
        return convertToDTO(bookmark);
    }

    public BookmarkDTO updateBookmark(Long id, BookmarkDTO bookmarkDTO) {
        Bookmark existingBookmark = bookmarkMapper.selectById(id);
        if (existingBookmark == null) {
            throw new RuntimeException("Bookmark not found with id: " + id);
        }
        
        BeanUtils.copyProperties(bookmarkDTO, existingBookmark, "id", "createdTime");
        existingBookmark.setUpdatedTime(LocalDateTime.now());
        
        bookmarkMapper.updateById(existingBookmark);
        return convertToDTO(existingBookmark);
    }

    public void deleteBookmark(Long id) {
        if (bookmarkMapper.selectById(id) == null) {
            throw new RuntimeException("Bookmark not found with id: " + id);
        }
        bookmarkMapper.deleteById(id);
    }

    public List<BookmarkDTO> getUncategorizedBookmarks(Long userId) {
        return bookmarkMapper.selectUncategorizedByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BookmarkDTO> searchBookmarks(Long userId, Long folderId, String titleKeyword, String urlKeyword) {
        List<Bookmark> byTitle = new ArrayList<>();
        List<Bookmark> byUrl = new ArrayList<>();
        
        if (titleKeyword != null && !titleKeyword.isEmpty()) {
            // 按标题搜索
            if (folderId != null) {
                byTitle = bookmarkMapper.selectByFolderIdAndTitleContaining(folderId, titleKeyword);
            } else {
                byTitle = bookmarkMapper.selectByUserIdAndTitleContaining(userId, titleKeyword);
            }
        }
        
        if (urlKeyword != null && !urlKeyword.isEmpty()) {
            // 按URL搜索
            if (folderId != null) {
                byUrl = bookmarkMapper.selectByFolderIdAndUrlContaining(folderId, urlKeyword);
            } else {
                byUrl = bookmarkMapper.selectByUserIdAndUrlContaining(userId, urlKeyword);
            }
        }
        
        // 如果两个关键词都填了，取交集（同时满足标题和URL）
        if (titleKeyword != null && !titleKeyword.isEmpty() && 
            urlKeyword != null && !urlKeyword.isEmpty()) {
            // 将byUrl的结果转为Set方便查找
            java.util.Set<Long> urlIds = byUrl.stream()
                .map(Bookmark::getId)
                .collect(java.util.stream.Collectors.toSet());
            
            // 返回同时满足两个条件的结果
            return byTitle.stream()
                .filter(b -> urlIds.contains(b.getId()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        }
        
        // 只填了一个关键词，合并结果去重
        Map<Long, BookmarkDTO> result = byTitle.stream()
                .collect(Collectors.toMap(Bookmark::getId, this::convertToDTO, (a, b) -> a));
        byUrl.stream()
                .forEach(b -> result.putIfAbsent(b.getId(), convertToDTO(b)));
        return new ArrayList<>(result.values());
    }

    public void incrementVisitCount(Long id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null) {
            throw new RuntimeException("Bookmark not found with id: " + id);
        }
        bookmark.setVisitCount(bookmark.getVisitCount() + 1);
        bookmark.setLastVisitTime(LocalDateTime.now());
        bookmarkMapper.updateById(bookmark);
    }

    private BookmarkDTO convertToDTO(Bookmark bookmark) {
        BookmarkDTO dto = new BookmarkDTO();
        BeanUtils.copyProperties(bookmark, dto);
        return dto;
    }
}

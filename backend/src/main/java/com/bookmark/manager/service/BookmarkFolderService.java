package com.bookmark.manager.service;

import com.bookmark.manager.dto.BookmarkFolderDTO;
import com.bookmark.manager.entity.BookmarkFolder;
import com.bookmark.manager.mapper.BookmarkFolderMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookmarkFolderService {

    @Resource
    private BookmarkFolderMapper folderMapper;

    public List<BookmarkFolderDTO> getAllFolders(Long userId) {
        return folderMapper.selectByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BookmarkFolderDTO> getRootFolders(Long userId) {
        List<BookmarkFolder> rootFolders = folderMapper.selectRootFoldersByUserId(userId);
        return rootFolders.stream()
                .map(this::convertToDTO)
                .map(folder -> buildFolderTree(folder, userId))
                .collect(Collectors.toList());
    }
    
    private BookmarkFolderDTO buildFolderTree(BookmarkFolderDTO folder, Long userId) {
        // 递归构建文件夹树
        List<BookmarkFolder> subFolders = folderMapper.selectByUserIdAndParentId(userId, folder.getId());
        List<BookmarkFolderDTO> subFolderDTOs = subFolders.stream()
                .map(this::convertToDTO)
                .map(sf -> buildFolderTree(sf, userId))
                .collect(Collectors.toList());
        folder.setSubFolders(subFolderDTOs);
        return folder;
    }

    public List<BookmarkFolderDTO> getSubFolders(Long userId, Long parentId) {
        return folderMapper.selectByUserIdAndParentId(userId, parentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookmarkFolderDTO> getChildFolders(Long userId, Long parentId) {
        return folderMapper.selectByUserIdAndParentId(userId, parentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BookmarkFolderDTO getFolderById(Long id) {
        BookmarkFolder folder = folderMapper.selectById(id);
        if (folder == null) {
            throw new RuntimeException("Folder not found with id: " + id);
        }
        return convertToDTO(folder);
    }

    public BookmarkFolderDTO createFolder(Long userId, BookmarkFolderDTO folderDTO) {
        BookmarkFolder folder = new BookmarkFolder();
        BeanUtils.copyProperties(folderDTO, folder);
        folder.setUserId(userId);
        folder.setCreatedTime(LocalDateTime.now());
        
        folderMapper.insert(folder);
        return convertToDTO(folder);
    }

    public BookmarkFolderDTO updateFolder(Long id, BookmarkFolderDTO folderDTO) {
        BookmarkFolder existingFolder = folderMapper.selectById(id);
        if (existingFolder == null) {
            throw new RuntimeException("Folder not found with id: " + id);
        }
        
        BeanUtils.copyProperties(folderDTO, existingFolder, "id", "createdTime");
        existingFolder.setUpdatedTime(LocalDateTime.now());
        
        folderMapper.updateById(existingFolder);
        return convertToDTO(existingFolder);
    }

    public void deleteFolder(Long id) {
        if (folderMapper.selectById(id) == null) {
            throw new RuntimeException("Folder not found with id: " + id);
        }
        folderMapper.deleteById(id);
    }

    private BookmarkFolderDTO convertToDTO(BookmarkFolder folder) {
        BookmarkFolderDTO dto = new BookmarkFolderDTO();
        BeanUtils.copyProperties(folder, dto);
        return dto;
    }
}

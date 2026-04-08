package com.bookmark.manager.controller;

import com.bookmark.manager.dto.BookmarkFolderDTO;
import com.bookmark.manager.service.BookmarkFolderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/folders")
@CrossOrigin(origins = "*")
public class BookmarkFolderController {

    @Resource
    private BookmarkFolderService folderService;

    @GetMapping
    public List<BookmarkFolderDTO> getAllFolders(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return folderService.getAllFolders(userId);
    }

    @GetMapping("/root")
    public List<BookmarkFolderDTO> getRootFolders(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return folderService.getRootFolders(userId);
    }

    @GetMapping("/parent/{parentId}")
    public List<BookmarkFolderDTO> getSubFolders(@PathVariable Long parentId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return folderService.getSubFolders(userId, parentId);
    }

    @GetMapping("/{id}")
    public BookmarkFolderDTO getFolderById(@PathVariable Long id) {
        return folderService.getFolderById(id);
    }

    @PostMapping
    public BookmarkFolderDTO createFolder(@RequestBody BookmarkFolderDTO folderDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return folderService.createFolder(userId, folderDTO);
    }

    @PutMapping("/{id}")
    public BookmarkFolderDTO updateFolder(@PathVariable Long id, @RequestBody BookmarkFolderDTO folderDTO) {
        return folderService.updateFolder(id, folderDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteFolder(@PathVariable Long id) {
        folderService.deleteFolder(id);
    }
}

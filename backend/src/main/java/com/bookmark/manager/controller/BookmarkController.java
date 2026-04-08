package com.bookmark.manager.controller;

import com.bookmark.manager.dto.BookmarkDTO;
import com.bookmark.manager.service.BookmarkService;
import com.bookmark.manager.service.ChromeBookmarkService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/bookmarks")
@CrossOrigin(origins = "*")
public class BookmarkController {

    @Resource
    private BookmarkService bookmarkService;

    @Resource
    private ChromeBookmarkService chromeBookmarkService;

    @GetMapping
    public List<BookmarkDTO> getAllBookmarks(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return bookmarkService.getAllBookmarks(userId);
    }

    @GetMapping("/folder/{folderId}")
    public List<BookmarkDTO> getBookmarksByFolder(@PathVariable Long folderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return bookmarkService.getBookmarksByFolderId(userId, folderId);
    }

    @GetMapping("/{id}")
    public BookmarkDTO getBookmarkById(@PathVariable Long id) {
        return bookmarkService.getBookmarkById(id);
    }

    @PostMapping
    public BookmarkDTO createBookmark(@RequestBody BookmarkDTO bookmarkDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return bookmarkService.createBookmark(userId, bookmarkDTO);
    }

    @PutMapping("/{id}")
    public BookmarkDTO updateBookmark(@PathVariable Long id, @RequestBody BookmarkDTO bookmarkDTO) {
        return bookmarkService.updateBookmark(id, bookmarkDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteBookmark(@PathVariable Long id) {
        bookmarkService.deleteBookmark(id);
    }

    @GetMapping("/search")
    public List<BookmarkDTO> searchBookmarks(@RequestParam(required = false) Long folderId,
                                            @RequestParam(required = false) String titleKeyword,
                                            @RequestParam(required = false) String urlKeyword,
                                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return bookmarkService.searchBookmarks(userId, folderId, titleKeyword, urlKeyword);
    }

    @PostMapping("/{id}/visit")
    public void recordVisit(@PathVariable Long id) {
        bookmarkService.incrementVisitCount(id);
    }

    @GetMapping("/export/chrome")
    public ResponseEntity<byte[]> exportChromeBookmarks(HttpServletRequest request) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        String jsonContent = chromeBookmarkService.exportToChromeFormat(userId);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", "bookmarks.json");
        
        return new ResponseEntity<>(jsonContent.getBytes(StandardCharsets.UTF_8), headers, org.springframework.http.HttpStatus.OK);
    }

    @GetMapping("/export/chrome/html")
    public ResponseEntity<byte[]> exportChromeBookmarksHTML(HttpServletRequest request) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        String htmlContent = chromeBookmarkService.exportToChromeHTML(userId);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);
        headers.setContentDispositionFormData("attachment", "bookmarks.html");
        
        return new ResponseEntity<>(htmlContent.getBytes(StandardCharsets.UTF_8), headers, org.springframework.http.HttpStatus.OK);
    }

    @PostMapping("/import/chrome")
    public ResponseEntity<String> importChromeBookmarks(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("文件不能为空");
            }
            
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                return ResponseEntity.badRequest().body("文件名无效");
            }
            
            // 检查文件大小（限制10MB）
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("文件大小不能超过10MB");
            }
            
            Long userId = (Long) request.getAttribute("userId");
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("文件内容为空");
            }
            
            // 根据文件类型选择解析方式
            if (fileName.toLowerCase().endsWith(".html")) {
                chromeBookmarkService.importFromChromeHTML(content, userId);
            } else if (fileName.toLowerCase().endsWith(".json")) {
                // 验证JSON格式
                content = content.trim();
                if (!content.startsWith("{")) {
                    return ResponseEntity.badRequest().body("文件格式错误：不是有效的JSON文件");
                }
                chromeBookmarkService.importFromChromeFormat(content, userId);
            } else {
                return ResponseEntity.badRequest().body("只支持HTML或JSON格式的书签文件");
            }
            
            return ResponseEntity.ok("导入成功");
        } catch (IOException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("导入失败: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("导入失败: " + e.getMessage());
        }
    }
}

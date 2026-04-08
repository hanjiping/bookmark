package com.bookmark.manager.service;

import com.bookmark.manager.dto.BookmarkDTO;
import com.bookmark.manager.dto.BookmarkFolderDTO;
import com.bookmark.manager.entity.Bookmark;
import com.bookmark.manager.entity.BookmarkFolder;
import com.bookmark.manager.mapper.BookmarkFolderMapper;
import com.bookmark.manager.mapper.BookmarkMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class ChromeBookmarkService {

    @Resource
    private BookmarkService bookmarkService;

    @Resource
    private BookmarkFolderService folderService;

    @Resource
    private BookmarkMapper bookmarkMapper;

    @Resource
    private BookmarkFolderMapper folderMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 导出为Chrome书签格式
     */
    public String exportToChromeFormat(Long userId) throws IOException {
        List<BookmarkFolderDTO> rootFolders = folderService.getRootFolders(userId);
        
        ObjectNode rootNode = objectMapper.createObjectNode();
        rootNode.put("checksum", "1");
        rootNode.put("version", 1);
        
        ObjectNode rootsNode = objectMapper.createObjectNode();
        
        // 构建书签栏
        ObjectNode bookmarkBarNode = buildChromeFolderNodeWithBookmarks("书签栏", rootFolders, userId);
        rootsNode.set("bookmark_bar", bookmarkBarNode);
        
        // 构建其他书签
        ObjectNode otherNode = buildChromeFolderNodeWithBookmarks("其他书签", Collections.emptyList(), userId);
        rootsNode.set("other", otherNode);
        
        rootNode.set("roots", rootsNode);
        
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
    }

    /**
     * 导出为Chrome HTML书签格式
     */
    public String exportToChromeHTML(Long userId) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE NETSCAPE-Bookmark-file-1>\n");
        html.append("<!-- This is an automatically generated file.\n");
        html.append("     It will be read and overwritten.\n");
        html.append("     DO NOT EDIT! -->\n");
        html.append("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n");
        html.append("<TITLE>Bookmarks</TITLE>\n");
        html.append("<H1>Bookmarks</H1>\n");
        html.append("<DL><p>\n");
        
        List<BookmarkFolderDTO> rootFolders = folderService.getRootFolders(userId);
        for (BookmarkFolderDTO folder : rootFolders) {
            buildHTMLFolderRecursive(html, folder, userId, 1);
        }
        
        html.append("</DL><p>\n");
        return html.toString();
    }

    private void buildHTMLFolderRecursive(StringBuilder html, BookmarkFolderDTO folder, Long userId, int indentLevel) {
        String indent = generateIndent(indentLevel);
        
        // 输出文件夹标题
        html.append(indent).append("<DT><H3>").append(escapeHtml(folder.getName())).append("</H3>\n");
        html.append(indent).append("<DL><p>\n");
        
        // 输出该文件夹下的书签
        List<BookmarkDTO> bookmarks = bookmarkService.getBookmarksByFolderId(userId, folder.getId());
        for (BookmarkDTO bookmark : bookmarks) {
            html.append(indent).append("    <DT><A HREF=\"").append(escapeHtml(bookmark.getUrl())).append("\"");
            if (bookmark.getIconUrl() != null && !bookmark.getIconUrl().isEmpty()) {
                html.append(" ICON=\"").append(escapeHtml(bookmark.getIconUrl())).append("\"");
            }
            html.append(">").append(escapeHtml(bookmark.getTitle())).append("</A>\n");
        }
        
        // 递归输出子文件夹
        List<BookmarkFolderDTO> subFolders = folderService.getChildFolders(userId, folder.getId());
        for (BookmarkFolderDTO subFolder : subFolders) {
            buildHTMLFolderRecursive(html, subFolder, userId, indentLevel + 1);
        }
        
        html.append(indent).append("</DL><p>\n");
    }
    
    private String generateIndent(int level) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < level; i++) {
            indent.append("    ");
        }
        return indent.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    /**
     * 从 Chrome HTML书签格式导入
     */
    public void importFromChromeHTML(String htmlContent, Long userId) {
        // 使用栈来维护文件夹层级
        Stack<Long> folderStack = new Stack<>();
        folderStack.push(null); // 根层级
        
        // 解析HTML，识别文件夹和书签
        // Chrome格式：<DT><H3>文件夹名</H3>\n<DL><p>\n...书签...\n</DL><p>
        // 书签格式：<DT><A HREF="url" ...>标题</A>
        
        // 先提取所有标签
        List<Token> tokens = tokenizeHTML(htmlContent);
        
        int count = 0;
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            
            if (token.type == TokenType.FOLDER_START) {
                // 检查是否存在同名文件夹
                String folderName = token.content;
                Long parentId = folderStack.peek();
                Long folderId = findExistingFolder(userId, parentId, folderName);
                
                if (folderId == null) {
                    // 不存在则创建
                    BookmarkFolderDTO folderDTO = new BookmarkFolderDTO();
                    folderDTO.setName(folderName);
                    folderDTO.setParentId(parentId);
                    folderDTO.setUserId(userId);
                    folderDTO.setSortOrder(count++);
                    
                    BookmarkFolderDTO savedFolder = folderService.createFolder(userId, folderDTO);
                    folderStack.push(savedFolder.getId());
                } else {
                    // 已存在，直接使用
                    folderStack.push(folderId);
                }
                
            } else if (token.type == TokenType.FOLDER_END) {
                // 文件夹结束，弹出栈
                if (folderStack.size() > 1) {
                    folderStack.pop();
                }
                
            } else if (token.type == TokenType.BOOKMARK) {
                // 解析书签
                String[] parts = token.content.split("\\|", 3);
                if (parts.length >= 2) {
                    String url = parts[0];
                    String title = parts[1];
                    String iconUrl = parts.length > 2 ? parts[2] : "";
                    
                    // 检查是否已存在相同URL的书签
                    if (!isBookmarkExists(userId, url)) {
                        BookmarkDTO bookmarkDTO = new BookmarkDTO();
                        bookmarkDTO.setTitle(title);
                        bookmarkDTO.setUrl(url);
                        bookmarkDTO.setFolderId(folderStack.peek());
                        bookmarkDTO.setUserId(userId);
                        bookmarkDTO.setDescription("");
                        bookmarkDTO.setIconUrl(iconUrl);
                        bookmarkDTO.setSortOrder(count++);
                        
                        try {
                            bookmarkService.createBookmark(userId, bookmarkDTO);
                        } catch (Exception e) {
                            System.err.println("导入书签失败: " + title + " - " + e.getMessage());
                        }
                    }
                }
            }
        }
    }
    
    private enum TokenType {
        FOLDER_START, FOLDER_END, BOOKMARK
    }
    
    private static class Token {
        TokenType type;
        String content;
        
        Token(TokenType type, String content) {
            this.type = type;
            this.content = content;
        }
    }
    
    private List<Token> tokenizeHTML(String html) {
        List<Token> tokens = new ArrayList<>();
        
        // 按行处理
        String[] lines = html.split("\n");
        
        // 匹配文件夹开始：<DT><H3>名称</H3>
        Pattern folderPattern = Pattern.compile("<DT>\\s*<H3[^>]*>([^<]+)</H3>", Pattern.CASE_INSENSITIVE);
        // 匹配文件夹结束： </DL><p>
        Pattern folderEndPattern = Pattern.compile("</DL>\\s*<p>", Pattern.CASE_INSENSITIVE);
        // 匹配文件夹开始标记：<DL><p>
        Pattern folderStartPattern = Pattern.compile("<DL>\\s*<p>", Pattern.CASE_INSENSITIVE);
        // 匹配书签：<DT><A HREF="url" ...>title</A>
        Pattern bookmarkPattern = Pattern.compile("<DT>\\s*<A\\s+HREF=\"([^\"]+)\"[^>]*>([^<]+)</A>", Pattern.CASE_INSENSITIVE);
        // 匹配ICON属性：ICON="url"
        Pattern iconPattern = Pattern.compile("ICON=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            
            // 检查是否是文件夹名称行
            Matcher folderMatcher = folderPattern.matcher(line);
            if (folderMatcher.find()) {
                String folderName = folderMatcher.group(1).trim();
                
                // 查看下一行，如果是 <DL><p>，说明这是文件夹开始
                if (i + 1 < lines.length && folderStartPattern.matcher(lines[i + 1].trim()).find()) {
                    tokens.add(new Token(TokenType.FOLDER_START, folderName));
                } else {
                    // 没有 <DL>，说明是普通书签
                    tokens.add(new Token(TokenType.BOOKMARK, "|" + folderName));
                }
                continue;
            }
            
            // 检查是否是文件夹结束标记
            Matcher folderEndMatcher = folderEndPattern.matcher(line);
            if (folderEndMatcher.find()) {
                tokens.add(new Token(TokenType.FOLDER_END, ""));
                continue;
            }
            
            // 检查是否是书签
            Matcher bookmarkMatcher = bookmarkPattern.matcher(line);
            if (bookmarkMatcher.find()) {
                String url = bookmarkMatcher.group(1);
                String title = bookmarkMatcher.group(2).trim();
                
                // 尝试从同一行提取ICON属性
                String iconUrl = "";
                Matcher iconMatcher = iconPattern.matcher(line);
                if (iconMatcher.find()) {
                    iconUrl = iconMatcher.group(1);
                } else {
                    // 如果没有ICON属性，自动生成favicon地址
                    try {
                        java.net.URL parsedUrl = new java.net.URL(url);
                        String protocol = parsedUrl.getProtocol();
                        String host = parsedUrl.getHost();
                        if (host != null) {
                            iconUrl = protocol + "://" + host + "/favicon.ico";
                        }
                    } catch (Exception e) {
                        // URL解析失败，使用空字符串
                    }
                }
                
                tokens.add(new Token(TokenType.BOOKMARK, url + "|" + title + "|" + iconUrl));
            }
        }
        
        return tokens;
    }

    /**
     * 从 Chrome书签格式导入
     */
    public void importFromChromeFormat(String jsonContent, Long userId) throws IOException {
        JsonNode rootNode = objectMapper.readTree(jsonContent);
        JsonNode rootsNode = rootNode.get("roots");
        
        if (rootsNode != null) {
            // 导入书签栏
            JsonNode bookmarkBar = rootsNode.get("bookmark_bar");
            if (bookmarkBar != null) {
                importChromeFolder(bookmarkBar, null, userId);
            }
            
            // 导入其他书签
            JsonNode other = rootsNode.get("other");
            if (other != null) {
                importChromeFolder(other, null, userId);
            }
        }
    }

    private ObjectNode buildChromeFolderNodeWithBookmarks(String name, List<BookmarkFolderDTO> folders, Long userId) {
        ObjectNode folderNode = objectMapper.createObjectNode();
        folderNode.put("date_added", String.valueOf(System.currentTimeMillis() * 1000));
        folderNode.put("guid", UUID.randomUUID().toString());
        folderNode.put("name", name);
        folderNode.put("type", "folder");
        
        List<ObjectNode> children = new ArrayList<>();
        
        for (BookmarkFolderDTO folder : folders) {
            ObjectNode childNode = buildFolderNodeRecursive(folder, userId);
            children.add(childNode);
        }
        
        if (!children.isEmpty()) {
            folderNode.set("children", objectMapper.createArrayNode().addAll(children));
        }
        
        return folderNode;
    }
    
    private ObjectNode buildFolderNodeRecursive(BookmarkFolderDTO folder, Long userId) {
        ObjectNode folderNode = objectMapper.createObjectNode();
        folderNode.put("date_added", String.valueOf(
            folder.getCreatedTime() != null ? 
            folder.getCreatedTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() * 1000 : 
            System.currentTimeMillis() * 1000
        ));
        folderNode.put("guid", UUID.randomUUID().toString());
        folderNode.put("name", folder.getName());
        folderNode.put("type", "folder");
        
        List<ObjectNode> children = new ArrayList<>();
        
        // 添加该文件夹下的书签
        List<BookmarkDTO> bookmarks = bookmarkService.getBookmarksByFolderId(userId, folder.getId());
        for (BookmarkDTO bookmark : bookmarks) {
            ObjectNode bookmarkNode = objectMapper.createObjectNode();
            bookmarkNode.put("date_added", String.valueOf(
                bookmark.getCreatedTime() != null ? 
                bookmark.getCreatedTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() * 1000 : 
                System.currentTimeMillis() * 1000
            ));
            bookmarkNode.put("guid", UUID.randomUUID().toString());
            bookmarkNode.put("name", bookmark.getTitle());
            bookmarkNode.put("type", "url");
            bookmarkNode.put("url", bookmark.getUrl());
            if (bookmark.getIconUrl() != null && !bookmark.getIconUrl().isEmpty()) {
                bookmarkNode.put("icon", bookmark.getIconUrl());
            }
            children.add(bookmarkNode);
        }
        
        // 递归添加子文件夹
        List<BookmarkFolderDTO> subFolders = folderService.getChildFolders(userId, folder.getId());
        for (BookmarkFolderDTO subFolder : subFolders) {
            ObjectNode subFolderNode = buildFolderNodeRecursive(subFolder, userId);
            children.add(subFolderNode);
        }
        
        if (!children.isEmpty()) {
            folderNode.set("children", objectMapper.createArrayNode().addAll(children));
        }
        
        return folderNode;
    }

    private void importChromeFolder(JsonNode folderNode, Long parentId, Long userId) {
        String folderName = folderNode.get("name").asText();
        
        // 检查是否存在同名文件夹
        Long folderId = findExistingFolder(userId, parentId, folderName);
        
        if (folderId == null) {
            // 创建文件夹
            BookmarkFolderDTO folderDTO = new BookmarkFolderDTO();
            folderDTO.setName(folderName);
            folderDTO.setParentId(parentId);
            folderDTO.setUserId(userId);
            folderDTO.setSortOrder(0);
            
            BookmarkFolderDTO savedFolder = folderService.createFolder(userId, folderDTO);
            folderId = savedFolder.getId();
        }
        
        // 处理子节点
        if (folderNode.has("children")) {
            JsonNode children = folderNode.get("children");
            for (JsonNode child : children) {
                String type = child.get("type").asText();
                
                if ("folder".equals(type)) {
                    // 递归导入子文件夹
                    importChromeFolder(child, folderId, userId);
                } else if ("url".equals(type)) {
                    // 导入书签（带去重）
                    importChromeBookmark(child, folderId, userId);
                }
            }
        }
    }

    private void importChromeBookmark(JsonNode bookmarkNode, Long folderId, Long userId) {
        String title = bookmarkNode.get("name").asText();
        String url = bookmarkNode.get("url").asText();
        
        // 检查是否已存在相同URL的书签
        if (isBookmarkExists(userId, url)) {
            return; // 跳过已存在的书签
        }
        
        BookmarkDTO bookmarkDTO = new BookmarkDTO();
        bookmarkDTO.setTitle(title);
        bookmarkDTO.setUrl(url);
        bookmarkDTO.setFolderId(folderId);
        bookmarkDTO.setUserId(userId);
        bookmarkDTO.setDescription("");
        
        // 提取图标URL
        String iconUrl = extractIconUrl(url, bookmarkNode);
        bookmarkDTO.setIconUrl(iconUrl);
        
        bookmarkDTO.setSortOrder(0);
        
        // 解析时间戳
        if (bookmarkNode.has("date_added")) {
            long dateAdded = Long.parseLong(bookmarkNode.get("date_added").asText()) / 1000;
            LocalDateTime createdTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(dateAdded), 
                ZoneId.systemDefault()
            );
            bookmarkDTO.setCreatedTime(createdTime);
        }
        
        bookmarkService.createBookmark(userId, bookmarkDTO);
    }
    
    /**
     * 从书签节点或URL中提取图标URL
     */
    private String extractIconUrl(String url, JsonNode bookmarkNode) {
        // 首先尝试从JSON中获取icon字段
        if (bookmarkNode.has("icon")) {
            String icon = bookmarkNode.get("icon").asText();
            if (icon != null && !icon.isEmpty()) {
                return icon;
            }
        }
        
        // 如果没有icon字段，尝试从favicon字段获取
        if (bookmarkNode.has("favicon")) {
            String favicon = bookmarkNode.get("favicon").asText();
            if (favicon != null && !favicon.isEmpty()) {
                return favicon;
            }
        }
        
        // 如果都没有，根据URL自动生成favicon地址
        try {
            java.net.URL parsedUrl = new java.net.URL(url);
            String protocol = parsedUrl.getProtocol();
            String host = parsedUrl.getHost();
            if (host != null) {
                return protocol + "://" + host + "/favicon.ico";
            }
        } catch (Exception e) {
            // URL解析失败，返回空
        }
        
        return "";
    }
    
    /**
     * 查找已存在的文件夹
     */
    private Long findExistingFolder(Long userId, Long parentId, String folderName) {
        try {
            LambdaQueryWrapper<BookmarkFolder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BookmarkFolder::getUserId, userId)
                   .eq(BookmarkFolder::getName, folderName);
            
            if (parentId == null) {
                wrapper.isNull(BookmarkFolder::getParentId);
            } else {
                wrapper.eq(BookmarkFolder::getParentId, parentId);
            }
            
            BookmarkFolder folder = folderMapper.selectOne(wrapper);
            return folder != null ? folder.getId() : null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 检查书签是否已存在（基于URL）
     */
    private boolean isBookmarkExists(Long userId, String url) {
        try {
            LambdaQueryWrapper<Bookmark> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Bookmark::getUserId, userId)
                   .eq(Bookmark::getUrl, url);
            
            Long count = bookmarkMapper.selectCount(wrapper);
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

-- 创建数据库
CREATE DATABASE IF NOT EXISTS bxsc1 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bxsc1;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色：ADMIN-超级管理员，USER-普通用户',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 书签文件夹表
CREATE TABLE IF NOT EXISTS bookmark_folder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件夹ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    name VARCHAR(255) NOT NULL COMMENT '文件夹名称',
    parent_id BIGINT DEFAULT NULL COMMENT '父文件夹ID，NULL表示根目录',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES bookmark_folder(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签文件夹表';

-- 书签表
CREATE TABLE IF NOT EXISTS bookmark (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '书签ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    title VARCHAR(500) NOT NULL COMMENT '书签标题',
    url TEXT NOT NULL COMMENT '书签URL',
    description TEXT COMMENT '书签描述',
    folder_id BIGINT DEFAULT NULL COMMENT '所属文件夹ID，NULL表示未分类',
    icon_url TEXT COMMENT '网站图标URL',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    visit_count INT DEFAULT 0 COMMENT '访问次数',
    last_visit_time DATETIME COMMENT '最后访问时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_folder_id (folder_id),
    INDEX idx_created_time (created_time),
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (folder_id) REFERENCES bookmark_folder(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签表';

-- 插入默认超级管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, email, nickname, role, status) VALUES 
('admin', '$2a$10$1uO9WxSDd1qrGG67g4Vb2ORxdyPwQ8nTDBzKch0okVUpzf9ZjbuC.', 'admin@example.com', '超级管理员', 'ADMIN', 1);

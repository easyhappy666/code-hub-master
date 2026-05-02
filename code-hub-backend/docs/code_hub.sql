-- ===========================================
-- Code Hub 开发者社区平台 - 数据库初始化脚本
-- 数据库版本: 1.0.0
-- 创建时间: 2024-01
-- ===========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `code_hub` 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `code_hub`;

-- ===========================================
-- 1. 用户相关表
-- ===========================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `bio` VARCHAR(255) DEFAULT NULL COMMENT '个人简介',
    `skills` TEXT DEFAULT NULL COMMENT '技术栈',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `is_vip` TINYINT NOT NULL DEFAULT 0 COMMENT '是否VIP：0-否，1-是',
    `vip_expire_time` DATETIME DEFAULT NULL COMMENT 'VIP过期时间',
    `积分` INT DEFAULT 0 COMMENT '用户积分',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
    `role_sort` INT DEFAULT 0 COMMENT '显示顺序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 权限表
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `permission_key` VARCHAR(100) NOT NULL COMMENT '权限标识',
    `permission_type` TINYINT NOT NULL COMMENT '权限类型：1-菜单，2-按钮',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_key` (`permission_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- ===========================================
-- 2. 资源导航相关表
-- ===========================================

-- 资源分类表
DROP TABLE IF EXISTS `resource_category`;
CREATE TABLE `resource_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    `color` VARCHAR(20) DEFAULT NULL COMMENT '分类颜色',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_sort` (`sort`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源分类表';

-- 资源条目表
DROP TABLE IF EXISTS `resource_item`;
CREATE TABLE `resource_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '资源标题',
    `description` TEXT COMMENT '资源描述',
    `url` VARCHAR(500) NOT NULL COMMENT '资源链接',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '资源图标/图标emoji',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签，逗号分隔',
    `stars` INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    `views` INT NOT NULL DEFAULT 0 COMMENT '浏览数',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `comments` INT NOT NULL DEFAULT 0 COMMENT '评论数',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已发布，2-已拒绝',
    `is_recommend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_is_recommend` (`is_recommend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源条目表';

-- 资源收藏表
DROP TABLE IF EXISTS `resource_collect`;
CREATE TABLE `resource_collect` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resource_id` BIGINT NOT NULL COMMENT '资源ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_resource` (`user_id`, `resource_id`),
    KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源收藏表';

-- 资源点赞表
DROP TABLE IF EXISTS `resource_like`;
CREATE TABLE `resource_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resource_id` BIGINT NOT NULL COMMENT '资源ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_resource` (`user_id`, `resource_id`),
    KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源点赞表';

-- 资源评论表
DROP TABLE IF EXISTS `resource_comment`;
CREATE TABLE `resource_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `resource_id` BIGINT NOT NULL COMMENT '资源ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID（0为顶层评论）',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_resource_id` (`resource_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源评论表';

-- ===========================================
-- 3. 技术博客相关表
-- ===========================================

-- 博客分类表
DROP TABLE IF EXISTS `blog_category`;
CREATE TABLE `blog_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客分类表';

-- 博客标签表
DROP TABLE IF EXISTS `blog_tag`;
CREATE TABLE `blog_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `color` VARCHAR(20) DEFAULT NULL COMMENT '标签颜色',
    `article_count` INT NOT NULL DEFAULT 0 COMMENT '文章数量',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客标签表';

-- 博客文章表
DROP TABLE IF EXISTS `blog_article`;
CREATE TABLE `blog_article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `user_id` BIGINT NOT NULL COMMENT '作者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '文章标题',
    `summary` TEXT COMMENT '文章摘要',
    `content` LONGTEXT COMMENT '文章内容（Markdown）',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签，逗号分隔',
    `views` INT NOT NULL DEFAULT 0 COMMENT '浏览数',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `comments` INT NOT NULL DEFAULT 0 COMMENT '评论数',
    `collects` INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布',
    `is_recommend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客文章表';

-- 博客评论表
DROP TABLE IF EXISTS `blog_comment`;
CREATE TABLE `blog_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客评论表';

-- ===========================================
-- 4. 问答社区相关表
-- ===========================================

-- 问题表
DROP TABLE IF EXISTS `qa_question`;
CREATE TABLE `qa_question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问题ID',
    `user_id` BIGINT NOT NULL COMMENT '提问用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '问题标题',
    `content` TEXT NOT NULL COMMENT '问题内容',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签',
    `bounty` INT DEFAULT 0 COMMENT '悬赏积分',
    `views` INT NOT NULL DEFAULT 0 COMMENT '浏览数',
    `answers` INT NOT NULL DEFAULT 0 COMMENT '回答数',
    `follows` INT NOT NULL DEFAULT 0 COMMENT '关注数',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待解决，1-已解决',
    `best_answer_id` BIGINT DEFAULT NULL COMMENT '最佳回答ID',
    `is_recommend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答问题表';

-- 回答表
DROP TABLE IF EXISTS `qa_answer`;
CREATE TABLE `qa_answer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '回答ID',
    `question_id` BIGINT NOT NULL COMMENT '问题ID',
    `user_id` BIGINT NOT NULL COMMENT '回答用户ID',
    `content` TEXT NOT NULL COMMENT '回答内容',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `is_best` TINYINT NOT NULL DEFAULT 0 COMMENT '是否最佳答案：0-否，1-是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_best` (`is_best`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答回答表';

-- ===========================================
-- 5. 社交互动相关表
-- ===========================================

-- 关注表
DROP TABLE IF EXISTS `social_follow`;
CREATE TABLE `social_follow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `follow_user_id` BIGINT NOT NULL COMMENT '被关注用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_follow` (`user_id`, `follow_user_id`),
    KEY `idx_follow_user_id` (`follow_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注表';

-- 通知表
DROP TABLE IF EXISTS `social_notification`;
CREATE TABLE `social_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '通知用户ID',
    `type` VARCHAR(20) NOT NULL COMMENT '通知类型：like-点赞，comment-评论，follow-关注，system-系统',
    `title` VARCHAR(100) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `source_user_id` BIGINT DEFAULT NULL COMMENT '来源用户ID',
    `source_id` BIGINT DEFAULT NULL COMMENT '来源ID（文章ID、评论ID等）',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-否，1-是',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户通知表';

-- ===========================================
-- 4. 初始化数据
-- ===========================================

-- 插入角色数据
INSERT INTO `sys_role` (`role_name`, `role_key`, `role_sort`, `status`, `remark`) VALUES
('超级管理员', 'admin', 1, 1, '拥有所有权限'),
('普通用户', 'user', 2, 1, '普通用户权限'),
('VIP用户', 'vip', 3, 1, 'VIP用户权限');

-- 插入管理员用户（密码: 123456，使用BCrypt加密）
INSERT INTO `sys_user` (`username`, `password`, `email`, `nickname`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@codehub.com', '管理员', 1);

-- 插入用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1);

-- 插入资源分类数据
INSERT INTO `resource_category` (`name`, `icon`, `color`, `sort`, `status`) VALUES
('前端资源', '⚡', '#667eea', 1, 1),
('后端资源', '🔧', '#4facfe', 2, 1),
('开发工具', '🛠️', '#43e97b', 3, 1),
('学习资料', '📚', '#f5576c', 4, 1);

-- 插入示例资源
INSERT INTO `resource_item` (`category_id`, `user_id`, `title`, `description`, `url`, `icon`, `tags`, `stars`, `views`, `likes`, `status`, `is_recommend`) VALUES
(1, 1, 'Vue3 Admin', '基于 Vue3 + Vite + TypeScript 的后台管理系统模板，开箱即用', 'https://github.com/example/vue3-admin', '⚡', 'Vue3,TypeScript,Vite', 1280, 5680, 256, 1, 1),
(2, 1, 'Spring Boot Plus', 'Spring Boot 增强版 starter，开箱即用的企业级解决方案', 'https://github.com/example/spring-boot-plus', '🔧', 'Spring Boot,Java,MyBatis-Plus', 2560, 10230, 512, 1, 1),
(3, 1, 'VS Code Cheatsheet', 'VS Code 常用快捷键速查表，提高编码效率必备', 'https://github.com/example/vscode-cheatsheet', '⌨️', 'VS Code,IDE,效率', 890, 3450, 128, 1, 0),
(4, 1, 'TypeScript 入门教程', 'TypeScript 从入门到精通的完整教程，适合零基础学习', 'https://github.com/example/ts-tutorial', '📚', 'TypeScript,教程,入门', 1680, 7890, 320, 1, 1);

-- 插入博客分类
INSERT INTO `blog_category` (`name`, `sort`, `status`) VALUES
('前端开发', 1, 1),
('后端开发', 2, 1),
('DevOps', 3, 1),
('人工智能', 4, 1),
('工具分享', 5, 1);

-- 插入博客标签
INSERT INTO `blog_tag` (`name`, `color`) VALUES
('Vue', '#42b983'),
('React', '#61dafb'),
('Spring Boot', '#6db33f'),
('Docker', '#2496ed'),
('Kubernetes', '#326ce5'),
('TypeScript', '#3178c6'),
('Python', '#3776ab'),
('Go', '#00add8');

-- ===========================================
-- 5. 创建视图（可选）
-- ===========================================

-- 用户详细信息视图
CREATE OR REPLACE VIEW `v_user_detail` AS
SELECT 
    u.id,
    u.username,
    u.nickname,
    u.email,
    u.avatar,
    u.bio,
    u.is_vip,
    u.积分,
    u.status,
    GROUP_CONCAT(DISTINCT r.role_name) AS roles,
    COUNT(DISTINCT r_item.id) AS resource_count,
    COUNT(DISTINCT b_article.id) AS article_count,
    COUNT(DISTINCT f.id) AS follower_count,
    u.create_time
FROM `sys_user` u
LEFT JOIN `sys_user_role` ur ON u.id = ur.user_id
LEFT JOIN `sys_role` r ON ur.role_id = r.id
LEFT JOIN `resource_item` r_item ON u.id = r_item.user_id AND r_item.deleted = 0
LEFT JOIN `blog_article` b_article ON u.id = b_article.user_id AND b_article.deleted = 0
LEFT JOIN `social_follow` f ON u.id = f.follow_user_id
WHERE u.deleted = 0
GROUP BY u.id;

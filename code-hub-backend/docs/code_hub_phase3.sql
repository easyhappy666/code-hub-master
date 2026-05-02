-- ===========================================
-- Code Hub 第三期数据库补丁
-- 问答社区 + AI 问答模块
-- 执行方式：在 code_hub 数据库中直接运行
-- ===========================================

USE `code_hub`;

-- ===========================================
-- 1. 问答社区相关表
-- ===========================================

-- 问题分类表
DROP TABLE IF EXISTS `qa_category`;
CREATE TABLE `qa_category` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    `icon`        VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    `color`       VARCHAR(20)  DEFAULT '#667eea' COMMENT '分类颜色',
    `sort`        INT          DEFAULT 0 COMMENT '显示顺序',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答分类表';

-- 问题表
DROP TABLE IF EXISTS `qa_question`;
CREATE TABLE `qa_question` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '问题ID',
    `user_id`        BIGINT        NOT NULL COMMENT '提问用户ID',
    `category_id`    BIGINT        DEFAULT NULL COMMENT '分类ID',
    `title`          VARCHAR(200)  NOT NULL COMMENT '问题标题',
    `content`        LONGTEXT      NOT NULL COMMENT '问题内容（Markdown）',
    `tags`           VARCHAR(255)  DEFAULT NULL COMMENT '标签（逗号分隔）',
    `bounty`         INT           NOT NULL DEFAULT 0 COMMENT '悬赏积分',
    `views`          INT           NOT NULL DEFAULT 0 COMMENT '浏览数',
    `answer_count`   INT           NOT NULL DEFAULT 0 COMMENT '回答数',
    `status`         TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：0-关闭，1-开放，2-已解决',
    `best_answer_id` BIGINT        DEFAULT NULL COMMENT '最佳答案ID',
    `is_top`         TINYINT       NOT NULL DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT       NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答问题表';

-- 回答表
DROP TABLE IF EXISTS `qa_answer`;
CREATE TABLE `qa_answer` (
    `id`          BIGINT    NOT NULL AUTO_INCREMENT COMMENT '回答ID',
    `question_id` BIGINT    NOT NULL COMMENT '问题ID',
    `user_id`     BIGINT    NOT NULL COMMENT '回答用户ID',
    `content`     LONGTEXT  NOT NULL COMMENT '回答内容（Markdown）',
    `likes`       INT       NOT NULL DEFAULT 0 COMMENT '点赞数',
    `is_best`     TINYINT   NOT NULL DEFAULT 0 COMMENT '是否最佳答案：0-否，1-是',
    `status`      TINYINT   NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_best` (`is_best`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答回答表';

-- 问答评论表（对回答的评论）
DROP TABLE IF EXISTS `qa_comment`;
CREATE TABLE `qa_comment` (
    `id`          BIGINT    NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `answer_id`   BIGINT    NOT NULL COMMENT '回答ID',
    `question_id` BIGINT    NOT NULL COMMENT '问题ID（冗余，方便查询）',
    `user_id`     BIGINT    NOT NULL COMMENT '评论用户ID',
    `parent_id`   BIGINT    DEFAULT 0 COMMENT '父评论ID',
    `content`     TEXT      NOT NULL COMMENT '评论内容',
    `likes`       INT       NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status`      TINYINT   NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_answer_id` (`answer_id`),
    KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答评论表';

-- 问答点赞表（对回答的点赞）
DROP TABLE IF EXISTS `qa_like`;
CREATE TABLE `qa_like` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `answer_id`   BIGINT   NOT NULL COMMENT '回答ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_answer` (`user_id`, `answer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答点赞表';

-- ===========================================
-- 2. AI 问答相关表
-- ===========================================

-- AI 对话会话表
DROP TABLE IF EXISTS `ai_chat_session`;
CREATE TABLE `ai_chat_session` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `title`       VARCHAR(200) DEFAULT '新对话' COMMENT '会话标题',
    `model`       VARCHAR(50)  DEFAULT 'qwen2.5:3b' COMMENT '使用的模型',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-已删除，1-正常',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话会话表';

-- AI 对话消息表
DROP TABLE IF EXISTS `ai_chat_message`;
CREATE TABLE `ai_chat_message` (
    `id`          BIGINT    NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `session_id`  BIGINT    NOT NULL COMMENT '会话ID',
    `user_id`     BIGINT    NOT NULL COMMENT '用户ID',
    `role`        VARCHAR(20) NOT NULL COMMENT '角色：user-用户，assistant-AI',
    `content`     LONGTEXT  NOT NULL COMMENT '消息内容',
    `create_time` DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话消息表';

-- ===========================================
-- 3. 初始化数据
-- ===========================================

-- 问答分类初始数据
INSERT INTO `qa_category` (`name`, `icon`, `color`, `sort`) VALUES
('前端开发', '🎨', '#f59e0b', 1),
('后端开发', '⚙️', '#3b82f6', 2),
('数据库', '🗄️', '#10b981', 3),
('DevOps', '🚀', '#8b5cf6', 4),
('移动开发', '📱', '#ec4899', 5),
('算法与数据结构', '🧮', '#f97316', 6),
('人工智能', '🤖', '#06b6d4', 7),
('其他', '💡', '#6b7280', 8);

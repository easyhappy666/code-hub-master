-- =====================================================
-- Code Hub 第四期：VIP 权限 + 管理后台
-- =====================================================

-- 1. VIP 套餐表
CREATE TABLE IF NOT EXISTS `vip_package` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '套餐ID',
    `name` VARCHAR(50) NOT NULL COMMENT '套餐名称',
    `description` VARCHAR(255) COMMENT '套餐描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格(元)',
    `duration_days` INT NOT NULL COMMENT '有效期(天)',
    `benefits` TEXT COMMENT '特权描述(JSON数组)',
    `icon` VARCHAR(50) COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='VIP套餐';

-- 2. 积分记录表
CREATE TABLE IF NOT EXISTS `score_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '类型:1-获得,2-消费',
    `score` INT NOT NULL COMMENT '积分数量',
    `reason` VARCHAR(100) NOT NULL COMMENT '原因',
    `ref_type` VARCHAR(20) COMMENT '关联类型(问题/回答/文章等)',
    `ref_id` BIGINT COMMENT '关联ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录';

-- 3. 管理员表
CREATE TABLE IF NOT EXISTS `sys_admin` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像',
    `role` VARCHAR(20) DEFAULT 'admin' COMMENT '角色:super_admin,admin,moderator',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员';

-- 4. 内容举报表
CREATE TABLE IF NOT EXISTS `report` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报ID',
    `reporter_id` BIGINT NOT NULL COMMENT '举报人ID',
    `target_type` VARCHAR(20) NOT NULL COMMENT '目标类型:question,answer,article,comment,user',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `reason` VARCHAR(50) NOT NULL COMMENT '举报原因',
    `description` TEXT COMMENT '详细说明',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0-待处理,1-已处理,2-已驳回',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handle_result` VARCHAR(255) COMMENT '处理结果',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `handled_at` DATETIME COMMENT '处理时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容举报';

-- 5. 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    `admin_id` BIGINT NOT NULL COMMENT '管理员ID',
    `action` VARCHAR(50) NOT NULL COMMENT '操作',
    `target_type` VARCHAR(20) COMMENT '目标类型',
    `target_id` BIGINT COMMENT '目标ID',
    `detail` TEXT COMMENT '详情',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- 初始化 VIP 套餐数据
INSERT INTO `vip_package` (`name`, `description`, `price`, `duration_days`, `benefits`, `icon`, `sort_order`, `status`) VALUES
('月度VIP', '有效期30天，适合短期体验', 9.90, 30, '["专属标识","每日签到双倍积分","问答优先回复","无限收藏"," AI 问答优先"]', '👑', 1, 1),
('季度VIP', '有效期90天，性价比之选', 29.90, 90, '["专属标识","每日签到双倍积分","问答优先回复","无限收藏"," AI 问答优先","VIP专享内容"]', '💎', 2, 1),
('年度VIP', '有效期365天，超级划算', 99.90, 365, '["专属标识","每日签到三倍积分","问答优先回复","无限收藏"," AI 问答优先","VIP专享内容","专属客服"]', '👸', 3, 1);

-- 初始化管理员账号 (密码: admin123)
INSERT INTO `sys_admin` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '超级管理员', 'super_admin', 1);
-- ============================================
-- Dify 知识库管理表
-- 创建时间：2026-04-02
-- ============================================

-- Dify 知识库管理表
CREATE TABLE IF NOT EXISTS `ai_dify_dataset` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `external_id` VARCHAR(64) NOT NULL COMMENT 'Dify 知识库外部ID',
    `name` VARCHAR(255) NOT NULL COMMENT '知识库名称',
    `description` TEXT COMMENT '知识库描述',
    `config` JSON COMMENT '配置信息',
    `api_url` VARCHAR(512) COMMENT 'API 地址',
    `api_key` VARCHAR(255) COMMENT 'API 密钥',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `creator` VARCHAR(64) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` VARCHAR(64) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BIT DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` BIGINT COMMENT '租户ID',
    PRIMARY KEY (`id`),
    INDEX `idx_external_id` (`external_id`),
    INDEX `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dify 知识库表';

-- Dify 文档管理表
CREATE TABLE IF NOT EXISTS `ai_dify_document` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dataset_id` BIGINT NOT NULL COMMENT '所属知识库ID',
    `external_id` VARCHAR(64) NOT NULL COMMENT 'Dify 文档外部ID',
    `name` VARCHAR(255) NOT NULL COMMENT '文档名称',
    `size` BIGINT COMMENT '文件大小(字节)',
    `status` VARCHAR(32) COMMENT '索引状态：pending/indexing/completed/failed',
    `token_count` INT COMMENT 'Token 数量',
    `chunk_count` INT COMMENT '分块数量',
    `file_path` VARCHAR(512) COMMENT '文件存储路径',
    `creator` VARCHAR(64) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` VARCHAR(64) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BIT DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` BIGINT COMMENT '租户ID',
    PRIMARY KEY (`id`),
    INDEX `idx_dataset_id` (`dataset_id`),
    INDEX `idx_external_id` (`external_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dify 文档表';

-- Dify 对话会话表
CREATE TABLE IF NOT EXISTS `ai_dify_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `external_id` VARCHAR(64) NOT NULL COMMENT 'Dify 会话外部ID',
    `app_id` VARCHAR(64) NOT NULL COMMENT 'Dify 应用ID',
    `user_id` VARCHAR(64) COMMENT '用户ID',
    `summary` VARCHAR(512) COMMENT '会话摘要',
    `creator` VARCHAR(64) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` VARCHAR(64) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BIT DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` BIGINT COMMENT '租户ID',
    PRIMARY KEY (`id`),
    INDEX `idx_external_id` (`external_id`),
    INDEX `idx_app_id` (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dify 对话会话表';

-- Dify 消息表
CREATE TABLE IF NOT EXISTS `ai_dify_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `external_id` VARCHAR(64) NOT NULL COMMENT 'Dify 消息外部ID',
    `conversation_id` BIGINT NOT NULL COMMENT '所属会话ID',
    `role` VARCHAR(16) NOT NULL COMMENT '角色：user/assistant/system',
    `content` TEXT COMMENT '消息内容',
    `tokens` INT COMMENT 'Token 数量',
    `feedback_rating` VARCHAR(16) COMMENT '反馈评分',
    `feedback_content` TEXT COMMENT '反馈内容',
    `creator` VARCHAR(64) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` BIT DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` BIGINT COMMENT '租户ID',
    PRIMARY KEY (`id`),
    INDEX `idx_conversation_id` (`conversation_id`),
    INDEX `idx_external_id` (`external_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dify 消息表';

-- ============================================================
-- 校园局域网即时通信与文件传输系统 - 数据库初始化脚本
-- ============================================================
-- 负责人：岳涛
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_im
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_im;

-- ============================================================
-- 1. 用户表
-- ============================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname`    VARCHAR(50)  NOT NULL COMMENT '昵称',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0正常 1禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 好友关系表
-- ============================================================
DROP TABLE IF EXISTS `friend`;
CREATE TABLE `friend` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`    BIGINT       NOT NULL COMMENT '用户ID',
    `friend_id`   BIGINT       NOT NULL COMMENT '好友ID',
    `remark`      VARCHAR(50)  DEFAULT NULL COMMENT '备注名',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 2已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_friend_id` (`friend_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系表';

-- ============================================================
-- 3. 群聊房间表
-- ============================================================
DROP TABLE IF EXISTS `chat_room`;
CREATE TABLE `chat_room` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '房间ID',
    `room_name`   VARCHAR(100) NOT NULL COMMENT '房间名称',
    `creator_id`  BIGINT       NOT NULL COMMENT '创建者ID',
    `room_type`   TINYINT      NOT NULL DEFAULT 0 COMMENT '房间类型：0公共 1私有',
    `max_members` INT          NOT NULL DEFAULT 200 COMMENT '最大成员数',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_creator_id` (`creator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群聊房间表';

-- ============================================================
-- 4. 群聊成员表
-- ============================================================
DROP TABLE IF EXISTS `room_member`;
CREATE TABLE `room_member` (
    `id`      BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `room_id` BIGINT  NOT NULL COMMENT '房间ID',
    `user_id` BIGINT  NOT NULL COMMENT '用户ID',
    `role`    TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0普通成员 1管理员 2群主',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群聊成员表';

-- ============================================================
-- 5. 消息记录表
-- ============================================================
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `msg_id`        VARCHAR(64)  NOT NULL COMMENT '客户端生成的唯一消息ID',
    `msg_type`      TINYINT      NOT NULL COMMENT '消息类型：0私聊 1群聊',
    `from_user_id`  BIGINT       NOT NULL COMMENT '发送者ID',
    `to_user_id`    BIGINT       DEFAULT NULL COMMENT '接收者ID（私聊）',
    `to_room_id`    BIGINT       DEFAULT NULL COMMENT '房间ID（群聊）',
    `content_type`  TINYINT      NOT NULL DEFAULT 0 COMMENT '内容类型：0文本 1文件 2图片',
    `content`       TEXT         NOT NULL COMMENT '消息内容',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `idx_msg_id` (`msg_id`),
    KEY `idx_from_user` (`from_user_id`),
    KEY `idx_to_user` (`to_user_id`),
    KEY `idx_to_room` (`to_room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息记录表';

-- ============================================================
-- 6. 离线消息表
-- ============================================================
DROP TABLE IF EXISTS `offline_message`;
CREATE TABLE `offline_message` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`      BIGINT       NOT NULL COMMENT '接收者ID',
    `msg_id`       VARCHAR(64)  NOT NULL COMMENT '原消息ID',
    `msg_type`     TINYINT      NOT NULL DEFAULT 0 COMMENT '类型：0私聊 1群聊',
    `from_user_id` BIGINT       NOT NULL COMMENT '发送者ID',
    `content`      TEXT         NOT NULL COMMENT '消息内容',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='离线消息表';

-- ============================================================
-- 7. 文件信息表
-- ============================================================
DROP TABLE IF EXISTS `file_info`;
CREATE TABLE `file_info` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `file_id`     VARCHAR(64)  NOT NULL COMMENT '文件唯一ID',
    `file_name`   VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_path`   VARCHAR(500) NOT NULL COMMENT '服务器存储路径',
    `file_size`   BIGINT       NOT NULL COMMENT '文件大小（字节）',
    `file_md5`    VARCHAR(64)  DEFAULT NULL COMMENT 'MD5校验值',
    `from_user_id` BIGINT      NOT NULL COMMENT '发送者ID',
    `to_user_id`  BIGINT       NOT NULL COMMENT '接收者ID',
    `upload_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    `expire_time` DATETIME     DEFAULT NULL COMMENT '过期时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_file_id` (`file_id`),
    KEY `idx_from_user` (`from_user_id`),
    KEY `idx_to_user` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件信息表';

-- ============================================================
-- 初始化测试数据（可选）
-- ============================================================
-- 插入测试用户（密码为 123456 的 BCrypt 加密）
INSERT INTO `user` (`username`, `password`, `nickname`) VALUES
('admin', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj3C6', '管理员'),
('user1', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj3C6', '用户一'),
('user2', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj3C6', '用户二');

-- 创建测试群聊房间
INSERT INTO `chat_room` (`room_name`, `creator_id`, `room_type`, `max_members`) VALUES
('公共聊天室', 1, 0, 200);

-- 添加群聊成员
INSERT INTO `room_member` (`room_id`, `user_id`, `role`) VALUES
(1, 1, 2);

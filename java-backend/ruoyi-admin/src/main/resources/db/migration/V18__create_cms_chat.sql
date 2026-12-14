-- ============================================================
-- V18__create_cms_chat.sql
-- ------------------------------------------------------------
-- 目的：
--   落地「在线客服」域：会话、消息、外部平台对接与推送日志，并预置客服默认配置。
--
--   设计口径：
--     - 小程序端通过 REST + 轮询拉取/发送消息（不引入 socket.io 依赖）
--     - 用户消息、客服回复、系统消息、外部平台消息全部落库
--     - 每条消息可异步推送到已启用的外部平台 Webhook（generic / 企业微信机器人 / 飞书机器人）
--     - 外部平台可通过 /no-auth/chat/platform/callback 回推消息给小程序用户
--
-- 影响表（全部新建）：
--   cms_chat_conversation   客服会话（一个会员一条会话）
--   cms_chat_message        客服消息
--   cms_chat_platform       外部平台对接配置
--   cms_chat_delivery_log   外部平台推送日志
--
-- 可重复执行：是（CREATE TABLE IF NOT EXISTS；sys_config 用 NOT EXISTS 判重）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.chat';
--   DROP TABLE IF EXISTS `cms_chat_delivery_log`;
--   DROP TABLE IF EXISTS `cms_chat_platform`;
--   DROP TABLE IF EXISTS `cms_chat_message`;
--   DROP TABLE IF EXISTS `cms_chat_conversation`;
-- ============================================================

-- ------------------------------------------------------------
-- 1. cms_chat_conversation：客服会话（每个会员一条，可关闭后重新开启）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_chat_conversation` (
  `id`                bigint(20)   NOT NULL AUTO_INCREMENT,
  `member_id`         bigint(20)   NOT NULL              COMMENT '会员id',
  `member_nickname`   varchar(64)  NULL DEFAULT NULL     COMMENT '会员昵称快照',
  `member_avatar`     varchar(500) NULL DEFAULT NULL     COMMENT '会员头像快照',
  `last_message`      varchar(500) NULL DEFAULT NULL     COMMENT '最后一条消息预览',
  `last_message_time` datetime(3)  NULL DEFAULT NULL     COMMENT '最后一条消息时间',
  `last_sender_type`  int(1)       NULL DEFAULT 1        COMMENT '最后发送方：1用户 2客服 3系统 4外部平台',
  `unread_admin`      int(11)      NULL DEFAULT 0        COMMENT '管理端未读数',
  `unread_member`     int(11)      NULL DEFAULT 0        COMMENT '会员端未读数',
  `status`            int(1)       NULL DEFAULT 1        COMMENT '会话状态：1进行中 0已结束',
  `source`            varchar(32)  NULL DEFAULT 'mini'   COMMENT '来源：mini小程序',
  `create_by`         bigint(20)   NULL DEFAULT NULL,
  `create_time`       datetime(3)  NULL DEFAULT NULL,
  `update_by`         bigint(20)   NULL DEFAULT NULL,
  `update_time`       datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_member` (`member_id`),
  INDEX `idx_status_time` (`status`, `last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客服会话';

-- ------------------------------------------------------------
-- 2. cms_chat_message：客服消息
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_chat_message` (
  `id`               bigint(20)   NOT NULL AUTO_INCREMENT,
  `conversation_id`  bigint(20)   NOT NULL              COMMENT '会话id',
  `member_id`        bigint(20)   NULL DEFAULT NULL     COMMENT '会员id',
  `sender_type`      int(1)       NOT NULL              COMMENT '发送方：1用户 2客服 3系统 4外部平台',
  `sender_id`        bigint(20)   NULL DEFAULT NULL     COMMENT '发送者账号id（用户/管理员）',
  `sender_name`      varchar(64)  NULL DEFAULT NULL     COMMENT '发送者名称',
  `sender_avatar`    varchar(500) NULL DEFAULT NULL     COMMENT '发送者头像',
  `msg_type`         varchar(16)  NULL DEFAULT 'text'   COMMENT '消息类型：text/image/goods/order/system',
  `content`          text         NULL                  COMMENT '消息内容（文本或图片URL等）',
  `extra`            varchar(1000) NULL DEFAULT NULL    COMMENT '附加信息JSON',
  `source`           varchar(32)  NULL DEFAULT 'mini'   COMMENT '来源：mini / admin / webhook',
  `platform_msg_id`  varchar(128) NULL DEFAULT NULL     COMMENT '外部平台消息id',
  `create_time`      datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_conversation_id` (`conversation_id`, `id`),
  INDEX `idx_member_id` (`member_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客服消息';

-- ------------------------------------------------------------
-- 3. cms_chat_platform：外部平台对接配置
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_chat_platform` (
  `id`              bigint(20)   NOT NULL AUTO_INCREMENT,
  `name`            varchar(64)  NOT NULL              COMMENT '平台名称',
  `platform_type`   varchar(16)  NULL DEFAULT 'generic' COMMENT '类型：generic通用 / wecom企业微信机器人 / feishu飞书机器人',
  `webhook_url`     varchar(500) NOT NULL              COMMENT '消息推送地址',
  `headers`         varchar(1000) NULL DEFAULT NULL    COMMENT '自定义请求头JSON（generic类型可用）',
  `callback_token`  varchar(64)  NULL DEFAULT NULL     COMMENT '入站回推校验token',
  `enabled`         int(1)       NULL DEFAULT 1        COMMENT '是否启用：0停用 1启用',
  `remark`          varchar(255) NULL DEFAULT NULL     COMMENT '备注',
  `create_by`       bigint(20)   NULL DEFAULT NULL,
  `create_time`     datetime(3)  NULL DEFAULT NULL,
  `update_by`       bigint(20)   NULL DEFAULT NULL,
  `update_time`     datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客服外部平台对接';

-- ------------------------------------------------------------
-- 4. cms_chat_delivery_log：外部平台推送日志
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_chat_delivery_log` (
  `id`               bigint(20)   NOT NULL AUTO_INCREMENT,
  `message_id`       bigint(20)   NULL DEFAULT NULL     COMMENT '消息id',
  `conversation_id`  bigint(20)   NULL DEFAULT NULL     COMMENT '会话id',
  `platform_id`      bigint(20)   NULL DEFAULT NULL     COMMENT '平台id',
  `event`            varchar(32)  NULL DEFAULT NULL     COMMENT '事件：chat.message / chat.conversation.close / test',
  `request_body`     text         NULL                  COMMENT '推送请求体',
  `response_body`    text         NULL                  COMMENT '推送响应体',
  `http_status`      int(11)      NULL DEFAULT NULL     COMMENT 'HTTP状态码',
  `success`          int(1)       NULL DEFAULT 0        COMMENT '是否成功：0否 1是',
  `error`            varchar(500) NULL DEFAULT NULL     COMMENT '失败原因',
  `create_time`      datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_message` (`message_id`),
  INDEX `idx_platform` (`platform_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客服外部平台推送日志';

-- ------------------------------------------------------------
-- 5. 客服默认配置（欢迎语 + 猜你想问）
-- ------------------------------------------------------------
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '在线客服配置', 'mall.chat',
       '{"welcome":"您好，欢迎咨询威勒商城，请问有什么可以帮您？","questions":[{"id":1,"title":"如何预约上门设计？"},{"id":2,"title":"产品有哪些系列？"},{"id":3,"title":"如何成为会员？"},{"id":4,"title":"如何成为代理？"}]}',
       'N', 1, NOW(), 'JSON：{welcome, questions:[{id,title}]}'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.chat');

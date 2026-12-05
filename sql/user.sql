-- =============================================================
-- 用户表
-- 数据库：MySQL 8.x（public_db）
-- 说明：注册 / 登录 / 忘记密码 / 修改密码 的核心用户表
--
-- global_id（简称 gid）生成规则 = UUID去掉横线的32位小写 + 用户名 MD5 摘要前6位
--   - 用户名 MD5 十六进制摘要，取前 6 位（结果仅 [0-9a-f]）
--   - global_id = UUID32 + MD5前6位 = 38 位
--   - 字段 VARCHAR(64) 留足余量
-- =============================================================

CREATE TABLE IF NOT EXISTS `user` (
    `id`
        INT NOT NULL AUTO_INCREMENT
        COMMENT '用户ID（自增主键）',

    `global_id`
        VARCHAR(64) NOT NULL
        COMMENT '全局用户ID',

    `phone`
        VARCHAR(20) DEFAULT NULL
        COMMENT '手机号',
    `email`
        VARCHAR(128) DEFAULT NULL
        COMMENT '邮箱',
    `password`
        VARCHAR(100) NOT NULL
        COMMENT '密码哈希',
    `username`
        VARCHAR(64) NOT NULL
        COMMENT '用户名（唯一）',
    `avatar`
        VARCHAR(512) DEFAULT NULL
        COMMENT '头像URL',
    `user_level`
        TINYINT NOT NULL DEFAULT 3
        COMMENT '用户等级：1亲密用户 2朋友用户 3外部用户',
    `status`
        TINYINT NOT NULL DEFAULT 1
        COMMENT '账号状态：1正常 0禁用 2锁定',
    `register_ip`
        VARCHAR(64) DEFAULT NULL
        COMMENT '注册IP',
    `last_login_time`
        DATETIME DEFAULT NULL
        COMMENT '最后登录时间',
    `last_login_ip`
        VARCHAR(64) DEFAULT NULL
        COMMENT '最后登录IP',
    `lock_until`
        DATETIME DEFAULT NULL
        COMMENT '账号锁定截止时间（NULL=未锁定）',
    `password_update_time`
        DATETIME DEFAULT NULL
        COMMENT '密码最后修改时间',
    `creator`
        VARCHAR(64) DEFAULT NULL
        COMMENT '创建者',
    `create_time`
        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        COMMENT '创建时间（即注册时间）',
    `update_time`
        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
        COMMENT '更新时间',
    `deleted`
        TINYINT NOT NULL DEFAULT 0
        COMMENT '软删除：0正常 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_global_id` (`global_id`),
    KEY `idx_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_email` (`email`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '用户表';

# 删除表（谨慎执行）
# DROP TABLE IF EXISTS `user`;

select * from user;


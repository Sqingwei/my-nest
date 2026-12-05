-- =============================================================
-- 忘记密码重置令牌表
-- 数据库：MySQL 8.x（public_db）
-- 说明：忘记密码时，邮箱发重置链接(token) / 短信发验证码(verify_code)，
--       两条通道共用此表，channel 区分
-- =============================================================

CREATE TABLE IF NOT EXISTS `password_reset_token` (
    `id`
        VARCHAR(36) NOT NULL
        COMMENT '令牌ID（UUID，主键）',

    `user_id`
        INT NOT NULL
        COMMENT '关联用户ID（user.id）',
    `token`
        VARCHAR(64) NOT NULL
        COMMENT '重置令牌（随机串，用于邮箱重置链接）',
    `verify_code`
        VARCHAR(10) DEFAULT NULL
        COMMENT '验证码（短信验证码场景使用）',
    `channel`
        TINYINT NOT NULL
        COMMENT '发送渠道：1邮箱重置链接 2短信验证码',
    `target`
        VARCHAR(128) DEFAULT NULL
        COMMENT '接收方（邮箱地址或手机号）',
    `expire_time`
        DATETIME NOT NULL
        COMMENT '过期时间',
    `used`
        TINYINT NOT NULL DEFAULT 0
        COMMENT '是否已使用：0未用 1已用',
    `use_time`
        DATETIME DEFAULT NULL
        COMMENT '使用时间',
    `create_time`
        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token` (`token`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '忘记密码重置令牌表';

# 删除表（谨慎执行）
# DROP TABLE IF EXISTS `password_reset_token`;

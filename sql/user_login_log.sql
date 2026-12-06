-- =============================================================
-- 用户登录日志表
-- 数据库：MySQL 8.x（public_db）
-- 说明：记录登录成功/失败，便于审计、锁定策略分析、防爆破
-- =============================================================

CREATE TABLE IF NOT EXISTS `user_login_log` (
    `id`
        VARCHAR(36) NOT NULL
        COMMENT '日志ID',
    `user_id`
        INT DEFAULT NULL
        COMMENT '用户ID',
    `account`
        VARCHAR(128) DEFAULT NULL
        COMMENT '登录时输入的账号',
    `login_type`
        TINYINT NOT NULL
        COMMENT '登录方式(1手机 2邮箱)',
    `result`
        TINYINT NOT NULL
        COMMENT '结果(1成功 0失败)',
    `fail_reason`
        VARCHAR(128) DEFAULT NULL
        COMMENT '失败原因',
    `ip`
        VARCHAR(64) DEFAULT NULL
        COMMENT '登录IP',
    `create_time`
        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        COMMENT '登录时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_account_time` (`account`, `create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '用户登录日志表';

# 删除表（谨慎执行）
# DROP TABLE IF EXISTS `user_login_log`;

select * from user_login_log

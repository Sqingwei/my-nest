-- =============================================================
-- 前端用户访问记录表
-- 数据库：MySQL 8.x（public_db）
-- 说明：记录前端用户的每一次访问/操作，便于审计、溯源与行为分析
-- =============================================================

CREATE TABLE IF NOT EXISTS `frontend_access_log` (
    `id`
        VARCHAR(36) NOT NULL
        COMMENT '操作ID',

    `ip`
        VARCHAR(64) DEFAULT NULL
        COMMENT '访问IP',
    `operation_page`
        VARCHAR(255) DEFAULT NULL
        COMMENT '操作页面',
    `operation_type`
        VARCHAR(64) DEFAULT NULL
        COMMENT '操作类型',
    `request_params`
        TEXT
        COMMENT '传入参数',
    `record_image_url`
        VARCHAR(512) DEFAULT NULL
        COMMENT '记录图片地址',
    `user_agent`
        VARCHAR(512) DEFAULT NULL
        COMMENT '浏览器User-Agent原始串',
    `browser`
        VARCHAR(64) DEFAULT NULL
        COMMENT '浏览器（1.Chrome 2.Edge 3.Safari）',
    `os`
        VARCHAR(64) DEFAULT NULL
        COMMENT '操作系统（1.Windows 2.macOS 3.Android 4.iOS）',
    `device`
        VARCHAR(64) DEFAULT NULL
        COMMENT '设备类型（1.PC 2.Mobile 3.Tablet）',
    `cost_time`
        BIGINT DEFAULT NULL
        COMMENT '操作耗时',
    `remark`
        VARCHAR(500) DEFAULT NULL
        COMMENT '备注',
    `creator`
        VARCHAR(64) DEFAULT NULL
        COMMENT '创建者',
    `create_time`
        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '前端用户访问记录表';

# 删除表
DROP TABLE IF EXISTS `frontend_access_log`;


select * from frontend_access_log where IP = '101.42.35.74';

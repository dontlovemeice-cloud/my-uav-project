CREATE DATABASE IF NOT EXISTS uav_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE uav_db;

DROP TABLE IF EXISTS t_uav;
DROP TABLE IF EXISTS t_user;

CREATE TABLE t_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE t_uav (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    model           VARCHAR(100)  NOT NULL COMMENT '无人机型号',
    manufacturer    VARCHAR(100)  DEFAULT NULL COMMENT '制造商',
    endurance       INT           DEFAULT NULL COMMENT '续航时间(分钟)',
    max_payload     DECIMAL(10,2) DEFAULT NULL COMMENT '最大载重(kg)',
    wind_resistance INT           DEFAULT NULL COMMENT '抗风等级',
    max_speed       DECIMAL(10,2) DEFAULT NULL COMMENT '最大速度(km/h)',
    max_altitude    INT           DEFAULT NULL COMMENT '最大飞行高度(m)',
    battery_capacity INT          DEFAULT NULL COMMENT '电池容量(mAh)',
    status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0-停用 1-正常',
    remark          VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_model (model)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无人机信息表';

-- 默认管理员由应用启动时自动创建 (admin / admin123)

INSERT INTO t_uav (model, manufacturer, endurance, max_payload, wind_resistance, max_speed, max_altitude, battery_capacity, status, remark) VALUES
('DJI Mavic 3', '大疆创新', 46, 0.90, 5, 75.00, 6000, 5000, 1, '旗舰级消费无人机'),
('DJI Mini 4 Pro', '大疆创新', 34, 0.25, 4, 57.00, 4000, 2453, 1, '轻便型航拍无人机'),
('Autel EVO II Pro', '道通智能', 40, 0.80, 5, 72.00, 7000, 7100, 1, '专业航拍无人机');

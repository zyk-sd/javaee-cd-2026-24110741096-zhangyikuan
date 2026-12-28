-- ============================================================
-- GamePal 游戏陪玩订单与评价系统 · 建表脚本
-- 数据库：MySQL 8.0+ · 字符集：utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS gamepal
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE gamepal;

-- ---------- 用户账号（玩家 / 陪玩师 / 管理员通用） ----------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户主键',
    username        VARCHAR(32)  NOT NULL                    COMMENT '登录账号',
    password_hash   CHAR(64)     NOT NULL                    COMMENT 'SHA-256(salt + password)',
    salt            CHAR(16)     NOT NULL                    COMMENT '盐值（注册时随机生成）',
    nickname        VARCHAR(32)  NOT NULL                    COMMENT '显示昵称',
    phone           VARCHAR(20)  NOT NULL                    COMMENT '手机号',
    role            TINYINT      NOT NULL DEFAULT 1          COMMENT '1玩家 2陪玩师 9管理员',
    status          TINYINT      NOT NULL DEFAULT 1          COMMENT '1正常 0冻结',
    fail_count      TINYINT      NOT NULL DEFAULT 0          COMMENT '连续登录失败次数',
    locked_until    DATETIME     DEFAULT NULL                COMMENT '锁定截止时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    KEY idx_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 陪玩师档案 ----------
DROP TABLE IF EXISTS companion;
CREATE TABLE companion (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT UNSIGNED NOT NULL                  COMMENT '关联 sys_user.id',
    game            VARCHAR(30)   NOT NULL                    COMMENT '主要游戏',
    rank_level      VARCHAR(30)   NOT NULL                    COMMENT '段位',
    price_per_round DECIMAL(10,2) NOT NULL                   COMMENT '单局价格（元）',
    rating          DECIMAL(3,2)  NOT NULL DEFAULT 5.00       COMMENT '平均评分（由评价聚合）',
    order_count     INT UNSIGNED  NOT NULL DEFAULT 0          COMMENT '累计接单量',
    review_count    INT UNSIGNED  NOT NULL DEFAULT 0          COMMENT '累计评价数',
    audit_status    TINYINT       NOT NULL DEFAULT 0          COMMENT '0待审 1通过 2驳回',
    intro           VARCHAR(300)  DEFAULT NULL                COMMENT '陪玩师自我介绍',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user (user_id),
    KEY idx_game_rating (game, rating DESC),
    CONSTRAINT fk_companion_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 游戏服务项目（每款游戏下可配置多种服务） ----------
DROP TABLE IF EXISTS game_service;
CREATE TABLE game_service (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    game            VARCHAR(30)   NOT NULL                    COMMENT '归属游戏',
    service_type    VARCHAR(40)   NOT NULL                    COMMENT '服务类型（如：单排陪练、双排上分、代练、技术指导）',
    duration_min    INT           NOT NULL                    COMMENT '时长（分钟）',
    price           DECIMAL(10,2) NOT NULL                    COMMENT '基础价格',
    description     VARCHAR(200)  DEFAULT NULL,
    status          TINYINT       NOT NULL DEFAULT 1          COMMENT '1上架 0下架',
    UNIQUE KEY uk_game_type (game, service_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 订单 ----------
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    order_no        CHAR(20)      NOT NULL                    COMMENT '订单号（GP + yyyyMMddHHmmss + 3 位随机）',
    user_id         BIGINT UNSIGNED NOT NULL                  COMMENT '下单玩家',
    companion_id    BIGINT UNSIGNED NOT NULL                  COMMENT '服务陪玩师',
    service_id      BIGINT UNSIGNED NOT NULL                  COMMENT '游戏服务',
    amount          DECIMAL(10,2) NOT NULL                    COMMENT '应付金额（服务端计算）',
    platform_fee    DECIMAL(10,2) NOT NULL DEFAULT 2.00       COMMENT '平台服务费',
    start_time      DATETIME      NOT NULL                    COMMENT '预约开始时间',
    duration_min    INT           NOT NULL                    COMMENT '实际服务时长（分钟）',
    status          TINYINT       NOT NULL DEFAULT 0          COMMENT '0待接单 1已接单 2进行中 3已完成 4已取消 5售后',
    remark          VARCHAR(300)  DEFAULT NULL                COMMENT '玩家备注',
    finish_time     DATETIME      DEFAULT NULL                COMMENT '完成时间',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_status (user_id, status),
    KEY idx_companion_time (companion_id, start_time),
    KEY idx_companion_timeend (companion_id, start_time, duration_min),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_order_companion FOREIGN KEY (companion_id) REFERENCES companion(id),
    CONSTRAINT fk_order_service FOREIGN KEY (service_id) REFERENCES game_service(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 评价 ----------
DROP TABLE IF EXISTS review;
CREATE TABLE review (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT UNSIGNED NOT NULL,
    user_id         BIGINT UNSIGNED NOT NULL,
    companion_id    BIGINT UNSIGNED NOT NULL,
    score           TINYINT       NOT NULL                    COMMENT '1-5 星',
    content         VARCHAR(200)  NOT NULL                    COMMENT '评价正文',
    tags            VARCHAR(100)  DEFAULT NULL                COMMENT '逗号分隔的标签（如：专业,沟通好）',
    anonymous       TINYINT       NOT NULL DEFAULT 0          COMMENT '1匿名 0实名',
    reply           VARCHAR(200)  DEFAULT NULL                COMMENT '陪玩师回复',
    reply_time      DATETIME      DEFAULT NULL,
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order (order_id),
    KEY idx_companion (companion_id, create_time DESC),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

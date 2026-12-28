-- ============================================================
-- GamePal / 游戏陪玩订单与评价平台 —— 建库建表脚本（MySQL 8.0+）
-- 说明：
--   1. 本项目默认使用 H2 文件数据库，启动即由 JPA 自动建表（ddl-auto=update）；
--      本脚本用于「换成 MySQL」或「提交数据库设计证据」。
--   2. 字段命名遵循 Hibernate 默认转换（驼峰 → 下划线），与实体类一一对应。
--   3. 金额统一 DECIMAL(10,2)；时间统一 DATETIME。
-- ============================================================

CREATE DATABASE IF NOT EXISTS gamepal
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE gamepal;

-- ------------------------------------------------------------
-- 1. 用户表：三种角色共用一张表，用 role 区分
-- ------------------------------------------------------------
DROP TABLE IF EXISTS settlement;
DROP TABLE IF EXISTS order_review;
DROP TABLE IF EXISTS game_order;
DROP TABLE IF EXISTS companion_account;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
  password    VARCHAR(100) NOT NULL COMMENT '登录密码（教学演示为明文，生产须改为加盐哈希）',
  real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名/昵称',
  role        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN 管理员 / PLAYER 玩家 / COMPANION 陪玩师',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  enabled     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1 正常 / 0 停用',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表（三种角色）';

-- ------------------------------------------------------------
-- 2. 陪玩账号表：与用户一对一（user_id 唯一）
-- ------------------------------------------------------------
CREATE TABLE companion_account (
  id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  name           VARCHAR(50)   NOT NULL COMMENT '陪玩师展示名',
  game_name      VARCHAR(50)   NOT NULL COMMENT '主打游戏',
  server_name    VARCHAR(50)   DEFAULT NULL COMMENT '所在区服',
  rank_level     VARCHAR(50)   DEFAULT NULL COMMENT '段位',
  price_per_hour DECIMAL(10,2) NOT NULL COMMENT '每小时单价',
  online         TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '1 在线/接单中 / 0 暂停接单',
  introduction   VARCHAR(300)  DEFAULT NULL COMMENT '个人介绍',
  user_id        BIGINT        DEFAULT NULL COMMENT '关联 sys_user.id',
  PRIMARY KEY (id),
  UNIQUE KEY uk_companion_user (user_id),
  KEY idx_companion_game (game_name),
  CONSTRAINT fk_companion_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='陪玩账号（资质）表';

-- ------------------------------------------------------------
-- 3. 订单表：玩家 × 陪玩 × 时长 → 金额
-- ------------------------------------------------------------
CREATE TABLE game_order (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no     VARCHAR(30)   NOT NULL COMMENT '订单号（业务唯一）',
  player_id    BIGINT        DEFAULT NULL COMMENT '下单玩家 -> sys_user.id',
  companion_id BIGINT        DEFAULT NULL COMMENT '接单陪玩 -> companion_account.id',
  hours        INT           NOT NULL COMMENT '服务时长（小时）',
  unit_price   DECIMAL(10,2) NOT NULL COMMENT '下单时单价快照',
  amount       DECIMAL(10,2) NOT NULL COMMENT '订单总额 = 单价 × 时长',
  status       VARCHAR(20)   NOT NULL COMMENT 'PENDING 待接单 / ACCEPTED 服务中 / COMPLETED 已完成 / CANCELLED 已取消',
  remark       VARCHAR(300)  DEFAULT NULL COMMENT '玩家备注',
  create_time  DATETIME      NOT NULL COMMENT '下单时间',
  accept_time  DATETIME      DEFAULT NULL COMMENT '接单时间',
  finish_time  DATETIME      DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_player (player_id),
  KEY idx_order_companion (companion_id),
  KEY idx_order_status (status),
  CONSTRAINT fk_order_player FOREIGN KEY (player_id) REFERENCES sys_user (id),
  CONSTRAINT fk_order_companion FOREIGN KEY (companion_id) REFERENCES companion_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='陪玩订单表';

-- ------------------------------------------------------------
-- 4. 评价表：一条订单最多一条评价（order_id 唯一）
-- ------------------------------------------------------------
CREATE TABLE order_review (
  id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id     BIGINT       DEFAULT NULL COMMENT '被评订单 -> game_order.id',
  player_id    BIGINT       DEFAULT NULL COMMENT '评价玩家',
  companion_id BIGINT       DEFAULT NULL COMMENT '被评陪玩（冗余，便于按陪玩聚合）',
  rating       INT          NOT NULL COMMENT '评分 1—5',
  content      VARCHAR(300) DEFAULT NULL COMMENT '评价内容',
  create_time  DATETIME     NOT NULL COMMENT '评价时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_review_order (order_id),
  KEY idx_review_companion (companion_id),
  CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES game_order (id),
  CONSTRAINT fk_review_player FOREIGN KEY (player_id) REFERENCES sys_user (id),
  CONSTRAINT fk_review_companion FOREIGN KEY (companion_id) REFERENCES companion_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- ------------------------------------------------------------
-- 5. 结算表：一条订单最多结算一次（order_id 唯一）
-- ------------------------------------------------------------
CREATE TABLE settlement (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id     BIGINT        DEFAULT NULL COMMENT '结算订单 -> game_order.id',
  companion_id BIGINT        DEFAULT NULL COMMENT '收款陪玩',
  gross_amount DECIMAL(10,2) NOT NULL COMMENT '订单总额',
  commission   DECIMAL(10,2) NOT NULL COMMENT '平台抽成（默认 10%）',
  net_amount   DECIMAL(10,2) NOT NULL COMMENT '陪玩实收 = 总额 - 抽成',
  settle_time  DATETIME      NOT NULL COMMENT '结算时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_settle_order (order_id),
  KEY idx_settle_companion (companion_id),
  CONSTRAINT fk_settle_order FOREIGN KEY (order_id) REFERENCES game_order (id),
  CONSTRAINT fk_settle_companion FOREIGN KEY (companion_id) REFERENCES companion_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='陪玩结算表';

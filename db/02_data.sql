-- ============================================================
-- GamePal / 游戏陪玩订单与评价平台 —— 演示数据脚本
-- 说明：
--   1. 与 DataInitializer 中的演示账号保持一致（密码均为 123456）；
--   2. 可重复执行：先清空 5 张表再插入；
--   3. 若使用默认 H2 模式，应用启动时 DataInitializer 会自动灌入同类数据，
--      本脚本主要用于 MySQL 部署或数据库设计证据。
-- ============================================================

USE gamepal;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE settlement;
TRUNCATE TABLE order_review;
TRUNCATE TABLE game_order;
TRUNCATE TABLE companion_account;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- 1. 用户：1 管理员 + 2 玩家 + 4 陪玩师 ----------
INSERT INTO sys_user (id, username, password, real_name, role, phone, enabled) VALUES
  (1, 'admin',       '123456', '平台管理员', 'ADMIN',     '13800000001', 1),
  (2, 'player01',    '123456', '小星',       'PLAYER',    '13800000002', 1),
  (3, 'player02',    '123456', '阿豪',       'PLAYER',    '13800000003', 1),
  (4, 'companion01', '123456', '夜风',       'COMPANION', '13800000004', 1),
  (5, 'companion02', '123456', '小鹿',       'COMPANION', '13800000005', 1),
  (6, 'companion03', '123456', '阿凯',       'COMPANION', '13800000006', 1),
  (7, 'companion04', '123456', '糖糖',       'COMPANION', '13800000007', 1);

-- ---------- 2. 陪玩账号 ----------
INSERT INTO companion_account
  (id, name, game_name, server_name, rank_level, price_per_hour, online, introduction, user_id) VALUES
  (1, '夜风', '王者荣耀',   'QQ区',     '王者 50 星',  68.00, 1, '三赛季王者，打野位，擅长节奏局。', 4),
  (2, '小鹿', '王者荣耀',   '微信区',   '最强王者',    88.00, 1, '中路法师，声音温柔，可以带新手。', 5),
  (3, '阿凯', '英雄联盟',   '艾欧尼亚', '大师 300 点', 120.00, 1, '上单剑姬专精，可复盘讲解对线细节。', 6),
  (4, '糖糖', '和平精英',   '官方服',   '无敌战神',    58.00, 0, '四指操作，苟分与刚枪均可。', 7);

-- ---------- 3. 订单：覆盖 4 种状态（并区分“已评价/已结算”与“待评价/待结算”） ----------
INSERT INTO game_order
  (id, order_no, player_id, companion_id, hours, unit_price, amount, status, remark, create_time, accept_time, finish_time) VALUES
  (1, 'GP202611280001', 2, 1, 2, 68.00,  136.00, 'COMPLETED', '想冲一波星耀（已评价、已结算）', '2026-11-28 19:00:00', '2026-11-28 19:05:00', '2026-11-28 21:00:00'),
  (2, 'GP202611290002', 3, 2, 1, 88.00,   88.00, 'ACCEPTED',  '带新手，请耐心（服务中，可演示“完成”）', '2026-11-29 20:00:00', '2026-11-29 20:02:00', NULL),
  (3, 'GP202611300003', 2, 3, 3, 120.00, 360.00, 'PENDING',   '想学上单对线（待接单，可演示“接单/取消”）', '2026-11-30 18:30:00', NULL, NULL),
  (4, 'GP202611300004', 3, 3, 1, 120.00, 120.00, 'CANCELLED', '临时有事，取消（已取消）', '2026-11-30 15:00:00', NULL, NULL),
  (5, 'GP202611300005', 2, 2, 2, 88.00,  176.00, 'COMPLETED', '想练中路（已完成，未评价、未结算）', '2026-11-30 09:00:00', '2026-11-30 09:03:00', '2026-11-30 11:00:00');

-- ---------- 4. 评价：仅已完成订单（id=1）可评 ----------
INSERT INTO order_review (id, order_id, player_id, companion_id, rating, content, create_time) VALUES
  (1, 1, 2, 1, 5, '节奏很好，两把就上星，沟通顺畅，会再来。', '2026-11-28 21:10:00');

-- ---------- 5. 结算：已完成订单结算一次，平台抽成 10% ----------
INSERT INTO settlement (id, order_id, companion_id, gross_amount, commission, net_amount, settle_time) VALUES
  (1, 1, 1, 136.00, 13.60, 122.40, '2026-11-29 10:00:00');

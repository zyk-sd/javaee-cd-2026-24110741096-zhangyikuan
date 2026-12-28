-- ============================================================
-- GamePal · 初始数据（演示账号 + 陪玩师 + 服务 + 订单 + 评价）
-- 密码规则：password_hash = SHA2(CONCAT(salt, plain), 256)，存十六进制字符串
-- 演示账号明文：
--   admin      / admin123     salt = "s1"
--   player_zyk / 12345678    salt = "s2"
--   beicheng   / abc12345     salt = "s3"
-- ============================================================

USE gamepal;

DELETE FROM review;
DELETE FROM orders;
DELETE FROM companion;
DELETE FROM sys_user;
DELETE FROM game_service;

INSERT INTO sys_user (username, password_hash, salt, nickname, phone, role) VALUES
('admin',      SHA2(CONCAT('s1','admin123'),256), 's1', '平台管理员', '13900000001', 9),
('player_zyk', SHA2(CONCAT('s2','12345678'),256), 's2', '张燚宽',     '13800006721', 1),
('beicheng',   SHA2(CONCAT('s3','abc12345'),256), 's3', '北城不夏',   '13700001234', 2);

INSERT INTO companion (user_id, game, rank_level, price_per_round, rating, order_count, review_count, audit_status, intro) VALUES
(3, '王者荣耀', '荣耀王者 78 星', 28.00, 4.90, 326, 218, 1, '主玩打野，节奏快、会指挥，排位赛胜率 70%+');

INSERT INTO game_service (game, service_type, duration_min, price, description) VALUES
('王者荣耀', '单排陪练',   60, 28.00, '陪你打一局排位，打野带节奏冲分'),
('王者荣耀', '双排上分',   60, 35.00, '双排上分开黑，配合更默契'),
('王者荣耀', '技术指导',   45, 40.00, '复盘 + 操作讲解 + 英雄教学'),
('英雄联盟', '双排上分',   60, 35.00, 'LOL 双排陪玩');

INSERT INTO orders (order_no, user_id, companion_id, service_id, amount, platform_fee, start_time, duration_min, status, remark) VALUES
('GP2026113001', 2, 1, 1, 30.00, 2.00, '2026-11-29 20:00:00', 60, 3, '今天排位有点崩，想找个能指挥的陪一下'),
('GP2026113002', 2, 1, 3, 42.00, 2.00, '2026-11-30 14:00:00', 45, 0, '想学露娜的操作，麻烦耐心一点'),
('GP2026113003', 2, 1, 1, 30.00, 2.00, '2026-11-28 21:00:00', 60, 3, '跟之前的打野小哥合作得不错');

INSERT INTO review (order_id, user_id, companion_id, score, content, tags, anonymous) VALUES
(1, 2, 1, 5, '北城不夏真的太专业了！全程节奏掌控得很好，最后一波团直接 GG 对面，推荐！', '专业,沟通好', 0),
(3, 2, 1, 5, '配合默契，人也很友善，下次还约他。', '配合默契', 0);

UPDATE companion c SET
    rating      = (SELECT ROUND(AVG(score), 2) FROM review WHERE companion_id = c.id),
    review_count = (SELECT COUNT(1) FROM review WHERE companion_id = c.id);
UPDATE companion SET order_count = 326 WHERE id = 1;

SELECT '初始化完成！' AS msg;
SELECT username, nickname, role FROM sys_user;
SELECT COUNT(*) AS companion_count FROM companion;
SELECT COUNT(*) AS order_count FROM orders;
SELECT COUNT(*) AS review_count FROM review;

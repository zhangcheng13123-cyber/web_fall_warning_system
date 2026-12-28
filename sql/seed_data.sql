-- ============================================================
-- 基于毫米波雷达的独居老人跌倒预警系统
-- seed_data.sql : 种子数据
-- 数据来源（数据集元数据）: mm-ADL split.json
--   source_url : https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv
--   source_sha256 : d80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575
--   仅使用元数据（分组 / 协议 / 受试者 / 录音条数），未读取原始信号文件
-- 说明: 先执行 table.sql，再执行本文件
-- ============================================================
SET NAMES utf8mb4;
USE fall_guard;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE event_timeline;
TRUNCATE TABLE alert_record;
TRUNCATE TABLE fall_event;
TRUNCATE TABLE replay_session;
TRUNCATE TABLE dataset_manifest;
TRUNCATE TABLE device;
TRUNCATE TABLE elder;
TRUNCATE TABLE operation_log;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 系统用户（密码统一为 123456 的 MD5）
-- ------------------------------------------------------------
INSERT INTO sys_user (id, username, password_hash, real_name, role_code, phone, email, status) VALUES
(1, 'admin',    MD5('123456'), '系统管理员',   'ADMIN',  '13800000001', 'admin@fallguard.local',   1),
(2, 'nurse01',  MD5('123456'), '护理员-李梅',  'NURSE',  '13800000002', 'nurse01@fallguard.local', 1),
(3, 'family01', MD5('123456'), '家属-王强',    'FAMILY', '13800000003', 'family01@fallguard.local', 1);

-- ------------------------------------------------------------
-- 2. 老人档案（11 人，与 mm-ADL 受试者 sub-01 ~ sub-11 一一对应）
-- ------------------------------------------------------------
INSERT INTO elder (id, name, gender, birth_date, room_no, bed_no, guardian_name, guardian_phone, guardian_email, medical_note, status) VALUES
(1,  '受试者sub-01', 1, '1945-03-12', '1-101', 'A床', '王建国', '13900000001', 'guardian01@example.com', '高血压', 1),
(2,  '受试者sub-02', 2, '1948-07-21', '1-102', 'A床', '李秀兰', '13900000002', 'guardian02@example.com', '糖尿病', 1),
(3,  '受试者sub-03', 1, '1942-11-05', '1-103', 'A床', '张卫东', '13900000003', 'guardian03@example.com', '冠心病', 1),
(4,  '受试者sub-04', 2, '1950-01-15', '1-104', 'A床', '刘芳',   '13900000004', 'guardian04@example.com', '骨质疏松', 1),
(5,  '受试者sub-05', 1, '1944-06-30', '2-201', 'A床', '陈国庆', '13900000005', 'guardian05@example.com', '高血压', 1),
(6,  '受试者sub-06', 2, '1947-09-09', '2-202', 'A床', '杨丽',   '13900000006', 'guardian06@example.com', '无', 1),
(7,  '受试者sub-07', 1, '1941-04-18', '2-203', 'A床', '赵明',   '13900000007', 'guardian07@example.com', '糖尿病', 1),
(8,  '受试者sub-08', 2, '1949-12-01', '2-204', 'A床', '周红',   '13900000008', 'guardian08@example.com', '白内障', 1),
(9,  '受试者sub-09', 1, '1943-08-25', '3-301', 'A床', '吴刚',   '13900000009', 'guardian09@example.com', '高血压', 1),
(10, '受试者sub-10', 2, '1951-02-14', '3-302', 'A床', '郑敏',   '13900000010', 'guardian10@example.com', '无', 1),
(11, '受试者sub-11', 1, '1946-05-07', '3-303', 'A床', '孙勇',   '13900000011', 'guardian11@example.com', '冠心病', 1);

-- ------------------------------------------------------------
-- 3. 雷达设备（11 台，1 对 1 绑定）
-- ------------------------------------------------------------
INSERT INTO device (id, device_no, model, install_location, elder_id, online_status, last_heartbeat) VALUES
(1,  'RD-WB-001', 'MW-60G-A', '1号楼101室', 1,  1, '2026-12-17 21:30:00'),
(2,  'RD-WB-002', 'MW-60G-A', '1号楼102室', 2,  1, '2026-12-17 21:29:00'),
(3,  'RD-WB-003', 'MW-60G-A', '1号楼103室', 3,  1, '2026-12-17 21:28:00'),
(4,  'RD-WB-004', 'MW-60G-A', '1号楼104室', 4,  1, '2026-12-17 21:27:00'),
(5,  'RD-WB-005', 'MW-60G-A', '2号楼201室', 5,  1, '2026-12-17 21:26:00'),
(6,  'RD-WB-006', 'MW-60G-A', '2号楼202室', 6,  1, '2026-12-17 21:25:00'),
(7,  'RD-WB-007', 'MW-60G-A', '2号楼203室', 7,  1, '2026-12-17 21:24:00'),
(8,  'RD-WB-008', 'MW-60G-A', '2号楼204室', 8,  1, '2026-12-17 21:23:00'),
(9,  'RD-WB-009', 'MW-60G-A', '3号楼301室', 9,  1, '2026-12-17 21:22:00'),
(10, 'RD-WB-010', 'MW-60G-A', '3号楼302室', 10, 1, '2026-12-17 21:21:00'),
(11, 'RD-WB-011', 'MW-60G-A', '3号楼303室', 11, 0, '2026-12-17 18:02:00');

-- ------------------------------------------------------------
-- 4. 数据集元数据（来自 mm-ADL split.json，4 组 × 4 协议 = 16 行）
--    每组 recording_count 为该组总条数，protocols 为各协议条数
-- ------------------------------------------------------------
INSERT INTO dataset_manifest (id, dataset_name, source_url, source_sha256, split_group, protocol, subject_ids, recording_count) VALUES
(1,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'train',   'fall', 'sub-03,sub-11,sub-04,sub-02,sub-08', 7),
(2,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'train',   'lie',  'sub-03,sub-11,sub-04,sub-02,sub-08', 8),
(3,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'train',   'sit',  'sub-03,sub-11,sub-04,sub-02,sub-08', 7),
(4,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'train',   'walk', 'sub-03,sub-11,sub-04,sub-02,sub-08', 5),
(5,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'control', 'fall', 'sub-10,sub-05', 3),
(6,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'control', 'lie',  'sub-10,sub-05', 3),
(7,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'control', 'sit',  'sub-10,sub-05', 2),
(8,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'control', 'walk', 'sub-10,sub-05', 2),
(9,  'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'score',   'fall', 'sub-06,sub-01', 2),
(10, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'score',   'lie',  'sub-06,sub-01', 2),
(11, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'score',   'sit',  'sub-06,sub-01', 3),
(12, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'score',   'walk', 'sub-06,sub-01', 2),
(13, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'holdout', 'fall', 'sub-09,sub-07', 3),
(14, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'holdout', 'lie',  'sub-09,sub-07', 2),
(15, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'holdout', 'sit',  'sub-09,sub-07', 2),
(16, 'mm-ADL', 'https://raw.githubusercontent.com/OwenHan10/mm-ADL/b51a7ffc25ea34c6822aafdc810588db360a8736/metadata/recording_manifest.csv', 'd80e347c0ff004e3ba0b2128f0564f5c3f10e7e9bec632e5b630a1ecf571e575', 'holdout', 'walk', 'sub-09,sub-07', 2);

-- ------------------------------------------------------------
-- 5. 仿真回放会话（2 个示例：train / control 组）
-- ------------------------------------------------------------
INSERT INTO replay_session (id, session_name, manifest_id, speed, status, `cursor`, start_time, end_time) VALUES
(1, 'mm-ADL train组跌倒事件回放演练',   1, 60, 'FINISHED', 7, '2026-12-16 09:00:00', '2026-12-16 09:12:00'),
(2, 'mm-ADL control组跌倒事件回放演练', 5, 60, 'FINISHED', 3, '2026-12-16 14:00:00', '2026-12-16 14:05:00');

-- ------------------------------------------------------------
-- 6. 跌倒事件（15 条，对应 mm-ADL fall 协议录音总数：7+3+2+3）
--    触发 trg_fall_event_after_insert 自动生成 PENDING 预警
-- ------------------------------------------------------------
INSERT INTO fall_event (id, event_no, device_id, elder_id, event_time, confidence, source_type, dataset_recording_id, replay_session_id, status, severity, create_time) VALUES
(1,  'EV202612170001', 1,  1,  '2026-12-17 08:12:00', 0.91, 'REPLAY', 'mmadl-train-fall-01',   1, 'ARCHIVED',  'HIGH', '2026-12-17 08:12:05'),
(2,  'EV202612170002', 2,  2,  '2026-12-17 09:03:00', 0.88, 'REPLAY', 'mmadl-train-fall-02',   1, 'ARCHIVED',  'HIGH', '2026-12-17 09:03:05'),
(3,  'EV202612170003', 3,  3,  '2026-12-17 10:20:00', 0.93, 'REPLAY', 'mmadl-train-fall-03',   1, 'CONFIRMED', 'HIGH', '2026-12-17 10:20:05'),
(4,  'EV202612170004', 4,  4,  '2026-12-17 11:05:00', 0.85, 'REPLAY', 'mmadl-train-fall-04',   1, 'CONFIRMED', 'HIGH', '2026-12-17 11:05:05'),
(5,  'EV202612170005', 5,  5,  '2026-12-17 12:40:00', 0.62, 'REPLAY', 'mmadl-train-fall-05',   1, 'REJECTED',  'HIGH', '2026-12-17 12:40:05'),
(6,  'EV202612170006', 6,  6,  '2026-12-17 14:15:00', 0.79, 'REPLAY', 'mmadl-train-fall-06',   1, 'PENDING',   'HIGH', '2026-12-17 14:15:05'),
(7,  'EV202612170007', 7,  7,  '2026-12-17 15:30:00', 0.87, 'REPLAY', 'mmadl-train-fall-07',   1, 'PENDING',   'HIGH', '2026-12-17 15:30:05'),
(8,  'EV202612170008', 8,  8,  '2026-12-17 16:05:00', 0.90, 'REPLAY', 'mmadl-control-fall-01', 2, 'ARCHIVED',  'HIGH', '2026-12-17 16:05:05'),
(9,  'EV202612170009', 9,  9,  '2026-12-17 16:50:00', 0.82, 'REPLAY', 'mmadl-control-fall-02', 2, 'CONFIRMED', 'HIGH', '2026-12-17 16:50:05'),
(10, 'EV202612170010', 10, 10, '2026-12-17 17:20:00', 0.76, 'REPLAY', 'mmadl-control-fall-03', 2, 'PENDING',   'HIGH', '2026-12-17 17:20:05'),
(11, 'EV202612170011', 11, 11, '2026-12-17 18:10:00', 0.71, 'REPLAY', 'mmadl-score-fall-01',   NULL, 'REJECTED',  'HIGH', '2026-12-17 18:10:05'),
(12, 'EV202612170012', 1,  1,  '2026-12-17 18:45:00', 0.89, 'REPLAY', 'mmadl-score-fall-02',   NULL, 'PENDING',   'HIGH', '2026-12-17 18:45:05'),
(13, 'EV202612170013', 2,  2,  '2026-12-17 19:20:00', 0.94, 'REPLAY', 'mmadl-holdout-fall-01', NULL, 'PENDING',   'HIGH', '2026-12-17 19:20:05'),
(14, 'EV202612170014', 3,  3,  '2026-12-17 20:05:00', 0.86, 'REPLAY', 'mmadl-holdout-fall-02', NULL, 'ARCHIVED',  'HIGH', '2026-12-17 20:05:05'),
(15, 'EV202612170015', 4,  4,  '2026-12-17 20:40:00', 0.80, 'REPLAY', 'mmadl-holdout-fall-03', NULL, 'PENDING',   'HIGH', '2026-12-17 20:40:05');

-- ------------------------------------------------------------
-- 7. 更新预警记录状态（触发器已插入 15 条 PENDING）
-- ------------------------------------------------------------
UPDATE alert_record
SET confirm_status = 'CONFIRMED', confirm_by = 'nurse01',
    confirm_time = CASE event_id
        WHEN 1  THEN '2026-12-17 08:15:00'
        WHEN 2  THEN '2026-12-17 09:06:00'
        WHEN 3  THEN '2026-12-17 10:24:00'
        WHEN 4  THEN '2026-12-17 11:09:00'
        WHEN 8  THEN '2026-12-17 16:07:00'
        WHEN 9  THEN '2026-12-17 16:53:00'
        WHEN 14 THEN '2026-12-17 20:08:00'
    END
WHERE event_id IN (1, 2, 3, 4, 8, 9, 14);

UPDATE alert_record
SET confirm_status = 'REJECTED', confirm_by = 'nurse01',
    confirm_time = CASE event_id
        WHEN 5  THEN '2026-12-17 12:42:00'
        WHEN 11 THEN '2026-12-17 18:12:00'
    END
WHERE event_id IN (5, 11);

UPDATE alert_record
SET confirm_status = 'ESCALATED',
    escalate_time = '2026-12-17 19:22:00',
    escalate_to = 'family01'
WHERE event_id = 13;

-- ------------------------------------------------------------
-- 8. 事件时间线（创新③ 审计闭环）
-- ------------------------------------------------------------
INSERT INTO event_timeline (event_id, action, operator, operator_role, detail, create_time)
SELECT id, 'CREATE', 'system', 'SYSTEM', CONCAT('事件生成（来源：', source_type, '）'), create_time
FROM fall_event;

INSERT INTO event_timeline (event_id, action, operator, operator_role, detail, create_time) VALUES
(1,  'CLAIM',   'nurse01', 'NURSE',  '认领事件，准备联系护理站',        '2026-12-17 08:13:00'),
(1,  'HANDLE',  'nurse01', 'NURSE',  '电话确认老人状态并查看现场',      '2026-12-17 08:14:00'),
(1,  'ARCHIVE', 'nurse01', 'NURSE',  '处置完成，归档',                  '2026-12-17 08:20:00'),
(2,  'CLAIM',   'nurse01', 'NURSE',  '认领事件',                        '2026-12-17 09:04:00'),
(2,  'ARCHIVE', 'nurse01', 'NURSE',  '处置完成，归档',                  '2026-12-17 09:15:00'),
(3,  'CONFIRM', 'nurse01', 'NURSE',  '人工确认为真实跌倒',              '2026-12-17 10:24:00'),
(5,  'REJECT',  'nurse01', 'NURSE',  '判定为误报（正常坐卧）',          '2026-12-17 12:42:00'),
(8,  'ARCHIVE', 'nurse01', 'NURSE',  '处置完成，归档',                  '2026-12-17 16:20:00'),
(9,  'CONFIRM', 'nurse01', 'NURSE',  '人工确认为真实跌倒',              '2026-12-17 16:53:00'),
(11, 'REJECT',  'nurse01', 'NURSE',  '判定为误报',                      '2026-12-17 18:12:00'),
(13, 'ESCALATE','system',  'SYSTEM', '超时未确认，自动升级通知家属',    '2026-12-17 19:22:00'),
(14, 'ARCHIVE', 'nurse01', 'NURSE',  '处置完成，归档',                  '2026-12-17 20:15:00');

-- ------------------------------------------------------------
-- 9. 操作日志示例（AOP 审计）
-- ------------------------------------------------------------
INSERT INTO operation_log (id, user_id, username, operation, method, params, ip, cost_ms, create_time) VALUES
(1, 1, 'admin',   '登录系统',     'POST /login',              '{"username":"admin"}',                '127.0.0.1',    28, '2026-12-17 08:00:00'),
(2, 2, 'nurse01', '确认预警',     'POST /api/alert/confirm',  '{"eventId":3,"action":"confirm"}',    '192.168.1.20', 45, '2026-12-17 10:24:00'),
(3, 2, 'nurse01', '驳回预警',     'POST /api/alert/confirm',  '{"eventId":5,"action":"reject"}',     '192.168.1.20', 31, '2026-12-17 12:42:00'),
(4, 2, 'nurse01', '归档事件',     'POST /api/event/archive',  '{"eventId":1}',                       '192.168.1.20', 52, '2026-12-17 08:20:00'),
(5, 1, 'admin',   '查询操作日志', 'GET /api/log/list',        '{}',                                  '127.0.0.1',    18, '2026-12-17 21:00:00');

-- ------------------------------------------------------------
-- 10. 演示时间轴相对化（按导入当日生成近 7 日事件分布与实时心跳）
-- ------------------------------------------------------------
UPDATE device
SET last_heartbeat = IF(online_status = 1, NOW() - INTERVAL (id * 8) SECOND, NOW() - INTERVAL 6 HOUR);

UPDATE replay_session
SET start_time = DATE_SUB(CURDATE(), INTERVAL 7 DAY) + INTERVAL TIME_TO_SEC(TIME(start_time)) SECOND,
    end_time   = DATE_SUB(CURDATE(), INTERVAL 7 DAY) + INTERVAL TIME_TO_SEC(TIME(end_time)) SECOND;

UPDATE fall_event
SET event_time = DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - id) / 2)) DAY)
               + INTERVAL TIME_TO_SEC(TIME(event_time)) SECOND,
    create_time = DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - id) / 2)) DAY)
               + INTERVAL TIME_TO_SEC(TIME(create_time)) SECOND;

UPDATE fall_event
SET event_no = CONCAT('EV', DATE_FORMAT(event_time, '%Y%m%d'), LPAD(id, 3, '0')),
    severity = CASE WHEN confidence >= 0.85 THEN 'HIGH'
                    WHEN confidence >= 0.75 THEN 'MEDIUM'
                    ELSE 'LOW' END;

UPDATE alert_record a
JOIN fall_event e ON e.id = a.event_id
SET a.send_time = DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - a.event_id) / 2)) DAY)
                + INTERVAL TIME_TO_SEC(TIME(a.send_time)) SECOND,
    a.create_time = IF(a.confirm_status = 'PENDING', a.create_time,
                       DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - a.event_id) / 2)) DAY)
                       + INTERVAL TIME_TO_SEC(TIME(a.create_time)) SECOND),
    a.confirm_time = IFNULL(DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - a.event_id) / 2)) DAY)
                       + INTERVAL TIME_TO_SEC(TIME(a.confirm_time)) SECOND, NULL),
    a.escalate_time = IFNULL(DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - a.event_id) / 2)) DAY)
                       + INTERVAL TIME_TO_SEC(TIME(a.escalate_time)) SECOND, NULL);

UPDATE event_timeline t
JOIN fall_event e ON e.id = t.event_id
SET t.create_time = DATE(e.event_time) + INTERVAL TIME_TO_SEC(TIME(t.create_time)) SECOND;

UPDATE operation_log
SET create_time = DATE_SUB(CURDATE(), INTERVAL GREATEST(0, FLOOR((14 - id) / 2)) DAY)
                + INTERVAL TIME_TO_SEC(TIME(create_time)) SECOND;

-- ------------------------------------------------------------
-- 11. 导入结果自检
-- ------------------------------------------------------------
SELECT 'sys_user'         AS table_name, COUNT(*) AS row_count FROM sys_user
UNION ALL SELECT 'elder',           COUNT(*) FROM elder
UNION ALL SELECT 'device',          COUNT(*) FROM device
UNION ALL SELECT 'dataset_manifest',COUNT(*) FROM dataset_manifest
UNION ALL SELECT 'replay_session',  COUNT(*) FROM replay_session
UNION ALL SELECT 'fall_event',      COUNT(*) FROM fall_event
UNION ALL SELECT 'alert_record',    COUNT(*) FROM alert_record
UNION ALL SELECT 'event_timeline',  COUNT(*) FROM event_timeline
UNION ALL SELECT 'operation_log',   COUNT(*) FROM operation_log;

SELECT * FROM v_fall_stat_daily ORDER BY stat_date;

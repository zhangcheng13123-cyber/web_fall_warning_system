-- ============================================================
-- 基于毫米波雷达的独居老人跌倒预警系统
-- table.sql : 创建表格 / 创建视图 / 创建 Trigger
-- 数据库: MySQL 8.0   字符集: utf8mb4
-- 说明: 9 张表 + 1 个视图 + 1 个触发器
-- ============================================================
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS fall_guard
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE fall_guard;

SET FOREIGN_KEY_CHECKS = 0;

DROP VIEW IF EXISTS v_fall_stat_daily;
DROP TRIGGER IF EXISTS trg_fall_event_after_insert;
DROP TABLE IF EXISTS event_timeline;
DROP TABLE IF EXISTS alert_record;
DROP TABLE IF EXISTS fall_event;
DROP TABLE IF EXISTS replay_session;
DROP TABLE IF EXISTS dataset_manifest;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS elder;
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS sys_user;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 系统用户表（角色: ADMIN 管理员 / NURSE 护理员 / FAMILY 家属）
-- ------------------------------------------------------------
CREATE TABLE sys_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(50)  NOT NULL COMMENT '登录账号',
  password_hash VARCHAR(64)  NOT NULL COMMENT '密码MD5摘要',
  real_name     VARCHAR(50)  NOT NULL COMMENT '姓名',
  role_code     VARCHAR(20)  NOT NULL COMMENT '角色: ADMIN/NURSE/FAMILY',
  phone         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  email         VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_role (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ------------------------------------------------------------
-- 2. 老人档案表
-- ------------------------------------------------------------
CREATE TABLE elder (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '老人ID',
  name          VARCHAR(50)  NOT NULL COMMENT '姓名',
  gender        TINYINT      NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
  birth_date    DATE         DEFAULT NULL COMMENT '出生日期',
  room_no       VARCHAR(30)  DEFAULT NULL COMMENT '房间号',
  bed_no        VARCHAR(20)  DEFAULT NULL COMMENT '床位号',
  guardian_name VARCHAR(50)  DEFAULT NULL COMMENT '家属姓名',
  guardian_phone VARCHAR(20) DEFAULT NULL COMMENT '家属电话',
  guardian_email VARCHAR(100) DEFAULT NULL COMMENT '家属邮箱',
  medical_note  VARCHAR(255) DEFAULT NULL COMMENT '病史备注',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1在住 0离院',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_elder_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='老人档案表';

-- ------------------------------------------------------------
-- 3. 毫米波雷达设备表
-- ------------------------------------------------------------
CREATE TABLE device (
  id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  device_no       VARCHAR(50)  NOT NULL COMMENT '设备编号',
  model           VARCHAR(50)  DEFAULT NULL COMMENT '设备型号',
  install_location VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
  elder_id        BIGINT       DEFAULT NULL COMMENT '绑定老人ID',
  online_status   TINYINT      NOT NULL DEFAULT 0 COMMENT '1在线 0离线',
  last_heartbeat  DATETIME     DEFAULT NULL COMMENT '最后心跳时间',
  create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_device_no (device_no),
  KEY idx_device_elder (elder_id),
  CONSTRAINT fk_device_elder FOREIGN KEY (elder_id) REFERENCES elder (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='毫米波雷达设备表';

-- ------------------------------------------------------------
-- 4. 数据集元数据表（创新① 仿真回放的数据来源）
-- ------------------------------------------------------------
CREATE TABLE dataset_manifest (
  id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  dataset_name    VARCHAR(50)  NOT NULL COMMENT '数据集名称',
  source_url      VARCHAR(255) DEFAULT NULL COMMENT '来源URL',
  source_sha256   VARCHAR(64)  DEFAULT NULL COMMENT '来源文件SHA-256',
  split_group     VARCHAR(20)  NOT NULL COMMENT '分组: train/control/score/holdout',
  protocol        VARCHAR(20)  NOT NULL COMMENT '协议: fall/lie/sit/walk',
  subject_ids     VARCHAR(200) DEFAULT NULL COMMENT '受试者编号列表(逗号分隔)',
  recording_count INT          NOT NULL DEFAULT 0 COMMENT '该分组该协议录音条数',
  import_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '导入时间',
  PRIMARY KEY (id),
  KEY idx_manifest_group (split_group, protocol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据集元数据表';

-- ------------------------------------------------------------
-- 5. 仿真回放会话表（创新①）
-- ------------------------------------------------------------
CREATE TABLE replay_session (
  id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  session_name VARCHAR(100) NOT NULL COMMENT '会话名称',
  manifest_id  BIGINT       DEFAULT NULL COMMENT '关联数据集元数据ID',
  speed        INT          NOT NULL DEFAULT 60 COMMENT '回放倍速',
  status       VARCHAR(20)  NOT NULL DEFAULT 'STOPPED' COMMENT 'RUNNING/PAUSED/FINISHED/STOPPED',
  `cursor`     INT          NOT NULL DEFAULT 0 COMMENT '回放游标(已处理条数)',
  start_time   DATETIME     DEFAULT NULL COMMENT '开始时间',
  end_time     DATETIME     DEFAULT NULL COMMENT '结束时间',
  PRIMARY KEY (id),
  KEY idx_replay_manifest (manifest_id),
  CONSTRAINT fk_replay_manifest FOREIGN KEY (manifest_id) REFERENCES dataset_manifest (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仿真回放会话表';

-- ------------------------------------------------------------
-- 6. 跌倒事件表
-- ------------------------------------------------------------
CREATE TABLE fall_event (
  id                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '事件ID',
  event_no             VARCHAR(40)  NOT NULL COMMENT '事件编号',
  device_id            BIGINT       DEFAULT NULL COMMENT '设备ID',
  elder_id             BIGINT       DEFAULT NULL COMMENT '老人ID',
  event_time           DATETIME     NOT NULL COMMENT '事件发生时间',
  confidence           DECIMAL(4,2) DEFAULT NULL COMMENT '置信度',
  source_type          VARCHAR(10)  NOT NULL DEFAULT 'REPORT' COMMENT '来源: REPORT上报/REPLAY回放',
  dataset_recording_id VARCHAR(60)  DEFAULT NULL COMMENT '数据集录音标识(回放来源)',
  replay_session_id    BIGINT       DEFAULT NULL COMMENT '回放会话ID',
  status               VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/REJECTED/ARCHIVED',
  severity             VARCHAR(10)  NOT NULL DEFAULT 'HIGH' COMMENT '级别: HIGH/MEDIUM/LOW',
  create_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_event_no (event_no),
  KEY idx_event_time (event_time),
  KEY idx_event_status (status),
  KEY idx_event_elder (elder_id),
  KEY idx_event_device (device_id),
  KEY idx_event_session (replay_session_id),
  CONSTRAINT fk_event_device FOREIGN KEY (device_id) REFERENCES device (id) ON DELETE SET NULL,
  CONSTRAINT fk_event_elder FOREIGN KEY (elder_id) REFERENCES elder (id) ON DELETE SET NULL,
  CONSTRAINT fk_event_session FOREIGN KEY (replay_session_id) REFERENCES replay_session (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跌倒事件表';

-- ------------------------------------------------------------
-- 7. 预警记录表（创新② 状态机载体）
-- ------------------------------------------------------------
CREATE TABLE alert_record (
  id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预警ID',
  event_id       BIGINT       NOT NULL COMMENT '跌倒事件ID',
  alert_type     VARCHAR(10)  NOT NULL DEFAULT 'IN_APP' COMMENT 'IN_APP站内信/MAIL邮件',
  receiver       VARCHAR(50)  DEFAULT NULL COMMENT '接收人',
  send_status    VARCHAR(10)  NOT NULL DEFAULT 'SENT' COMMENT '发送状态',
  send_time      DATETIME     DEFAULT NULL COMMENT '发送时间',
  confirm_status VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/REJECTED/ESCALATED',
  confirm_by     VARCHAR(50)  DEFAULT NULL COMMENT '确认/驳回人',
  confirm_time   DATETIME     DEFAULT NULL COMMENT '确认/驳回时间',
  escalate_time  DATETIME     DEFAULT NULL COMMENT '升级时间',
  escalate_to    VARCHAR(50)  DEFAULT NULL COMMENT '升级通知对象',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_alert_event (event_id),
  KEY idx_alert_status (confirm_status),
  CONSTRAINT fk_alert_event FOREIGN KEY (event_id) REFERENCES fall_event (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警记录表';

-- ------------------------------------------------------------
-- 8. 事件处置时间线表（创新③ 审计闭环）
-- ------------------------------------------------------------
CREATE TABLE event_timeline (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '时间线ID',
  event_id      BIGINT       NOT NULL COMMENT '跌倒事件ID',
  action        VARCHAR(20)  NOT NULL COMMENT 'CREATE/CLAIM/HANDLE/ARCHIVE/CONFIRM/REJECT/ESCALATE',
  operator      VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
  operator_role VARCHAR(20)  DEFAULT NULL COMMENT '操作人角色',
  detail        VARCHAR(255) DEFAULT NULL COMMENT '操作说明',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_timeline_event (event_id),
  CONSTRAINT fk_timeline_event FOREIGN KEY (event_id) REFERENCES fall_event (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事件处置时间线表';

-- ------------------------------------------------------------
-- 9. 操作日志表（AOP 审计落库）
-- ------------------------------------------------------------
CREATE TABLE operation_log (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  user_id     BIGINT       DEFAULT NULL COMMENT '用户ID',
  username    VARCHAR(50)  DEFAULT NULL COMMENT '用户名',
  operation   VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
  method      VARCHAR(200) DEFAULT NULL COMMENT '方法签名',
  params      VARCHAR(500) DEFAULT NULL COMMENT '请求参数',
  ip          VARCHAR(50)  DEFAULT NULL COMMENT '客户端IP',
  cost_ms     INT          DEFAULT NULL COMMENT '耗时(毫秒)',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_log_user (user_id),
  KEY idx_log_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 创建视图：按日跌倒统计
-- ============================================================
CREATE OR REPLACE VIEW v_fall_stat_daily AS
SELECT
  DATE(fe.event_time) AS stat_date,
  COUNT(*) AS total_count,
  SUM(CASE WHEN fe.status IN ('CONFIRMED', 'ARCHIVED') THEN 1 ELSE 0 END) AS confirmed_count,
  SUM(CASE WHEN fe.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_count,
  ROUND(AVG(CASE WHEN ar.confirm_time IS NOT NULL
                 THEN TIMESTAMPDIFF(MINUTE, fe.event_time, ar.confirm_time) END), 1) AS avg_confirm_minutes
FROM fall_event fe
LEFT JOIN alert_record ar ON ar.event_id = fe.id
GROUP BY DATE(fe.event_time);

-- ============================================================
-- 创建 Trigger：跌倒事件入库后自动生成一条 PENDING 预警
-- ============================================================
DELIMITER $$
CREATE TRIGGER trg_fall_event_after_insert
AFTER INSERT ON fall_event
FOR EACH ROW
BEGIN
  INSERT INTO alert_record
    (event_id, alert_type, receiver, send_status, send_time, confirm_status, create_time)
  VALUES
    (NEW.id, 'IN_APP', 'nurse01', 'SENT', NOW(), 'PENDING', NOW());
END$$
DELIMITER ;

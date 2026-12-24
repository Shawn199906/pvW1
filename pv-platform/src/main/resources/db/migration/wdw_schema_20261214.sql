/*
 =====================================================================
  wdw 库表结构（交付版 · 含字段注释）
  源环境：MySQL 8.0.31，schema = wdw
  整理日期：2026-12-14

  说明：
    1. 每张表、每个字段均带中文注释，可在 Navicat「设计表」的注释列、
       以及 SHOW FULL COLUMNS 中直接看到。
    2. 列级字符集声明已省略，统一由表默认 utf8mb4 / utf8mb4_general_ci 决定，
       与原结构完全等价（原表所有列均为该字符集）。
    3. 含 CREATE DATABASE + USE，导入时不必手工选库。
    4. pv_station 先建表，外键不依赖 FOREIGN_KEY_CHECKS=0 也能建立。
    5. 三个周期任务的 STARTS 使用 CURRENT_TIMESTAMP，换环境导入不会落在过期时间。

  内容：10 张表 + 4 个定时任务，仅结构，不含业务数据。
  导入后请确认：SHOW VARIABLES LIKE 'event_scheduler';  须为 ON 事件才会执行。
 =====================================================================
*/

SET NAMES utf8mb4;

-- 目标库；导入到其他库名时改这两行
CREATE DATABASE IF NOT EXISTS `wdw`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `wdw`;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- 场站（asset 模块维护，唯一来源）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_station`;
CREATE TABLE `pv_station`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键，场站 ID，自增',
  `tenant_id` bigint NOT NULL COMMENT '租户 ID，多租户数据隔离用',
  `station_name` varchar(64) NOT NULL COMMENT '场站名称，同一租户内不可重名',
  `capacity_mwp` decimal(8, 2) NOT NULL COMMENT '装机容量，单位 MWp（兆瓦峰值）',
  `line_loss_rate` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '线损率，百分比，取值 0~100',
  `status` varchar(16) NULL DEFAULT 'NORMAL' COMMENT '场站状态：NORMAL 正常 / OFFLINE 停运 / MAINTENANCE 检修',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_pv_station_name`(`tenant_id` ASC, `station_name` ASC) USING BTREE,
  INDEX `idx_pv_station_tenant`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '光伏场站（asset 维护，唯一来源）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 逆变器主档（asset 维护；在线状态由 iot 维护）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_inverter`;
CREATE TABLE `pv_inverter`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键，逆变器 ID，自增；时序表的 device_id 引用本列',
  `station_id` bigint UNSIGNED NOT NULL COMMENT '所属场站 ID，外键指向 pv_station.id',
  `device_code` varchar(32) NOT NULL COMMENT '设备编码，全局唯一，如 INV-BJ-018',
  `device_type` varchar(32) NOT NULL DEFAULT 'PV_INVERTER' COMMENT '设备类型编码，对应 device_type.type_code',
  `model` varchar(64) NULL COMMENT '设备型号，厂家型号字符串',
  `vendor` varchar(64) NULL COMMENT '设备厂商名称',
  `rated_power` decimal(8, 2) NULL COMMENT '额定功率，单位 kW',
  `collect_mode` varchar(16) NULL DEFAULT 'MODBUS' COMMENT '采集方式：MODBUS 有线 / MQTT 无线 / SIM 蜂窝',
  `gateway_id` bigint UNSIGNED NULL COMMENT '所属采集网关 ID',
  `status` varchar(16) NULL DEFAULT 'NORMAL' COMMENT '运行状态：NORMAL 正常 / STANDBY 待机 / FAULT 故障 / OFFLINE 离线',
  `health_score` int NULL COMMENT '健康度评分，取值 0~100，由运维算法计算',
  `online` tinyint(1) NULL DEFAULT 1 COMMENT '是否在线：1 在线 / 0 离线，由 iot 服务维护',
  `last_seen_at` datetime NULL COMMENT '最后一次成功采集的时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_pv_inverter_code`(`device_code` ASC) USING BTREE,
  INDEX `idx_pv_inverter_station`(`station_id` ASC) USING BTREE,
  INDEX `idx_pv_inverter_gateway`(`gateway_id` ASC) USING BTREE,
  CONSTRAINT `fk_pv_inverter_station` FOREIGN KEY (`station_id`) REFERENCES `pv_station` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '逆变器主档（asset 维护；在线状态由 iot 维护）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 设备类型字典
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `device_type`;
CREATE TABLE `device_type`  (
  `type_code` varchar(32) NOT NULL COMMENT '设备类型编码，主键，如 PV_INVERTER 光伏逆变器',
  `type_name` varchar(64) NULL COMMENT '设备类型名称，中文名称',
  `default_proto` varchar(32) NULL COMMENT '默认通信协议，如 MODBUS_TCP / MQTT / IEC104',
  `default_tpl` varchar(64) NULL COMMENT '默认测点模板标识，指向该类型默认使用的一套测点',
  PRIMARY KEY (`type_code`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备类型字典' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 测点模板（版本化）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `metric_template`;
CREATE TABLE `metric_template`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  `type_code` varchar(32) NULL COMMENT '所属设备类型编码，对应 device_type.type_code',
  `metric_code` varchar(64) NULL COMMENT '测点编码，如 actual_power 有功功率',
  `metric_name` varchar(64) NULL COMMENT '测点名称，前端展示用',
  `unit` varchar(16) NULL COMMENT '单位，如 kW / kWh / V / A / ℃',
  `data_type` varchar(16) NULL COMMENT '数据类型：UINT16 无符号16位 / INT32 有符号32位 / FLOAT 浮点',
  `precision_` int NULL COMMENT '小数保留位数；因 precision 为关键字，列名加下划线后缀',
  `frequency_s` int NULL COMMENT '采集频率，单位秒',
  `range_min` decimal(12, 3) NULL COMMENT '有效值下限，低于此值判为异常数据',
  `range_max` decimal(12, 3) NULL COMMENT '有效值上限，高于此值判为异常数据',
  `required` tinyint(1) NULL COMMENT '是否必需测点：1 必需 / 0 可选',
  `version` int NULL DEFAULT 1 COMMENT '模板版本号，同一测点可多版本并存',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_metric_template`(`type_code` ASC, `metric_code` ASC, `version` ASC) USING BTREE,
  INDEX `idx_metric_template_type`(`type_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测点模板（版本化）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 寄存器映射（配置化接入）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_register_mapping`;
CREATE TABLE `pv_register_mapping`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  `device_code` varchar(32) NULL COMMENT '设备编码，对应 pv_inverter.device_code',
  `metric_code` varchar(64) NULL COMMENT '测点编码，对应 metric_template.metric_code',
  `register_addr` int NULL COMMENT 'Modbus 寄存器起始地址',
  `register_cnt` int NULL COMMENT '占用寄存器个数：1 表示 16 位，2 表示 32 位',
  `data_type` varchar(16) NULL COMMENT '寄存器数据类型：UINT16 / INT32 / FLOAT',
  `byte_order` varchar(8) NULL COMMENT '字节序：ABCD 大端 / CDAB 字交换 / BADC 字节交换 / DCBA 小端',
  `scale_factor` decimal(10, 4) NULL DEFAULT 1.0000 COMMENT '换算系数，工程值 = 寄存器原始值 × 该系数',
  `enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用采集：1 启用 / 0 停用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_reg_mapping`(`device_code` ASC, `metric_code` ASC) USING BTREE,
  INDEX `idx_reg_mapping_device`(`device_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '寄存器映射（配置化接入）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 逆变器功率时序明细（替代 TDengine 超级表 st_pv_power）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_power_data`;
CREATE TABLE `pv_power_data`  (
  `device_id` bigint UNSIGNED NOT NULL COMMENT '设备 ID，对应 pv_inverter.id',
  `ts` datetime(3) NOT NULL COMMENT '采集时间，毫秒精度，与 device_id 组成联合主键',
  `station_id` bigint UNSIGNED NOT NULL COMMENT '所属场站 ID，冗余字段，避免查询时关联设备表',
  `tenant_id` bigint NOT NULL COMMENT '租户 ID，冗余字段，多租户过滤用',
  `actual_power` float NULL COMMENT '实发有功功率，单位 kW',
  `theory_power` float NULL COMMENT '理论功率，单位 kW，由辐照度与装机容量推算',
  `energy_day` float NULL COMMENT '当日累计发电量，单位 kWh；设备重启后会归零',
  `energy_total` double NULL COMMENT '累计发电量，单位 kWh；设备重启或换机会归零',
  `dc_voltage` float NULL COMMENT '直流侧电压，单位 V',
  `dc_current` float NULL COMMENT '直流侧电流，单位 A',
  `ac_voltage` float NULL COMMENT '交流侧电压，单位 V',
  `inner_temp` float NULL COMMENT '机内温度，单位 ℃',
  `status_code` smallint NULL COMMENT '设备状态字，需按厂家协议码表解析',
  `quality` tinyint NOT NULL DEFAULT 0 COMMENT '数据质量：0 正常 / 1 补采 / 2 异常',
  `device_ts` datetime(3) NULL COMMENT '设备内部原始时间戳，用于排查设备时钟偏差',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '数据入库时间',
  PRIMARY KEY (`device_id`, `ts`) USING BTREE,
  INDEX `idx_power_station_ts`(`station_id` ASC, `ts` ASC) USING BTREE,
  INDEX `idx_power_tenant_ts`(`tenant_id` ASC, `ts` ASC) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '逆变器功率时序明细（替代 TDengine 超级表 st_pv_power）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 5 分钟聚合
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_power_5min`;
CREATE TABLE `pv_power_5min`  (
  `device_id` bigint UNSIGNED NOT NULL COMMENT '设备 ID，对应 pv_inverter.id',
  `bucket_ts` datetime NOT NULL COMMENT '时间桶起点，如 10:05:00 表示 10:05:00~10:09:59',
  `station_id` bigint UNSIGNED NOT NULL COMMENT '所属场站 ID，冗余字段',
  `tenant_id` bigint NOT NULL COMMENT '租户 ID，冗余字段',
  `avg_power` float NULL COMMENT '桶内平均有功功率，单位 kW',
  `max_power` float NULL COMMENT '桶内最大有功功率，单位 kW',
  `min_power` float NULL COMMENT '桶内最小有功功率，单位 kW',
  `energy_kwh` decimal(12, 3) NULL COMMENT '桶内电量，单位 kWh，等于平均功率乘桶时长',
  `sample_count` int NULL COMMENT '桶内样本条数，用于判断采集完整度',
  PRIMARY KEY (`device_id`, `bucket_ts`) USING BTREE,
  INDEX `idx_5min_station_ts`(`station_id` ASC, `bucket_ts` ASC) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '逆变器功率 5 分钟聚合' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 小时聚合（长期保留）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_power_hour`;
CREATE TABLE `pv_power_hour`  (
  `device_id` bigint UNSIGNED NOT NULL COMMENT '设备 ID，对应 pv_inverter.id',
  `bucket_ts` datetime NOT NULL COMMENT '时间桶起点，如 10:00:00 表示 10:00:00~10:59:59',
  `station_id` bigint UNSIGNED NOT NULL COMMENT '所属场站 ID，冗余字段',
  `tenant_id` bigint NOT NULL COMMENT '租户 ID，冗余字段',
  `avg_power` float NULL COMMENT '该小时平均有功功率，单位 kW',
  `max_power` float NULL COMMENT '该小时最大有功功率，单位 kW',
  `min_power` float NULL COMMENT '该小时最小有功功率，单位 kW',
  `energy_kwh` decimal(12, 3) NULL COMMENT '该小时发电量，单位 kWh',
  `sample_count` int NULL COMMENT '该小时样本条数，用于判断采集完整度',
  PRIMARY KEY (`device_id`, `bucket_ts`) USING BTREE,
  INDEX `idx_hour_station_ts`(`station_id` ASC, `bucket_ts` ASC) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '逆变器功率小时聚合（长期保留）' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 场站日统计
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_daily_stat`;
CREATE TABLE `pv_daily_stat`  (
  `station_id` bigint UNSIGNED NOT NULL COMMENT '场站 ID，对应 pv_station.id',
  `stat_date` date NOT NULL COMMENT '统计日期，与 station_id 组成联合主键',
  `energy_kwh` decimal(12, 2) NULL COMMENT '日发电量，单位 kWh',
  `equiv_hours` decimal(6, 2) NULL COMMENT '等效利用小时数，单位 h，等于发电量除以装机容量',
  `pr` decimal(5, 2) NULL COMMENT '性能比 PR，单位 %，等于实际发电量除以理论发电量；缺辐照度时为空',
  `pr_delta` decimal(5, 2) NULL COMMENT 'PR 变化量，单位 %，与上期对比',
  `online_rate` decimal(5, 2) NULL COMMENT '设备在线率，单位 %，等于当天有数据设备数除以设备总数',
  `offline_count` int NULL COMMENT '当日离线设备台数',
  PRIMARY KEY (`station_id`, `stat_date`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '场站日统计' ROW_FORMAT = DYNAMIC;

-- ---------------------------------------------------------------------
-- 告警
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `pv_alarm`;
CREATE TABLE `pv_alarm`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  `station_id` bigint UNSIGNED NULL COMMENT '场站 ID，对应 pv_station.id',
  `device_code` varchar(32) NULL COMMENT '设备编码，可为空，空值表示场站级告警',
  `level` varchar(16) NULL COMMENT '告警等级：URGENT 紧急 / IMPORTANT 重要 / NORMAL 一般',
  `alarm_desc` varchar(256) NULL COMMENT '告警描述文本',
  `happen_at` datetime NULL COMMENT '告警发生时间',
  `status` varchar(16) NULL DEFAULT 'OPEN' COMMENT '处理状态：OPEN 未处理 / ACK 已确认 / CLOSED 已关闭',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pv_alarm_station_time`(`station_id` ASC, `happen_at` ASC) USING BTREE,
  INDEX `idx_pv_alarm_device`(`device_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '告警记录' ROW_FORMAT = DYNAMIC;

-- =====================================================================
-- 定时任务
-- 导入后需确认 event_scheduler = ON，否则事件不会执行：
--   SHOW VARIABLES LIKE 'event_scheduler';
--   SET GLOBAL event_scheduler = ON;
-- =====================================================================

DROP EVENT IF EXISTS `ev_pv_agg_5min`;
CREATE EVENT `ev_pv_agg_5min`
ON SCHEDULE
EVERY '5' MINUTE STARTS CURRENT_TIMESTAMP
ON COMPLETION PRESERVE
COMMENT '每5分钟把上一个闭合窗口的明细聚合成5分钟数据'
DO INSERT INTO pv_power_5min
  (device_id, bucket_ts, station_id, tenant_id,
   avg_power, max_power, min_power, energy_kwh, sample_count)
SELECT
  device_id,
  FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(ts) / 300) * 300) AS bucket_ts,
  station_id,
  tenant_id,
  AVG(actual_power),
  MAX(actual_power),
  MIN(actual_power),
  AVG(actual_power) * 300 / 3600.0,
  COUNT(*)
FROM pv_power_data
WHERE ts >= FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(NOW()) / 300) * 300 - 300)
  AND ts <  FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(NOW()) / 300) * 300)
GROUP BY device_id, bucket_ts, station_id, tenant_id
ON DUPLICATE KEY UPDATE
  avg_power    = VALUES(avg_power),
  max_power    = VALUES(max_power),
  min_power    = VALUES(min_power),
  energy_kwh   = VALUES(energy_kwh),
  sample_count = VALUES(sample_count);

DROP EVENT IF EXISTS `ev_pv_agg_hour`;
CREATE EVENT `ev_pv_agg_hour`
ON SCHEDULE
EVERY '1' HOUR STARTS CURRENT_TIMESTAMP
ON COMPLETION PRESERVE
COMMENT '每小时从5分钟表聚合上一小时数据到小时表'
DO INSERT INTO pv_power_hour
  (device_id, bucket_ts, station_id, tenant_id,
   avg_power, max_power, min_power, energy_kwh, sample_count)
SELECT
  device_id,
  FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(bucket_ts) / 3600) * 3600) AS bucket_ts,
  station_id,
  tenant_id,
  AVG(avg_power),
  MAX(max_power),
  MIN(min_power),
  SUM(energy_kwh),
  SUM(sample_count)
FROM pv_power_5min
WHERE bucket_ts >= FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(NOW()) / 3600) * 3600 - 3600)
  AND bucket_ts <  FROM_UNIXTIME(FLOOR(UNIX_TIMESTAMP(NOW()) / 3600) * 3600)
GROUP BY device_id, bucket_ts, station_id, tenant_id
ON DUPLICATE KEY UPDATE
  avg_power    = VALUES(avg_power),
  max_power    = VALUES(max_power),
  min_power    = VALUES(min_power),
  energy_kwh   = VALUES(energy_kwh),
  sample_count = VALUES(sample_count);

DROP EVENT IF EXISTS `ev_pv_daily_stat`;
CREATE EVENT `ev_pv_daily_stat`
ON SCHEDULE
EVERY '1' DAY STARTS DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 1 DAY), INTERVAL 30 MINUTE)
ON COMPLETION PRESERVE
COMMENT '每天00:30生成前一天的场站日统计'
DO INSERT INTO pv_daily_stat
  (station_id, stat_date, energy_kwh, equiv_hours, online_rate, offline_count)
SELECT
  st.id,
  DATE_SUB(CURDATE(), INTERVAL 1 DAY) AS stat_date,
  COALESCE(e.energy_kwh, 0),
  ROUND(COALESCE(e.energy_kwh, 0) / NULLIF(st.capacity_mwp * 1000, 0), 2),
  ROUND(COALESCE(r.reporting, 0) * 100.0 / NULLIF(r.total, 0), 2),
  GREATEST(COALESCE(r.total, 0) - COALESCE(r.reporting, 0), 0)
FROM pv_station st
LEFT JOIN (
  SELECT station_id, SUM(energy_kwh) AS energy_kwh
  FROM pv_power_5min
  WHERE bucket_ts >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)
    AND bucket_ts <  CURDATE()
  GROUP BY station_id
) e ON e.station_id = st.id
LEFT JOIN (
  SELECT i.station_id,
         COUNT(*) AS total,
         COUNT(DISTINCT p.device_id) AS reporting
  FROM pv_inverter i
  LEFT JOIN (
    SELECT DISTINCT station_id, device_id
    FROM pv_power_5min
    WHERE bucket_ts >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)
      AND bucket_ts <  CURDATE()
  ) p ON p.station_id = i.station_id AND p.device_id = i.id
  GROUP BY i.station_id
) r ON r.station_id = st.id
ON DUPLICATE KEY UPDATE
  energy_kwh    = VALUES(energy_kwh),
  equiv_hours   = VALUES(equiv_hours),
  online_rate   = VALUES(online_rate),
  offline_count = VALUES(offline_count);

DROP EVENT IF EXISTS `ev_pv_purge_detail`;
CREATE EVENT `ev_pv_purge_detail`
ON SCHEDULE
EVERY '1' HOUR STARTS CURRENT_TIMESTAMP
ON COMPLETION PRESERVE
COMMENT '每小时清理180天前的明细数据，每次5000行'
DO DELETE FROM pv_power_data
 WHERE ts < DATE_SUB(NOW(), INTERVAL 180 DAY)
 ORDER BY ts
 LIMIT 5000;

SET FOREIGN_KEY_CHECKS = 1;

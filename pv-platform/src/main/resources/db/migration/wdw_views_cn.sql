/*
 =====================================================================
  wdw 库中文视图（表头：原列名（中文））
  表头样式示例：type_code（设备类型编码）
  说明：只读视图，不改动原表结构；视图名统一 v_ 前缀
        使用 CREATE OR REPLACE VIEW，可反复执行
  注意：这种列名含全角括号，写 SQL 时必须用反引号包住，例如
        SELECT `type_code（设备类型编码）` FROM v_device_type;
        日常查数据建议直接 SELECT *，不要手写列名
 =====================================================================
*/

USE `wdw`;

-- 场站
CREATE OR REPLACE VIEW `v_pv_station` AS
SELECT `id` AS `id（场站ID）`,
       `tenant_id` AS `tenant_id（租户ID）`,
       `station_name` AS `station_name（场站名称）`,
       `capacity_mwp` AS `capacity_mwp（装机容量 MWp）`,
       `line_loss_rate` AS `line_loss_rate（线损率 %）`,
       `status` AS `status（场站状态）`,
       `created_at` AS `created_at（创建时间）`
FROM `pv_station`;

-- 逆变器
CREATE OR REPLACE VIEW `v_pv_inverter` AS
SELECT `id` AS `id（逆变器ID）`,
       `station_id` AS `station_id（所属场站ID）`,
       `device_code` AS `device_code（设备编码）`,
       `device_type` AS `device_type（设备类型）`,
       `model` AS `model（设备型号）`,
       `vendor` AS `vendor（厂商）`,
       `rated_power` AS `rated_power（额定功率 kW）`,
       `collect_mode` AS `collect_mode（采集方式）`,
       `gateway_id` AS `gateway_id（网关ID）`,
       `status` AS `status（运行状态）`,
       `health_score` AS `health_score（健康度）`,
       `online` AS `online（是否在线）`,
       `last_seen_at` AS `last_seen_at（最后采集时间）`
FROM `pv_inverter`;

-- 设备类型
CREATE OR REPLACE VIEW `v_device_type` AS
SELECT `type_code` AS `type_code（设备类型编码）`,
       `type_name` AS `type_name（类型名称）`,
       `default_proto` AS `default_proto（默认协议）`,
       `default_tpl` AS `default_tpl（默认模板）`
FROM `device_type`;

-- 测点模板
CREATE OR REPLACE VIEW `v_metric_template` AS
SELECT `id` AS `id（模板ID）`,
       `type_code` AS `type_code（设备类型）`,
       `metric_code` AS `metric_code（测点编码）`,
       `metric_name` AS `metric_name（测点名称）`,
       `unit` AS `unit（单位）`,
       `data_type` AS `data_type（数据类型）`,
       `precision_` AS `precision_（小数位数）`,
       `frequency_s` AS `frequency_s（采集频率 秒）`,
       `range_min` AS `range_min（下限）`,
       `range_max` AS `range_max（上限）`,
       `required` AS `required（是否必需）`,
       `version` AS `version（版本号）`
FROM `metric_template`;

-- 寄存器映射
CREATE OR REPLACE VIEW `v_pv_register_mapping` AS
SELECT `id` AS `id（映射ID）`,
       `device_code` AS `device_code（设备编码）`,
       `metric_code` AS `metric_code（测点编码）`,
       `register_addr` AS `register_addr（寄存器地址）`,
       `register_cnt` AS `register_cnt（寄存器个数）`,
       `data_type` AS `data_type（数据类型）`,
       `byte_order` AS `byte_order（字节序）`,
       `scale_factor` AS `scale_factor（换算系数）`,
       `enabled` AS `enabled（是否启用）`
FROM `pv_register_mapping`;

-- 功率明细
CREATE OR REPLACE VIEW `v_pv_power_data` AS
SELECT `device_id` AS `device_id（设备ID）`,
       `ts` AS `ts（采集时间）`,
       `station_id` AS `station_id（场站ID）`,
       `tenant_id` AS `tenant_id（租户ID）`,
       `actual_power` AS `actual_power（实发功率 kW）`,
       `theory_power` AS `theory_power（理论功率 kW）`,
       `energy_day` AS `energy_day（当日发电量 kWh）`,
       `energy_total` AS `energy_total（累计发电量 kWh）`,
       `dc_voltage` AS `dc_voltage（直流电压 V）`,
       `dc_current` AS `dc_current（直流电流 A）`,
       `ac_voltage` AS `ac_voltage（交流电压 V）`,
       `inner_temp` AS `inner_temp（机内温度 ℃）`,
       `status_code` AS `status_code（状态码）`,
       `quality` AS `quality（数据质量）`,
       `device_ts` AS `device_ts（设备时间戳）`,
       `created_at` AS `created_at（入库时间）`
FROM `pv_power_data`;

-- 5分钟聚合
CREATE OR REPLACE VIEW `v_pv_power_5min` AS
SELECT `device_id` AS `device_id（设备ID）`,
       `bucket_ts` AS `bucket_ts（时间桶起点）`,
       `station_id` AS `station_id（场站ID）`,
       `tenant_id` AS `tenant_id（租户ID）`,
       `avg_power` AS `avg_power（平均功率 kW）`,
       `max_power` AS `max_power（最大功率 kW）`,
       `min_power` AS `min_power（最小功率 kW）`,
       `energy_kwh` AS `energy_kwh（电量 kWh）`,
       `sample_count` AS `sample_count（样本数）`
FROM `pv_power_5min`;

-- 小时聚合
CREATE OR REPLACE VIEW `v_pv_power_hour` AS
SELECT `device_id` AS `device_id（设备ID）`,
       `bucket_ts` AS `bucket_ts（时间桶起点）`,
       `station_id` AS `station_id（场站ID）`,
       `tenant_id` AS `tenant_id（租户ID）`,
       `avg_power` AS `avg_power（平均功率 kW）`,
       `max_power` AS `max_power（最大功率 kW）`,
       `min_power` AS `min_power（最小功率 kW）`,
       `energy_kwh` AS `energy_kwh（电量 kWh）`,
       `sample_count` AS `sample_count（样本数）`
FROM `pv_power_hour`;

-- 日统计
CREATE OR REPLACE VIEW `v_pv_daily_stat` AS
SELECT `station_id` AS `station_id（场站ID）`,
       `stat_date` AS `stat_date（统计日期）`,
       `energy_kwh` AS `energy_kwh（日发电量 kWh）`,
       `equiv_hours` AS `equiv_hours（等效小时 h）`,
       `pr` AS `pr（性能比 PR %）`,
       `pr_delta` AS `pr_delta（PR变化 %）`,
       `online_rate` AS `online_rate（在线率 %）`,
       `offline_count` AS `offline_count（离线台数）`
FROM `pv_daily_stat`;

-- 告警
CREATE OR REPLACE VIEW `v_pv_alarm` AS
SELECT `id` AS `id（告警ID）`,
       `station_id` AS `station_id（场站ID）`,
       `device_code` AS `device_code（设备编码）`,
       `level` AS `level（告警等级）`,
       `alarm_desc` AS `alarm_desc（告警描述）`,
       `happen_at` AS `happen_at（发生时间）`,
       `status` AS `status（处理状态）`
FROM `pv_alarm`;

-- =====================================================================
-- 验收
-- =====================================================================
-- SELECT TABLE_NAME FROM information_schema.VIEWS WHERE TABLE_SCHEMA = 'wdw';
-- SELECT * FROM v_device_type;

package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 逆变器功率时序明细（替代 TDengine 超级表 st_pv_power）。
 * <p>对应 wdw.pv_power_data，字段见《光伏场站数据表结构说明》v2 附录 A.6。</p>
 * <p>联合主键 (device_id, ts)；MyBatis-Plus BaseMapper 仅支持单主键，
 * 本表的批量 UPSERT（ON DUPLICATE KEY UPDATE，见说明 4.2 写入幂等）由后续时序仓储用 SQL 实现。</p>
 */
@Data
@TableName("pv_power_data")
public class PvPowerData {

    /** 设备 ID，对应 pv_inverter.id（联合主键） */
    private Long deviceId;

    /** 采集时间，毫秒精度（联合主键） */
    private LocalDateTime ts;

    /** 所属场站 ID，冗余字段，避免查询时关联设备表 */
    private Long stationId;

    /** 租户 ID，冗余字段，多租户过滤用 */
    private Long tenantId;

    /** 实发有功功率，单位 kW */
    private Float actualPower;

    /** 理论功率，单位 kW，由辐照度与装机容量推算 */
    private Float theoryPower;

    /** 当日累计发电量，单位 kWh；设备重启后会归零 */
    private Float energyDay;

    /** 累计发电量，单位 kWh；设备重启或换机会归零 */
    private Double energyTotal;

    /** 直流侧电压，单位 V */
    private Float dcVoltage;

    /** 直流侧电流，单位 A */
    private Float dcCurrent;

    /** 交流侧电压，单位 V */
    private Float acVoltage;

    /** 机内温度，单位 ℃ */
    private Float innerTemp;

    /** 设备状态字，需按厂家协议码表解析 */
    private Short statusCode;

    /** 数据质量：0 正常 / 1 补采 / 2 异常 */
    private Integer quality;

    /** 设备内部原始时间戳，用于排查设备时钟偏差 */
    private LocalDateTime deviceTs;

    /** 数据入库时间 */
    private LocalDateTime createdAt;
}
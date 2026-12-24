package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 逆变器功率小时聚合（长期保留）。
 * <p>对应 wdw.pv_power_hour，字段见《光伏场站数据表结构说明》v2 附录 A.8；
 * 由定时任务 ev_pv_agg_hour 每小时从 5 分钟聚合表汇总。</p>
 */
@Data
@TableName("pv_power_hour")
public class PvPowerHour {

    /** 设备 ID，对应 pv_inverter.id（联合主键） */
    private Long deviceId;

    /** 时间桶起点，如 10:00:00 表示 10:00:00~10:59:59（联合主键） */
    private LocalDateTime bucketTs;

    /** 所属场站 ID，冗余字段 */
    private Long stationId;

    /** 租户 ID，冗余字段 */
    private Long tenantId;

    /** 该小时平均有功功率，单位 kW */
    private Float avgPower;

    /** 该小时最大有功功率，单位 kW */
    private Float maxPower;

    /** 该小时最小有功功率，单位 kW */
    private Float minPower;

    /** 该小时发电量，单位 kWh */
    private BigDecimal energyKwh;

    /** 该小时样本条数，用于判断采集完整度 */
    private Integer sampleCount;
}
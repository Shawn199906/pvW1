package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 逆变器功率 5 分钟聚合。
 * <p>对应 wdw.pv_power_5min，字段见《光伏场站数据表结构说明》v2 附录 A.7；
 * 由定时任务 ev_pv_agg_5min 每 5 分钟从明细表聚合。</p>
 */
@Data
@TableName("pv_power_5min")
public class PvPower5Min {

    /** 设备 ID，对应 pv_inverter.id（联合主键） */
    private Long deviceId;

    /** 时间桶起点，如 10:05:00 表示 10:05:00~10:09:59（联合主键） */
    private LocalDateTime bucketTs;

    /** 所属场站 ID，冗余字段 */
    private Long stationId;

    /** 租户 ID，冗余字段 */
    private Long tenantId;

    /** 桶内平均有功功率，单位 kW */
    private Float avgPower;

    /** 桶内最大有功功率，单位 kW */
    private Float maxPower;

    /** 桶内最小有功功率，单位 kW */
    private Float minPower;

    /** 桶内电量，单位 kWh，等于平均功率乘桶时长 */
    private BigDecimal energyKwh;

    /** 桶内样本条数，用于判断采集完整度 */
    private Integer sampleCount;
}
package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 场站日统计。
 * <p>对应 wdw.pv_daily_stat，字段见《光伏场站数据表结构说明》v2 附录 A.9；
 * 由定时任务 ev_pv_daily_stat 每天 00:30 生成前一天统计。</p>
 */
@Data
@TableName("pv_daily_stat")
public class PvDailyStat {

    /** 场站 ID，对应 pv_station.id（联合主键） */
    private Long stationId;

    /** 统计日期（联合主键） */
    private LocalDate statDate;

    /** 日发电量，单位 kWh */
    private BigDecimal energyKwh;

    /** 等效利用小时数，单位 h，等于发电量除以装机容量 */
    private BigDecimal equivHours;

    /** 性能比 PR，单位 %，等于实际发电量除以理论发电量；缺辐照度时为空 */
    private BigDecimal pr;

    /** PR 变化量，单位 %，与上期对比 */
    private BigDecimal prDelta;

    /** 设备在线率，单位 %，等于当天有数据设备数除以设备总数 */
    private BigDecimal onlineRate;

    /** 当日离线设备台数 */
    private Integer offlineCount;
}
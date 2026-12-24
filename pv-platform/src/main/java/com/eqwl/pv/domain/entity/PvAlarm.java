package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警记录（最小集）。
 * <p>对应 wdw.pv_alarm，字段见《光伏场站数据表结构说明》v2 附录 A.10。</p>
 */
@Data
@TableName("pv_alarm")
public class PvAlarm {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 场站 ID，对应 pv_station.id */
    private Long stationId;

    /** 设备编码，可为空，空值表示场站级告警 */
    private String deviceCode;

    /** 告警等级：URGENT 紧急 / IMPORTANT 重要 / NORMAL 一般 */
    private String level;

    /** 告警描述文本 */
    private String alarmDesc;

    /** 告警发生时间 */
    private LocalDateTime happenAt;

    /** 处理状态：OPEN 未处理 / ACK 已确认 / CLOSED 已关闭 */
    private String status;
}
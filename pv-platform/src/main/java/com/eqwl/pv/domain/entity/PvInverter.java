package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 逆变器主档（asset 维护；在线状态由 iot 维护）。
 * <p>对应 wdw.pv_inverter，字段见《光伏场站数据表结构说明》v2 附录 A.2。</p>
 */
@Data
@TableName("pv_inverter")
public class PvInverter {

    /** 主键，逆变器 ID，自增；时序表的 device_id 引用本列 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属场站 ID，外键指向 pv_station.id */
    private Long stationId;

    /** 设备编码，全局唯一，如 INV-BJ-018 */
    private String deviceCode;

    /** 设备类型编码，对应 device_type.type_code */
    private String deviceType;

    /** 设备型号 */
    private String model;

    /** 设备厂商名称 */
    private String vendor;

    /** 额定功率，单位 kW */
    private BigDecimal ratedPower;

    /** 采集方式：MODBUS 有线 / MQTT 无线 / SIM 蜂窝 */
    private String collectMode;

    /** 所属采集网关 ID */
    private Long gatewayId;

    /** 运行状态：NORMAL 正常 / STANDBY 待机 / FAULT 故障 / OFFLINE 离线 */
    private String status;

    /** 健康度评分，取值 0~100 */
    private Integer healthScore;

    /** 是否在线：1 在线 / 0 离线，由 iot 服务维护 */
    private Boolean online;

    /** 最后一次成功采集的时间 */
    private LocalDateTime lastSeenAt;
}
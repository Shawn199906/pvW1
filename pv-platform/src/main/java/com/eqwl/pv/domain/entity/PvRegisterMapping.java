package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 寄存器映射（配置化接入）。
 * <p>对应 wdw.pv_register_mapping，字段见《光伏场站数据表结构说明》v2 附录 A.5。</p>
 */
@Data
@TableName("pv_register_mapping")
public class PvRegisterMapping {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备编码，对应 pv_inverter.device_code */
    private String deviceCode;

    /** 测点编码，对应 metric_template.metric_code */
    private String metricCode;

    /** Modbus 寄存器起始地址 */
    private Integer registerAddr;

    /** 占用寄存器个数：1 表示 16 位，2 表示 32 位 */
    private Integer registerCnt;

    /** 寄存器数据类型：UINT16 / INT32 / FLOAT */
    private String dataType;

    /** 字节序：ABCD 大端 / CDAB 字交换 / BADC 字节交换 / DCBA 小端 */
    private String byteOrder;

    /** 换算系数，工程值 = 寄存器原始值 × 该系数 */
    private BigDecimal scaleFactor;

    /** 是否启用采集：1 启用 / 0 停用 */
    private Boolean enabled;
}
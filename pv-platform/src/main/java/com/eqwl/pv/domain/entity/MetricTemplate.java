package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 测点模板（版本化）。
 * <p>对应 wdw.metric_template，字段见《光伏场站数据表结构说明》v2 附录 A.4。</p>
 */
@Data
@TableName("metric_template")
public class MetricTemplate {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属设备类型编码，对应 device_type.type_code */
    private String typeCode;

    /** 测点编码，如 actual_power 有功功率 */
    private String metricCode;

    /** 测点名称，前端展示用 */
    private String metricName;

    /** 单位，如 kW / kWh / V / A / ℃ */
    private String unit;

    /** 数据类型：UINT16 / INT32 / FLOAT */
    private String dataType;

    /** 小数保留位数；因 precision 为关键字，列名加下划线后缀 */
    @TableField("precision_")
    private Integer precision;

    /** 采集频率，单位秒 */
    private Integer frequencyS;

    /** 有效值下限，低于此值判为异常数据 */
    private BigDecimal rangeMin;

    /** 有效值上限，高于此值判为异常数据 */
    private BigDecimal rangeMax;

    /** 是否必需测点：1 必需 / 0 可选 */
    private Boolean required;

    /** 模板版本号，同一测点可多版本并存 */
    private Integer version;
}
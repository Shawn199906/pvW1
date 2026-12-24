package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 光伏场站（asset 维护，唯一来源）。
 * <p>对应 wdw.pv_station，字段见《光伏场站数据表结构说明》v2 附录 A.1。</p>
 */
@Data
@TableName("pv_station")
public class PvStation {

    /** 主键，场站 ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 租户 ID，多租户数据隔离用 */
    private Long tenantId;

    /** 场站名称，同一租户内不可重名 */
    private String stationName;

    /** 装机容量，单位 MWp */
    private BigDecimal capacityMwp;

    /** 线损率，百分比，取值 0~100 */
    private BigDecimal lineLossRate;

    /** 场站状态：NORMAL 正常 / OFFLINE 停运 / MAINTENANCE 检修 */
    private String status;

    /** 记录创建时间 */
    private LocalDateTime createdAt;
}
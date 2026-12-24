package com.eqwl.pv.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 设备类型字典。
 * <p>对应 wdw.device_type，字段见《光伏场站数据表结构说明》v2 附录 A.3。</p>
 */
@Data
@TableName("device_type")
public class DeviceType {

    /** 设备类型编码，主键，如 PV_INVERTER 光伏逆变器 */
    @TableId(type = IdType.INPUT)
    private String typeCode;

    /** 设备类型名称，中文名称 */
    private String typeName;

    /** 默认通信协议，如 MODBUS_TCP / MQTT / IEC104 */
    private String defaultProto;

    /** 默认测点模板标识 */
    private String defaultTpl;
}
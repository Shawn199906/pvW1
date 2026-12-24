package com.eqwl.pv.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eqwl.pv.domain.entity.DeviceType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备类型字典 Mapper（wdw.device_type）。
 */
@Mapper
public interface DeviceTypeMapper extends BaseMapper<DeviceType> {
}
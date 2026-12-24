package com.eqwl.pv.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eqwl.pv.domain.entity.PvRegisterMapping;
import org.apache.ibatis.annotations.Mapper;

/**
 * 寄存器映射 Mapper（wdw.pv_register_mapping，配置化接入）。
 */
@Mapper
public interface PvRegisterMappingMapper extends BaseMapper<PvRegisterMapping> {
}
package com.eqwl.pv.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eqwl.pv.domain.entity.PvStation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 光伏场站 Mapper（wdw.pv_station，asset 模块唯一来源）。
 */
@Mapper
public interface PvStationMapper extends BaseMapper<PvStation> {
}
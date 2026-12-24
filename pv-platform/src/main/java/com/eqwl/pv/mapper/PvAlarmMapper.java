package com.eqwl.pv.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eqwl.pv.domain.entity.PvAlarm;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警记录 Mapper（wdw.pv_alarm）。
 */
@Mapper
public interface PvAlarmMapper extends BaseMapper<PvAlarm> {
}
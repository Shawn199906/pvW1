package com.eqwl.pv.common;

import java.time.LocalDateTime;

/**
 * 5min / 15min 整点对齐工具（方案 5.2 common/TimeAlignUtil.java）。
 * <p>对齐口径参考交付表结构说明：5 分钟桶如 10:05:00 表示 10:05:00~10:09:59；
 * 小时桶如 10:00:00 表示 10:00:00~10:59:59；15 分钟档“整点对齐落库”（方案 7.5）。</p>
 */
public final class TimeAlignUtil {

    private TimeAlignUtil() {
    }

    /** 向下取整到 5 分钟时间桶起点 */
    public static LocalDateTime floor5Min(LocalDateTime time) {
        return floorToMinutes(time, 5);
    }

    /** 向下取整到 15 分钟时间桶起点 */
    public static LocalDateTime floor15Min(LocalDateTime time) {
        return floorToMinutes(time, 15);
    }

    /** 向下取整到小时时间桶起点 */
    public static LocalDateTime floorHour(LocalDateTime time) {
        return floorToMinutes(time, 60);
    }

    /** 向下取整到指定分钟粒度（要求 60 % minutes == 0） */
    public static LocalDateTime floorToMinutes(LocalDateTime time, int minutes) {
        if (minutes <= 0 || minutes > 60 || 60 % minutes != 0) {
            throw new IllegalArgumentException("minutes 必须为 1~60 且能整除 60");
        }
        int minute = (time.getMinute() / minutes) * minutes;
        return time.withMinute(minute).withSecond(0).withNano(0);
    }
}
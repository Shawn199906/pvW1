package com.eqwl.pv.common;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeAlignUtilTest {

    @Test
    void floor5Min() {
        LocalDateTime t = LocalDateTime.of(2026, 10, 28, 10, 7, 35, 123_000_000);
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 5, 0), TimeAlignUtil.floor5Min(t));
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 5, 0),
                TimeAlignUtil.floor5Min(LocalDateTime.of(2026, 10, 28, 10, 5, 0)));
    }

    @Test
    void floor15Min() {
        LocalDateTime t = LocalDateTime.of(2026, 10, 28, 10, 29, 59);
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 15, 0), TimeAlignUtil.floor15Min(t));
    }

    @Test
    void floorHour() {
        LocalDateTime t = LocalDateTime.of(2026, 10, 28, 10, 59, 59, 999_000_000);
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 0, 0), TimeAlignUtil.floorHour(t));
    }
}
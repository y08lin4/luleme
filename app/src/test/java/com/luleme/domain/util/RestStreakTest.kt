package com.luleme.domain.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RestStreakTest {

    private val today = LocalDate.of(2026, 12, 8)

    @Test
    fun `today took off means zero streak`() {
        val takeoffs = setOf(today)
        assertEquals(0, RestStreak.currentRestStreak(takeoffs, LocalDate.of(2026, 1, 1), today))
    }

    @Test
    fun `unrecorded days still count as rest days`() {
        // 12-05 起飞，06/07/08 没有任何记录（没打卡起飞就算没起飞）
        val takeoffs = setOf(LocalDate.of(2026, 12, 5))
        assertEquals(3, RestStreak.currentRestStreak(takeoffs, LocalDate.of(2026, 1, 1), today))
    }

    @Test
    fun `streak is bounded by first record date`() {
        // 从没起飞过，首条记录是 12-06 的没起飞打卡 → 只能数到 12-06
        val first = LocalDate.of(2026, 12, 6)
        assertEquals(3, RestStreak.currentRestStreak(emptySet(), first, today))
    }

    @Test
    fun `no records at all means zero streak`() {
        assertEquals(0, RestStreak.currentRestStreak(emptySet(), null, today))
    }

    @Test
    fun `max rest streak finds the longest gap`() {
        // 起飞：12-01、12-05；空档 02-04（3 天）与 06-08（3 天）
        val takeoffs = setOf(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5))
        val first = LocalDate.of(2026, 12, 1)
        assertEquals(3, RestStreak.maxRestStreak(takeoffs, first, today))
    }

    @Test
    fun `max rest streak without any takeoff covers whole range`() {
        val first = LocalDate.of(2026, 12, 1)
        assertEquals(8, RestStreak.maxRestStreak(emptySet(), first, today))
    }
}

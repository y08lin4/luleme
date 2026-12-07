package com.luleme.domain.util

import java.time.LocalDate

/**
 * "没起飞"蓄力天数计算。
 *
 * 语义（产品约定）：没打卡起飞就算没起飞——任意一天只要没有起飞记录，
 * 就计入蓄力，漏记的天数同样计入。锚点 [firstRecordDate]（首条记录日）
 * 之前无数据可考，不计入。
 */
object RestStreak {

    /**
     * 当前连续没起飞天数：从今天（含）往前逐日累计，
     * 遇到起飞日或越过锚点即停止。今天已起飞则返回 0。
     */
    fun currentRestStreak(
        takeoffDates: Set<LocalDate>,
        firstRecordDate: LocalDate?,
        today: LocalDate
    ): Int {
        val anchor = firstRecordDate ?: return 0
        if (takeoffDates.contains(today)) return 0
        var streak = 0
        var day = today
        while (!day.isBefore(anchor) && !takeoffDates.contains(day)) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    /**
     * 最长蓄力纪录：[firstRecordDate, today] 区间内
     * 连续无起飞记录的最长天数。
     */
    fun maxRestStreak(
        takeoffDates: Set<LocalDate>,
        firstRecordDate: LocalDate?,
        today: LocalDate
    ): Int {
        val anchor = firstRecordDate ?: return 0
        if (anchor.isAfter(today)) return 0
        var max = 0
        var run = 0
        var day = anchor
        while (!day.isAfter(today)) {
            if (takeoffDates.contains(day)) {
                run = 0
            } else {
                run++
                if (run > max) max = run
            }
            day = day.plusDays(1)
        }
        return max
    }
}

package com.luleme.domain.model

/**
 * 记录类型：
 * - [TAKEOFF] 起飞：一次主动记录，一天可以有多条。
 * - [REST] 没起飞：显式打卡"这天没起飞"，一天最多一条。
 *
 * 蓄力语义：没打卡起飞就算没起飞——任意一天没有起飞记录即计入蓄力，
 * 漏记的天数同样计入（见 [com.luleme.domain.util.RestStreak]）。
 */
object RecordType {
    const val TAKEOFF = "takeoff"
    const val REST = "rest"
}

data class Record(
    val id: Long = 0,
    val uuid: String = "",
    val timestamp: Long,
    val date: String,
    val note: String? = null,
    val type: String = RecordType.TAKEOFF,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)

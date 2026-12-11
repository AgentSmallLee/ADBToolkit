package com.lixiaoniu.adbplugintools.services

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class LogcatTimeRange(val label: String, val lookbackMinutes: Long? = null) {
    MANUAL("指定时间之后"),
    FIVE_MINUTES("5分钟之内", 5),
    TEN_MINUTES("10分钟之内", 10),
    FIFTEEN_MINUTES("15分钟之内", 15),
    THIRTY_MINUTES("30分钟之内", 30),
    ALL("全部缓存");

    override fun toString(): String = label

    fun startTimeFromDeviceClock(deviceClock: String): String {
        val minutes = requireNotNull(lookbackMinutes) { "该日志范围无需计算快捷起始时间" }
        val match = requireNotNull(DEVICE_CLOCK.matchEntire(deviceClock.trim())) {
            "设备返回的时间格式无效：$deviceClock"
        }
        // 同时使用设备的 Unix 时间和时区，避免电脑时钟、时区不同导致筛选错误。
        val current = OffsetDateTime.ofInstant(
            Instant.ofEpochSecond(match.groupValues[1].toLong()),
            ZoneOffset.of(match.groupValues[2])
        )
        return current.minusMinutes(minutes).format(LOGCAT_TIME)
    }

    companion object {
        private val DEVICE_CLOCK = Regex("""(-?[0-9]+)([+-][0-9]{4})""")
        private val LOGCAT_TIME = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss.SSS", Locale.ROOT)
    }
}

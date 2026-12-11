package com.lixiaoniu.adbplugintools.services

import junit.framework.TestCase
import java.time.OffsetDateTime

class LogcatTimeRangeTest : TestCase() {
    private fun clock(time: String): String {
        val value = OffsetDateTime.parse(time)
        val offset = value.offset.id.replace(":", "").let { if (it == "Z") "+0000" else it }
        return "${value.toEpochSecond()}$offset"
    }

    fun testAllFourPresetsUseDeviceTime() {
        val deviceClock = clock("2026-12-11T10:30:00+08:00")
        assertEquals("12-11 10:25:00.000", LogcatTimeRange.FIVE_MINUTES.startTimeFromDeviceClock(deviceClock))
        assertEquals("12-11 10:20:00.000", LogcatTimeRange.TEN_MINUTES.startTimeFromDeviceClock(deviceClock))
        assertEquals("12-11 10:15:00.000", LogcatTimeRange.FIFTEEN_MINUTES.startTimeFromDeviceClock(deviceClock))
        assertEquals("12-11 10:00:00.000", LogcatTimeRange.THIRTY_MINUTES.startTimeFromDeviceClock(deviceClock))
    }

    fun testCrossesYearBoundary() {
        assertEquals(
            "12-31 23:55:00.000",
            LogcatTimeRange.TEN_MINUTES.startTimeFromDeviceClock(clock("2027-01-01T00:05:00+08:00"))
        )
    }

    fun testCrossesLeapDayBoundaryInNegativeTimezone() {
        assertEquals(
            "02-29 23:40:00.000",
            LogcatTimeRange.THIRTY_MINUTES.startTimeFromDeviceClock(clock("2028-03-01T00:10:00-05:00"))
        )
    }

    fun testSupportsTimezoneWithNonzeroMinutesAndTrailingNewline() {
        assertEquals(
            "12-11 10:25:12.000",
            LogcatTimeRange.FIVE_MINUTES.startTimeFromDeviceClock(clock("2026-12-11T10:30:12+05:45") + "\n")
        )
    }

    fun testRejectsInvalidDeviceClock() {
        listOf("", "date: not found", "1796975400%z", "1796975400+9999").forEach { value ->
            try {
                LogcatTimeRange.FIVE_MINUTES.startTimeFromDeviceClock(value)
                fail("设备时间无效时应拒绝导出：$value")
            } catch (_: IllegalArgumentException) {
                // 格式或时区无效，不能改用电脑时间继续导出。
            } catch (_: java.time.DateTimeException) {
                // 非法时区。
            }
        }
    }
}

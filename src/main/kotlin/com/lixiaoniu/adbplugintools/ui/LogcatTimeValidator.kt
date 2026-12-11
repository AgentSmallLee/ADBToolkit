package com.lixiaoniu.adbplugintools.ui

import java.time.DateTimeException
import java.time.LocalTime
import java.time.MonthDay

object LogcatTimeValidator {
    private val format = Regex("""[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}""")

    fun validate(value: String): String? {
        if (value.isBlank()) return "请输入起始时间"
        if (!format.matches(value)) return "时间格式必须为 MM-dd HH:mm:ss.SSS，例如 12-08 10:00:00.000"
        return try {
            // logcat 的该格式不包含年份，月日校验允许 02-29。
            MonthDay.of(value.substring(0, 2).toInt(), value.substring(3, 5).toInt())
            LocalTime.of(
                value.substring(6, 8).toInt(),
                value.substring(9, 11).toInt(),
                value.substring(12, 14).toInt(),
                value.substring(15, 18).toInt() * 1_000_000
            )
            null
        } catch (_: DateTimeException) {
            "日期或时间无效，请检查月份、日期、时、分、秒"
        }
    }
}

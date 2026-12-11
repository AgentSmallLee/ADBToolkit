package com.lixiaoniu.adbplugintools.ui

import junit.framework.TestCase

class LogcatTimeValidatorTest : TestCase() {
    fun testValidTimesIncludingLeapDayAndBoundaries() {
        listOf(
            "12-08 10:00:00.000",
            "01-01 00:00:00.000",
            "12-31 23:59:59.999",
            "02-29 12:34:56.789"
        ).forEach { assertNull(it, LogcatTimeValidator.validate(it)) }
    }

    fun testRejectsInvalidCalendarDatesAndClockValues() {
        listOf(
            "00-08 10:00:00.000", "13-08 10:00:00.000",
            "12-00 10:00:00.000", "04-31 10:00:00.000",
            "02-30 10:00:00.000", "12-08 24:00:00.000",
            "12-08 10:60:00.000", "12-08 10:00:60.000"
        ).forEach { assertNotNull(it, LogcatTimeValidator.validate(it)) }
    }

    fun testRejectsMissingValuesAndLooseFormats() {
        listOf(
            "", " ", "12-8 10:00:00.000", "12-08 1:00:00.000",
            "12-08 10:00:00", "12-08 10:00:00.00", "12-08 10:00:00.0000",
            "2026-12-08 10:00:00.000", "12-08T10:00:00.000",
            " 12-08 10:00:00.000", "12-08 10:00:00.000 ",
            "12-08 10:00:00.000; ls"
        ).forEach { assertNotNull(it, LogcatTimeValidator.validate(it)) }
    }
}

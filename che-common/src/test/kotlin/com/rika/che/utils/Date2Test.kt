package com.rika.che.utils

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.sql.Timestamp
import java.time.*
import java.util.Date

class Date2Test : StringSpec({
    val localDate = LocalDate.of(2024, 1, 15)
    val localDateTime = LocalDateTime.of(2024, 1, 15, 10, 30, 45)

    "Date 与 LocalDate/LocalDateTime 互转" {
        Date2.localDate(Date(Timestamp.valueOf("2024-01-15 10:00:00").time)) shouldBe localDate
        Date2.localDate(java.sql.Date.valueOf("2024-01-15")) shouldBe localDate
        Date2.localDate(null as Date?) shouldBe null

        Date2.localDateTime(Timestamp.valueOf("2024-01-15 10:30:45")) shouldBe localDateTime
        Date2.localDateTime(Date(Timestamp.valueOf("2024-01-15 10:30:45").time)) shouldBe localDateTime
        Date2.localDateTime(null as Date?) shouldBe null

        val date = Date2.date(localDateTime)
        Date2.localDateTime(date!!) shouldBe localDateTime
        Date2.date(localDate) shouldNotBe null
        Date2.date(null as LocalDateTime?) shouldBe null
        Date2.date(null as LocalDate?) shouldBe null
    }

    "parseLocalDate/Time/DateTime 解析" {
        Date2.parseLocalDate("2024-01-15") shouldBe localDate
        Date2.parseLocalDate(null) shouldBe null
        Date2.parseLocalTime("10:30:45") shouldBe LocalTime.of(10, 30, 45)
        Date2.parseLocalTime(null) shouldBe null
        Date2.parseLocalDateTime("2024-01-15 10:30:45") shouldBe localDateTime
        Date2.parseLocalDateTime(null) shouldBe null
    }

    "format 格式化" {
        Date2.format(localDate) shouldBe "2024-01-15"
        Date2.format(null as LocalDate?) shouldBe null
        Date2.format(localDateTime) shouldBe "2024-01-15 10:30:45"
        Date2.format(null as LocalDateTime?) shouldBe null
        Date2.format(LocalTime.of(10, 30, 45)) shouldBe "10:30:45"
        Date2.format(null as LocalTime?) shouldBe null
    }

    "formatMonth/formatMonthDay 格式化" {
        Date2.formatMonth(localDate) shouldBe "2024-01"
        Date2.formatMonth(localDateTime) shouldBe "2024-01"
        Date2.formatMonthDay(localDate) shouldBe "01-15"
        Date2.formatMonthDay(localDateTime) shouldBe "01-15"
    }

    "listDays 列出日期范围" {
        val start = LocalDate.of(2024, 1, 1)
        val end = LocalDate.of(2024, 1, 3)
        Date2.listDays(start, end) shouldContainExactly listOf(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2), LocalDate.of(2024, 1, 3)
        )
        Date2.listDays(start, end, false) shouldContainExactly listOf(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2)
        )
        Date2.listDays(start, end, setOf(LocalDate.of(2024, 1, 2))) shouldContainExactly listOf(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 3)
        )
    }

    "listMonths 列出月份范围" {
        val result = Date2.listMonths(LocalDate.of(2024, 1, 15), LocalDate.of(2024, 3, 20))
        result shouldContainExactly listOf(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1), LocalDate.of(2024, 3, 1)
        )
    }

    "min/max 比较" {
        val a = LocalDate.of(2024, 1, 1)
        val b = LocalDate.of(2024, 6, 1)
        Date2.min(a, b) shouldBe a
        Date2.max(a, b) shouldBe b
        Date2.min(LocalTime.of(10, 0), LocalTime.of(12, 0)) shouldBe LocalTime.of(10, 0)
        Date2.max(LocalTime.of(10, 0), LocalTime.of(12, 0)) shouldBe LocalTime.of(12, 0)
        Date2.min(LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 6, 1, 0, 0)) shouldBe LocalDateTime.of(2024, 1, 1, 0, 0)
    }

    "isSameYearAndMonth 同年同月" {
        Date2.isSameYearAndMonth(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)) shouldBe true
        Date2.isSameYearAndMonth(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1)) shouldBe false
    }

    "startOfDay/endOfDay 一天起止" {
        Date2.startOfDay(localDate) shouldBe LocalDateTime.of(2024, 1, 15, 0, 0)
        Date2.endOfDay(localDate) shouldBe LocalDateTime.of(2024, 1, 15, 23, 59, 59)
        Date2.startOfDay(null as LocalDate?) shouldBe null
        Date2.endOfDay(null as LocalDate?) shouldBe null
    }

    "duration 时长计算" {
        val s = LocalDateTime.of(2024, 1, 1, 0, 0)
        val e = LocalDateTime.of(2024, 1, 2, 12, 30)
        Date2.monthDuration(s, e) shouldBe 0
        Date2.dayDuration(s, e) shouldBe 1
        Date2.dayDuration(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 3)) shouldBe 2
        Date2.weekDuration(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 15)) shouldBe 2
        Date2.hourDuration(s, e) shouldBe 36
        Date2.minuteDuration(s, e) shouldBe 2190
        Date2.secondDuration(s, e) shouldBe 131400
    }

    "gt/gte/lt/lte 比较与 between" {
        val a = LocalDateTime.of(2024, 1, 1, 0, 0)
        val b = LocalDateTime.of(2024, 1, 2, 0, 0)
        Date2.gt(b, a) shouldBe true
        Date2.gte(a, a) shouldBe true
        Date2.lt(a, b) shouldBe true
        Date2.lte(a, a) shouldBe true

        Date2.gt(LocalDate.of(2024, 1, 2), LocalDate.of(2024, 1, 1)) shouldBe true
        Date2.lt(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2)) shouldBe true

        Date2.gt(LocalTime.of(12, 0), LocalTime.of(10, 0)) shouldBe true
        Date2.lte(LocalTime.of(10, 0), LocalTime.of(10, 0)) shouldBe true

        val s = LocalDateTime.of(2024, 1, 1, 0, 0)
        val e = LocalDateTime.of(2024, 12, 31, 0, 0)
        Date2.between(LocalDateTime.of(2024, 6, 15, 0, 0), s, e) shouldBe true
        Date2.between(s, s, e) shouldBe true
        Date2.between(LocalDateTime.of(2023, 12, 31, 0, 0), s, e) shouldBe false
    }

    "roundToMinutes 秒数四舍五入到分钟" {
        Date2.roundToMinutes(0) shouldBe 0
        Date2.roundToMinutes(30) shouldBe 1
        Date2.roundToMinutes(90) shouldBe 2
        Date2.roundToMinutes(120) shouldBe 2
        Date2.roundToMinutes(150) shouldBe 3
    }

    "milliseconds/fromMilliseconds 毫秒转换" {
        val millis = Date2.toEpochMilli(localDateTime)
        Date2.fromMilliseconds(millis) shouldBe localDateTime
        Date2.fromMilliseconds(millis, false).nano shouldBe localDateTime.nano
        Date2.fromMilliseconds(millis, true).nano shouldBe 0
    }

    "milliseconds 基于 CN_ZONE_OFFSET" {
        val time = LocalDateTime.of(2024, 1, 1, 8, 0, 0)
        Date2.milliseconds(time) shouldBe 1704067200000L
    }

    "startOfMonth/endOfMonth 月份起止" {
        Date2.startOfMonth(YearMonth.of(2024, 2)) shouldBe LocalDate.of(2024, 2, 1)
        Date2.startOfMonth(LocalDate.of(2024, 1, 15)) shouldBe LocalDate.of(2024, 1, 1)
        Date2.startOfMonth(LocalDateTime.of(2024, 1, 15, 10, 0)) shouldBe LocalDateTime.of(2024, 1, 1, 0, 0)
        Date2.endOfMonth(YearMonth.of(2024, 2)) shouldBe LocalDate.of(2024, 2, 29)
        Date2.endOfMonth(LocalDate.of(2024, 1, 15)) shouldBe LocalDate.of(2024, 1, 31)
    }

    "startOfWeek/endOfWeek" {
        Date2.startOfWeek(LocalDate.of(2024, 1, 17)) shouldBe LocalDate.of(2024, 1, 15)
        Date2.endOfWeek(LocalDate.of(2024, 1, 17)) shouldBe LocalDate.of(2024, 1, 21)
    }

    "secondOfDay 当天秒数" {
        Date2.secondOfDay(LocalDateTime.of(2024, 1, 1, 1, 1, 1)) shouldBe 3661L
    }

    "yearMonthOf 提取年月" {
        Date2.yearMonthOf(localDate) shouldBe YearMonth.of(2024, 1)
        Date2.yearMonthOf(localDateTime) shouldBe YearMonth.of(2024, 1)
    }

    "isLocalDatePattern 日期格式校验" {
        Date2.isLocalDatePattern("2024-01-15") shouldBe true
        Date2.isLocalDatePattern("invalid") shouldBe false
        Date2.isLocalDatePattern(null) shouldBe false
    }

    "today/yesterday/tomorrow/nextDay/previousDay" {
        Date2.today() shouldBe LocalDate.now()
        Date2.yesterday() shouldBe LocalDate.now().minusDays(1)
        Date2.tomorrow() shouldBe LocalDate.now().plusDays(1)
        Date2.nextDay(localDate) shouldBe LocalDate.of(2024, 1, 16)
        Date2.nextMonth(localDate) shouldBe LocalDate.of(2024, 2, 15)
        Date2.nextWeek(localDate) shouldBe LocalDate.of(2024, 1, 22)
        Date2.previousDay(localDate) shouldBe LocalDate.of(2024, 1, 14)
    }
})

package com.rika.che.utils;

import org.jspecify.annotations.Nullable;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import java.util.Date;

public final class Date2 {

    public static final ZoneOffset CN_ZONE_OFFSET = ZoneOffset.of("+8");

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    public static final DateTimeFormatter MONTH_DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Date2() {
    }

    @Nullable
    public static LocalDate localDate(@Nullable Date date) {
        if (date == null) return null;
        if (date instanceof java.sql.Date) return ((java.sql.Date) date).toLocalDate();
        return new java.sql.Date(date.getTime()).toLocalDate();
    }

    @Nullable
    public static LocalDateTime localDateTime(@Nullable Date date) {
        if (date == null) return null;
        if (date instanceof Timestamp) return ((Timestamp) date).toLocalDateTime();
        return new Timestamp(date.getTime()).toLocalDateTime();
    }

    @Nullable
    public static Date date(@Nullable LocalDateTime localDateTime) {
        return localDateTime == null ? null : Timestamp.valueOf(localDateTime);
    }

    @Nullable
    public static Date date(@Nullable LocalDate localDate) {
        return localDate == null ? null : Timestamp.valueOf(localDate.atStartOfDay());
    }

    @Nullable
    public static LocalDate parseLocalDate(@Nullable String localDate) {
        return localDate == null ? null : LocalDate.parse(localDate, DATE_FORMATTER);
    }

    @Nullable
    public static LocalTime parseLocalTime(@Nullable String localTime) {
        return localTime == null ? null : LocalTime.parse(localTime, TIME_FORMATTER);
    }

    @Nullable
    public static LocalDateTime parseLocalDateTime(@Nullable String localDateTime) {
        return localDateTime == null ? null : LocalDateTime.parse(localDateTime, DATE_TIME_FORMATTER);
    }

    @Nullable
    public static String format(@Nullable LocalDate localDate) {
        return localDate == null ? null : localDate.format(DATE_FORMATTER);
    }

    @Nullable
    public static String formatMonth(@Nullable LocalDate localDate) {
        return localDate == null ? null : localDate.format(MONTH_FORMATTER);
    }

    @Nullable
    public static String formatMonth(@Nullable LocalDateTime localDateTime) {
        return localDateTime == null ? null : localDateTime.format(MONTH_FORMATTER);
    }

    @Nullable
    public static String formatMonthDay(@Nullable LocalDate localDate) {
        return localDate == null ? null : localDate.format(MONTH_DAY_FORMATTER);
    }

    @Nullable
    public static String formatMonthDay(@Nullable LocalDateTime localDateTime) {
        return localDateTime == null ? null : localDateTime.format(MONTH_DAY_FORMATTER);
    }

    @Nullable
    public static String format(@Nullable LocalTime localTime) {
        return localTime == null ? null : localTime.format(TIME_FORMATTER);
    }

    @Nullable
    public static String format(@Nullable LocalDateTime localDateTime) {
        return localDateTime == null ? null : localDateTime.format(DATE_TIME_FORMATTER);
    }

    public static List<LocalDate> listDays(LocalDate start, LocalDate end) {
        return listDays(start, end, true, Collections.emptySet());
    }

    public static List<LocalDate> listDays(LocalDate start, LocalDate end, boolean includeEnd) {
        return listDays(start, end, includeEnd, Collections.emptySet());
    }

    public static List<LocalDate> listDays(LocalDate start, LocalDate end, Set<LocalDate> filterDays) {
        return listDays(start, end, true, filterDays);
    }

    public static List<LocalDate> listDays(LocalDate start, LocalDate end, boolean includeEnd, Set<LocalDate> filterDays) {
        List<LocalDate> result = new ArrayList<>();
        LocalDate boundary = includeEnd ? end.plusDays(1) : end;
        while (start.isBefore(boundary)) {
            if (!filterDays.contains(start)) {
                result.add(start);
            }
            start = start.plusDays(1);
        }
        return result;
    }

    public static List<LocalDate> listMonths(LocalDate start, LocalDate end) {
        LocalDate startMonth = startOfMonth(start);
        LocalDate endMonth = startOfMonth(end);
        List<LocalDate> result = new ArrayList<>();
        while (!startMonth.isAfter(endMonth)) {
            result.add(startMonth);
            startMonth = startMonth.plusMonths(1);
        }
        return result;
    }

    public static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }

    public static LocalTime min(LocalTime a, LocalTime b) {
        return a.isBefore(b) ? a : b;
    }

    public static LocalDateTime min(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b) ? a : b;
    }

    public static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    public static LocalTime max(LocalTime a, LocalTime b) {
        return a.isAfter(b) ? a : b;
    }

    public static LocalDateTime max(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    public static boolean isSameYearAndMonth(LocalDate a, LocalDate b) {
        return a.getYear() == b.getYear() && a.getMonth().equals(b.getMonth());
    }

    @Nullable
    public static LocalDateTime startOfDay(@Nullable LocalDate day) {
        return day == null ? null : day.atStartOfDay();
    }

    @Nullable
    public static LocalDateTime endOfDay(@Nullable LocalDate day) {
        return day == null ? null : day.atTime(23, 59, 59);
    }

    public static long toEpochMilli(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static long monthDuration(LocalDate start, LocalDate end) {
        return start.until(end, ChronoUnit.MONTHS);
    }

    public static long monthDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.MONTHS);
    }

    public static long weekDuration(LocalDate start, LocalDate end) {
        return start.until(end, ChronoUnit.WEEKS);
    }

    public static long weekDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.WEEKS);
    }

    public static long dayDuration(LocalDate start, LocalDate end) {
        return start.until(end, ChronoUnit.DAYS);
    }

    public static long dayDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.DAYS);
    }

    public static long hourDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.HOURS);
    }

    public static long minuteDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.MINUTES);
    }

    public static long secondDuration(LocalDateTime start, LocalDateTime end) {
        return start.until(end, ChronoUnit.SECONDS);
    }

    public static long toEpochSecond(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZoneId.systemDefault()).toEpochSecond();
    }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDate yesterday() {
        return LocalDate.now().minusDays(1);
    }

    public static LocalDate tomorrow() {
        return LocalDate.now().plusDays(1);
    }

    public static LocalDate nextDay(LocalDate date) {
        return date.plusDays(1);
    }

    public static LocalDate nextMonth(LocalDate date) {
        return date.plusMonths(1);
    }

    public static LocalDate nextWeek(LocalDate date) {
        return date.plusWeeks(1);
    }

    public static LocalDate previousDay(LocalDate date) {
        return date.minusDays(1);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public static boolean isToday(LocalDateTime ldt) {
        return now().toLocalDate().isEqual(ldt.toLocalDate());
    }

    public static boolean gt(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b);
    }

    public static boolean gte(LocalDateTime a, LocalDateTime b) {
        return !a.isBefore(b);
    }

    public static boolean lt(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b);
    }

    public static boolean lte(LocalDateTime a, LocalDateTime b) {
        return !a.isAfter(b);
    }

    public static boolean gt(LocalDate a, LocalDate b) {
        return a.isAfter(b);
    }

    public static boolean gte(LocalDate a, LocalDate b) {
        return !a.isBefore(b);
    }

    public static boolean lt(LocalDate a, LocalDate b) {
        return a.isBefore(b);
    }

    public static boolean lte(LocalDate a, LocalDate b) {
        return !a.isAfter(b);
    }

    public static boolean gt(LocalTime a, LocalTime b) {
        return a.isAfter(b);
    }

    public static boolean gte(LocalTime a, LocalTime b) {
        return !a.isBefore(b);
    }

    public static boolean lt(LocalTime a, LocalTime b) {
        return a.isBefore(b);
    }

    public static boolean lte(LocalTime a, LocalTime b) {
        return !a.isAfter(b);
    }

    public static boolean between(LocalDateTime time, LocalDateTime start, LocalDateTime end) {
        return !time.isBefore(start) && !time.isAfter(end);
    }

    public static int roundToMinutes(int seconds) {
        int minutes = seconds / 60;
        int remainSeconds = seconds % 60;
        return minutes + remainSeconds / 30;
    }

    public static long milliseconds(LocalDateTime time) {
        return time.toInstant(CN_ZONE_OFFSET).toEpochMilli();
    }

    public static LocalDateTime fromMilliseconds(long milliseconds) {
        return Instant.ofEpochMilli(milliseconds).atZone(CN_ZONE_OFFSET).toLocalDateTime();
    }

    public static LocalDateTime fromMilliseconds(long milliseconds, boolean trimNanos) {
        LocalDateTime result = fromMilliseconds(milliseconds);
        return trimNanos ? result.withNano(0) : result;
    }

    public static LocalDate startOfMonth() {
        return startOfMonth(YearMonth.now());
    }

    public static LocalDate startOfMonth(YearMonth month) {
        return month.atDay(1);
    }

    public static LocalDate startOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    public static LocalDateTime startOfMonth(LocalDateTime dateTime) {
        return startOfMonth(dateTime.toLocalDate()).atStartOfDay();
    }

    public static LocalDate endOfMonth(YearMonth month) {
        return month.atEndOfMonth();
    }

    public static LocalDate endOfMonth(LocalDate date) {
        return startOfMonth(date).plusMonths(1).minusDays(1);
    }

    public static LocalDate startOfWeek(LocalDate date) {
        return date.with(ChronoField.DAY_OF_WEEK, 1);
    }

    public static LocalDate endOfWeek(LocalDate date) {
        return date.with(ChronoField.DAY_OF_WEEK, 7);
    }

    public static long secondOfDay(LocalDateTime time) {
        return time.getHour() * 3600L + time.getMinute() * 60 + time.getSecond();
    }

    public static YearMonth yearMonthOf(LocalDateTime dateTime) {
        return YearMonth.from(dateTime);
    }

    public static YearMonth yearMonthOf(LocalDate date) {
        return YearMonth.from(date);
    }

    public static boolean isLocalDatePattern(@Nullable String text) {
        try {
            LocalDate.parse(text, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }
}

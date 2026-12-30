package com.aquames.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 日期工具类。日期区间参数统一按 yyyy-MM-dd 解析为当日 00:00:00 ~ 23:59:59。
 */
public final class DateUtils {

    public static final String PATTERN_DATE = "yyyy-MM-dd";
    public static final String PATTERN_DATETIME = "yyyy-MM-dd HH:mm:ss";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATE);
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATETIME);

    private DateUtils() {
    }

    public static String format(LocalDateTime time) {
        return time == null ? "" : DATETIME_FORMATTER.format(time);
    }

    public static String format(LocalDate date) {
        return date == null ? "" : DATE_FORMATTER.format(date);
    }

    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String s = text.trim();
        try {
            return LocalDateTime.parse(s, DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(s, DATE_FORMATTER).atStartOfDay();
        }
    }

    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), DATE_FORMATTER);
    }

    /** 时间区间起点：yyyy-MM-dd -> 当日 00:00:00 */
    public static LocalDateTime startOfDay(String text) {
        LocalDate date = parseDate(text);
        return date == null ? null : date.atStartOfDay();
    }

    /** 时间区间终点：yyyy-MM-dd -> 当日 23:59:59 */
    public static LocalDateTime endOfDay(String text) {
        LocalDate date = parseDate(text);
        return date == null ? null : date.atTime(23, 59, 59);
    }
}
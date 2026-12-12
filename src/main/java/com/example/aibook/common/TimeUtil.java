package com.example.aibook.common;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 时间统一用 epoch millis 入库，接口层使用 yyyy-MM-dd HH:mm，时区固定 Asia/Shanghai。
 */
public final class TimeUtil {

    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TimeUtil() {
    }

    public static long toEpochMillis(String dateTime) {
        return LocalDateTime.parse(dateTime, DATE_TIME_FORMATTER)
                .atZone(ZONE)
                .toInstant()
                .toEpochMilli();
    }

    public static String format(long epochMillis) {
        return Instant.ofEpochMilli(epochMillis).atZone(ZONE).format(DATE_TIME_FORMATTER);
    }

    public static String currentMonth() {
        return YearMonth.now(ZONE).toString();
    }

    public static YearMonth parseMonth(String month) {
        if (month == null || month.trim().isEmpty()) {
            return YearMonth.now(ZONE);
        }
        return YearMonth.parse(month);
    }

    public static long monthStart(YearMonth month) {
        return month.atDay(1).atStartOfDay(ZONE).toInstant().toEpochMilli();
    }

    public static long nextMonthStart(YearMonth month) {
        return month.plusMonths(1).atDay(1).atStartOfDay(ZONE).toInstant().toEpochMilli();
    }
}
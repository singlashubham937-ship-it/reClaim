package com.reclaim.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateTimeUtil() {}

    public static String todayAsString() { return LocalDate.now().format(DATE_FORMATTER); }
    public static String nowAsString() { return LocalDateTime.now().format(DATETIME_FORMATTER); }
    public static String formatDate(LocalDate date) { return date != null ? date.format(DATE_FORMATTER) : "N/A"; }
    public static String formatDateTime(LocalDateTime dateTime) { return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "N/A"; }
}

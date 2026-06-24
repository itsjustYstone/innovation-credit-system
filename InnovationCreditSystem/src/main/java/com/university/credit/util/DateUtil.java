package com.university.credit.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期工具类
 */
public class DateUtil {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat ID_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");

    public static String formatDate(Date date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    public static String formatDateTime(Date date) {
        return date == null ? "" : DATETIME_FORMAT.format(date);
    }

    public static String generateId() {
        return ID_FORMAT.format(new Date()) + (int)(Math.random() * 1000);
    }

    public static Date parseDate(String dateStr) {
        try {
            return DATE_FORMAT.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
}

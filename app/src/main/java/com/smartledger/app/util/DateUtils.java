package com.smartledger.app.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {
    private static final String PATTERN = "yyyy-MM-dd HH:mm";

    private DateUtils() {
    }

    public static String format(long millis) {
        return new SimpleDateFormat(PATTERN, Locale.CHINA).format(new Date(millis));
    }

    public static long parse(String text) throws ParseException {
        return new SimpleDateFormat(PATTERN, Locale.CHINA).parse(text.trim()).getTime();
    }

    public static long startOfWeek(long nowMillis) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(nowMillis);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        startOfDay(calendar);
        return calendar.getTimeInMillis();
    }

    public static long startOfMonth(long nowMillis) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(nowMillis);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        startOfDay(calendar);
        return calendar.getTimeInMillis();
    }

    public static long startOfYear(long nowMillis) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(nowMillis);
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        startOfDay(calendar);
        return calendar.getTimeInMillis();
    }

    public static long addDays(long millis, int days) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(millis);
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTimeInMillis();
    }

    public static long addMonths(long millis, int months) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(millis);
        calendar.add(Calendar.MONTH, months);
        return calendar.getTimeInMillis();
    }

    public static long addYears(long millis, int years) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(millis);
        calendar.add(Calendar.YEAR, years);
        return calendar.getTimeInMillis();
    }

    private static void startOfDay(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }
}

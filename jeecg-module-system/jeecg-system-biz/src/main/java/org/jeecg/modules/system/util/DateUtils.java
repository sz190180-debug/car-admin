package org.jeecg.modules.system.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class DateUtils {

    // ... [保留原有的常量和私有构造函数] ...
    /** 默认的日期时间格式：yyyy-MM-dd HH:mm:ss */
    public static final String DEFAULT_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 默认的日期格式：yyyy-MM-dd */
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";
    /** 默认的时间格式：HH:mm:ss */
    public static final String DEFAULT_TIME_PATTERN = "HH:mm:ss";

    /** 私有构造函数，防止外部实例化 */
    private DateUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ... [保留原有的格式化、解析、类型转换方法] ...
    // --- 格式化 ---

    /**
     * 将 LocalDateTime 格式化为默认格式的字符串
     * @param dateTime 日期时间对象
     * @return 格式化后的字符串，如 "2023-10-27 16:30:00"
     */
    public static String format(LocalDateTime dateTime) {
        return format(dateTime, DEFAULT_DATETIME_PATTERN);
    }

    /**
     * 将 LocalDateTime 格式化为指定格式的字符串
     * @param dateTime 日期时间对象
     * @param pattern 格式模板，如 "yyyy-MM-dd"
     * @return 格式化后的字符串
     */
    public static String format(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 将 Date 对象（java.util.Date）格式化为默认格式的字符串
     * @param date Date 对象
     * @return 格式化后的字符串
     */
    public static String format(Date date) {
        return format(date, DEFAULT_DATETIME_PATTERN);
    }

    /**
     * 将 Date 对象（java.util.Date）格式化为指定格式的字符串
     * @param date Date 对象
     * @param pattern 格式模板
     * @return 格式化后的字符串
     */
    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        LocalDateTime localDateTime = dateToLocalDateTime(date);
        return format(localDateTime, pattern);
    }

    // --- 解析 ---

    /**
     * 将默认格式的字符串解析为 LocalDateTime
     * @param dateTimeStr 日期时间字符串，如 "2023-10-27 16:30:00"
     * @return LocalDateTime 对象
     */
    public static LocalDateTime parse(String dateTimeStr) {
        return parse(dateTimeStr, DEFAULT_DATETIME_PATTERN);
    }

    /**
     * 将指定格式的字符串解析为 LocalDateTime
     * @param dateTimeStr 日期时间字符串
     * @param pattern 格式模板
     * @return LocalDateTime 对象
     */
    public static LocalDateTime parse(String dateTimeStr, String pattern) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern));
    }

    // --- 类型转换 ---

    /**
     * 将 java.util.Date 转换为 LocalDateTime
     * @param date Date 对象
     * @return LocalDateTime 对象
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * 将 LocalDateTime 转换为 java.util.Date
     * @param localDateTime LocalDateTime 对象
     * @return Date 对象
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    // --- 新增：直接对 Date 对象进行操作 ---

    /**
     * 在指定的 Date 对象上增加指定数量的时间单位。
     * @param date 原始 Date 对象
     * @param amount 要增加的数量，可以为负数（表示减少）
     * @param unit 时间单位，如 ChronoUnit.DAYS, ChronoUnit.HOURS
     * @return 增加后的新 Date 对象
     */
    public static Date add(Date date, long amount, ChronoUnit unit) {
        if (date == null) {
            return null;
        }
        LocalDateTime ldt = dateToLocalDateTime(date);
        LocalDateTime newLdt = ldt.plus(amount, unit);
        return localDateTimeToDate(newLdt);
    }

    /**
     * 获取指定 Date 对象所在日期的开始时间（00:00:00）。
     * @param date 原始 Date 对象
     * @return 当天开始时间的 Date 对象
     */
    public static Date getStartOfDay(Date date) {
        if (date == null) {
            return null;
        }
        LocalDate localDate = dateToLocalDateTime(date).toLocalDate();
        LocalDateTime startOfDayLdt = localDate.atStartOfDay();
        return localDateTimeToDate(startOfDayLdt);
    }

    /**
     * 获取指定 Date 对象所在日期的结束时间（23:59:59.999）。
     * @param date 原始 Date 对象
     * @return 当天结束时间的 Date 对象
     */
    public static Date getEndOfDay(Date date) {
        if (date == null) {
            return null;
        }
        LocalDate localDate = dateToLocalDateTime(date).toLocalDate();
        LocalDateTime endOfDayLdt = localDate.atTime(23, 59, 59, 999);
        return localDateTimeToDate(endOfDayLdt);
    }

    /**
     * 计算两个 Date 对象之间的差值。
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param unit 时间单位，用于指定返回结果的单位
     * @return 差值 (endDate - startDate)，单位由 unit 指定
     */
    public static long between(Date startDate, Date endDate, ChronoUnit unit) {
        if (startDate == null || endDate == null || unit == null) {
            return 0;
        }
        Instant startInstant = startDate.toInstant();
        Instant endInstant = endDate.toInstant();
        return unit.between(startInstant, endInstant);
    }

    /**
     * 计算两个 Date 对象之间的天数差。
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 天数差 (endDate - startDate)
     */
    public static long daysBetween(Date startDate, Date endDate) {
        return between(startDate, endDate, ChronoUnit.DAYS);
    }

    /**
     * 根据年、月、日、时、分、秒创建一个 Date 对象。
     * @param year 年
     * @param month 月 (1-12)
     * @param day 日 (1-31)
     * @param hour 时 (0-23)
     * @param minute 分 (0-59)
     * @param second 秒 (0-59)
     * @return 创建的 Date 对象
     */
    public static Date createDate(int year, int month, int day, int hour, int minute, int second) {
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
        return localDateTimeToDate(ldt);
    }

    /**
     * 根据年、月、日创建一个 Date 对象，时间部分为 00:00:00。
     * @param year 年
     * @param month 月 (1-12)
     * @param day 日 (1-31)
     * @return 创建的 Date 对象
     */
    public static Date createDate(int year, int month, int day) {
        return createDate(year, month, day, 0, 0, 0);
    }

    /**
     * 计算两个 Date 对象之间的天数差（基于完整的24小时周期）。
     * <p>
     * 例如：
     * - 2023-10-25 23:00:00 和 2023-10-26 01:00:00 相差 0 天 (不足24小时)。
     * - 2023-10-25 10:00:00 和 2023-10-26 10:00:00 相差 1 天。
     * - 2023-10-26 10:00:00 和 2023-10-25 10:00:00 相差 -1 天。
     *
     * @param deadline 截至时间
     * @return 时间差（单位：天）。正数表示 deadline 在 currentTime 之后，负数表示在之前。
     */
    public static Long calculateDayDifference(Date deadline) {
        if (deadline == null) {
            return 0L;
        }
        Date currentTime = new Date();
        // 1. 获取两个日期的毫秒数
        long currentTimeMillis = currentTime.getTime();
        long deadlineMillis = deadline.getTime();

        // 2. 计算毫秒差值
        long diffInMillis = deadlineMillis - currentTimeMillis;

        // 3. 将毫秒差值转换为天数
        // 一天的毫秒数：1000ms * 60s * 60m * 24h
        long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);

        return diffInDays;
    }

}

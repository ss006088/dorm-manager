package com.dorm.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一的时间格式工具：数据库里日期用 yyyy-MM-dd，时间用 yyyy-MM-dd HH:mm。
 */
public final class DateTimeUtil {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateTimeUtil() {
    }

    // 今天，用作账单日期、入库日期等默认值
    public static String today() {
        return LocalDate.now().format(DATE);
    }

    // 当前时刻，用作提交时间、完成时间
    public static String now() {
        return LocalDateTime.now().format(DATETIME);
    }

    // 往后推几小时，报修承诺时限用
    public static String plusHours(int hours) {
        return LocalDateTime.now().plusHours(hours).format(DATETIME);
    }

    // 往后推几天，排班生成用
    public static String plusDays(int days) {
        return LocalDate.now().plusDays(days).format(DATE);
    }
}
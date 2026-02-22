// [AI] 2026-02-22 kxshi: 日期工具类 - ISO 8601 周数计算
package com.taskmanager.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;

/**
 * 日期工具类
 *
 * 主要功能：
 * - ISO 8601 周数计算
 * - 获取周的起止日期
 */
public class DateUtils {

    /**
     * 获取指定日期的 ISO 8601 年份
     */
    public static int getIsoYear(LocalDate date) {
        return date.get(IsoFields.WEEK_BASED_YEAR);
    }

    /**
     * 获取指定日期的 ISO 8601 周数
     */
    public static int getIsoWeek(LocalDate date) {
        return date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    /**
     * 获取指定年份和周数的周起始日期（周一）
     *
     * @param year ISO 8601 年份
     * @param week ISO 8601 周数
     * @return 周一的日期
     */
    public static LocalDate getWeekStartDate(int year, int week) {
        // ISO 8601 规定：每年第一周是包含1月4日的那一周
        return LocalDate.of(year, 1, 4)
                .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * 获取指定年份和周数的周结束日期（周日）
     *
     * @param year ISO 8601 年份
     * @param week ISO 8601 周数
     * @return 周日的日期
     */
    public static LocalDate getWeekEndDate(int year, int week) {
        return getWeekStartDate(year, week).plusDays(6);
    }

    /**
     * 获取指定年份和周数的周日期区间
     *
     * @param year ISO 8601 年份
     * @param week ISO 8601 周数
     * @return [周一, 周日]
     */
    public static LocalDate[] getWeekRange(int year, int week) {
        LocalDate startDate = getWeekStartDate(year, week);
        LocalDate endDate = startDate.plusDays(6);
        return new LocalDate[]{startDate, endDate};
    }

    /**
     * 格式化周标识符 (YYYY-WNN)
     */
    public static String formatWeekIdentifier(int year, int week) {
        return String.format("%d-W%02d", year, week);
    }

    /**
     * 解析周标识符 (YYYY-WNN)
     *
     * @return [year, week]
     */
    public static int[] parseWeekIdentifier(String weekId) {
        String[] parts = weekId.split("-W");
        return new int[]{
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1])
        };
    }

    /**
     * 获取 N 周前的年份和周数
     */
    public static int[] getWeeksAgo(int year, int week, int weeksAgo) {
        LocalDate date = getWeekStartDate(year, week).minusWeeks(weeksAgo);
        return new int[]{getIsoYear(date), getIsoWeek(date)};
    }

    /**
     * 获取当前日期
     */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /**
     * 获取当前周
     */
    public static int[] currentWeek() {
        LocalDate today = today();
        return new int[]{getIsoYear(today), getIsoWeek(today)};
    }
}

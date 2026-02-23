// [AI] 2026-02-22 kxshi: 日期工具类测试
package com.taskmanager.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 日期工具类测试
 *
 * 验证 ISO 8601 周数计算的正确性
 */
class DateUtilsTest {

    @Test
    void testGetIsoYear() {
        // 2026-01-01 是周四，属于 2026 年第1周
        LocalDate date1 = LocalDate.of(2026, 1, 1);
        assertEquals(2026, DateUtils.getIsoYear(date1));

        // 2025-12-29 是周一，属于 2026 年第1周（跨年）
        LocalDate date2 = LocalDate.of(2025, 12, 29);
        assertEquals(2026, DateUtils.getIsoYear(date2));
    }

    @Test
    void testGetIsoWeek() {
        // 2026-01-01 是周四，属于第1周
        LocalDate date1 = LocalDate.of(2026, 1, 1);
        assertEquals(1, DateUtils.getIsoWeek(date1));

        // 2026-01-05 是周一，属于第2周
        LocalDate date2 = LocalDate.of(2026, 1, 5);
        assertEquals(2, DateUtils.getIsoWeek(date2));

        // 2026-02-22 是周日
        LocalDate date3 = LocalDate.of(2026, 2, 22);
        int week = DateUtils.getIsoWeek(date3);
        assertTrue(week >= 1 && week <= 53);
    }

    @Test
    void testGetWeekStartDate() {
        // 2026年第8周的周一
        LocalDate startDate = DateUtils.getWeekStartDate(2026, 8);

        assertNotNull(startDate);
        assertEquals(1, startDate.getDayOfWeek().getValue()); // 周一
        assertEquals(8, DateUtils.getIsoWeek(startDate));
    }

    @Test
    void testGetWeekEndDate() {
        // 2026年第8周的周日
        LocalDate endDate = DateUtils.getWeekEndDate(2026, 8);

        assertNotNull(endDate);
        assertEquals(7, endDate.getDayOfWeek().getValue()); // 周日
        assertEquals(8, DateUtils.getIsoWeek(endDate));
    }

    @Test
    void testGetWeekRange() {
        // 2026年第8周
        LocalDate[] range = DateUtils.getWeekRange(2026, 8);

        assertNotNull(range);
        assertEquals(2, range.length);

        LocalDate start = range[0];
        LocalDate end = range[1];

        // 验证周一到周日
        assertEquals(1, start.getDayOfWeek().getValue());
        assertEquals(7, end.getDayOfWeek().getValue());

        // 验证日期差为6天
        assertEquals(6, end.toEpochDay() - start.toEpochDay());
    }

    @Test
    void testFormatWeekIdentifier() {
        String weekId = DateUtils.formatWeekIdentifier(2026, 8);
        assertEquals("2026-W08", weekId);

        String weekId2 = DateUtils.formatWeekIdentifier(2026, 52);
        assertEquals("2026-W52", weekId2);
    }

    @Test
    void testParseWeekIdentifier() {
        int[] result = DateUtils.parseWeekIdentifier("2026-W08");

        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(2026, result[0]);
        assertEquals(8, result[1]);
    }

    @Test
    void testGetWeeksAgo() {
        // 从 2026-W08 往前推 4 周
        int[] result = DateUtils.getWeeksAgo(2026, 8, 4);

        assertNotNull(result);
        assertEquals(2, result.length);

        // 验证结果是 2026-W04
        assertEquals(2026, result[0]);
        assertEquals(4, result[1]);
    }

    @Test
    void testGetWeeksAgoAcrossYear() {
        // 从 2026-W02 往前推 4 周，应该到 2025 年
        int[] result = DateUtils.getWeeksAgo(2026, 2, 4);

        assertNotNull(result);
        assertEquals(2, result.length);

        // 结果应该在 2025 年
        assertEquals(2025, result[0]);
    }

    @Test
    void testCurrentWeek() {
        int[] currentWeek = DateUtils.currentWeek();

        assertNotNull(currentWeek);
        assertEquals(2, currentWeek.length);

        // 年份应该合理
        assertTrue(currentWeek[0] >= 2026 && currentWeek[0] <= 2030);

        // 周数应该在 1-53 之间
        assertTrue(currentWeek[1] >= 1 && currentWeek[1] <= 53);
    }

    @Test
    void testToday() {
        LocalDate today = DateUtils.today();

        assertNotNull(today);
        // 验证是当前日期
        assertTrue(today.getYear() >= 2026);
    }
}

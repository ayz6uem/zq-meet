package com.zq.meeting.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecurringDateCalculatorTest {

    @Test
    @DisplayName("测试每周重复 - 单天")
    void testWeeklySingleDay() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 30, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(4, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
        assertEquals(LocalDateTime.of(2024, 6, 10, 10, 0), dates.get(1));
        assertEquals(LocalDateTime.of(2024, 6, 17, 10, 0), dates.get(2));
        assertEquals(LocalDateTime.of(2024, 6, 24, 10, 0), dates.get(3));
    }

    @Test
    @DisplayName("测试每周重复 - 多天（周一、周三、周五）")
    void testWeeklyMultipleDays() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 14, 23, 59);

        List<Integer> weekDays = Arrays.asList(1, 3, 5);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(6, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
        assertEquals(LocalDateTime.of(2024, 6, 5, 10, 0), dates.get(1));
        assertEquals(LocalDateTime.of(2024, 6, 7, 10, 0), dates.get(2));
        assertEquals(LocalDateTime.of(2024, 6, 10, 10, 0), dates.get(3));
        assertEquals(LocalDateTime.of(2024, 6, 12, 10, 0), dates.get(4));
        assertEquals(LocalDateTime.of(2024, 6, 14, 10, 0), dates.get(5));
    }

    @Test
    @DisplayName("测试双周重复")
    void testBiWeekly() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 7, 1, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "BIWEEKLY", weekDays, endDate
        );

        assertEquals(3, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
        assertEquals(LocalDateTime.of(2024, 6, 17, 10, 0), dates.get(1));
        assertEquals(LocalDateTime.of(2024, 7, 1, 10, 0), dates.get(2));
    }

    @Test
    @DisplayName("测试时间槽生成 - 包含正确的开始和结束时间")
    void testGenerateRecurringSlots() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 30);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 17, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<RecurringDateCalculator.TimeSlot> slots = RecurringDateCalculator.generateRecurringSlots(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(3, slots.size());

        RecurringDateCalculator.TimeSlot firstSlot = slots.get(0);
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), firstSlot.getStart());
        assertEquals(LocalDateTime.of(2024, 6, 3, 12, 30), firstSlot.getEnd());

        RecurringDateCalculator.TimeSlot lastSlot = slots.get(2);
        assertEquals(LocalDateTime.of(2024, 6, 17, 10, 0), lastSlot.getStart());
        assertEquals(LocalDateTime.of(2024, 6, 17, 12, 30), lastSlot.getEnd());
    }

    @Test
    @DisplayName("测试结束日期边界 - 不超过结束日期")
    void testEndDateBoundary() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 10, 9, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(1, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
    }

    @Test
    @DisplayName("测试空的重复日列表")
    void testEmptyWeekDays() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 30, 23, 59);

        List<LocalDateTime> dates1 = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", null, endDate
        );

        List<LocalDateTime> dates2 = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", List.of(), endDate
        );

        assertTrue(dates1.isEmpty());
        assertTrue(dates2.isEmpty());
    }

    @Test
    @DisplayName("测试无效的频率类型")
    void testInvalidFrequency() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 30, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "INVALID", weekDays, endDate
        );

        assertEquals(1, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
    }

    @Test
    @DisplayName("测试周末预约")
    void testWeekendBooking() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 8, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 8, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 22, 23, 59);

        List<Integer> weekDays = Arrays.asList(6, 7);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(4, dates.size());
        assertEquals(DayOfWeek.SATURDAY, dates.get(0).getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, dates.get(1).getDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, dates.get(2).getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, dates.get(3).getDayOfWeek());
    }

    @Test
    @DisplayName("测试单次会议场景 - 只选择开始日期当天")
    void testSingleOccurrence() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 3, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 3, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 6, 3, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(1, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 3, 10, 0), dates.get(0));
    }

    @Test
    @DisplayName("测试跨月的周期性会议")
    void testCrossMonthRecurring() {
        LocalDateTime baseStart = LocalDateTime.of(2024, 6, 24, 10, 0);
        LocalDateTime baseEnd = LocalDateTime.of(2024, 6, 24, 12, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 7, 15, 23, 59);

        List<Integer> weekDays = List.of(1);

        List<LocalDateTime> dates = RecurringDateCalculator.calculateRecurringDates(
                baseStart, baseEnd, "WEEKLY", weekDays, endDate
        );

        assertEquals(4, dates.size());
        assertEquals(LocalDateTime.of(2024, 6, 24, 10, 0), dates.get(0));
        assertEquals(LocalDateTime.of(2024, 7, 1, 10, 0), dates.get(1));
        assertEquals(LocalDateTime.of(2024, 7, 8, 10, 0), dates.get(2));
        assertEquals(LocalDateTime.of(2024, 7, 15, 10, 0), dates.get(3));
    }
}

package com.zq.meeting.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeConflictCheckerTest {

    @Test
    @DisplayName("测试完全重叠的时间段冲突")
    void testFullyOverlappingConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 12, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 11, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 13, 0);

        assertTrue(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试完全包含的时间段冲突")
    void testFullyIncludedConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 17, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 12, 0);

        assertTrue(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试相邻时间段不冲突")
    void testAdjacentNoConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 12, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 12, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 14, 0);

        assertFalse(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
        assertTrue(TimeConflictChecker.isAdjacent(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试完全分开的时间段不冲突")
    void testSeparatedNoConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 11, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 13, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 14, 0);

        assertFalse(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试部分重叠的时间段冲突")
    void testPartialOverlapConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 12, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 11, 30);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 13, 0);

        assertTrue(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试跨天预约冲突")
    void testCrossDayConflict() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 22, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 2, 2, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 23, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 2, 1, 0);

        assertTrue(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试空值处理")
    void testNullValues() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 12, 0);

        assertFalse(TimeConflictChecker.hasConflict(null, end1, start1, end1));
        assertFalse(TimeConflictChecker.hasConflict(start1, null, start1, end1));
        assertFalse(TimeConflictChecker.hasConflict(start1, end1, null, end1));
        assertFalse(TimeConflictChecker.hasConflict(start1, end1, start1, null));
    }

    @Test
    @DisplayName("测试开始时间晚于结束时间的情况")
    void testStartAfterEnd() {
        LocalDateTime start1 = LocalDateTime.of(2024, 6, 1, 12, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 6, 1, 11, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 6, 1, 13, 0);

        assertFalse(TimeConflictChecker.hasConflict(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试与列表中的时间段冲突检测")
    void testConflictWithList() {
        LocalDateTime start = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 6, 1, 12, 0);

        List<TimeConflictChecker.TimeSlot> slots = Arrays.asList(
                new TimeConflictChecker.TimeSlot(
                        LocalDateTime.of(2024, 6, 1, 9, 0),
                        LocalDateTime.of(2024, 6, 1, 10, 0)
                ),
                new TimeConflictChecker.TimeSlot(
                        LocalDateTime.of(2024, 6, 1, 11, 0),
                        LocalDateTime.of(2024, 6, 1, 13, 0)
                )
        );

        assertTrue(TimeConflictChecker.hasConflictWithList(start, end, slots));
    }

    @Test
    @DisplayName("测试查找所有冲突的时间段")
    void testFindConflicts() {
        LocalDateTime start = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 6, 1, 14, 0);

        List<TimeConflictChecker.TimeSlot> slots = Arrays.asList(
                new TimeConflictChecker.TimeSlot(
                        1L, LocalDateTime.of(2024, 6, 1, 9, 0),
                        LocalDateTime.of(2024, 6, 1, 11, 0), "Meeting A"
                ),
                new TimeConflictChecker.TimeSlot(
                        2L, LocalDateTime.of(2024, 6, 1, 11, 0),
                        LocalDateTime.of(2024, 6, 1, 12, 0), "Meeting B"
                ),
                new TimeConflictChecker.TimeSlot(
                        3L, LocalDateTime.of(2024, 6, 1, 13, 0),
                        LocalDateTime.of(2024, 6, 1, 15, 0), "Meeting C"
                ),
                new TimeConflictChecker.TimeSlot(
                        4L, LocalDateTime.of(2024, 6, 1, 15, 0),
                        LocalDateTime.of(2024, 6, 1, 16, 0), "Meeting D"
                )
        );

        List<TimeConflictChecker.TimeSlot> conflicts = TimeConflictChecker.findConflicts(start, end, slots);
        assertEquals(3, conflicts.size());
        assertEquals(1L, conflicts.get(0).getId());
        assertEquals("Meeting A", conflicts.get(0).getTitle());
    }

    @Test
    @DisplayName("测试时间点是否在时间段内")
    void testIsWithin() {
        LocalDateTime start = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 6, 1, 12, 0);

        assertTrue(TimeConflictChecker.isWithin(LocalDateTime.of(2024, 6, 1, 11, 0), start, end));
        assertTrue(TimeConflictChecker.isWithin(start, start, end));
        assertTrue(TimeConflictChecker.isWithin(end, start, end));
        assertFalse(TimeConflictChecker.isWithin(LocalDateTime.of(2024, 6, 1, 9, 59), start, end));
        assertFalse(TimeConflictChecker.isWithin(LocalDateTime.of(2024, 6, 1, 12, 1), start, end));
    }

    @Test
    @DisplayName("测试计算两个时间点之间的分钟数")
    void testGetMinutesBetween() {
        LocalDateTime start = LocalDateTime.of(2024, 6, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 6, 1, 12, 30);

        assertEquals(150, TimeConflictChecker.getMinutesBetween(start, end));
        assertEquals(0, TimeConflictChecker.getMinutesBetween(end, start));
        assertEquals(0, TimeConflictChecker.getMinutesBetween(null, end));
    }
}

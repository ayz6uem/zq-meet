package com.zq.meeting.common.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TimeConflictChecker {

    private TimeConflictChecker() {
    }

    public static boolean hasConflict(LocalDateTime start1, LocalDateTime end1,
                                       LocalDateTime start2, LocalDateTime end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        if (start1.isAfter(end1) || start2.isAfter(end2)) {
            return false;
        }
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    public static boolean hasConflictWithList(LocalDateTime start, LocalDateTime end,
                                               List<TimeSlot> existingSlots) {
        for (TimeSlot slot : existingSlots) {
            if (hasConflict(start, end, slot.getStart(), slot.getEnd())) {
                return true;
            }
        }
        return false;
    }

    public static List<TimeSlot> findConflicts(LocalDateTime start, LocalDateTime end,
                                                 List<TimeSlot> existingSlots) {
        List<TimeSlot> conflicts = new ArrayList<>();
        for (TimeSlot slot : existingSlots) {
            if (hasConflict(start, end, slot.getStart(), slot.getEnd())) {
                conflicts.add(slot);
            }
        }
        return conflicts;
    }

    public static boolean isAdjacent(LocalDateTime start1, LocalDateTime end1,
                                      LocalDateTime start2, LocalDateTime end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        return end1.equals(start2) || end2.equals(start1);
    }

    public static boolean isWithin(LocalDateTime time, LocalDateTime start, LocalDateTime end) {
        if (time == null || start == null || end == null) {
            return false;
        }
        return !time.isBefore(start) && !time.isAfter(end);
    }

    public static long getMinutesBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || start.isAfter(end)) {
            return 0;
        }
        return java.time.Duration.between(start, end).toMinutes();
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TimeSlot {
        private Long id;
        private LocalDateTime start;
        private LocalDateTime end;
        private String title;

        public TimeSlot(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }
    }
}

package com.zq.meeting.common.util;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RecurringDateCalculator {

    private RecurringDateCalculator() {
    }

    public static List<LocalDateTime> calculateRecurringDates(LocalDateTime baseStart,
                                                                 LocalDateTime baseEnd,
                                                                 String frequency,
                                                                 List<Integer> weekDays,
                                                                 LocalDateTime endDate) {
        List<LocalDateTime> dates = new ArrayList<>();
        
        if (weekDays == null || weekDays.isEmpty()) {
            return dates;
        }

        LocalDateTime current = baseStart;
        long baseDurationMinutes = ChronoUnit.MINUTES.between(baseStart, baseEnd);

        while (!current.isAfter(endDate)) {
            int dayOfWeekValue = toDayOfWeekValue(current.getDayOfWeek());
            
            if (weekDays.contains(dayOfWeekValue)) {
                dates.add(current);
            }

            if ("WEEKLY".equals(frequency)) {
                current = current.plusWeeks(1);
            } else if ("BIWEEKLY".equals(frequency)) {
                current = current.plusWeeks(2);
            } else {
                break;
            }
        }

        return dates;
    }

    public static List<TimeSlot> generateRecurringSlots(LocalDateTime baseStart,
                                                          LocalDateTime baseEnd,
                                                          String frequency,
                                                          List<Integer> weekDays,
                                                          LocalDateTime endDate) {
        List<TimeSlot> slots = new ArrayList<>();
        
        List<LocalDateTime> startDates = calculateRecurringDates(baseStart, baseEnd, frequency, weekDays, endDate);
        long durationMinutes = ChronoUnit.MINUTES.between(baseStart, baseEnd);

        for (LocalDateTime start : startDates) {
            LocalDateTime end = start.plusMinutes(durationMinutes);
            slots.add(new TimeSlot(start, end));
        }

        return slots;
    }

    private static int toDayOfWeekValue(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> 1;
            case TUESDAY -> 2;
            case WEDNESDAY -> 3;
            case THURSDAY -> 4;
            case FRIDAY -> 5;
            case SATURDAY -> 6;
            case SUNDAY -> 7;
        };
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TimeSlot {
        private LocalDateTime start;
        private LocalDateTime end;
    }
}

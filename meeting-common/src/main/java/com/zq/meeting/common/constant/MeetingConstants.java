package com.zq.meeting.common.constant;

public interface MeetingConstants {

    interface Time {
        int CHECK_IN_CODE_GENERATE_MINUTES_BEFORE = 15;
        int NO_SHOW_MINUTES_AFTER_START = 30;
        int CANCEL_ALLOWED_MINUTES_BEFORE = 60;
        int WORK_START_HOUR = 8;
        int WORK_END_HOUR = 22;
        int CHECK_IN_CODE_LENGTH = 6;
    }

    interface Role {
        String USER = "USER";
        String ADMIN = "ADMIN";
    }

    interface RecurringFrequency {
        String WEEKLY = "WEEKLY";
        String BIWEEKLY = "BIWEEKLY";
    }

    interface WeekDay {
        int MONDAY = 1;
        int TUESDAY = 2;
        int WEDNESDAY = 3;
        int THURSDAY = 4;
        int FRIDAY = 5;
        int SATURDAY = 6;
        int SUNDAY = 7;
    }

    interface CacheKey {
        String CHECK_IN_CODE_PREFIX = "checkin:code:";
        String ROOM_AVAILABILITY_PREFIX = "room:availability:";
        int CHECK_IN_CODE_EXPIRE_MINUTES = 60;
    }
}

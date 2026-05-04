package com.zq.meeting.service;

import com.zq.meeting.entity.enums.AttendeeStatus;

public interface AttendeeService {

    void respondToInvitation(Long bookingId, Long userId, AttendeeStatus status);

    void sendDeclineNotification(Long bookingId, Long userId);
}

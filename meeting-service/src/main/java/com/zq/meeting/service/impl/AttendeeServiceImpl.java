package com.zq.meeting.service.impl;

import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.mapper.AttendeeMapper;
import com.zq.meeting.mapper.RoomBookingMapper;
import com.zq.meeting.service.AttendeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendeeServiceImpl implements AttendeeService {

    private final AttendeeMapper attendeeMapper;
    private final RoomBookingMapper bookingMapper;

    @Override
    @Transactional
    public void respondToInvitation(Long bookingId, Long userId, AttendeeStatus status) {
        if (status != AttendeeStatus.ACCEPTED && status != AttendeeStatus.DECLINED) {
            throw BusinessException.badRequest("无效的回复状态");
        }

        RoomBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw BusinessException.notFound("预约不存在");
        }

        Attendee attendee = attendeeMapper.findByBookingIdAndUserId(bookingId, userId);
        if (attendee == null) {
            throw BusinessException.notFound("您不是该会议的参会人");
        }

        if (attendee.getStatus() == AttendeeStatus.ACCEPTED || attendee.getStatus() == AttendeeStatus.DECLINED) {
            throw BusinessException.badRequest("您已回复过该邀请");
        }

        attendee.setStatus(status);
        attendee.setRespondedAt(LocalDateTime.now());
        attendeeMapper.updateById(attendee);

        log.info("User {} responded to booking {} with {}", userId, bookingId, status);

        if (status == AttendeeStatus.DECLINED) {
            sendDeclineNotification(bookingId, userId);
        }
    }

    @Override
    public void sendDeclineNotification(Long bookingId, Long userId) {
        RoomBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            return;
        }

        log.info("Sending decline notification to organizer {} for booking {} from user {}",
                booking.getOrganizerId(), bookingId, userId);
    }
}

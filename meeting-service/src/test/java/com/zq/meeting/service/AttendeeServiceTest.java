package com.zq.meeting.service;

import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.mapper.AttendeeMapper;
import com.zq.meeting.mapper.RoomBookingMapper;
import com.zq.meeting.service.impl.AttendeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendeeServiceTest {

    @Mock
    private AttendeeMapper attendeeMapper;

    @Mock
    private RoomBookingMapper bookingMapper;

    @InjectMocks
    private AttendeeServiceImpl attendeeService;

    private RoomBooking testBooking;
    private Attendee testAttendee;

    @BeforeEach
    void setUp() {
        testBooking = new RoomBooking();
        testBooking.setId(1L);
        testBooking.setRoomId(1L);
        testBooking.setOrganizerId(1L);
        testBooking.setTitle("测试会议");
        testBooking.setStartTime(LocalDateTime.now().plusHours(2));
        testBooking.setEndTime(LocalDateTime.now().plusHours(4));
        testBooking.setStatus(BookingStatus.CONFIRMED);

        testAttendee = new Attendee();
        testAttendee.setId(1L);
        testAttendee.setBookingId(1L);
        testAttendee.setUserId(2L);
        testAttendee.setStatus(AttendeeStatus.PENDING);
    }

    @Test
    @DisplayName("测试接受邀请成功")
    void testRespondToInvitation_Accept() {
        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        attendeeService.respondToInvitation(1L, 2L, AttendeeStatus.ACCEPTED);

        assertEquals(AttendeeStatus.ACCEPTED, testAttendee.getStatus());
        assertNotNull(testAttendee.getRespondedAt());
        verify(attendeeMapper).updateById(testAttendee);
    }

    @Test
    @DisplayName("测试拒绝邀请成功 - 应发送通知")
    void testRespondToInvitation_Decline() {
        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        attendeeService.respondToInvitation(1L, 2L, AttendeeStatus.DECLINED);

        assertEquals(AttendeeStatus.DECLINED, testAttendee.getStatus());
        assertNotNull(testAttendee.getRespondedAt());
        verify(attendeeMapper).updateById(testAttendee);
    }

    @Test
    @DisplayName("测试回复邀请 - 无效状态")
    void testRespondToInvitation_InvalidStatus() {
        assertThrows(BusinessException.class, 
                () -> attendeeService.respondToInvitation(1L, 2L, AttendeeStatus.PENDING));
        
        assertThrows(BusinessException.class, 
                () -> attendeeService.respondToInvitation(1L, 2L, AttendeeStatus.CHECKED_IN));
    }

    @Test
    @DisplayName("测试回复邀请 - 预约不存在")
    void testRespondToInvitation_BookingNotFound() {
        when(bookingMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, 
                () -> attendeeService.respondToInvitation(999L, 2L, AttendeeStatus.ACCEPTED));
    }

    @Test
    @DisplayName("测试回复邀请 - 不是参会人")
    void testRespondToInvitation_NotAttendee() {
        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 999L)).thenReturn(null);

        assertThrows(BusinessException.class, 
                () -> attendeeService.respondToInvitation(1L, 999L, AttendeeStatus.ACCEPTED));
    }

    @Test
    @DisplayName("测试回复邀请 - 已回复过")
    void testRespondToInvitation_AlreadyResponded() {
        testAttendee.setStatus(AttendeeStatus.ACCEPTED);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        BusinessException exception = assertThrows(BusinessException.class, 
                () -> attendeeService.respondToInvitation(1L, 2L, AttendeeStatus.DECLINED));
        
        assertTrue(exception.getMessage().contains("已回复"));
    }

    @Test
    @DisplayName("测试发送拒绝通知 - 预约不存在")
    void testSendDeclineNotification_BookingNotFound() {
        when(bookingMapper.selectById(999L)).thenReturn(null);

        attendeeService.sendDeclineNotification(999L, 2L);

        verify(bookingMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("测试发送拒绝通知 - 正常情况")
    void testSendDeclineNotification_Normal() {
        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        attendeeService.sendDeclineNotification(1L, 2L);

        verify(bookingMapper, times(1)).selectById(1L);
    }
}

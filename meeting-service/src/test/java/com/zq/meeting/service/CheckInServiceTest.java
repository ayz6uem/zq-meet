package com.zq.meeting.service;

import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.CheckInRecord;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.CheckInRequestDTO;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.CheckInMethod;
import com.zq.meeting.mapper.*;
import com.zq.meeting.service.impl.CheckInServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    @Mock
    private CheckInRecordMapper checkInRecordMapper;

    @Mock
    private RoomBookingMapper bookingMapper;

    @Mock
    private AttendeeMapper attendeeMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private CheckInServiceImpl checkInService;

    private RoomBooking testBooking;
    private User testUser;
    private Attendee testAttendee;

    @BeforeEach
    void setUp() {
        testBooking = new RoomBooking();
        testBooking.setId(1L);
        testBooking.setRoomId(1L);
        testBooking.setOrganizerId(1L);
        testBooking.setTitle("测试会议");
        testBooking.setStartTime(LocalDateTime.now().plusMinutes(5));
        testBooking.setEndTime(LocalDateTime.now().plusHours(2));
        testBooking.setStatus(BookingStatus.CONFIRMED);
        testBooking.setCheckInCode("123456");

        testUser = new User();
        testUser.setId(2L);
        testUser.setName("测试参会人");
        testUser.setDepartment("技术部");

        testAttendee = new Attendee();
        testAttendee.setId(1L);
        testAttendee.setBookingId(1L);
        testAttendee.setUserId(2L);
        testAttendee.setStatus(AttendeeStatus.ACCEPTED);
    }

    @Test
    @DisplayName("测试签到成功 - 使用预约ID")
    void testCheckIn_Success_WithBookingId() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);
        request.setCheckInMethod(CheckInMethod.QR_CODE);
        request.setDeviceInfo("iPhone 15");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(0L);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        checkInService.checkIn(2L, request);

        verify(checkInRecordMapper).insert(any(CheckInRecord.class));
        verify(attendeeMapper).updateById(testAttendee);
        assertEquals(AttendeeStatus.CHECKED_IN, testAttendee.getStatus());
        assertNotNull(testAttendee.getCheckInAt());
        assertEquals(CheckInMethod.QR_CODE, testAttendee.getCheckInMethod());
    }

    @Test
    @DisplayName("测试签到成功 - 使用签到码")
    void testCheckIn_Success_WithCheckInCode() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setCheckInCode("123456");
        request.setCheckInMethod(CheckInMethod.CODE);

        when(bookingMapper.findByCheckInCode("123456")).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(0L);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        checkInService.checkIn(2L, request);

        verify(checkInRecordMapper).insert(any(CheckInRecord.class));
    }

    @Test
    @DisplayName("测试签到成功 - 组织者签到")
    void testCheckIn_Success_Organizer() {
        Long organizerId = 1L;
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);
        request.setCheckInMethod(CheckInMethod.MANUAL);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, organizerId)).thenReturn(0L);
        when(attendeeMapper.findByBookingIdAndUserId(1L, organizerId)).thenReturn(null);

        checkInService.checkIn(organizerId, request);

        verify(checkInRecordMapper).insert(any(CheckInRecord.class));
    }

    @Test
    @DisplayName("测试签到 - 签到码无效")
    void testCheckIn_InvalidCode() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setCheckInCode("999999");

        when(bookingMapper.findByCheckInCode("999999")).thenReturn(null);

        assertThrows(BusinessException.class, () -> checkInService.checkIn(2L, request));
    }

    @Test
    @DisplayName("测试签到 - 预约不存在")
    void testCheckIn_BookingNotFound() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(999L);

        when(bookingMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> checkInService.checkIn(2L, request));
    }

    @Test
    @DisplayName("测试签到 - 预约状态不是已确认")
    void testCheckIn_InvalidBookingStatus() {
        testBooking.setStatus(BookingStatus.CANCELLED);

        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, () -> checkInService.checkIn(2L, request));
    }

    @Test
    @DisplayName("测试签到 - 签到码不正确")
    void testCheckIn_IncorrectCode() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);
        request.setCheckInCode("654321");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, () -> checkInService.checkIn(2L, request));
    }

    @Test
    @DisplayName("测试签到 - 签到时间太早")
    void testCheckIn_TooEarly() {
        testBooking.setStartTime(LocalDateTime.now().plusMinutes(30));

        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        BusinessException exception = assertThrows(BusinessException.class, 
                () -> checkInService.checkIn(2L, request));
        assertTrue(exception.getMessage().contains("签到尚未开始"));
    }

    @Test
    @DisplayName("测试签到 - 重复签到")
    void testCheckIn_Duplicate() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, 
                () -> checkInService.checkIn(2L, request));
        assertTrue(exception.getMessage().contains("请勿重复签到"));
    }

    @Test
    @DisplayName("测试签到 - 不是参会人也不是组织者")
    void testCheckIn_NotAttendeeOrOrganizer() {
        Long otherUserId = 999L;

        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, otherUserId)).thenReturn(0L);
        when(attendeeMapper.findByBookingIdAndUserId(1L, otherUserId)).thenReturn(null);

        assertThrows(BusinessException.class, () -> checkInService.checkIn(otherUserId, request));
    }

    @Test
    @DisplayName("测试签到统计 - 有参会人签到")
    void testGetCheckInStats_WithCheckedIn() {
        User organizer = new User();
        organizer.setId(1L);
        organizer.setName("组织者");
        organizer.setDepartment("技术部");

        User attendee1 = new User();
        attendee1.setId(2L);
        attendee1.setName("参会人1");
        attendee1.setDepartment("技术部");

        User attendee2 = new User();
        attendee2.setId(3L);
        attendee2.setName("参会人2");
        attendee2.setDepartment("产品部");

        Attendee attendee1Record = new Attendee();
        attendee1Record.setId(1L);
        attendee1Record.setBookingId(1L);
        attendee1Record.setUserId(2L);
        attendee1Record.setStatus(AttendeeStatus.CHECKED_IN);

        Attendee attendee2Record = new Attendee();
        attendee2Record.setId(2L);
        attendee2Record.setBookingId(1L);
        attendee2Record.setUserId(3L);
        attendee2Record.setStatus(AttendeeStatus.ACCEPTED);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingId(1L)).thenReturn(Arrays.asList(attendee1Record, attendee2Record));
        when(userMapper.selectBatchIds(Arrays.asList(1L, 2L, 3L))).thenReturn(Arrays.asList(organizer, attendee1, attendee2));
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 1L)).thenReturn(1L);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(1L);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 3L)).thenReturn(0L);

        var stats = checkInService.getCheckInStats(1L);

        assertEquals(1L, stats.getBookingId());
        assertEquals(3, stats.getExpectedCount());
        assertEquals(2, stats.getActualCount());
        assertEquals(1, stats.getAbsentCount());
        assertEquals(2, stats.getCheckedInList().size());
        assertEquals(1, stats.getAbsentList().size());
    }

    @Test
    @DisplayName("测试签到统计 - 预约不存在")
    void testGetCheckInStats_BookingNotFound() {
        when(bookingMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> checkInService.getCheckInStats(999L));
    }

    @Test
    @DisplayName("测试已签到检查 - 已签到")
    void testHasCheckedIn_True() {
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(1L);

        assertTrue(checkInService.hasCheckedIn(1L, 2L));
    }

    @Test
    @DisplayName("测试已签到检查 - 未签到")
    void testHasCheckedIn_False() {
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(0L);

        assertFalse(checkInService.hasCheckedIn(1L, 2L));
    }

    @Test
    @DisplayName("测试签到 - 默认签到方式为手动")
    void testCheckIn_DefaultMethod() {
        CheckInRequestDTO request = new CheckInRequestDTO();
        request.setBookingId(1L);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 2L)).thenReturn(0L);
        when(attendeeMapper.findByBookingIdAndUserId(1L, 2L)).thenReturn(testAttendee);

        checkInService.checkIn(2L, request);

        verify(checkInRecordMapper).insert(any(CheckInRecord.class));
        assertEquals(CheckInMethod.MANUAL, testAttendee.getCheckInMethod());
    }

    @Test
    @DisplayName("测试签到统计 - 只有组织者")
    void testGetCheckInStats_OnlyOrganizer() {
        User organizer = new User();
        organizer.setId(1L);
        organizer.setName("组织者");
        organizer.setDepartment("技术部");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingId(1L)).thenReturn(Collections.emptyList());
        when(userMapper.selectBatchIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(organizer));
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 1L)).thenReturn(1L);

        var stats = checkInService.getCheckInStats(1L);

        assertEquals(1, stats.getExpectedCount());
        assertEquals(1, stats.getActualCount());
        assertEquals(0, stats.getAbsentCount());
    }

    @Test
    @DisplayName("测试签到统计 - 组织者不计入缺勤")
    void testGetCheckInStats_OrganizerNotInAbsent() {
        User organizer = new User();
        organizer.setId(1L);
        organizer.setName("组织者");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(attendeeMapper.findByBookingId(1L)).thenReturn(Collections.emptyList());
        when(userMapper.selectBatchIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(organizer));
        when(checkInRecordMapper.existsByBookingIdAndUserId(1L, 1L)).thenReturn(0L);

        var stats = checkInService.getCheckInStats(1L);

        assertEquals(1, stats.getExpectedCount());
        assertEquals(0, stats.getActualCount());
        assertEquals(0, stats.getAbsentCount());
    }
}

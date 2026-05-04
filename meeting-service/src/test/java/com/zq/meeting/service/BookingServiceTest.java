package com.zq.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.meeting.common.constant.MeetingConstants;
import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.common.util.CheckInCodeGenerator;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.BookingCreateDTO;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.MeetingType;
import com.zq.meeting.entity.mapper.EntityMapper;
import com.zq.meeting.entity.vo.BookingVO;
import com.zq.meeting.mapper.*;
import com.zq.meeting.service.impl.BookingServiceImpl;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private RoomBookingMapper bookingMapper;

    @Mock
    private MeetingRoomMapper roomMapper;

    @Mock
    private AttendeeMapper attendeeMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private MeetingRoom testRoom;
    private User testUser;
    private RoomBooking testBooking;

    @BeforeEach
    void setUp() {
        testRoom = new MeetingRoom();
        testRoom.setId(1L);
        testRoom.setName("测试会议室A");
        testRoom.setBuilding("A座");
        testRoom.setFloor(1);
        testRoom.setCapacity(10);

        testUser = new User();
        testUser.setId(1L);
        testUser.setName("测试用户");
        testUser.setDepartment("技术部");

        testBooking = new RoomBooking();
        testBooking.setId(1L);
        testBooking.setRoomId(1L);
        testBooking.setOrganizerId(1L);
        testBooking.setTitle("测试会议");
        testBooking.setMeetingType(MeetingType.REGULAR);
        testBooking.setStartTime(LocalDateTime.now().plusHours(2));
        testBooking.setEndTime(LocalDateTime.now().plusHours(4));
        testBooking.setStatus(BookingStatus.CONFIRMED);
        testBooking.setAttendeeCount(3);
    }

    @Test
    @DisplayName("测试创建单次预约成功")
    void testCreateSingleBooking_Success() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("新会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));
        dto.setAttendeeIds(Arrays.asList(2L, 3L));

        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(bookingMapper.findConflictingBookings(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(bookingMapper.insert(any(RoomBooking.class))).thenAnswer(inv -> {
            RoomBooking b = inv.getArgument(0);
            b.setId(100L);
            return 1;
        });
        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(entityMapper.toBookingVO(any())).thenReturn(new BookingVO());

        BookingVO result = bookingService.createBooking(dto, 1L);

        assertNotNull(result);
        verify(bookingMapper, times(1)).insert(any(RoomBooking.class));
        verify(attendeeMapper, times(2)).insert(any(Attendee.class));
    }

    @Test
    @DisplayName("测试创建预约 - 会议室不存在")
    void testCreateBooking_RoomNotFound() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(999L);
        dto.setTitle("新会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));

        when(roomMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试创建预约 - 时间冲突")
    void testCreateBooking_TimeConflict() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("冲突会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));

        RoomBooking conflictingBooking = new RoomBooking();
        conflictingBooking.setId(2L);
        conflictingBooking.setTitle("已存在的会议");
        conflictingBooking.setStartTime(dto.getStartTime());
        conflictingBooking.setEndTime(dto.getEndTime());
        conflictingBooking.setOrganizerId(2L);

        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(bookingMapper.findConflictingBookings(eq(1L), any(), any()))
                .thenReturn(Collections.singletonList(conflictingBooking));

        BusinessException exception = assertThrows(BusinessException.class, 
                () -> bookingService.createBooking(dto, 1L));
        assertTrue(exception.getMessage().contains("冲突"));
    }

    @Test
    @DisplayName("测试创建预约 - 开始时间晚于结束时间")
    void testCreateBooking_StartTimeAfterEndTime() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("无效会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(3));
        dto.setEndTime(LocalDateTime.now().plusHours(1));

        when(roomMapper.selectById(1L)).thenReturn(testRoom);

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试创建预约 - 预约过去的时间")
    void testCreateBooking_PastTime() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("过去的会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().minusHours(2));
        dto.setEndTime(LocalDateTime.now().minusHours(1));

        when(roomMapper.selectById(1L)).thenReturn(testRoom);

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试创建预约 - 会议时长小于15分钟")
    void testCreateBooking_DurationTooShort() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("太短的会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(1).plusMinutes(10));

        when(roomMapper.selectById(1L)).thenReturn(testRoom);

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试创建预约 - 会议时长超过8小时")
    void testCreateBooking_DurationTooLong() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("太长的会议");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(10));

        when(roomMapper.selectById(1L)).thenReturn(testRoom);

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试取消预约 - 普通用户提前1小时以上")
    void testCancelBooking_NormalUser_Allowed() {
        testBooking.setStartTime(LocalDateTime.now().plusHours(2));

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        bookingService.cancelBooking(1L, 1L, false);

        assertEquals(BookingStatus.CANCELLED, testBooking.getStatus());
        verify(bookingMapper).updateById(testBooking);
    }

    @Test
    @DisplayName("测试取消预约 - 普通用户在1小时内不可取消")
    void testCancelBooking_NormalUser_WithinOneHour() {
        testBooking.setStartTime(LocalDateTime.now().plusMinutes(30));

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> bookingService.cancelBooking(1L, 1L, false));
        assertTrue(exception.getMessage().contains("不可取消"));
    }

    @Test
    @DisplayName("测试取消预约 - 管理员在1小时内可以取消")
    void testCancelBooking_Admin_WithinOneHour() {
        testBooking.setStartTime(LocalDateTime.now().plusMinutes(30));

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        bookingService.cancelBooking(1L, 2L, true);

        assertEquals(BookingStatus.CANCELLED, testBooking.getStatus());
        verify(bookingMapper).updateById(testBooking);
    }

    @Test
    @DisplayName("测试取消预约 - 已取消的预约")
    void testCancelBooking_AlreadyCancelled() {
        testBooking.setStatus(BookingStatus.CANCELLED);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, () -> bookingService.cancelBooking(1L, 1L, false));
    }

    @Test
    @DisplayName("测试取消预约 - 无权限用户")
    void testCancelBooking_NoPermission() {
        testBooking.setStartTime(LocalDateTime.now().plusHours(2));

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, () -> bookingService.cancelBooking(1L, 999L, false));
    }

    @Test
    @DisplayName("测试创建周期性会议")
    void testCreateRecurringBooking() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("周例会");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        dto.setEndTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(0));
        dto.setRecurring(true);

        BookingCreateDTO.RecurringRuleDTO rule = new BookingCreateDTO.RecurringRuleDTO();
        rule.setFrequency("WEEKLY");
        rule.setWeekDays(Collections.singletonList(1));
        rule.setEndDate(LocalDateTime.now().plusDays(15));
        dto.setRecurringRule(rule);

        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(bookingMapper.findConflictingBookings(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(bookingMapper.insert(any(RoomBooking.class))).thenAnswer(inv -> {
            RoomBooking b = inv.getArgument(0);
            b.setId(100L);
            return 1;
        });
        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(entityMapper.toBookingVO(any())).thenReturn(new BookingVO());

        BookingVO result = bookingService.createBooking(dto, 1L);

        assertNotNull(result);
        verify(bookingMapper, atLeast(2)).insert(any(RoomBooking.class));
    }

    @Test
    @DisplayName("测试周期性会议存在冲突")
    void testCreateRecurringBooking_Conflict() {
        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setTitle("周例会");
        dto.setMeetingType(MeetingType.REGULAR);
        dto.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        dto.setEndTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(0));
        dto.setRecurring(true);

        BookingCreateDTO.RecurringRuleDTO rule = new BookingCreateDTO.RecurringRuleDTO();
        rule.setFrequency("WEEKLY");
        rule.setWeekDays(Collections.singletonList(1));
        rule.setEndDate(LocalDateTime.now().plusDays(15));
        dto.setRecurringRule(rule);

        RoomBooking conflictingBooking = new RoomBooking();
        conflictingBooking.setId(2L);
        conflictingBooking.setTitle("已存在的会议");
        conflictingBooking.setOrganizerId(2L);

        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(bookingMapper.findConflictingBookings(eq(1L), any(), any()))
                .thenReturn(Collections.singletonList(conflictingBooking));

        assertThrows(BusinessException.class, () -> bookingService.createBooking(dto, 1L));
    }

    @Test
    @DisplayName("测试获取我的预约 - 组织者和参会人")
    void testGetMyBookings() {
        RoomBooking organizedBooking = new RoomBooking();
        organizedBooking.setId(1L);
        organizedBooking.setOrganizerId(1L);
        organizedBooking.setTitle("我组织的会议");
        organizedBooking.setStatus(BookingStatus.CONFIRMED);
        organizedBooking.setStartTime(LocalDateTime.now().plusHours(1));

        RoomBooking attendingBooking = new RoomBooking();
        attendingBooking.setId(2L);
        attendingBooking.setOrganizerId(2L);
        attendingBooking.setTitle("我参加的会议");
        attendingBooking.setStatus(BookingStatus.CONFIRMED);
        attendingBooking.setStartTime(LocalDateTime.now().plusHours(2));

        when(bookingMapper.findByOrganizerId(1L)).thenReturn(Collections.singletonList(organizedBooking));
        when(bookingMapper.findByAttendeeUserId(1L)).thenReturn(Collections.singletonList(attendingBooking));
        when(roomMapper.selectById(any())).thenReturn(testRoom);
        when(userMapper.selectById(any())).thenReturn(testUser);
        when(entityMapper.toBookingVO(any())).thenReturn(new BookingVO());

        List<BookingVO> result = bookingService.getMyBookings(1L);

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("测试更新预约 - 时间变更无冲突")
    void testUpdateBooking_TimeChange_NoConflict() {
        testBooking.setStartTime(LocalDateTime.now().plusHours(2));
        testBooking.setEndTime(LocalDateTime.now().plusHours(4));

        BookingCreateDTO dto = new BookingCreateDTO();
        dto.setRoomId(1L);
        dto.setStartTime(LocalDateTime.now().plusHours(5));
        dto.setEndTime(LocalDateTime.now().plusHours(7));
        dto.setTitle("新标题");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(bookingMapper.findConflictingBookings(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(roomMapper.selectById(1L)).thenReturn(testRoom);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(entityMapper.toBookingVO(any())).thenReturn(new BookingVO());

        bookingService.updateBooking(1L, null);

        verify(bookingMapper).updateById(testBooking);
    }

    @Test
    @DisplayName("测试更新预约 - 已取消的预约不可更新")
    void testUpdateBooking_Cancelled() {
        testBooking.setStatus(BookingStatus.CANCELLED);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, () -> bookingService.updateBooking(1L, null));
    }

    @Test
    @DisplayName("测试签到二维码 - 会前15分钟内生成")
    void testGetCheckInQRCode_BeforeMeeting() {
        testBooking.setStartTime(LocalDateTime.now().plusMinutes(10));
        testBooking.setCheckInCode("123456");

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);
        when(roomMapper.selectById(1L)).thenReturn(testRoom);

        assertThrows(BusinessException.class, 
                () -> bookingService.getCheckInQRCode(1L, 1L));
    }

    @Test
    @DisplayName("测试签到二维码 - 会议状态不是已确认")
    void testGetCheckInQRCode_InvalidStatus() {
        testBooking.setStatus(BookingStatus.CANCELLED);

        when(bookingMapper.selectById(1L)).thenReturn(testBooking);

        assertThrows(BusinessException.class, 
                () -> bookingService.getCheckInQRCode(1L, 1L));
    }

    @Test
    @DisplayName("测试NO_SHOW自动标记")
    void testProcessNoShowBookings() {
        RoomBooking noShowBooking = new RoomBooking();
        noShowBooking.setId(1L);
        noShowBooking.setTitle("未签到会议");
        noShowBooking.setStatus(BookingStatus.CONFIRMED);

        when(bookingMapper.findNoShowBookings()).thenReturn(Collections.singletonList(noShowBooking));

        bookingService.processNoShowBookings();

        assertEquals(BookingStatus.NO_SHOW, noShowBooking.getStatus());
        verify(bookingMapper).updateById(noShowBooking);
    }

    @Test
    @DisplayName("测试会前15分钟生成签到码")
    void testGenerateCheckInCodeIfNeeded() {
        RoomBooking booking = new RoomBooking();
        booking.setId(1L);
        booking.setTitle("即将开始的会议");

        when(bookingMapper.findBookingsNeedingCheckInCode()).thenReturn(Collections.singletonList(booking));
        when(bookingMapper.findByCheckInCode(any())).thenReturn(null);

        bookingService.generateCheckInCodeIfNeeded();

        assertNotNull(booking.getCheckInCode());
        assertTrue(CheckInCodeGenerator.isValid(booking.getCheckInCode()));
        verify(bookingMapper).updateById(booking);
    }
}

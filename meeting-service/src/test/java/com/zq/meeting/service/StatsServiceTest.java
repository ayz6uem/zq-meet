package com.zq.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.StatsQueryDTO;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.MeetingType;
import com.zq.meeting.entity.vo.RoomUsageStatsVO;
import com.zq.meeting.mapper.MeetingRoomMapper;
import com.zq.meeting.mapper.RoomBookingMapper;
import com.zq.meeting.mapper.UserMapper;
import com.zq.meeting.service.impl.StatsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private RoomBookingMapper bookingMapper;

    @Mock
    private MeetingRoomMapper roomMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private StatsServiceImpl statsService;

    private MeetingRoom room1;
    private MeetingRoom room2;
    private User techUser;
    private User productUser;

    @BeforeEach
    void setUp() {
        room1 = new MeetingRoom();
        room1.setId(1L);
        room1.setName("会议室A");

        room2 = new MeetingRoom();
        room2.setId(2L);
        room2.setName("会议室B");

        techUser = new User();
        techUser.setId(1L);
        techUser.setName("张三");
        techUser.setDepartment("技术部");

        productUser = new User();
        productUser.setId(2L);
        productUser.setName("李四");
        productUser.setDepartment("产品部");
    }

    @Test
    @DisplayName("测试使用率计算 - 正常情况")
    void testGetUsageStats_Normal() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        RoomBooking booking1 = new RoomBooking();
        booking1.setId(1L);
        booking1.setRoomId(1L);
        booking1.setOrganizerId(1L);
        booking1.setStartTime(LocalDateTime.of(2024, 6, 3, 10, 0));
        booking1.setEndTime(LocalDateTime.of(2024, 6, 3, 12, 0));
        booking1.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking2 = new RoomBooking();
        booking2.setId(2L);
        booking2.setRoomId(1L);
        booking2.setOrganizerId(1L);
        booking2.setStartTime(LocalDateTime.of(2024, 6, 4, 14, 0));
        booking2.setEndTime(LocalDateTime.of(2024, 6, 4, 16, 0));
        booking2.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking3 = new RoomBooking();
        booking3.setId(3L);
        booking3.setRoomId(2L);
        booking3.setOrganizerId(2L);
        booking3.setStartTime(LocalDateTime.of(2024, 6, 5, 9, 0));
        booking3.setEndTime(LocalDateTime.of(2024, 6, 5, 12, 0));
        booking3.setStatus(BookingStatus.CONFIRMED);

        RoomBooking cancelledBooking = new RoomBooking();
        cancelledBooking.setId(4L);
        cancelledBooking.setRoomId(1L);
        cancelledBooking.setStartTime(LocalDateTime.of(2024, 6, 6, 10, 0));
        cancelledBooking.setEndTime(LocalDateTime.of(2024, 6, 6, 11, 0));
        cancelledBooking.setStatus(BookingStatus.CANCELLED);

        List<RoomBooking> bookings = Arrays.asList(booking1, booking2, booking3, cancelledBooking);

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(bookings);
        when(roomMapper.selectById(1L)).thenReturn(room1);
        when(roomMapper.selectById(2L)).thenReturn(room2);
        when(userMapper.selectById(1L)).thenReturn(techUser);
        when(userMapper.selectById(2L)).thenReturn(productUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertNotNull(stats);
        assertEquals(2, stats.getRoomUsages().size());

        RoomUsageStatsVO.RoomUsage usage1 = stats.getRoomUsages().stream()
                .filter(u -> u.getRoomId().equals(1L))
                .findFirst()
                .orElseThrow();
        assertEquals(240, usage1.getBookedMinutes());

        RoomUsageStatsVO.RoomUsage usage2 = stats.getRoomUsages().stream()
                .filter(u -> u.getRoomId().equals(2L))
                .findFirst()
                .orElseThrow();
        assertEquals(180, usage2.getBookedMinutes());
    }

    @Test
    @DisplayName("测试使用率计算 - 无预约数据")
    void testGetUsageStats_NoBookings() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(roomMapper.selectList(isNull())).thenReturn(Arrays.asList(room1, room2));

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertNotNull(stats);
        assertEquals(2, stats.getRoomUsages().size());
        for (RoomUsageStatsVO.RoomUsage usage : stats.getRoomUsages()) {
            assertEquals(0L, usage.getBookedMinutes());
            assertEquals(BigDecimal.ZERO, usage.getUsageRate());
        }
    }

    @Test
    @DisplayName("测试高峰时段计算")
    void testPeakHours() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 3));

        RoomBooking booking1 = new RoomBooking();
        booking1.setId(1L);
        booking1.setStartTime(LocalDateTime.of(2024, 6, 3, 9, 0));
        booking1.setEndTime(LocalDateTime.of(2024, 6, 3, 11, 0));
        booking1.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking2 = new RoomBooking();
        booking2.setId(2L);
        booking2.setStartTime(LocalDateTime.of(2024, 6, 3, 10, 0));
        booking2.setEndTime(LocalDateTime.of(2024, 6, 3, 12, 0));
        booking2.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking3 = new RoomBooking();
        booking3.setId(3L);
        booking3.setStartTime(LocalDateTime.of(2024, 6, 3, 14, 0));
        booking3.setEndTime(LocalDateTime.of(2024, 6, 3, 17, 0));
        booking3.setStatus(BookingStatus.CONFIRMED);

        List<RoomBooking> bookings = Arrays.asList(booking1, booking2, booking3);

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(bookings);
        when(roomMapper.selectById(any())).thenReturn(room1);
        when(userMapper.selectById(any())).thenReturn(techUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        Map<Integer, Long> peakHours = stats.getPeakHours();

        assertEquals(2L, peakHours.get(10));
        assertEquals(1L, peakHours.get(9));
        assertEquals(1L, peakHours.get(11));
        assertEquals(1L, peakHours.get(14));
        assertEquals(1L, peakHours.get(15));
        assertEquals(1L, peakHours.get(16));
    }

    @Test
    @DisplayName("测试部门排名")
    void testDepartmentRankings() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        RoomBooking techBooking1 = createBooking(1L, 1L, "技术部会议1");
        RoomBooking techBooking2 = createBooking(2L, 1L, "技术部会议2");
        RoomBooking techBooking3 = createBooking(3L, 1L, "技术部会议3");
        RoomBooking productBooking1 = createBooking(4L, 2L, "产品部会议1");
        RoomBooking productBooking2 = createBooking(5L, 2L, "产品部会议2");
        RoomBooking cancelledBooking = createBooking(6L, 1L, "已取消会议");
        cancelledBooking.setStatus(BookingStatus.CANCELLED);

        List<RoomBooking> bookings = Arrays.asList(
                techBooking1, techBooking2, techBooking3,
                productBooking1, productBooking2, cancelledBooking
        );

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(bookings);
        when(roomMapper.selectById(any())).thenReturn(room1);
        when(userMapper.selectById(1L)).thenReturn(techUser);
        when(userMapper.selectById(2L)).thenReturn(productUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        List<RoomUsageStatsVO.DepartmentStats> rankings = stats.getDepartmentRankings();

        assertEquals(2, rankings.size());
        assertEquals("技术部", rankings.get(0).getDepartment());
        assertEquals(3L, rankings.get(0).getMeetingCount());
        assertEquals("产品部", rankings.get(1).getDepartment());
        assertEquals(2L, rankings.get(1).getMeetingCount());
    }

    @Test
    @DisplayName("测试平均会议时长")
    void testAvgMeetingDuration() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        RoomBooking booking1 = new RoomBooking();
        booking1.setId(1L);
        booking1.setRoomId(1L);
        booking1.setOrganizerId(1L);
        booking1.setStartTime(LocalDateTime.of(2024, 6, 3, 10, 0));
        booking1.setEndTime(LocalDateTime.of(2024, 6, 3, 11, 0));
        booking1.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking2 = new RoomBooking();
        booking2.setId(2L);
        booking2.setRoomId(1L);
        booking2.setOrganizerId(1L);
        booking2.setStartTime(LocalDateTime.of(2024, 6, 4, 14, 0));
        booking2.setEndTime(LocalDateTime.of(2024, 6, 4, 16, 0));
        booking2.setStatus(BookingStatus.CONFIRMED);

        RoomBooking booking3 = new RoomBooking();
        booking3.setId(3L);
        booking3.setRoomId(1L);
        booking3.setOrganizerId(1L);
        booking3.setStartTime(LocalDateTime.of(2024, 6, 5, 9, 0));
        booking3.setEndTime(LocalDateTime.of(2024, 6, 5, 12, 0));
        booking3.setStatus(BookingStatus.CONFIRMED);

        RoomBooking cancelledBooking = new RoomBooking();
        cancelledBooking.setId(4L);
        cancelledBooking.setRoomId(1L);
        cancelledBooking.setStatus(BookingStatus.CANCELLED);

        List<RoomBooking> bookings = Arrays.asList(booking1, booking2, booking3, cancelledBooking);

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(bookings);
        when(roomMapper.selectById(any())).thenReturn(room1);
        when(userMapper.selectById(any())).thenReturn(techUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertEquals(new BigDecimal("120.00"), stats.getAvgMeetingDuration());
    }

    @Test
    @DisplayName("测试平均会议时长 - 无有效预约")
    void testAvgMeetingDuration_NoValidBookings() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        RoomBooking cancelledBooking = new RoomBooking();
        cancelledBooking.setId(1L);
        cancelledBooking.setStatus(BookingStatus.CANCELLED);

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(cancelledBooking));
        when(roomMapper.selectById(any())).thenReturn(room1);
        when(userMapper.selectById(any())).thenReturn(techUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertEquals(BigDecimal.ZERO, stats.getAvgMeetingDuration());
    }

    @Test
    @DisplayName("测试按会议室筛选统计")
    void testGetUsageStats_ByRoomId() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));
        dto.setRoomId(1L);

        RoomBooking booking = createBooking(1L, 1L, "测试会议");

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(booking));
        when(roomMapper.selectById(1L)).thenReturn(room1);
        when(userMapper.selectById(1L)).thenReturn(techUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertNotNull(stats);
        assertEquals(1, stats.getRoomUsages().size());
        assertEquals(1L, stats.getRoomUsages().get(0).getRoomId());
    }

    @Test
    @DisplayName("测试默认日期范围（过去7天）")
    void testGetUsageStats_DefaultDateRange() {
        StatsQueryDTO dto = new StatsQueryDTO();

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(roomMapper.selectList(isNull())).thenReturn(Collections.singletonList(room1));

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        assertNotNull(stats);
        verify(bookingMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("测试高峰时段 - 工作时间外的预约不计入")
    void testPeakHours_OutsideWorkHours() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 3));

        RoomBooking earlyBooking = new RoomBooking();
        earlyBooking.setId(1L);
        earlyBooking.setStartTime(LocalDateTime.of(2024, 6, 3, 6, 0));
        earlyBooking.setEndTime(LocalDateTime.of(2024, 6, 3, 7, 0));
        earlyBooking.setStatus(BookingStatus.CONFIRMED);

        RoomBooking lateBooking = new RoomBooking();
        lateBooking.setId(2L);
        lateBooking.setStartTime(LocalDateTime.of(2024, 6, 3, 22, 0));
        lateBooking.setEndTime(LocalDateTime.of(2024, 6, 3, 23, 0));
        lateBooking.setStatus(BookingStatus.CONFIRMED);

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(earlyBooking, lateBooking));
        when(roomMapper.selectById(any())).thenReturn(room1);
        when(userMapper.selectById(any())).thenReturn(techUser);

        RoomUsageStatsVO stats = statsService.getUsageStats(dto);

        Map<Integer, Long> peakHours = stats.getPeakHours();

        assertNull(peakHours.get(6));
        assertNull(peakHours.get(22));
    }

    @Test
    @DisplayName("测试导出统计数据")
    void testExportUsageStats() {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 3));
        dto.setEndDate(LocalDate.of(2024, 6, 7));

        RoomBooking booking = createBooking(1L, 1L, "测试会议");

        when(bookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(booking));
        when(roomMapper.selectById(1L)).thenReturn(room1);
        when(userMapper.selectById(1L)).thenReturn(techUser);

        OutputStream outputStream = new ByteArrayOutputStream();

        statsService.exportUsageStats(dto, outputStream);

        verify(bookingMapper).selectList(any(LambdaQueryWrapper.class));
    }

    private RoomBooking createBooking(Long id, Long organizerId, String title) {
        RoomBooking booking = new RoomBooking();
        booking.setId(id);
        booking.setRoomId(1L);
        booking.setOrganizerId(organizerId);
        booking.setTitle(title);
        booking.setMeetingType(MeetingType.REGULAR);
        booking.setStartTime(LocalDateTime.of(2024, 6, 3, 10, 0));
        booking.setEndTime(LocalDateTime.of(2024, 6, 3, 12, 0));
        booking.setStatus(BookingStatus.CONFIRMED);
        return booking;
    }
}

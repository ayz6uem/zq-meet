package com.zq.meeting.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.StatsQueryDTO;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.vo.RoomUsageStatsVO;
import com.zq.meeting.mapper.MeetingRoomMapper;
import com.zq.meeting.mapper.RoomBookingMapper;
import com.zq.meeting.mapper.UserMapper;
import com.zq.meeting.service.StatsService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final RoomBookingMapper bookingMapper;
    private final MeetingRoomMapper roomMapper;
    private final UserMapper userMapper;

    private static final int WORK_START_HOUR = 8;
    private static final int WORK_END_HOUR = 22;

    @Override
    public RoomUsageStatsVO getUsageStats(StatsQueryDTO dto) {
        LocalDate startDate = dto.getStartDate() != null ? dto.getStartDate() : LocalDate.now().minusDays(7);
        LocalDate endDate = dto.getEndDate() != null ? dto.getEndDate() : LocalDate.now();
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<RoomBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.notIn(RoomBooking::getStatus, BookingStatus.CANCELLED)
                .ge(RoomBooking::getStartTime, start)
                .lt(RoomBooking::getStartTime, end);
        
        if (dto.getRoomId() != null) {
            wrapper.eq(RoomBooking::getRoomId, dto.getRoomId());
        }
        
        List<RoomBooking> bookings = bookingMapper.selectList(wrapper);

        RoomUsageStatsVO vo = new RoomUsageStatsVO();
        
        vo.setRoomUsages(calculateRoomUsage(bookings, startDate, endDate));
        vo.setPeakHours(calculatePeakHours(bookings));
        vo.setDepartmentRankings(calculateDepartmentRankings(bookings));
        vo.setAvgMeetingDuration(calculateAvgMeetingDuration(bookings));

        return vo;
    }

    private List<RoomUsageStatsVO.RoomUsage> calculateRoomUsage(List<RoomBooking> bookings,
                                                                   LocalDate startDate, LocalDate endDate) {
        List<RoomUsageStatsVO.RoomUsage> result = new ArrayList<>();
        
        Map<Long, List<RoomBooking>> bookingsByRoom = bookings.stream()
                .collect(Collectors.groupingBy(RoomBooking::getRoomId));

        long totalDays = Duration.between(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay()).toDays();
        long totalMinutesPerDay = (WORK_END_HOUR - WORK_START_HOUR) * 60L;

        List<Long> roomIds = new ArrayList<>(bookingsByRoom.keySet());
        if (roomIds.isEmpty()) {
            List<MeetingRoom> allRooms = roomMapper.selectList(null);
            roomIds = allRooms.stream().map(MeetingRoom::getId).collect(Collectors.toList());
        }

        for (Long roomId : roomIds) {
            List<RoomBooking> roomBookings = bookingsByRoom.getOrDefault(roomId, new ArrayList<>());
            
            long bookedMinutes = roomBookings.stream()
                    .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                    .mapToLong(b -> Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                    .sum();

            long totalMinutes = totalDays * totalMinutesPerDay;

            MeetingRoom room = roomMapper.selectById(roomId);
            
            RoomUsageStatsVO.RoomUsage usage = new RoomUsageStatsVO.RoomUsage();
            usage.setRoomId(roomId);
            usage.setRoomName(room != null ? room.getName() : "Unknown");
            usage.setBookedMinutes(bookedMinutes);
            usage.setTotalMinutes(totalMinutes);
            
            if (totalMinutes > 0) {
                usage.setUsageRate(BigDecimal.valueOf(bookedMinutes * 100.0 / totalMinutes)
                        .setScale(2, RoundingMode.HALF_UP));
            } else {
                usage.setUsageRate(BigDecimal.ZERO);
            }

            result.add(usage);
        }

        result.sort((a, b) -> b.getUsageRate().compareTo(a.getUsageRate()));
        
        return result;
    }

    private Map<Integer, Long> calculatePeakHours(List<RoomBooking> bookings) {
        Map<Integer, Long> hourCount = new LinkedHashMap<>();
        
        for (int i = WORK_START_HOUR; i < WORK_END_HOUR; i++) {
            hourCount.put(i, 0L);
        }

        for (RoomBooking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                continue;
            }
            
            LocalTime start = booking.getStartTime().toLocalTime();
            LocalTime end = booking.getEndTime().toLocalTime();
            
            int startHour = start.getHour();
            int endHour = end.getHour();
            
            for (int hour = startHour; hour < endHour && hour < WORK_END_HOUR; hour++) {
                if (hour >= WORK_START_HOUR) {
                    hourCount.put(hour, hourCount.get(hour) + 1);
                }
            }
        }

        return hourCount;
    }

    private List<RoomUsageStatsVO.DepartmentStats> calculateDepartmentRankings(List<RoomBooking> bookings) {
        Map<String, Long> deptCount = new LinkedHashMap<>();

        for (RoomBooking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                continue;
            }

            User organizer = userMapper.selectById(booking.getOrganizerId());
            if (organizer != null && organizer.getDepartment() != null) {
                String dept = organizer.getDepartment();
                deptCount.put(dept, deptCount.getOrDefault(dept, 0L) + 1);
            }
        }

        List<RoomUsageStatsVO.DepartmentStats> result = new ArrayList<>();
        
        deptCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    RoomUsageStatsVO.DepartmentStats stats = new RoomUsageStatsVO.DepartmentStats();
                    stats.setDepartment(entry.getKey());
                    stats.setMeetingCount(entry.getValue());
                    result.add(stats);
                });

        return result;
    }

    private BigDecimal calculateAvgMeetingDuration(List<RoomBooking> bookings) {
        List<RoomBooking> validBookings = bookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .collect(Collectors.toList());

        if (validBookings.isEmpty()) {
            return BigDecimal.ZERO;
        }

        double totalMinutes = validBookings.stream()
                .mapToLong(b -> Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                .sum();

        return BigDecimal.valueOf(totalMinutes / validBookings.size())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void exportUsageStats(StatsQueryDTO dto, OutputStream outputStream) {
        RoomUsageStatsVO stats = getUsageStats(dto);
        
        List<RoomUsageExcelData> data = stats.getRoomUsages().stream()
                .map(usage -> new RoomUsageExcelData(
                        usage.getRoomName(),
                        usage.getBookedMinutes(),
                        usage.getTotalMinutes(),
                        usage.getUsageRate().doubleValue()
                ))
                .collect(Collectors.toList());

        EasyExcel.write(outputStream, RoomUsageExcelData.class)
                .sheet("会议室使用统计")
                .doWrite(data);
    }

    @Data
    @AllArgsConstructor
    public static class RoomUsageExcelData {
        @com.alibaba.excel.annotation.ExcelProperty("会议室名称")
        private String roomName;

        @com.alibaba.excel.annotation.ExcelProperty("已预约时长(分钟)")
        private Long bookedMinutes;

        @com.alibaba.excel.annotation.ExcelProperty("总可预约时长(分钟)")
        private Long totalMinutes;

        @com.alibaba.excel.annotation.ExcelProperty("使用率(%)")
        private Double usageRate;
    }
}

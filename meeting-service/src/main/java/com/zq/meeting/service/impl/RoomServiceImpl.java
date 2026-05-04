package com.zq.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.common.util.TimeConflictChecker;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.dto.RoomCreateDTO;
import com.zq.meeting.entity.dto.RoomQueryDTO;
import com.zq.meeting.entity.enums.RoomStatus;
import com.zq.meeting.entity.mapper.EntityMapper;
import com.zq.meeting.entity.vo.AvailabilitySlotVO;
import com.zq.meeting.entity.vo.RoomVO;
import com.zq.meeting.entity.vo.ScheduleSlotVO;
import com.zq.meeting.entity.vo.UserVO;
import com.zq.meeting.mapper.*;
import com.zq.meeting.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final MeetingRoomMapper roomMapper;
    private final RoomBookingMapper bookingMapper;
    private final BookingBlackoutMapper blackoutMapper;
    private final UserMapper userMapper;
    private final EntityMapper entityMapper;

    private static final int WORK_START_HOUR = 8;
    private static final int WORK_END_HOUR = 22;

    @Override
    @Transactional
    public RoomVO createRoom(RoomCreateDTO dto) {
        MeetingRoom room = entityMapper.toMeetingRoom(dto);
        room.setStatus(RoomStatus.AVAILABLE);
        roomMapper.insert(room);
        return entityMapper.toRoomVO(room);
    }

    @Override
    @Transactional
    public RoomVO updateRoom(Long id, RoomCreateDTO dto) {
        MeetingRoom room = getRoomEntityById(id);
        room.setName(dto.getName());
        room.setBuilding(dto.getBuilding());
        room.setFloor(dto.getFloor());
        room.setCapacity(dto.getCapacity());
        room.setEquipment(dto.getEquipment());
        room.setImages(dto.getImages());
        roomMapper.updateById(room);
        return entityMapper.toRoomVO(room);
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        MeetingRoom room = getRoomEntityById(id);
        roomMapper.deleteById(id);
    }

    @Override
    public RoomVO getById(Long id) {
        MeetingRoom room = getRoomEntityById(id);
        return entityMapper.toRoomVO(room);
    }

    @Override
    public Page<RoomVO> queryRooms(RoomQueryDTO dto) {
        Page<MeetingRoom> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<MeetingRoom> wrapper = new LambdaQueryWrapper<>();
        
        if (dto.getFloor() != null) {
            wrapper.eq(MeetingRoom::getFloor, dto.getFloor());
        }
        
        if (dto.getMinCapacity() != null) {
            wrapper.ge(MeetingRoom::getCapacity, dto.getMinCapacity());
        }
        
        if (dto.getStatus() != null) {
            wrapper.eq(MeetingRoom::getStatus, dto.getStatus());
        }
        
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w.like(MeetingRoom::getName, dto.getKeyword())
                    .or().like(MeetingRoom::getBuilding, dto.getKeyword()));
        }
        
        wrapper.orderByAsc(MeetingRoom::getBuilding, MeetingRoom::getFloor, MeetingRoom::getName);
        
        Page<MeetingRoom> result = roomMapper.selectPage(page, wrapper);
        
        Page<RoomVO> voPage = new Page<>();
        voPage.setCurrent(result.getCurrent());
        voPage.setSize(result.getSize());
        voPage.setTotal(result.getTotal());
        voPage.setPages(result.getPages());
        voPage.setRecords(entityMapper.toRoomVOList(result.getRecords()));
        
        return voPage;
    }

    @Override
    public List<RoomVO> listAllRooms() {
        LambdaQueryWrapper<MeetingRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingRoom::getStatus, RoomStatus.AVAILABLE)
                .orderByAsc(MeetingRoom::getBuilding, MeetingRoom::getFloor, MeetingRoom::getName);
        return entityMapper.toRoomVOList(roomMapper.selectList(wrapper));
    }

    @Override
    public List<AvailabilitySlotVO> getAvailability(Long roomId, LocalDate date) {
        List<AvailabilitySlotVO> slots = new ArrayList<>();
        
        LocalDateTime dayStart = date.atTime(WORK_START_HOUR, 0);
        LocalDateTime dayEnd = date.atTime(WORK_END_HOUR, 0);
        
        List<RoomBooking> bookings = bookingMapper.findByRoomAndDate(roomId, dayStart);
        List<com.zq.meeting.entity.BookingBlackout> blackouts = blackoutMapper.findByRoomAndDate(roomId, dayStart);
        
        List<TimeConflictChecker.TimeSlot> occupiedSlots = new ArrayList<>();
        
        for (RoomBooking booking : bookings) {
            occupiedSlots.add(new TimeConflictChecker.TimeSlot(
                    booking.getId(),
                    booking.getStartTime(),
                    booking.getEndTime(),
                    booking.getTitle()
            ));
        }
        
        for (com.zq.meeting.entity.BookingBlackout blackout : blackouts) {
            occupiedSlots.add(new TimeConflictChecker.TimeSlot(
                    null,
                    blackout.getStartTime(),
                    blackout.getEndTime(),
                    blackout.getReason()
            ));
        }
        
        occupiedSlots.sort(Comparator.comparing(TimeConflictChecker.TimeSlot::getStart));
        
        LocalDateTime currentStart = dayStart;
        
        for (TimeConflictChecker.TimeSlot slot : occupiedSlots) {
            if (slot.getStart().isAfter(currentStart)) {
                slots.add(createSlot(currentStart.toLocalTime(), slot.getStart().toLocalTime(), true, null, null));
            }
            slots.add(createSlot(slot.getStart().toLocalTime(), slot.getEnd().toLocalTime(), false, slot.getId(), slot.getTitle()));
            currentStart = slot.getEnd();
        }
        
        if (currentStart.isBefore(dayEnd)) {
            slots.add(createSlot(currentStart.toLocalTime(), dayEnd.toLocalTime(), true, null, null));
        }
        
        return slots;
    }

    @Override
    public List<ScheduleSlotVO> getRoomSchedule(Long roomId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        
        LambdaQueryWrapper<RoomBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomBooking::getRoomId, roomId)
                .notIn(RoomBooking::getStatus, com.zq.meeting.entity.enums.BookingStatus.CANCELLED, 
                        com.zq.meeting.entity.enums.BookingStatus.NO_SHOW)
                .ge(RoomBooking::getStartTime, start)
                .lt(RoomBooking::getStartTime, end)
                .orderByAsc(RoomBooking::getStartTime);
        
        List<RoomBooking> bookings = bookingMapper.selectList(wrapper);
        
        return bookings.stream().map(this::toScheduleSlotVO).collect(Collectors.toList());
    }

    @Override
    public List<ScheduleSlotVO> getAllRoomsSchedule(LocalDate startDate, LocalDate endDate, List<Long> roomIds) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        
        LambdaQueryWrapper<RoomBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.notIn(RoomBooking::getStatus, com.zq.meeting.entity.enums.BookingStatus.CANCELLED,
                        com.zq.meeting.entity.enums.BookingStatus.NO_SHOW)
                .ge(RoomBooking::getStartTime, start)
                .lt(RoomBooking::getStartTime, end)
                .orderByAsc(RoomBooking::getRoomId, RoomBooking::getStartTime);
        
        if (roomIds != null && !roomIds.isEmpty()) {
            wrapper.in(RoomBooking::getRoomId, roomIds);
        }
        
        List<RoomBooking> bookings = bookingMapper.selectList(wrapper);
        
        return bookings.stream().map(this::toScheduleSlotVO).collect(Collectors.toList());
    }

    @Override
    public boolean checkAvailability(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            return false;
        }
        
        List<RoomBooking> conflictingBookings = bookingMapper.findConflictingBookings(roomId, startTime, endTime);
        if (!conflictingBookings.isEmpty()) {
            return false;
        }
        
        List<com.zq.meeting.entity.BookingBlackout> conflictingBlackouts = blackoutMapper.findConflictingBlackouts(roomId, startTime, endTime);
        return conflictingBlackouts.isEmpty();
    }

    @Override
    public MeetingRoom getRoomEntityById(Long id) {
        MeetingRoom room = roomMapper.selectById(id);
        if (room == null) {
            throw BusinessException.notFound("会议室不存在");
        }
        return room;
    }

    private AvailabilitySlotVO createSlot(LocalTime start, LocalTime end, boolean available, Long bookingId, String title) {
        AvailabilitySlotVO slot = new AvailabilitySlotVO();
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setAvailable(available);
        slot.setBookingId(bookingId);
        slot.setMeetingTitle(title);
        return slot;
    }

    private ScheduleSlotVO toScheduleSlotVO(RoomBooking booking) {
        ScheduleSlotVO vo = new ScheduleSlotVO();
        vo.setBookingId(booking.getId());
        vo.setRoomId(booking.getRoomId());
        vo.setTitle(booking.getTitle());
        vo.setStartTime(booking.getStartTime());
        vo.setEndTime(booking.getEndTime());
        vo.setStatus("booked");
        
        if (booking.getOrganizerId() != null) {
            var user = userMapper.selectById(booking.getOrganizerId());
            if (user != null) {
                vo.setOrganizerName(user.getName());
            }
        }
        
        return vo;
    }
}

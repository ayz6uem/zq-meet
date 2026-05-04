package com.zq.meeting.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.dto.RoomCreateDTO;
import com.zq.meeting.entity.dto.RoomQueryDTO;
import com.zq.meeting.entity.vo.AvailabilitySlotVO;
import com.zq.meeting.entity.vo.RoomVO;
import com.zq.meeting.entity.vo.ScheduleSlotVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface RoomService {

    RoomVO createRoom(RoomCreateDTO dto);

    RoomVO updateRoom(Long id, RoomCreateDTO dto);

    void deleteRoom(Long id);

    RoomVO getById(Long id);

    Page<RoomVO> queryRooms(RoomQueryDTO dto);

    List<RoomVO> listAllRooms();

    List<AvailabilitySlotVO> getAvailability(Long roomId, LocalDate date);

    List<ScheduleSlotVO> getRoomSchedule(Long roomId, LocalDate startDate, LocalDate endDate);

    List<ScheduleSlotVO> getAllRoomsSchedule(LocalDate startDate, LocalDate endDate, List<Long> roomIds);

    boolean checkAvailability(Long roomId, LocalDateTime startTime, LocalDateTime endTime);

    MeetingRoom getRoomEntityById(Long id);
}

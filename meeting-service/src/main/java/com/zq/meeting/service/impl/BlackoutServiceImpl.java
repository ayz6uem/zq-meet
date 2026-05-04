package com.zq.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.entity.BookingBlackout;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.dto.BlackoutCreateDTO;
import com.zq.meeting.mapper.BookingBlackoutMapper;
import com.zq.meeting.mapper.MeetingRoomMapper;
import com.zq.meeting.service.BlackoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlackoutServiceImpl implements BlackoutService {

    private final BookingBlackoutMapper blackoutMapper;
    private final MeetingRoomMapper roomMapper;

    @Override
    @Transactional
    public BookingBlackout createBlackout(BlackoutCreateDTO dto) {
        MeetingRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw BusinessException.notFound("会议室不存在");
        }

        validateBlackoutTime(dto.getStartTime(), dto.getEndTime());

        List<BookingBlackout> conflictingBlackouts = blackoutMapper.findConflictingBlackouts(
                dto.getRoomId(), dto.getStartTime(), dto.getEndTime()
        );
        
        if (!conflictingBlackouts.isEmpty()) {
            throw BusinessException.conflict("与现有不可预约时段冲突");
        }

        BookingBlackout blackout = new BookingBlackout();
        blackout.setRoomId(dto.getRoomId());
        blackout.setStartTime(dto.getStartTime());
        blackout.setEndTime(dto.getEndTime());
        blackout.setReason(dto.getReason());
        
        blackoutMapper.insert(blackout);
        
        log.info("Created blackout for room {}: {} - {}, reason: {}", 
                dto.getRoomId(), dto.getStartTime(), dto.getEndTime(), dto.getReason());
        
        return blackout;
    }

    @Override
    @Transactional
    public void deleteBlackout(Long id) {
        BookingBlackout blackout = blackoutMapper.selectById(id);
        if (blackout == null) {
            throw BusinessException.notFound("不可预约时段不存在");
        }
        blackoutMapper.deleteById(id);
        log.info("Deleted blackout {}", id);
    }

    @Override
    public List<BookingBlackout> getBlackoutsByRoom(Long roomId) {
        LambdaQueryWrapper<BookingBlackout> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookingBlackout::getRoomId, roomId)
                .orderByAsc(BookingBlackout::getStartTime);
        return blackoutMapper.selectList(wrapper);
    }

    private void validateBlackoutTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw BusinessException.badRequest("开始时间和结束时间不能为空");
        }

        if (startTime.isAfter(endTime)) {
            throw BusinessException.badRequest("开始时间不能晚于结束时间");
        }

        if (endTime.isBefore(LocalDateTime.now())) {
            throw BusinessException.badRequest("不能设置过去的不可预约时段");
        }
    }
}

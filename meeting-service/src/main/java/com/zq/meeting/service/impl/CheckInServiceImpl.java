package com.zq.meeting.service.impl;

import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.common.util.CheckInCodeGenerator;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.CheckInRecord;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.CheckInRequestDTO;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.CheckInMethod;
import com.zq.meeting.entity.vo.CheckInStatsVO;
import com.zq.meeting.entity.vo.UserVO;
import com.zq.meeting.mapper.*;
import com.zq.meeting.service.CheckInService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements CheckInService {

    private final CheckInRecordMapper checkInRecordMapper;
    private final RoomBookingMapper bookingMapper;
    private final AttendeeMapper attendeeMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void checkIn(Long userId, CheckInRequestDTO request) {
        Long bookingId = request.getBookingId();
        String checkInCode = request.getCheckInCode();
        CheckInMethod method = request.getCheckInMethod();

        if (bookingId == null && checkInCode != null) {
            RoomBooking booking = bookingMapper.findByCheckInCode(checkInCode);
            if (booking == null) {
                throw BusinessException.badRequest("签到码无效");
            }
            bookingId = booking.getId();
        }

        if (bookingId == null) {
            throw BusinessException.badRequest("请提供预约ID或签到码");
        }

        RoomBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw BusinessException.notFound("预约不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw BusinessException.badRequest("该预约状态不允许签到");
        }

        if (checkInCode != null && !checkInCode.equals(booking.getCheckInCode())) {
            throw BusinessException.badRequest("签到码不正确");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(booking.getStartTime().minusMinutes(15))) {
            throw BusinessException.badRequest("签到尚未开始，请在会前15分钟内签到");
        }

        if (hasCheckedIn(bookingId, userId)) {
            throw BusinessException.badRequest("您已签到，请勿重复签到");
        }

        Attendee attendee = attendeeMapper.findByBookingIdAndUserId(bookingId, userId);
        if (attendee == null && !booking.getOrganizerId().equals(userId)) {
            throw BusinessException.forbidden("您不是该会议的参会人");
        }

        CheckInRecord record = new CheckInRecord();
        record.setBookingId(bookingId);
        record.setUserId(userId);
        record.setCheckInAt(now);
        record.setCheckInMethod(method != null ? method : CheckInMethod.MANUAL);
        record.setDeviceInfo(request.getDeviceInfo());
        checkInRecordMapper.insert(record);

        if (attendee != null) {
            attendee.setStatus(AttendeeStatus.CHECKED_IN);
            attendee.setCheckInAt(now);
            attendee.setCheckInMethod(method != null ? method : CheckInMethod.MANUAL);
            attendeeMapper.updateById(attendee);
        }

        log.info("User {} checked in to booking {} via {}", userId, bookingId, method);
    }

    @Override
    public CheckInStatsVO getCheckInStats(Long bookingId) {
        RoomBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw BusinessException.notFound("预约不存在");
        }

        List<Attendee> attendees = attendeeMapper.findByBookingId(bookingId);
        
        List<Long> userIds = new ArrayList<>();
        userIds.add(booking.getOrganizerId());
        if (attendees != null && !attendees.isEmpty()) {
            userIds.addAll(attendees.stream().map(Attendee::getUserId).collect(Collectors.toList()));
        }
        
        List<User> users = userMapper.selectBatchIds(userIds);
        
        int totalCount = users.size();
        int checkedInCount = 0;
        List<UserVO> checkedInList = new ArrayList<>();
        List<UserVO> absentList = new ArrayList<>();

        for (User user : users) {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setName(user.getName());
            vo.setDepartment(user.getDepartment());

            boolean isOrganizer = user.getId().equals(booking.getOrganizerId());
            boolean hasCheckedIn = hasCheckedIn(bookingId, user.getId());

            if (hasCheckedIn) {
                checkedInCount++;
                checkedInList.add(vo);
            } else if (!isOrganizer) {
                absentList.add(vo);
            }
        }

        CheckInStatsVO vo = new CheckInStatsVO();
        vo.setBookingId(bookingId);
        vo.setTitle(booking.getTitle());
        vo.setExpectedCount(totalCount);
        vo.setActualCount(checkedInCount);
        vo.setAbsentCount(absentList.size());
        vo.setCheckedInList(checkedInList);
        vo.setAbsentList(absentList);

        return vo;
    }

    @Override
    public boolean hasCheckedIn(Long bookingId, Long userId) {
        return checkInRecordMapper.existsByBookingIdAndUserId(bookingId, userId) > 0;
    }
}

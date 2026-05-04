package com.zq.meeting.service;

import com.zq.meeting.entity.dto.CheckInRequestDTO;
import com.zq.meeting.entity.vo.CheckInStatsVO;

public interface CheckInService {

    void checkIn(Long userId, CheckInRequestDTO request);

    CheckInStatsVO getCheckInStats(Long bookingId);

    boolean hasCheckedIn(Long bookingId, Long userId);
}

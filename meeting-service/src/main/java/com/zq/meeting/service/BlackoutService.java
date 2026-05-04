package com.zq.meeting.service;

import com.zq.meeting.entity.BookingBlackout;
import com.zq.meeting.entity.dto.BlackoutCreateDTO;

import java.util.List;

public interface BlackoutService {

    BookingBlackout createBlackout(BlackoutCreateDTO dto);

    void deleteBlackout(Long id);

    List<BookingBlackout> getBlackoutsByRoom(Long roomId);
}

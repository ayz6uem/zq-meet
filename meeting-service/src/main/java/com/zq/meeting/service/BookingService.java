package com.zq.meeting.service;

import com.zq.meeting.entity.dto.BookingCreateDTO;
import com.zq.meeting.entity.dto.BookingUpdateDTO;
import com.zq.meeting.entity.vo.BookingVO;
import com.zq.meeting.entity.vo.ConflictInfoVO;
import com.zq.meeting.entity.vo.QRCodeVO;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    BookingVO createBooking(BookingCreateDTO dto, Long organizerId);

    BookingVO updateBooking(Long id, BookingUpdateDTO dto);

    void cancelBooking(Long id, Long userId, boolean isAdmin);

    BookingVO getById(Long id);

    List<BookingVO> getMyBookings(Long userId);

    List<BookingVO> getTodayBookings(Long userId);

    List<ConflictInfoVO> checkConflicts(Long roomId, BookingCreateDTO dto);

    QRCodeVO getCheckInQRCode(Long bookingId, Long userId);

    void generateCheckInCodeIfNeeded();

    void processNoShowBookings();

    void updateBookingStatus(Long bookingId);
}

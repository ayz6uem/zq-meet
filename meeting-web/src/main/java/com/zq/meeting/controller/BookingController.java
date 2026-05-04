package com.zq.meeting.controller;

import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.dto.BookingCreateDTO;
import com.zq.meeting.entity.dto.BookingUpdateDTO;
import com.zq.meeting.entity.vo.BookingVO;
import com.zq.meeting.entity.vo.ConflictInfoVO;
import com.zq.meeting.entity.vo.QRCodeVO;
import com.zq.meeting.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "会议预约管理", description = "会议预约相关接口")
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<BookingVO> createBooking(
            @Valid @RequestBody BookingCreateDTO dto,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        BookingVO booking = bookingService.createBooking(dto, userId);
        return Result.success(booking);
    }

    @Operation(summary = "更新预约")
    @PutMapping("/{id}")
    public Result<BookingVO> updateBooking(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @Valid @RequestBody BookingUpdateDTO dto) {
        BookingVO booking = bookingService.updateBooking(id, dto);
        return Result.success(booking);
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelBooking(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "USER") String userRole) {
        boolean isAdmin = "ADMIN".equals(userRole);
        bookingService.cancelBooking(id, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "获取预约详情")
    @GetMapping("/{id}")
    public Result<BookingVO> getBookingById(@Parameter(description = "预约ID") @PathVariable Long id) {
        BookingVO booking = bookingService.getById(id);
        return Result.success(booking);
    }

    @Operation(summary = "获取我的预约")
    @GetMapping("/mine")
    public Result<List<BookingVO>> getMyBookings(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        List<BookingVO> bookings = bookingService.getMyBookings(userId);
        return Result.success(bookings);
    }

    @Operation(summary = "获取今日会议")
    @GetMapping("/today")
    public Result<List<BookingVO>> getTodayBookings(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        List<BookingVO> bookings = bookingService.getTodayBookings(userId);
        return Result.success(bookings);
    }

    @Operation(summary = "检查时间冲突")
    @PostMapping("/conflicts")
    public Result<List<ConflictInfoVO>> checkConflicts(
            @RequestParam Long roomId,
            @Valid @RequestBody BookingCreateDTO dto) {
        List<ConflictInfoVO> conflicts = bookingService.checkConflicts(roomId, dto);
        return Result.success(conflicts);
    }

    @Operation(summary = "获取签到二维码")
    @GetMapping("/{id}/qrcode")
    public Result<QRCodeVO> getCheckInQRCode(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        QRCodeVO qrCode = bookingService.getCheckInQRCode(id, userId);
        return Result.success(qrCode);
    }
}

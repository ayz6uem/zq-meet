package com.zq.meeting.controller;

import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.dto.CheckInRequestDTO;
import com.zq.meeting.entity.vo.CheckInStatsVO;
import com.zq.meeting.service.CheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "签到管理", description = "签到相关接口")
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @Operation(summary = "签到")
    @PostMapping("/{id}/checkin")
    public Result<Void> checkIn(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @Valid @RequestBody CheckInRequestDTO request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        if (request.getBookingId() == null) {
            request.setBookingId(id);
        }
        checkInService.checkIn(userId, request);
        return Result.success();
    }

    @Operation(summary = "获取签到统计")
    @GetMapping("/{id}/checkin/stats")
    public Result<CheckInStatsVO> getCheckInStats(
            @Parameter(description = "预约ID") @PathVariable Long id) {
        CheckInStatsVO stats = checkInService.getCheckInStats(id);
        return Result.success(stats);
    }

    @Operation(summary = "检查是否已签到")
    @GetMapping("/{id}/checkin/status")
    public Result<Boolean> hasCheckedIn(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        boolean checkedIn = checkInService.hasCheckedIn(id, userId);
        return Result.success(checkedIn);
    }
}

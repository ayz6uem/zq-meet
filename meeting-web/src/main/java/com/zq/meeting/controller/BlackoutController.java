package com.zq.meeting.controller;

import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.BookingBlackout;
import com.zq.meeting.entity.dto.BlackoutCreateDTO;
import com.zq.meeting.service.BlackoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "不可预约时段管理", description = "不可预约时段相关接口（管理后台）")
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class BlackoutController {

    private final BlackoutService blackoutService;

    @Operation(summary = "设置不可预约时段")
    @PostMapping("/{roomId}/blackout")
    public Result<BookingBlackout> createBlackout(
            @Parameter(description = "会议室ID") @PathVariable Long roomId,
            @Valid @RequestBody BlackoutCreateDTO dto) {
        if (dto.getRoomId() == null) {
            dto.setRoomId(roomId);
        }
        BookingBlackout blackout = blackoutService.createBlackout(dto);
        return Result.success(blackout);
    }

    @Operation(summary = "删除不可预约时段")
    @DeleteMapping("/blackout/{id}")
    public Result<Void> deleteBlackout(@Parameter(description = "时段ID") @PathVariable Long id) {
        blackoutService.deleteBlackout(id);
        return Result.success();
    }

    @Operation(summary = "获取会议室的不可预约时段")
    @GetMapping("/{roomId}/blackout")
    public Result<List<BookingBlackout>> getBlackoutsByRoom(
            @Parameter(description = "会议室ID") @PathVariable Long roomId) {
        List<BookingBlackout> blackouts = blackoutService.getBlackoutsByRoom(roomId);
        return Result.success(blackouts);
    }
}

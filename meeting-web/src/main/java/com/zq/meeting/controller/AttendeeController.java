package com.zq.meeting.controller;

import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.dto.AttendeeRespondDTO;
import com.zq.meeting.service.AttendeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "参会人管理", description = "参会人相关接口")
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class AttendeeController {

    private final AttendeeService attendeeService;

    @Operation(summary = "回复会议邀请")
    @PutMapping("/{bookingId}/attendees/{userId}/respond")
    public Result<Void> respondToInvitation(
            @Parameter(description = "预约ID") @PathVariable Long bookingId,
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Valid @RequestBody AttendeeRespondDTO dto) {
        attendeeService.respondToInvitation(bookingId, userId, dto.getStatus());
        return Result.success();
    }
}

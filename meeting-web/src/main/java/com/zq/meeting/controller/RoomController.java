package com.zq.meeting.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.dto.RoomCreateDTO;
import com.zq.meeting.entity.dto.RoomQueryDTO;
import com.zq.meeting.entity.vo.AvailabilitySlotVO;
import com.zq.meeting.entity.vo.RoomVO;
import com.zq.meeting.entity.vo.ScheduleSlotVO;
import com.zq.meeting.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "会议室管理", description = "会议室相关接口")
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "创建会议室")
    @PostMapping
    public Result<RoomVO> createRoom(@Valid @RequestBody RoomCreateDTO dto) {
        RoomVO room = roomService.createRoom(dto);
        return Result.success(room);
    }

    @Operation(summary = "更新会议室")
    @PutMapping("/{id}")
    public Result<RoomVO> updateRoom(
            @Parameter(description = "会议室ID") @PathVariable Long id,
            @Valid @RequestBody RoomCreateDTO dto) {
        RoomVO room = roomService.updateRoom(id, dto);
        return Result.success(room);
    }

    @Operation(summary = "删除会议室")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@Parameter(description = "会议室ID") @PathVariable Long id) {
        roomService.deleteRoom(id);
        return Result.success();
    }

    @Operation(summary = "获取会议室详情")
    @GetMapping("/{id}")
    public Result<RoomVO> getRoomById(@Parameter(description = "会议室ID") @PathVariable Long id) {
        RoomVO room = roomService.getById(id);
        return Result.success(room);
    }

    @Operation(summary = "查询会议室列表")
    @GetMapping
    public Result<Page<RoomVO>> queryRooms(@Valid RoomQueryDTO dto) {
        Page<RoomVO> rooms = roomService.queryRooms(dto);
        return Result.success(rooms);
    }

    @Operation(summary = "获取所有可用会议室")
    @GetMapping("/list")
    public Result<List<RoomVO>> listAllRooms() {
        List<RoomVO> rooms = roomService.listAllRooms();
        return Result.success(rooms);
    }

    @Operation(summary = "查询会议室可用时间段")
    @GetMapping("/{id}/availability")
    public Result<List<AvailabilitySlotVO>> getAvailability(
            @Parameter(description = "会议室ID") @PathVariable Long id,
            @Parameter(description = "查询日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AvailabilitySlotVO> slots = roomService.getAvailability(id, date);
        return Result.success(slots);
    }

    @Operation(summary = "查询会议室时间表")
    @GetMapping("/{id}/schedule")
    public Result<List<ScheduleSlotVO>> getRoomSchedule(
            @Parameter(description = "会议室ID") @PathVariable Long id,
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<ScheduleSlotVO> slots = roomService.getRoomSchedule(id, startDate, endDate);
        return Result.success(slots);
    }

    @Operation(summary = "查询所有会议室时间表")
    @GetMapping("/schedule")
    public Result<List<ScheduleSlotVO>> getAllRoomsSchedule(
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "会议室ID列表（可选）") @RequestParam(required = false) List<Long> roomIds) {
        List<ScheduleSlotVO> slots = roomService.getAllRoomsSchedule(startDate, endDate, roomIds);
        return Result.success(slots);
    }

    @Operation(summary = "检查时间段是否可用")
    @GetMapping("/{id}/check-availability")
    public Result<Boolean> checkAvailability(
            @Parameter(description = "会议室ID") @PathVariable Long id,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        boolean available = roomService.checkAvailability(id, startTime, endTime);
        return Result.success(available);
    }
}

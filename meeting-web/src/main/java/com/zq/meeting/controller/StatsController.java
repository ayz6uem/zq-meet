package com.zq.meeting.controller;

import com.zq.meeting.common.result.Result;
import com.zq.meeting.entity.dto.StatsQueryDTO;
import com.zq.meeting.entity.vo.RoomUsageStatsVO;
import com.zq.meeting.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Tag(name = "统计分析", description = "统计分析相关接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "获取会议室使用率统计")
    @GetMapping("/usage")
    public Result<RoomUsageStatsVO> getUsageStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long roomId) {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setRoomId(roomId);
        RoomUsageStatsVO stats = statsService.getUsageStats(dto);
        return Result.success(stats);
    }

    @Operation(summary = "导出统计数据为Excel")
    @GetMapping("/usage/export")
    public void exportUsageStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long roomId,
            HttpServletResponse response) throws IOException {
        StatsQueryDTO dto = new StatsQueryDTO();
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setRoomId(roomId);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("会议室使用统计", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        statsService.exportUsageStats(dto, response.getOutputStream());
    }
}

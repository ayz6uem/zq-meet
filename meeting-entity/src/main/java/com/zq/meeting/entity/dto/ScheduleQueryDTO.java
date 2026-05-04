package com.zq.meeting.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "会议室时间表查询请求")
public class ScheduleQueryDTO {

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "会议室ID列表（可选，为空则查询所有）")
    private java.util.List<Long> roomIds;
}

package com.zq.meeting.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "可用时间段查询请求")
public class AvailabilityQueryDTO {

    @NotNull(message = "会议室ID不能为空")
    @Schema(description = "会议室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @NotNull(message = "查询日期不能为空")
    @Schema(description = "查询日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate date;
}

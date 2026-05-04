package com.zq.meeting.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "不可预约时段创建请求")
public class BlackoutCreateDTO {

    @NotNull(message = "会议室ID不能为空")
    @Schema(description = "会议室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @NotBlank(message = "原因不能为空")
    @Schema(description = "原因", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;
}

package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "冲突信息视图对象")
public class ConflictInfoVO {

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "会议标题")
    private String title;

    @Schema(description = "组织者姓名")
    private String organizerName;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "冲突描述")
    private String conflictDescription;
}

package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "时间轴槽位视图对象")
public class ScheduleSlotVO {

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "会议室ID")
    private Long roomId;

    @Schema(description = "会议标题")
    private String title;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态颜色标识：available-绿色，booked-灰色，conflict-红色")
    private String status;

    @Schema(description = "组织者姓名")
    private String organizerName;
}

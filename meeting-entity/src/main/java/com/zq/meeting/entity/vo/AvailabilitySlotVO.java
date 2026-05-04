package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

@Data
@Schema(description = "可用时间段视图对象")
public class AvailabilitySlotVO {

    @Schema(description = "开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    private LocalTime endTime;

    @Schema(description = "是否可用")
    private Boolean available;

    @Schema(description = "预约ID（如果已预约）")
    private Long bookingId;

    @Schema(description = "会议标题（如果已预约）")
    private String meetingTitle;
}

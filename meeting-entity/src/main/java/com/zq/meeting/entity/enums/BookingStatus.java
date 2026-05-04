package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "预约状态")
public enum BookingStatus {

    @Schema(description = "待确认")
    PENDING,

    @Schema(description = "已确认")
    CONFIRMED,

    @Schema(description = "已取消")
    CANCELLED,

    @Schema(description = "已完成")
    COMPLETED,

    @Schema(description = "未出席")
    NO_SHOW
}

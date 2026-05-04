package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "会议室状态")
public enum RoomStatus {

    @Schema(description = "可用")
    AVAILABLE,

    @Schema(description = "维护中")
    MAINTENANCE,

    @Schema(description = "已禁用")
    DISABLED
}

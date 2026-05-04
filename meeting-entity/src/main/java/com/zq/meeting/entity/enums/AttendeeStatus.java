package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "参会人状态")
public enum AttendeeStatus {

    @Schema(description = "待回复")
    PENDING,

    @Schema(description = "接受")
    ACCEPTED,

    @Schema(description = "拒绝")
    DECLINED,

    @Schema(description = "已签到")
    CHECKED_IN
}

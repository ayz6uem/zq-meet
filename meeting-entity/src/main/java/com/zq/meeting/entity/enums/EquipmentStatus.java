package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "设备状态")
public enum EquipmentStatus {

    @Schema(description = "正常")
    NORMAL,

    @Schema(description = "故障")
    FAULTY,

    @Schema(description = "维护中")
    MAINTENANCE
}

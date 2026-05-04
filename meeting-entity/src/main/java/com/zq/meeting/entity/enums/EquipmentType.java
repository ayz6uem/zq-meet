package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "设备类型")
public enum EquipmentType {

    @Schema(description = "投影仪")
    PROJECTOR,

    @Schema(description = "白板")
    WHITEBOARD,

    @Schema(description = "视频会议系统")
    VIDEO_CONF,

    @Schema(description = "音响系统")
    SPEAKER
}

package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "签到方式")
public enum CheckInMethod {

    @Schema(description = "二维码签到")
    QR_CODE,

    @Schema(description = "手动签到")
    MANUAL,

    @Schema(description = "签到码签到")
    CODE
}

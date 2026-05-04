package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.CheckInMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "签到请求")
public class CheckInRequestDTO {

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "签到码（当方式为CODE时必填）")
    private String checkInCode;

    @Schema(description = "签到方式")
    private CheckInMethod checkInMethod;

    @Schema(description = "设备信息")
    private String deviceInfo;
}

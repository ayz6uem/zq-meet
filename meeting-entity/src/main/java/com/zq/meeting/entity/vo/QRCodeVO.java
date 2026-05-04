package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "签到二维码视图对象")
public class QRCodeVO {

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "签到码")
    private String checkInCode;

    @Schema(description = "二维码内容URL（用于扫码签到）")
    private String qrContent;

    @Schema(description = "二维码图片Base64")
    private String qrImageBase64;

    @Schema(description = "会议标题")
    private String meetingTitle;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "会议室名称")
    private String roomName;
}

package com.zq.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.meeting.entity.enums.CheckInMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("check_in_record")
@Schema(description = "签到记录实体")
public class CheckInRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "签到记录ID")
    private Long id;

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "签到时间")
    private LocalDateTime checkInAt;

    @Schema(description = "签到方式")
    private CheckInMethod checkInMethod;

    @Schema(description = "设备信息（如IP地址、设备型号等）")
    private String deviceInfo;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

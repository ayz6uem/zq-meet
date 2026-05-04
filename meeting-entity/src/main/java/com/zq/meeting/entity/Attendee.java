package com.zq.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.entity.enums.CheckInMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("attendee")
@Schema(description = "参会人实体")
public class Attendee {

    @TableId(type = IdType.AUTO)
    @Schema(description = "参会记录ID")
    private Long id;

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "参会状态")
    private AttendeeStatus status;

    @Schema(description = "回复时间")
    private LocalDateTime respondedAt;

    @Schema(description = "签到时间")
    private LocalDateTime checkInAt;

    @Schema(description = "签到方式")
    private CheckInMethod checkInMethod;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}

package com.zq.meeting.entity.vo;

import com.zq.meeting.entity.enums.AttendeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "用户视图对象")
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "部门")
    private String department;

    @Schema(description = "角色：USER-普通用户，ADMIN-管理员")
    private String role;

    @Schema(description = "参会状态（仅在会议上下文中使用）")
    private AttendeeStatus attendeeStatus;

    @Schema(description = "签到时间（仅在会议上下文中使用）")
    private LocalDateTime checkInAt;
}

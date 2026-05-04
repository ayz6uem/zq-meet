package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.AttendeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "参会人回复请求")
public class AttendeeRespondDTO {

    @NotNull(message = "回复状态不能为空")
    @Schema(description = "回复状态：ACCEPTED-接受，DECLINED-拒绝", requiredMode = Schema.RequiredMode.REQUIRED)
    private AttendeeStatus status;
}

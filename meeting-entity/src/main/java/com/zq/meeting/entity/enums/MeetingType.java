package com.zq.meeting.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "会议类型")
public enum MeetingType {

    @Schema(description = "例会")
    REGULAR,

    @Schema(description = "培训")
    TRAINING,

    @Schema(description = "面试")
    INTERVIEW,

    @Schema(description = "客户会议")
    CLIENT,

    @Schema(description = "其他")
    OTHER
}

package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.MeetingType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "会议预约更新请求")
public class BookingUpdateDTO {

    @Schema(description = "会议标题")
    private String title;

    @Schema(description = "会议描述")
    private String description;

    @Schema(description = "会议类型")
    private MeetingType meetingType;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "参会人ID列表")
    private List<Long> attendeeIds;
}

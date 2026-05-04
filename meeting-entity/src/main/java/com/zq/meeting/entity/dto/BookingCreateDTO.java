package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.MeetingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "会议预约创建请求")
public class BookingCreateDTO {

    @NotNull(message = "会议室ID不能为空")
    @Schema(description = "会议室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @NotBlank(message = "会议标题不能为空")
    @Schema(description = "会议标题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "会议描述")
    private String description;

    @Schema(description = "会议类型")
    private MeetingType meetingType;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @Schema(description = "参会人ID列表")
    private List<Long> attendeeIds;

    @Schema(description = "是否周期性会议")
    private Boolean recurring = false;

    @Schema(description = "周期性会议规则")
    private RecurringRuleDTO recurringRule;

    @Data
    @Schema(description = "周期性会议规则")
    public static class RecurringRuleDTO {

        @Schema(description = "频率：WEEKLY-周，BIWEEKLY-双周")
        private String frequency;

        @Schema(description = "重复的星期几：1-周一，2-周二...7-周日")
        private List<Integer> weekDays;

        @Schema(description = "结束日期")
        private LocalDateTime endDate;
    }
}

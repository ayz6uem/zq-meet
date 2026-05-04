package com.zq.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.MeetingType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("room_booking")
@Schema(description = "会议预约实体")
public class RoomBooking {

    @TableId(type = IdType.AUTO)
    @Schema(description = "预约ID")
    private Long id;

    @Schema(description = "会议室ID")
    private Long roomId;

    @Schema(description = "组织者ID")
    private Long organizerId;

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

    @TableField(typeHandler = org.apache.ibatis.type.JsonTypeHandler.class)
    @Schema(description = "参会人ID列表")
    private List<Long> attendeeIds;

    @Schema(description = "参会人数")
    private Integer attendeeCount;

    @Schema(description = "预约状态")
    private BookingStatus status;

    @TableField(typeHandler = org.apache.ibatis.type.JsonTypeHandler.class)
    @Schema(description = "周期性会议规则（JSON格式）")
    private RecurringRule recurringRule;

    @Schema(description = "6位签到码")
    private String checkInCode;

    @Schema(description = "周期性会议父ID（用于标识同一系列的会议）")
    private Long parentId;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @TableLogic
    @Schema(description = "逻辑删除标记")
    private Integer deleted;

    @Data
    @Schema(description = "周期性会议规则")
    public static class RecurringRule {

        @Schema(description = "频率：WEEKLY-周，BIWEEKLY-双周")
        private String frequency;

        @Schema(description = "重复的星期几：1-周一，2-周二...7-周日")
        private List<Integer> weekDays;

        @Schema(description = "结束日期")
        private LocalDateTime endDate;
    }
}

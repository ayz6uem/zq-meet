package com.zq.meeting.entity.vo;

import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.enums.MeetingType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "会议预约视图对象")
public class BookingVO {

    @Schema(description = "预约ID")
    private Long id;

    @Schema(description = "会议室ID")
    private Long roomId;

    @Schema(description = "会议室名称")
    private String roomName;

    @Schema(description = "组织者ID")
    private Long organizerId;

    @Schema(description = "组织者姓名")
    private String organizerName;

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

    @Schema(description = "参会人列表")
    private List<UserVO> attendees;

    @Schema(description = "参会人数")
    private Integer attendeeCount;

    @Schema(description = "预约状态")
    private BookingStatus status;

    @Schema(description = "周期性会议规则")
    private RoomBooking.RecurringRule recurringRule;

    @Schema(description = "6位签到码（会前15分钟生成）")
    private String checkInCode;

    @Schema(description = "是否周期性会议")
    private Boolean isRecurring;

    @Schema(description = "周期性会议父ID")
    private Long parentId;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

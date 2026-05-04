package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "签到统计视图对象")
public class CheckInStatsVO {

    @Schema(description = "预约ID")
    private Long bookingId;

    @Schema(description = "会议标题")
    private String title;

    @Schema(description = "应到人数")
    private Integer expectedCount;

    @Schema(description = "实到人数")
    private Integer actualCount;

    @Schema(description = "缺勤人数")
    private Integer absentCount;

    @Schema(description = "已签到列表")
    private List<UserVO> checkedInList;

    @Schema(description = "缺勤列表")
    private List<UserVO> absentList;
}

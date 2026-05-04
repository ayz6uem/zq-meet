package com.zq.meeting.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(description = "会议室使用率统计视图对象")
public class RoomUsageStatsVO {

    @Schema(description = "各会议室使用率")
    private List<RoomUsage> roomUsages;

    @Schema(description = "高峰时段分布（小时-次数）")
    private Map<Integer, Long> peakHours;

    @Schema(description = "部门会议量排名")
    private List<DepartmentStats> departmentRankings;

    @Schema(description = "平均会议时长（分钟）")
    private BigDecimal avgMeetingDuration;

    @Data
    @Schema(description = "会议室使用统计")
    public static class RoomUsage {
        @Schema(description = "会议室ID")
        private Long roomId;

        @Schema(description = "会议室名称")
        private String roomName;

        @Schema(description = "已预约时长（分钟）")
        private Long bookedMinutes;

        @Schema(description = "可预约时长（分钟）")
        private Long totalMinutes;

        @Schema(description = "使用率百分比")
        private BigDecimal usageRate;
    }

    @Data
    @Schema(description = "部门会议统计")
    public static class DepartmentStats {
        @Schema(description = "部门名称")
        private String department;

        @Schema(description = "会议数量")
        private Long meetingCount;
    }
}

package com.zq.meeting.entity.vo;

import com.zq.meeting.entity.enums.EquipmentType;
import com.zq.meeting.entity.enums.RoomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "会议室视图对象")
public class RoomVO {

    @Schema(description = "会议室ID")
    private Long id;

    @Schema(description = "会议室名称")
    private String name;

    @Schema(description = "所在楼栋")
    private String building;

    @Schema(description = "所在楼层")
    private Integer floor;

    @Schema(description = "容纳人数")
    private Integer capacity;

    @Schema(description = "设备列表")
    private List<EquipmentType> equipment;

    @Schema(description = "实景图片URL列表")
    private List<String> images;

    @Schema(description = "会议室状态")
    private RoomStatus status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

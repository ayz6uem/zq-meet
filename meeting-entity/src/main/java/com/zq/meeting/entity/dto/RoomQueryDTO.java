package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.EquipmentType;
import com.zq.meeting.entity.enums.RoomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "会议室查询条件")
public class RoomQueryDTO {

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "最小容量")
    private Integer minCapacity;

    @Schema(description = "设备类型列表")
    private List<EquipmentType> equipment;

    @Schema(description = "状态")
    private RoomStatus status;

    @Schema(description = "关键词搜索（名称、楼栋）")
    private String keyword;

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", defaultValue = "10")
    private Integer pageSize = 10;
}

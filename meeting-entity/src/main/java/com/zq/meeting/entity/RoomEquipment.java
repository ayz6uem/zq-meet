package com.zq.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.meeting.entity.enums.EquipmentStatus;
import com.zq.meeting.entity.enums.EquipmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room_equipment")
@Schema(description = "会议室设备实体")
public class RoomEquipment {

    @TableId(type = IdType.AUTO)
    @Schema(description = "设备ID")
    private Long id;

    @Schema(description = "会议室ID")
    private Long roomId;

    @Schema(description = "设备类型")
    private EquipmentType equipmentType;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "型号")
    private String model;

    @Schema(description = "设备状态")
    private EquipmentStatus status;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @TableLogic
    @Schema(description = "逻辑删除标记")
    private Integer deleted;
}

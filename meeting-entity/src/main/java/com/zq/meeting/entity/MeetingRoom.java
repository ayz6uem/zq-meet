package com.zq.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.meeting.entity.enums.EquipmentType;
import com.zq.meeting.entity.enums.RoomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("meeting_room")
@Schema(description = "会议室实体")
public class MeetingRoom {

    @TableId(type = IdType.AUTO)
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

    @TableField(typeHandler = org.apache.ibatis.type.JsonTypeHandler.class)
    @Schema(description = "设备列表")
    private List<EquipmentType> equipment;

    @TableField(typeHandler = org.apache.ibatis.type.JsonTypeHandler.class)
    @Schema(description = "实景图片URL列表")
    private List<String> images;

    @Schema(description = "会议室状态")
    private RoomStatus status;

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

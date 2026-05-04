package com.zq.meeting.entity.dto;

import com.zq.meeting.entity.enums.EquipmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "会议室创建/更新请求")
public class RoomCreateDTO {

    @NotBlank(message = "会议室名称不能为空")
    @Schema(description = "会议室名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "楼栋不能为空")
    @Schema(description = "所在楼栋", requiredMode = Schema.RequiredMode.REQUIRED)
    private String building;

    @NotNull(message = "楼层不能为空")
    @Schema(description = "所在楼层", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer floor;

    @NotNull(message = "容量不能为空")
    @Positive(message = "容量必须大于0")
    @Schema(description = "容纳人数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer capacity;

    @Schema(description = "设备列表")
    private List<EquipmentType> equipment;

    @Schema(description = "实景图片URL列表")
    private List<String> images;
}

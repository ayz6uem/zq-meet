package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.RoomEquipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoomEquipmentMapper extends BaseMapper<RoomEquipment> {

    @Select("SELECT * FROM room_equipment WHERE room_id = #{roomId} AND deleted = 0")
    List<RoomEquipment> findByRoomId(@Param("roomId") Long roomId);
}

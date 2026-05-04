package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.BookingBlackout;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BookingBlackoutMapper extends BaseMapper<BookingBlackout> {

    @Select("SELECT * FROM booking_blackout WHERE room_id = #{roomId} " +
            "AND ((start_time < #{endTime} AND end_time > #{startTime})) " +
            "AND deleted = 0")
    List<BookingBlackout> findConflictingBlackouts(@Param("roomId") Long roomId,
                                                      @Param("startTime") LocalDateTime startTime,
                                                      @Param("endTime") LocalDateTime endTime);

    @Select("SELECT * FROM booking_blackout WHERE room_id = #{roomId} " +
            "AND DATE(start_time) = DATE(#{date}) " +
            "AND deleted = 0 " +
            "ORDER BY start_time")
    List<BookingBlackout> findByRoomAndDate(@Param("roomId") Long roomId,
                                               @Param("date") LocalDateTime date);
}

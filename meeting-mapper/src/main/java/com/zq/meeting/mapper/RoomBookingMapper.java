package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.RoomBooking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface RoomBookingMapper extends BaseMapper<RoomBooking> {

    @Select("SELECT * FROM room_booking WHERE room_id = #{roomId} " +
            "AND status NOT IN ('CANCELLED', 'NO_SHOW') " +
            "AND ((start_time < #{endTime} AND end_time > #{startTime})) " +
            "AND deleted = 0")
    List<RoomBooking> findConflictingBookings(@Param("roomId") Long roomId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime);

    @Select("SELECT * FROM room_booking WHERE room_id = #{roomId} " +
            "AND status NOT IN ('CANCELLED', 'NO_SHOW') " +
            "AND DATE(start_time) = DATE(#{date}) " +
            "AND deleted = 0 " +
            "ORDER BY start_time")
    List<RoomBooking> findByRoomAndDate(@Param("roomId") Long roomId,
                                          @Param("date") LocalDateTime date);

    @Select("SELECT * FROM room_booking WHERE organizer_id = #{organizerId} " +
            "AND deleted = 0 " +
            "ORDER BY start_time DESC")
    List<RoomBooking> findByOrganizerId(@Param("organizerId") Long organizerId);

    @Select("SELECT * FROM room_booking WHERE id IN " +
            "(SELECT booking_id FROM attendee WHERE user_id = #{userId}) " +
            "AND deleted = 0 " +
            "ORDER BY start_time DESC")
    List<RoomBooking> findByAttendeeUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM room_booking WHERE " +
            "start_time >= #{start} AND start_time <= #{end} " +
            "AND status NOT IN ('CANCELLED', 'NO_SHOW') " +
            "AND deleted = 0")
    List<RoomBooking> findByTimeRange(@Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);

    @Select("SELECT * FROM room_booking WHERE " +
            "DATE(start_time) = CURDATE() " +
            "AND status = 'CONFIRMED' " +
            "AND check_in_code IS NULL " +
            "AND TIMESTAMPDIFF(MINUTE, NOW(), start_time) <= 15 " +
            "AND deleted = 0")
    List<RoomBooking> findBookingsNeedingCheckInCode();

    @Select("SELECT * FROM room_booking WHERE " +
            "status = 'CONFIRMED' " +
            "AND start_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE) " +
            "AND NOT EXISTS (SELECT 1 FROM check_in_record WHERE booking_id = room_booking.id) " +
            "AND deleted = 0")
    List<RoomBooking> findNoShowBookings();

    @Select("SELECT * FROM room_booking WHERE check_in_code = #{checkInCode} " +
            "AND status = 'CONFIRMED' " +
            "AND deleted = 0")
    RoomBooking findByCheckInCode(@Param("checkInCode") String checkInCode);
}

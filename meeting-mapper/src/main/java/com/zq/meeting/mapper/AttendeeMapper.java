package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.Attendee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AttendeeMapper extends BaseMapper<Attendee> {

    @Select("SELECT * FROM attendee WHERE booking_id = #{bookingId}")
    List<Attendee> findByBookingId(@Param("bookingId") Long bookingId);

    @Select("SELECT * FROM attendee WHERE booking_id = #{bookingId} AND user_id = #{userId}")
    Attendee findByBookingIdAndUserId(@Param("bookingId") Long bookingId,
                                        @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM attendee WHERE booking_id = #{bookingId} AND status = 'CHECKED_IN'")
    long countCheckedInByBookingId(@Param("bookingId") Long bookingId);

    @Select("SELECT COUNT(*) FROM attendee WHERE booking_id = #{bookingId}")
    long countTotalByBookingId(@Param("bookingId") Long bookingId);
}

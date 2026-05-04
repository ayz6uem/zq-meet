package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.CheckInRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CheckInRecordMapper extends BaseMapper<CheckInRecord> {

    @Select("SELECT * FROM check_in_record WHERE booking_id = #{bookingId}")
    List<CheckInRecord> findByBookingId(@Param("bookingId") Long bookingId);

    @Select("SELECT * FROM check_in_record WHERE booking_id = #{bookingId} AND user_id = #{userId}")
    CheckInRecord findByBookingIdAndUserId(@Param("bookingId") Long bookingId,
                                              @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM check_in_record WHERE booking_id = #{bookingId} AND user_id = #{userId}")
    long existsByBookingIdAndUserId(@Param("bookingId") Long bookingId,
                                      @Param("userId") Long userId);
}

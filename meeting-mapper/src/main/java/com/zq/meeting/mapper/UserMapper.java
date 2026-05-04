package com.zq.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.meeting.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username} AND deleted = 0")
    User findByUsername(@Param("username") String username);

    @Select("SELECT * FROM user WHERE name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR username LIKE CONCAT('%', #{keyword}, '%') " +
            "AND deleted = 0")
    List<User> searchByNameOrUsername(@Param("keyword") String keyword);

    @Select("SELECT * FROM user WHERE id IN " +
            "(SELECT user_id FROM attendee WHERE booking_id = #{bookingId} AND status = 'DECLINED') " +
            "AND deleted = 0")
    List<User> findDeclinedAttendeesByBookingId(@Param("bookingId") Long bookingId);
}

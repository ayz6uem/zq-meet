package com.zq.meeting.entity.mapper;

import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.BookingCreateDTO;
import com.zq.meeting.entity.dto.RoomCreateDTO;
import com.zq.meeting.entity.vo.BookingVO;
import com.zq.meeting.entity.vo.RoomVO;
import com.zq.meeting.entity.vo.UserVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EntityMapper {

    RoomVO toRoomVO(MeetingRoom room);

    List<RoomVO> toRoomVOList(List<MeetingRoom> rooms);

    @Mapping(target = "isRecurring", expression = "java(booking.getRecurringRule() != null)")
    @Mapping(target = "roomName", ignore = true)
    @Mapping(target = "organizerName", ignore = true)
    @Mapping(target = "attendees", ignore = true)
    BookingVO toBookingVO(RoomBooking booking);

    List<BookingVO> toBookingVOList(List<RoomBooking> bookings);

    UserVO toUserVO(User user);

    List<UserVO> toUserVOList(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    MeetingRoom toMeetingRoom(RoomCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizerId", ignore = true)
    @Mapping(target = "attendeeCount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "checkInCode", ignore = true)
    @Mapping(target = "parentId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "recurringRule", source = "recurringRule")
    RoomBooking toRoomBooking(BookingCreateDTO dto);

    @Mapping(target = "recurringRule", expression = "java(dto.getRecurring() ? toRecurringRule(dto.getRecurringRule()) : null)")
    default RoomBooking.RecurringRule toRecurringRule(BookingCreateDTO.RecurringRuleDTO dto) {
        if (dto == null) {
            return null;
        }
        RoomBooking.RecurringRule rule = new RoomBooking.RecurringRule();
        rule.setFrequency(dto.getFrequency());
        rule.setWeekDays(dto.getWeekDays());
        rule.setEndDate(dto.getEndDate());
        return rule;
    }
}

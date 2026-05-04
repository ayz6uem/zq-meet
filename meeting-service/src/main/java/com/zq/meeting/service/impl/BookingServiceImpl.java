package com.zq.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.meeting.common.constant.MeetingConstants;
import com.zq.meeting.common.exception.BusinessException;
import com.zq.meeting.common.util.CheckInCodeGenerator;
import com.zq.meeting.common.util.QRCodeGenerator;
import com.zq.meeting.common.util.RecurringDateCalculator;
import com.zq.meeting.common.util.TimeConflictChecker;
import com.zq.meeting.entity.Attendee;
import com.zq.meeting.entity.MeetingRoom;
import com.zq.meeting.entity.RoomBooking;
import com.zq.meeting.entity.User;
import com.zq.meeting.entity.dto.BookingCreateDTO;
import com.zq.meeting.entity.dto.BookingUpdateDTO;
import com.zq.meeting.entity.enums.AttendeeStatus;
import com.zq.meeting.entity.enums.BookingStatus;
import com.zq.meeting.entity.mapper.EntityMapper;
import com.zq.meeting.entity.vo.BookingVO;
import com.zq.meeting.entity.vo.ConflictInfoVO;
import com.zq.meeting.entity.vo.QRCodeVO;
import com.zq.meeting.mapper.*;
import com.zq.meeting.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final RoomBookingMapper bookingMapper;
    private final MeetingRoomMapper roomMapper;
    private final AttendeeMapper attendeeMapper;
    private final UserMapper userMapper;
    private final EntityMapper entityMapper;

    @Override
    @Transactional
    public BookingVO createBooking(BookingCreateDTO dto, Long organizerId) {
        validateBookingTime(dto.getStartTime(), dto.getEndTime());
        
        MeetingRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw BusinessException.notFound("会议室不存在");
        }

        List<ConflictInfoVO> conflicts = checkConflicts(dto.getRoomId(), dto);
        if (!conflicts.isEmpty()) {
            throw BusinessException.conflict("预约时间冲突：" + conflicts.get(0).getConflictDescription());
        }

        if (Boolean.TRUE.equals(dto.getRecurring()) && dto.getRecurringRule() != null) {
            return createRecurringBookings(dto, organizerId);
        }

        return createSingleBooking(dto, organizerId, null);
    }

    private BookingVO createSingleBooking(BookingCreateDTO dto, Long organizerId, Long parentId) {
        RoomBooking booking = new RoomBooking();
        booking.setRoomId(dto.getRoomId());
        booking.setOrganizerId(organizerId);
        booking.setTitle(dto.getTitle());
        booking.setDescription(dto.getDescription());
        booking.setMeetingType(dto.getMeetingType());
        booking.setStartTime(dto.getStartTime());
        booking.setEndTime(dto.getEndTime());
        booking.setAttendeeIds(dto.getAttendeeIds());
        booking.setAttendeeCount(dto.getAttendeeIds() != null ? dto.getAttendeeIds().size() : 0);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setParentId(parentId);
        
        if (parentId == null && dto.getRecurringRule() != null) {
            RoomBooking.RecurringRule rule = new RoomBooking.RecurringRule();
            rule.setFrequency(dto.getRecurringRule().getFrequency());
            rule.setWeekDays(dto.getRecurringRule().getWeekDays());
            rule.setEndDate(dto.getRecurringRule().getEndDate());
            booking.setRecurringRule(rule);
        }

        bookingMapper.insert(booking);
        createAttendees(booking.getId(), dto.getAttendeeIds());

        return toBookingVO(booking);
    }

    private BookingVO createRecurringBookings(BookingCreateDTO dto, Long organizerId) {
        BookingCreateDTO.RecurringRuleDTO rule = dto.getRecurringRule();
        
        List<RecurringDateCalculator.TimeSlot> slots = RecurringDateCalculator.generateRecurringSlots(
                dto.getStartTime(),
                dto.getEndTime(),
                rule.getFrequency(),
                rule.getWeekDays(),
                rule.getEndDate()
        );

        if (slots.isEmpty()) {
            throw BusinessException.badRequest("周期性会议规则无效，未生成任何会议实例");
        }

        for (RecurringDateCalculator.TimeSlot slot : slots) {
            if (!checkAvailability(dto.getRoomId(), slot.getStart(), slot.getEnd())) {
                throw BusinessException.conflict("周期性会议存在时间冲突，请检查规则");
            }
        }

        BookingCreateDTO firstDto = new BookingCreateDTO();
        firstDto.setRoomId(dto.getRoomId());
        firstDto.setTitle(dto.getTitle());
        firstDto.setDescription(dto.getDescription());
        firstDto.setMeetingType(dto.getMeetingType());
        firstDto.setStartTime(slots.get(0).getStart());
        firstDto.setEndTime(slots.get(0).getEnd());
        firstDto.setAttendeeIds(dto.getAttendeeIds());
        firstDto.setRecurringRule(rule);

        BookingVO firstBooking = createSingleBooking(firstDto, organizerId, null);
        Long parentId = firstBooking.getId();

        for (int i = 1; i < slots.size(); i++) {
            RecurringDateCalculator.TimeSlot slot = slots.get(i);
            BookingCreateDTO slotDto = new BookingCreateDTO();
            slotDto.setRoomId(dto.getRoomId());
            slotDto.setTitle(dto.getTitle());
            slotDto.setDescription(dto.getDescription());
            slotDto.setMeetingType(dto.getMeetingType());
            slotDto.setStartTime(slot.getStart());
            slotDto.setEndTime(slot.getEnd());
            slotDto.setAttendeeIds(dto.getAttendeeIds());
            createSingleBooking(slotDto, organizerId, parentId);
        }

        return firstBooking;
    }

    private void createAttendees(Long bookingId, List<Long> attendeeIds) {
        if (attendeeIds == null || attendeeIds.isEmpty()) {
            return;
        }

        Set<Long> uniqueIds = new HashSet<>(attendeeIds);
        for (Long userId : uniqueIds) {
            Attendee attendee = new Attendee();
            attendee.setBookingId(bookingId);
            attendee.setUserId(userId);
            attendee.setStatus(AttendeeStatus.PENDING);
            attendeeMapper.insert(attendee);
        }
    }

    private void validateBookingTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw BusinessException.badRequest("开始时间和结束时间不能为空");
        }

        if (startTime.isAfter(endTime)) {
            throw BusinessException.badRequest("开始时间不能晚于结束时间");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw BusinessException.badRequest("不能预约过去的时间");
        }

        long durationMinutes = Duration.between(startTime, endTime).toMinutes();
        if (durationMinutes < 15) {
            throw BusinessException.badRequest("会议时长不能少于15分钟");
        }

        if (durationMinutes > 480) {
            throw BusinessException.badRequest("会议时长不能超过8小时");
        }
    }

    private boolean checkAvailability(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        List<RoomBooking> conflictingBookings = bookingMapper.findConflictingBookings(roomId, startTime, endTime);
        return conflictingBookings.isEmpty();
    }

    @Override
    @Transactional
    public BookingVO updateBooking(Long id, BookingUpdateDTO dto) {
        RoomBooking booking = getBookingById(id);
        
        if (booking.getStatus() == BookingStatus.CANCELLED || 
            booking.getStatus() == BookingStatus.COMPLETED ||
            booking.getStatus() == BookingStatus.NO_SHOW) {
            throw BusinessException.badRequest("该预约状态不允许修改");
        }

        if (dto.getStartTime() != null || dto.getEndTime() != null) {
            LocalDateTime newStartTime = dto.getStartTime() != null ? dto.getStartTime() : booking.getStartTime();
            LocalDateTime newEndTime = dto.getEndTime() != null ? dto.getEndTime() : booking.getEndTime();
            validateBookingTime(newStartTime, newEndTime);
            
            List<RoomBooking> conflicts = bookingMapper.findConflictingBookings(booking.getRoomId(), newStartTime, newEndTime);
            for (RoomBooking conflict : conflicts) {
                if (!conflict.getId().equals(booking.getId())) {
                    throw BusinessException.conflict("新时间与已有预约冲突");
                }
            }
        }

        if (dto.getTitle() != null) booking.setTitle(dto.getTitle());
        if (dto.getDescription() != null) booking.setDescription(dto.getDescription());
        if (dto.getMeetingType() != null) booking.setMeetingType(dto.getMeetingType());
        if (dto.getStartTime() != null) booking.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) booking.setEndTime(dto.getEndTime());

        if (dto.getAttendeeIds() != null) {
            updateAttendees(booking.getId(), dto.getAttendeeIds());
            booking.setAttendeeIds(dto.getAttendeeIds());
            booking.setAttendeeCount(dto.getAttendeeIds().size());
        }

        bookingMapper.updateById(booking);
        return toBookingVO(booking);
    }

    private void updateAttendees(Long bookingId, List<Long> newAttendeeIds) {
        List<Attendee> existingAttendees = attendeeMapper.findByBookingId(bookingId);
        Set<Long> existingIds = existingAttendees.stream()
                .map(Attendee::getUserId)
                .collect(Collectors.toSet());
        
        Set<Long> newIds = new HashSet<>(newAttendeeIds);

        for (Long id : newIds) {
            if (!existingIds.contains(id)) {
                Attendee attendee = new Attendee();
                attendee.setBookingId(bookingId);
                attendee.setUserId(id);
                attendee.setStatus(AttendeeStatus.PENDING);
                attendeeMapper.insert(attendee);
            }
        }

        for (Attendee attendee : existingAttendees) {
            if (!newIds.contains(attendee.getUserId())) {
                attendeeMapper.deleteById(attendee.getId());
            }
        }
    }

    @Override
    @Transactional
    public void cancelBooking(Long id, Long userId, boolean isAdmin) {
        RoomBooking booking = getBookingById(id);
        
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw BusinessException.badRequest("该预约已被取消");
        }

        if (!isAdmin && !booking.getOrganizerId().equals(userId)) {
            throw BusinessException.forbidden("没有权限取消该预约");
        }

        LocalDateTime now = LocalDateTime.now();
        long minutesUntilStart = Duration.between(now, booking.getStartTime()).toMinutes();
        
        if (!isAdmin && minutesUntilStart < MeetingConstants.Time.CANCEL_ALLOWED_MINUTES_BEFORE) {
            throw BusinessException.badRequest("会议开始前1小时内不可取消");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingMapper.updateById(booking);
    }

    @Override
    public BookingVO getById(Long id) {
        RoomBooking booking = getBookingById(id);
        return toBookingVO(booking);
    }

    @Override
    public List<BookingVO> getMyBookings(Long userId) {
        List<RoomBooking> organizedBookings = bookingMapper.findByOrganizerId(userId);
        List<RoomBooking> attendingBookings = bookingMapper.findByAttendeeUserId(userId);
        
        Set<Long> seenIds = new HashSet<>();
        List<RoomBooking> allBookings = new ArrayList<>();
        
        for (RoomBooking booking : organizedBookings) {
            if (seenIds.add(booking.getId())) {
                allBookings.add(booking);
            }
        }
        
        for (RoomBooking booking : attendingBookings) {
            if (seenIds.add(booking.getId())) {
                allBookings.add(booking);
            }
        }

        allBookings.sort((a, b) -> b.getStartTime().compareTo(a.getStartTime()));
        
        return allBookings.stream().map(this::toBookingVO).collect(Collectors.toList());
    }

    @Override
    public List<BookingVO> getTodayBookings(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        List<BookingVO> allBookings = getMyBookings(userId);
        
        return allBookings.stream()
                .filter(b -> {
                    LocalDateTime startTime = b.getStartTime();
                    return !startTime.isBefore(startOfDay) && startTime.isBefore(endOfDay);
                })
                .sorted((a, b) -> a.getStartTime().compareTo(b.getStartTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ConflictInfoVO> checkConflicts(Long roomId, BookingCreateDTO dto) {
        List<ConflictInfoVO> conflicts = new ArrayList<>();

        if (Boolean.TRUE.equals(dto.getRecurring()) && dto.getRecurringRule() != null) {
            List<RecurringDateCalculator.TimeSlot> slots = RecurringDateCalculator.generateRecurringSlots(
                    dto.getStartTime(),
                    dto.getEndTime(),
                    dto.getRecurringRule().getFrequency(),
                    dto.getRecurringRule().getWeekDays(),
                    dto.getRecurringRule().getEndDate()
            );

            for (RecurringDateCalculator.TimeSlot slot : slots) {
                List<RoomBooking> conflictingBookings = bookingMapper.findConflictingBookings(roomId, slot.getStart(), slot.getEnd());
                for (RoomBooking booking : conflictingBookings) {
                    conflicts.add(toConflictInfo(booking, slot.getStart(), slot.getEnd()));
                }
            }
        } else {
            List<RoomBooking> conflictingBookings = bookingMapper.findConflictingBookings(roomId, dto.getStartTime(), dto.getEndTime());
            for (RoomBooking booking : conflictingBookings) {
                conflicts.add(toConflictInfo(booking, dto.getStartTime(), dto.getEndTime()));
            }
        }

        return conflicts;
    }

    @Override
    public QRCodeVO getCheckInQRCode(Long bookingId, Long userId) {
        RoomBooking booking = getBookingById(bookingId);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw BusinessException.badRequest("该预约状态不允许签到");
        }

        LocalDateTime now = LocalDateTime.now();
        long minutesUntilStart = Duration.between(now, booking.getStartTime()).toMinutes();
        
        if (minutesUntilStart > MeetingConstants.Time.CHECK_IN_CODE_GENERATE_MINUTES_BEFORE) {
            throw BusinessException.badRequest("签到码将于会前15分钟生成");
        }

        if (booking.getCheckInCode() == null) {
            String code = generateUniqueCheckInCode();
            booking.setCheckInCode(code);
            bookingMapper.updateById(booking);
        }

        QRCodeVO vo = new QRCodeVO();
        vo.setBookingId(booking.getId());
        vo.setCheckInCode(booking.getCheckInCode());
        vo.setMeetingTitle(booking.getTitle());
        vo.setStartTime(booking.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        
        MeetingRoom room = roomMapper.selectById(booking.getRoomId());
        if (room != null) {
            vo.setRoomName(room.getName());
        }

        String qrContent = QRCodeGenerator.generateCheckInContent(booking.getId(), booking.getCheckInCode());
        vo.setQrContent(qrContent);
        vo.setQrImageBase64(QRCodeGenerator.generateBase64(qrContent));

        return vo;
    }

    private String generateUniqueCheckInCode() {
        String code;
        int maxAttempts = 100;
        int attempts = 0;
        
        do {
            code = CheckInCodeGenerator.generate();
            RoomBooking existing = bookingMapper.findByCheckInCode(code);
            if (existing == null) {
                return code;
            }
            attempts++;
        } while (attempts < maxAttempts);
        
        throw BusinessException.conflict("无法生成唯一签到码，请稍后重试");
    }

    @Override
    @Transactional
    public void generateCheckInCodeIfNeeded() {
        List<RoomBooking> bookings = bookingMapper.findBookingsNeedingCheckInCode();
        
        for (RoomBooking booking : bookings) {
            try {
                String code = generateUniqueCheckInCode();
                booking.setCheckInCode(code);
                bookingMapper.updateById(booking);
                log.info("Generated check-in code {} for booking {}", code, booking.getId());
            } catch (Exception e) {
                log.error("Failed to generate check-in code for booking {}", booking.getId(), e);
            }
        }
    }

    @Override
    @Transactional
    public void processNoShowBookings() {
        List<RoomBooking> noShowBookings = bookingMapper.findNoShowBookings();
        
        for (RoomBooking booking : noShowBookings) {
            booking.setStatus(BookingStatus.NO_SHOW);
            bookingMapper.updateById(booking);
            log.info("Marked booking {} as NO_SHOW", booking.getId());
        }
    }

    @Override
    @Transactional
    public void updateBookingStatus(Long bookingId) {
        RoomBooking booking = getBookingById(bookingId);
        LocalDateTime now = LocalDateTime.now();

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            if (now.isAfter(booking.getEndTime())) {
                long checkedInCount = attendeeMapper.countCheckedInByBookingId(bookingId);
                if (checkedInCount > 0) {
                    booking.setStatus(BookingStatus.COMPLETED);
                }
                bookingMapper.updateById(booking);
            }
        }
    }

    private RoomBooking getBookingById(Long id) {
        RoomBooking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw BusinessException.notFound("预约不存在");
        }
        return booking;
    }

    private BookingVO toBookingVO(RoomBooking booking) {
        BookingVO vo = entityMapper.toBookingVO(booking);
        
        MeetingRoom room = roomMapper.selectById(booking.getRoomId());
        if (room != null) {
            vo.setRoomName(room.getName());
        }

        User organizer = userMapper.selectById(booking.getOrganizerId());
        if (organizer != null) {
            vo.setOrganizerName(organizer.getName());
        }

        List<Attendee> attendees = attendeeMapper.findByBookingId(booking.getId());
        if (attendees != null && !attendees.isEmpty()) {
            List<Long> userIds = attendees.stream().map(Attendee::getUserId).collect(Collectors.toList());
            List<User> users = userMapper.selectBatchIds(userIds);
            
            vo.setAttendees(users.stream().map(u -> {
                var userVO = entityMapper.toUserVO(u);
                attendees.stream()
                        .filter(a -> a.getUserId().equals(u.getId()))
                        .findFirst()
                        .ifPresent(a -> {
                            userVO.setAttendeeStatus(a.getStatus());
                            userVO.setCheckInAt(a.getCheckInAt());
                        });
                return userVO;
            }).collect(Collectors.toList()));
        }

        return vo;
    }

    private ConflictInfoVO toConflictInfo(RoomBooking booking, LocalDateTime requestedStart, LocalDateTime requestedEnd) {
        ConflictInfoVO vo = new ConflictInfoVO();
        vo.setBookingId(booking.getId());
        vo.setTitle(booking.getTitle());
        vo.setStartTime(booking.getStartTime());
        vo.setEndTime(booking.getEndTime());

        User organizer = userMapper.selectById(booking.getOrganizerId());
        if (organizer != null) {
            vo.setOrganizerName(organizer.getName());
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        vo.setConflictDescription(String.format("与会议 \"%s\" 冲突 (%s - %s)",
                booking.getTitle(),
                booking.getStartTime().format(formatter),
                booking.getEndTime().format(formatter)));

        return vo;
    }
}

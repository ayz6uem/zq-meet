package com.zq.meeting.config;

import com.zq.meeting.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulingConfig {

    private final BookingService bookingService;

    @Scheduled(fixedRate = 60000)
    public void generateCheckInCodes() {
        log.info("Running scheduled task: generateCheckInCodes");
        bookingService.generateCheckInCodeIfNeeded();
    }

    @Scheduled(fixedRate = 300000)
    public void processNoShowBookings() {
        log.info("Running scheduled task: processNoShowBookings");
        bookingService.processNoShowBookings();
    }
}

package com.zq.meeting.service;

import com.zq.meeting.entity.dto.StatsQueryDTO;
import com.zq.meeting.entity.vo.RoomUsageStatsVO;

import java.io.OutputStream;

public interface StatsService {

    RoomUsageStatsVO getUsageStats(StatsQueryDTO dto);

    void exportUsageStats(StatsQueryDTO dto, OutputStream outputStream);
}

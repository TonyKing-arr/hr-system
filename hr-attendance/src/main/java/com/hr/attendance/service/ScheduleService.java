package com.hr.attendance.service;

import com.hr.attendance.dto.ScheduleRequest;
import com.hr.attendance.dto.ScheduleResult;
import java.util.List;

public interface ScheduleService {
    List<ScheduleResult> generateSchedule(ScheduleRequest request);
    void publishSchedule(Long scheduleId);
    void adjustSchedule(Long scheduleId, ScheduleRequest.Adjustment adjustment);
}
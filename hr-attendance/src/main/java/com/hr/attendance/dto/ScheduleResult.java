package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ScheduleResult {
    private Long scheduleId;
    private Long personId;
    private Long orgId;
    private Long shiftId;
    private String shiftName;
    private LocalDate scheduleDate;
    private String scheduleType;
    private String scheduleStatus;
}
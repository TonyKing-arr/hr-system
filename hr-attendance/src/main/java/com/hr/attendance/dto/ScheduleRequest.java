package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class ScheduleRequest {
    private Long orgId;
    private Long shiftId;
    private List<Long> personIds;
    private LocalDate startDate;
    private LocalDate endDate;

    @Data
    public static class Adjustment {
        private Long scheduleId;
        private Long newShiftId;
        private String reason;
    }
}
package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceCalcResult {
    private Long personId;
    private LocalDate recordDate;
    private String dailyResult;
    private Double actualWorkHours;
    private String clockInStatus;
    private String clockOutStatus;
}
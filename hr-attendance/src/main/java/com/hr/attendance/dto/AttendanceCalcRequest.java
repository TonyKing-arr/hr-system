package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceCalcRequest {
    private Long personId;
    private Long shiftId;
    private LocalDate recordDate;
}
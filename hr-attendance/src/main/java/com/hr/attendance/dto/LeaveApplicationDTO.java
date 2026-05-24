package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveApplicationDTO {
    private String leaveNo;
    private Long personId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalDays;
    private String startPeriod;
    private String endPeriod;
    private String reason;
    private String status;
}
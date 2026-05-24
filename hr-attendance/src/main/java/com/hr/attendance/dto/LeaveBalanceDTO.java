package com.hr.attendance.dto;

import lombok.Data;

@Data
public class LeaveBalanceDTO {
    private Long personId;
    private String year;
    private String leaveType;
    private Double totalDays;
    private Double usedDays;
    private Double remainingDays;
}
package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OvertimeApplicationDTO {
    private String overtimeNo;
    private Long personId;
    private LocalDate overtimeDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double overtimeHours;
    private String overtimeType;
    private String reason;
    private String status;
}
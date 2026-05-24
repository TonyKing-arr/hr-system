package com.hr.performance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PerformancePlanDTO {
    private String planNo;
    private String planName;
    private Integer planYear;
    private String planCycle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String assessmentMethod;
    private String status;
    private Integer participantCount;
    private Integer completedCount;
}
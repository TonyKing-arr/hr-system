package com.hr.performance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PerformancePlanCreateDTO {
    private String planName;
    private Integer planYear;
    private String planCycle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String assessmentMethod;
    private List<String> targetOrgIds;
    private List<String> targetPersonIds;
}
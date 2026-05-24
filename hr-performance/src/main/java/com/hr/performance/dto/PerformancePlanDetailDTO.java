package com.hr.performance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class PerformancePlanDetailDTO {
    private String planNo;
    private String planName;
    private Integer planYear;
    private String planCycle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String assessmentMethod;
    private String status;
    private List<KpiIndicatorDTO> kpiIndicators;
    private List<OkrObjectiveDTO> okrObjectives;
    private List<String> targetOrgs;
    private List<String> targetPersons;
}
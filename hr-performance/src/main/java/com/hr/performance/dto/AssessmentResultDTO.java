package com.hr.performance.dto;

import lombok.Data;

@Data
public class AssessmentResultDTO {
    private Long planId;
    private String planName;
    private Long personId;
    private String personName;
    private Double totalScore;
    private String grade;
    private String level;
    private String improvementPlan;
    private String status;
}